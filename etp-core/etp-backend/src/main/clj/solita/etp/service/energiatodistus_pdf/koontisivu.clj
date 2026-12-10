(ns solita.etp.service.energiatodistus-pdf.koontisivu
  (:require
    [clojure.string :as str]
    [clojure.tools.logging :as log]
    [hiccup.core :refer [h]]
    [solita.common.formats :as formats]
    [solita.etp.service.localization :as loc])
  (:import
    (java.time Instant LocalDate ZoneId)
    (java.time.format DateTimeFormatter)))

(def ^:private datetime-formatter
  (.withZone (DateTimeFormatter/ofPattern "dd.MM.yyyy, HH:mm")
             (ZoneId/of "Europe/Helsinki")))

(def ^:private date-formatter
  (DateTimeFormatter/ofPattern "dd.MM.yyyy"))

(defn- fmt
  "Format number with specified decimal places. Returns empty string for nil."
  [value decimals] (or (formats/format-number value decimals false) ""))

(defn- fullname->firstname-last
  "Converts 'Sukunimi, Etunimi' to 'Etunimi Sukunimi'.
  Logs a warning (with the id) and returns the original if the format is unexpected."
  [fullname id]
  (let [parts (str/split fullname #", " 2)]
    (if (and (= (count parts) 2)
             (not (str/includes? (second parts) ",")))
      (str (second parts) " " (first parts))
      (do (log/warn "Unexpected format of laatija name for id:" id)
          fullname))))

(defn format-allekirjoitusaika
  "Format an instant into the desired format in Europe/Helsinki time.
  Returns empty string for nil."
  [^Instant time]
  (if time
    (.format datetime-formatter time)
    ""))

(defn- format-havainnointikaynti-date
  "Format a LocalDate into dd.MM.yyyy format.
  Returns empty string for nil."
  [^LocalDate date]
  (if date
    (.format date-formatter date)
    ""))

(defn koontisivu [{:keys [energiatodistus kieli]}]
  (let [l (kieli loc/et-pdf-localization)]
    {:page-border? true
     :content
     [:div {:class "koontisivu"}

      [:div {:class "page-section"
             :id    "koontisivu-yleiset-tiedot"}
       [:div {:id "koontisivu-suuruudet"}
        [:dl
         [:div
          [:dt (l :vertailupinta-ala)]
          [:dd {:id "koontisivu-lammitetty-nettoala"}
           (-> energiatodistus
               (get-in [:lahtotiedot :lammitetty-nettoala])
               (fmt 1)
               (str " " (l :m2)))]
          [:dt (l :lammin-ilmatilavuus)]
          [:dd {:id "koontisivu-ilmatilavuus"}
           (-> energiatodistus
               (get-in [:lahtotiedot :rakennusvaippa :ilmatilavuus])
               (fmt 0)
               (str " " (l :m3)))]]
         [:div
          [:dt (l :rakennus-kykenee-reagoimaan)]
          [:dd  {:id "koontisivu-valmius-reagoida-ulkoisiin-signaaleihin"}
            (-> energiatodistus
                :lahtotiedot :energiankulutuksen-valmius-reagoida-ulkoisiin-signaaleihin
                {false :ei true :kylla}
                l)]]]]
       [:h2 (l :lammitysjarjestelma-kuvaus)]

       [:dl {:class "table-description-list koontisivu-lammitys-compact"}
        [:div
         [:dt (str (l :lammitysjarjestelma) ":")]
         [:dd (->> (-> energiatodistus
                       (get-in [:lahtotiedot :lammitys (kieli {:fi :lammitysmuoto-label-fi
                                                               :sv :lammitysmuoto-label-sv})])
                       (str/split #", "))
                   (map (fn [lammitysjarjestelma-label]
                          [:div (h lammitysjarjestelma-label)])))]]
        [:div
         [:dt (str (l :lammonjako) ":")]
         [:dd (-> energiatodistus
                  (get-in [:lahtotiedot :lammitys (kieli {:fi :lammonjako-label-fi
                                                          :sv :lammonjako-label-sv})])
                  h)]]]

       [:dl {:id    "koontisivu-lammonjakojarjestelma"
             :class "table-description-list"}
        [:div
         [:dt (l :lammonjakojarjestelma-lampotila)]
         [:dd {:id "koontisivu-lammonjakojarjestelma-lampotilajousto-value"}
          [:div {:id "lammonjako-lampotilajousto"}
           (-> energiatodistus
               :lahtotiedot :lammitys :lammonjako-lampotilajousto
               {false :ei true :kylla}
               l)]]]]
       [:h2 (l :ilmanvaihtojärjestelmän-kuvaus)]

       [:dl {:class "table-description-list koontisivu-lammitys-compact"}
        [:div
         [:dt (str (l :ilmanvaihtojärjestelmä) ":")]
         [:dd (-> energiatodistus
                  (get-in [:lahtotiedot :ilmanvaihto (kieli {:fi :label-fi
                                                             :sv :label-sv})])
                  h)]]]

       [:h2 (l :toteutunut-ostoenergy-ja-uusiutuva)]
       [:dl {:id "koontisivu-tiedot-ovat-vuodelta-dl"}
        [:dt (l :tiedot-ovat-vuodelta)]
        [:dd (-> energiatodistus :toteutunut-ostoenergiankulutus :tietojen-alkuperavuosi (fmt 0))]]
       [:div {:id "koontisivu-toteutunut-ostoenergia-lisatietoja"}
        (-> energiatodistus
            :toteutunut-ostoenergiankulutus
            (get-in [(kieli {:fi :lisatietoja-fi
                             :sv :lisatietoja-sv})])
            h)]
       [:table {:id "koontisivu-toteutunut-vuosikulutus-table" :class "common-table"}
        [:thead
         [:tr
          [:th]
          [:th (l :kaukolampo-table)]
          [:th (l :sahko-table)]
          [:th (l :uusiutuva-polttoaine-table)]
          [:th (l :fossiilinen-polttoaine-table)]
          [:th (l :kaukojaahdytys-table)]
          [:th (l :uusiutuva-energia-table)]]]
        [:tbody
         [:tr
          [:th (l :kwh-vuosi)]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :kaukolampo-vuosikulutus-yhteensa (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :sahko-vuosikulutus-yhteensa (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :uusiutuvat-polttoaineet-vuosikulutus-yhteensa (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :fossiiliset-polttoaineet-vuosikulutus-yhteensa (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :kaukojaahdytys-vuosikulutus-yhteensa (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :uusiutuva-energia-vuosituotto-yhteensa (fmt 0))]]
         [:tr
          [:th (l :kwh-m2-vuosi)]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :kaukolampo-vuosikulutus-yhteensa-nettoala (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :sahko-vuosikulutus-yhteensa-nettoala (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :uusiutuvat-polttoaineet-vuosikulutus-yhteensa-nettoala (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :fossiiliset-polttoaineet-vuosikulutus-yhteensa-nettoala (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :kaukojaahdytys-vuosikulutus-yhteensa-nettoala (fmt 0))]
          [:td (-> energiatodistus :toteutunut-ostoenergiankulutus :uusiutuva-energia-vuosituotto-yhteensa-nettoala (fmt 0))]]]]
       [:div {:id "toteutunut-energia-info"}
        [:p (l :toteutunut-ostoenergia-info)]]]
      [:div {:class "page-section"
             :id    "koontisivu-keskeiset-toimenpiteet-section"}
       [:h2 (l :keskeiset-toimenpiteet-otsikko)]
       [:p [:strong (l :ei-koske-teksti)]]
       (let [ei-olemassaoleva (not= (get-in energiatodistus [:perustiedot :laatimisvaihe]) 2)
             a-luokka (#{"A" "A+"} (get-in energiatodistus [:tulokset :e-luokka]))]
         (if (-> energiatodistus :perusparannuspassi-valid)
           [:div
            (when ei-olemassaoleva
              [:p (l :toimenpiteet-ei-koske-uudisrakennusta)])
            (when a-luokka
              [:p (l :toimenpiteet-ei-koske-a-luokkaa)])
            [:p (str (l :perusparannuspassi-laadinta)
                     " "
                     (-> energiatodistus :perusparannuspassi-id h))]]
           [:div
            (when ei-olemassaoleva
              [:p (l :toimenpiteet-ei-koske-uudisrakennusta)])
            (when a-luokka
              [:p (l :toimenpiteet-ei-koske-a-luokkaa)])
            (when (and (not ei-olemassaoleva) (not a-luokka))
              (list
                [:p {:id "koontisivu-keskeiset-toimenpiteet"}
                 (-> energiatodistus :perustiedot (get-in [(kieli {:fi :keskeiset-suositukset-fi
                                                                   :sv :keskeiset-suositukset-sv})]) h)]
                [:p (l :toimenpiteet-yksityiskohtaisemmin)]))]))]

      [:div {:class "page-section"
             :id    "koontisivu-havaintokaynti-tyokalu"}
       [:dl {:class "table-description-list"
             :id    "koontisivu-havaintokaynti-tyokalu-dl"}
        [:div
         [:dt (l :havainnointikaynti-ajankohta)]
         [:dd
          [:span
           {:id "koontisivu-havaintokaynti-ajankohta"}
           (-> energiatodistus :perustiedot :havainnointikaynti format-havainnointikaynti-date)]
          " "
          [:span
           {:id "koontisivu-tyokalu"}
           (-> (some-> energiatodistus
                       :perustiedot
                       (get-in [(kieli {:fi :havainnointikayntityyppi-fi
                                        :sv :havainnointikayntityyppi-sv})])
                       str/lower-case)
               (or (l :havainnointikayntityyppi-ei-asetettu))
               h)]]]
        [:div
         [:dt (l :laskentatyokalu-nimi-versio)]
         [:dd (-> energiatodistus :tulokset :laskentatyokalu h)]]]]
      [:div {:class "page-section"
             :id    "koontisivu-laatijan-tiedot"}
       [:dl {:class "table-description-list"
             :id    "koontisivu-laatijan-tiedot-dl"}
        [:div
         [:dt (str (l :yritys) ":")]
         [:dd (-> energiatodistus :perustiedot :yritys :nimi h)]]
        [:div
         [:dt (str (l :sahkoinen-allekirjoitus) ":")]
         [:dd
          (str (-> energiatodistus :laatija-fullname
                   (fullname->firstname-last (-> energiatodistus :laatija-id))
                   h)
               ", "
               (-> energiatodistus :allekirjoitusaika format-allekirjoitusaika))]]]]]}))
