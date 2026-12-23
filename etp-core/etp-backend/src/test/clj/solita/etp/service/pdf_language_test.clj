(ns solita.etp.service.pdf-language-test
  (:require [clojure.java.io :as io]
            [clojure.test :as t]
            [solita.etp.service.complete-energiatodistus :as complete-energiatodistus]
            [solita.etp.service.energiatodistus-pdf :as energiatodistus-pdf]
            [solita.etp.service.perusparannuspassi :as perusparannuspassi]
            [solita.etp.test-data.energiatodistus :as energiatodistus-test-data]
            [solita.etp.test-data.laatija :as laatija]
            [solita.etp.test-data.perusparannuspassi :as ppp-test-data]
            [solita.etp.test-system :as ts])
  (:import (java.time LocalDate)
           (org.apache.pdfbox Loader)
           (org.apache.pdfbox.cos COSName)
           (org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure
            PDStructureElement
            PDStructureNode)))

(t/use-fixtures :each ts/fixture)

(def ^:private expected-language-tags
  {"fi" #{"fi" "fi-FI"}
   "sv" #{"sv" "sv-FI"}})

(defn- structure-elements [node]
  (cond
    (instance? PDStructureElement node)
    (cons node (mapcat structure-elements (.getKids ^PDStructureElement node)))

    (instance? PDStructureNode node)
    (mapcat structure-elements (.getKids ^PDStructureNode node))

    :else nil))

(defn- lang-of [element]
  (.getString (.getCOSObject element) (COSName/getPDFName "Lang")))

(defn- pdf-language-report [pdf-path]
  (with-open [document (Loader/loadPDF (io/file pdf-path))]
    (let [catalog (.getDocumentCatalog document)
          root (.getStructureTreeRoot catalog)
          elements (structure-elements root)
          typed (fn [type] (filterv #(= type (.getStructureType ^PDStructureElement %)) elements))]
      {:catalog (.getLanguage catalog)
       ;; A structure element without its own /Lang inherits the catalog language.
       :document (mapv #(or (lang-of %) (.getLanguage catalog)) (typed "Document"))
       :part (mapv lang-of (typed "Part"))})))

(t/deftest energiatodistus-2027-pdf-language-test
  (let [laatija-id (laatija/insert-suomifi-laatija!
                     {:etunimi "Liisa"
                      :sukunimi "Specimen-Potex"
                      :puhelin "0501234567"
                      :patevyystaso 4
                      :jakeluosoite "Testikatu 1"
                      :postinumero "00100"
                      :postitoimipaikka "Helsinki"
                      :maa "FI"
                      :toteamispaivamaara (LocalDate/of 2025 1 1)
                      :toteaja "ARA"})
        whoami {:id laatija-id :rooli 0 :patevyystaso 4}
        [et-id _] (energiatodistus-test-data/generate-and-insert!
                    2027 true laatija-id)
        ppp-add (-> (ppp-test-data/generate-add et-id)
                    (assoc-in [:vaiheet 0 :tulokset :vaiheen-alku-pvm] (LocalDate/of 2025 1 1)))
        _ (perusparannuspassi/insert-perusparannuspassi!
            (ts/db-user laatija-id)
            whoami
            ppp-add)
        complete-et (complete-energiatodistus/find-complete-energiatodistus
                      ts/*db* whoami et-id)]
    (doseq [[kieli expected-tags] expected-language-tags]
      (t/testing (str "kieli " kieli)
        (let [pdf-path (energiatodistus-pdf/generate-et-pdf-as-file
                         ts/*db* whoami complete-et kieli true "pdf-language")]
          (try
            (let [{:keys [catalog document part]} (pdf-language-report pdf-path)]
              (t/is (contains? expected-tags catalog)
                    "Catalog /Lang should match the document language")
              (t/is (seq document) "PDF should contain a Document structure element")
              (t/is (every? expected-tags document)
                    "Document structure element /Lang should match the document language")
              (t/is (seq part) "PDF should contain Part structure elements")
              (t/is (every? expected-tags part)
                    "Part structure element /Lang should match the document language"))
            (finally
              (io/delete-file pdf-path true))))))))
