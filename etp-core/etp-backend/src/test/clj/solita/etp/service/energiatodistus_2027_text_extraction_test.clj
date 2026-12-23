(ns solita.etp.service.energiatodistus-2027-text-extraction-test
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :as t]
            [solita.etp.service.complete-energiatodistus :as complete-energiatodistus-service]
            [solita.etp.service.energiatodistus-pdf :as energiatodistus-pdf-service]
            [solita.etp.service.pdf :as pdf-service]
            [solita.etp.test-data.energiatodistus :as energiatodistus-test-data]
            [solita.etp.test-data.laatija :as laatija-test-data]
            [solita.etp.test-system :as ts])
  (:import (org.apache.pdfbox Loader)
           (org.apache.pdfbox.text PDFTextStripper)))

(t/use-fixtures :each ts/fixture)

(defn- create-energiatodistus-2027!
  []
  (let [laatijat (laatija-test-data/generate-and-insert! 1)
        laatija-id (-> laatijat keys sort first)
        db (ts/db-user laatija-id)
        whoami {:id laatija-id :rooli 0}
        [energiatodistus-id _] (energiatodistus-test-data/generate-and-insert! 2027 true laatija-id)]
    {:db db
     :whoami whoami
     :energiatodistus-id energiatodistus-id}))

(defn- generate-et-2027-pdf-and-html
  "Generates the ET2027 PDF through the production path. Returns the PDF bytes and
  the HTML document that was handed to OpenHTMLToPDF for rendering."
  [db whoami energiatodistus-id]
  (let [complete-energiatodistus (or (complete-energiatodistus-service/find-complete-energiatodistus db whoami energiatodistus-id)
                                     (throw (ex-info "Energiatodistus was not found"
                                                     {:energiatodistus-id energiatodistus-id})))
        original-html->pdf pdf-service/html->pdf
        rendered-html (atom nil)
        pdf-path (with-redefs [pdf-service/html->pdf (fn [html-doc output-stream]
                                                       (reset! rendered-html html-doc)
                                                       (original-html->pdf html-doc output-stream))]
                   (energiatodistus-pdf-service/generate-et-pdf-as-file db
                                                                        whoami
                                                                        complete-energiatodistus
                                                                        "fi"
                                                                        true
                                                                        "text-extraction-test-signature-id"))]
    (try
      {:pdf-bytes (with-open [pdf-stream (io/input-stream pdf-path)]
                    (.readAllBytes pdf-stream))
       :html @rendered-html}
      (finally
        (io/delete-file pdf-path true)))))

(defn- html-visible-text [html]
  (-> html
      (str/replace #"(?s)<head>.*?</head>" " ")
      (str/replace #"<[^>]+>" " ")
      (str/replace #"&[#\w]+;" " ")))

(defn- pdf-text [pdf-bytes]
  (with-open [document (Loader/loadPDF pdf-bytes)]
    (.getText (PDFTextStripper.) document)))

(defn- html-words
  "Distinct lowercase words of 3+ letters. Shorter tokens are skipped because
  layout merges neighbouring cells in the extracted PDF text."
  [text]
  (->> (re-seq #"\p{L}{3,}" (str/lower-case text))
       distinct))

(defn- missing-words
  "Words of the HTML text that cannot be found from the PDF text. Whitespace is
  ignored in the PDF text since text extraction may split or join words across
  lines and cells."
  [html-text pdf-text]
  (let [pdf-compact (-> pdf-text str/lower-case (str/replace #"\s+" ""))]
    (remove #(str/includes? pdf-compact %) (html-words html-text))))

(t/deftest et2027-pdf-text-extraction-keeps-all-words-test
  (let [{:keys [db whoami energiatodistus-id]} (create-energiatodistus-2027!)
        {:keys [pdf-bytes html]} (generate-et-2027-pdf-and-html db whoami energiatodistus-id)
        missing (missing-words (html-visible-text html) (pdf-text pdf-bytes))]
    (t/is (empty? missing)
          (str (count missing) " words rendered in the ET2027 PDF cannot be found from its extracted text: "
               (pr-str (take 50 missing))))))
