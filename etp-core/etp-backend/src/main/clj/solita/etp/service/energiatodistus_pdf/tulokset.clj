(ns solita.etp.service.energiatodistus-pdf.tulokset
  "E-luvun laskennan tulokset page for Energiatodistus 2027 PDF"
  (:require [solita.common.formats :as formats]
            [solita.etp.service.localization :as loc]))

(defn- fmt
  "Format number with specified decimal places. Returns empty string for nil."
  ([value] (fmt value 0))
  ([value decimals] (or (formats/format-number value decimals false) "")))

(defn- fmt-summa
  "Format a sum value, returning empty string for nil or zero."
  ([value] (fmt-summa value 0))
  ([value decimals]
   (when (and (some? value) (not (zero? value)))
     (fmt value decimals))))

(defn- ostoenergia-row
  [label energiamuoto prefix]
  (let [ostoenergia (get energiamuoto (keyword prefix))
        ostoenergia-netto (get energiamuoto (keyword (str prefix "-nettoala")))
        kerroin (get energiamuoto (keyword (str prefix "-kerroin")))
        kertoimella (get energiamuoto (keyword (str prefix "-kertoimella")))
        kertoimella-netto (get energiamuoto (keyword (str prefix "-nettoala-kertoimella")))]
    [:tr
     [:td {:class "tulokset-label"} label]
     [:td {:class "num"} (fmt ostoenergia)]
     [:td {:class "num"} (fmt ostoenergia-netto)]
     [:td {:class "num"} (fmt kerroin 2)]
     [:td {:class "num"} (fmt kertoimella)]
     [:td {:class "num"} (fmt kertoimella-netto)]]))

(defn- ostoenergia-section
  [energiatodistus l]
  (let [energiamuoto (get-in energiatodistus [:tulokset :kaytettavat-energiamuodot])
        e-luku-value (get-in energiatodistus [:tulokset :e-luku])]
    [:div {:class "tulokset-section"}
     [:table {:class "tulokset-table tulokset-ostoenergia-table tulokset-6col-table"}
      [:colgroup
       [:col ]
       [:col ]
       [:col ]
       [:col ]
       [:col ]
       [:col ]]
      [:thead
       [:tr
        [:th {:class "tulokset-th" :style "text-align:left;"} "\u00a0"]
        [:th {:class "tulokset-th" :colspan "2"} (l :tulokset-laskennallinen-ostoenergia)]
        [:th {:class "tulokset-th" :rowspan "2"}
         (l :tulokset-energiamuodon-kerroin)]
        [:th {:class "tulokset-th" :colspan "2"} (l :tulokset-painotettu-energiankulutus)]]
       [:tr
        [:th {:class "tulokset-th" :style "text-align:left;"} "\u00a0"]
        [:th {:class "tulokset-th-sub"} (l :kwh-vuosi)]
        [:th {:class "tulokset-th-sub"} (l :kwh-m2-vuosi)]
        [:th {:class "tulokset-th-sub"} (loc/with-subscript (l :kwhE-vuosi))]
        [:th {:class "tulokset-th-sub"} (loc/with-subscript (l :kwhE-m2-vuosi))]]]
      [:tbody
       (ostoenergia-row (l :kaukolampo-table) energiamuoto "kaukolampo")
       (ostoenergia-row (l :sahko-table) energiamuoto "sahko")
       (ostoenergia-row (l :uusiutuva-polttoaine-table) energiamuoto "uusiutuva-polttoaine")
       (ostoenergia-row (l :fossiilinen-polttoaine-table) energiamuoto "fossiilinen-polttoaine")
       (ostoenergia-row (l :kaukojaahdytys-table-tulokset) energiamuoto "kaukojaahdytys")
       [:tr
        [:td {:class "tulokset-label"} (l :tulokset-yhteensa)]
        [:td {:class "num"} (fmt-summa (:summa energiamuoto))]
        [:td {:class "num without-border"} ""]
        [:td {:class "num without-border"} ""]
        [:td {:class "num"} (fmt-summa (:kertoimella-summa energiamuoto))]
        [:td {:class "num"} (fmt-summa e-luku-value)]]]]]))

(defn- uusiutuva-row
  [label omavarais kokonaistuotanto field-key]
  (let [hyodynnetty (get omavarais field-key)
        hyodynnetty-netto (get omavarais (keyword (str (name field-key) "-nettoala")))
        kokonais (get kokonaistuotanto field-key)]
    [:tr
     [:td {:class "tulokset-label"} label]
     [:td {:class "num"} (fmt hyodynnetty)]
     [:td {:class "num"} (fmt hyodynnetty-netto)]
     [:td {:class "num"} (fmt kokonais)]]))

(defn- uusiutuva-section
  [energiatodistus l]
  (let [omavarais (get-in energiatodistus [:tulokset :uusiutuvat-omavaraisenergiat])
        kokonaistuotanto (get-in energiatodistus [:tulokset :uusiutuvat-omavaraisenergiat-kokonaistuotanto])]
    [:div {:class "tulokset-section"}
     [:h3 (l :tulokset-uusiutuva-energia)]
     [:table {:class "tulokset-table tulokset-4col-table tulokset-uusiutuva-table"}
      [:colgroup
       [:col ]
       [:col ]
       [:col ]
       [:col ]]
      [:thead
       [:tr
        [:th {:class "tulokset-th" :style "text-align:left;"} "\u00a0"]
        [:th {:class "tulokset-th" :colspan "2"} (l :tulokset-hyodynnetty-osuus)]
        [:th {:class "tulokset-th" :rowspan "2"}
         [:span (str (l :tulokset-kokonaistuotanto))]
         [:br]
         [:span {:class "tulokset-th-unit"} (l :kwh-vuosi)]]]
       [:tr
        [:th {:class "tulokset-th"} "\u00a0"]
        [:th {:class "tulokset-th-sub"} (l :kwh-vuosi)]
        [:th {:class "tulokset-th-sub"} (l :kwh-m2-vuosi)]]]
      [:tbody
       (uusiutuva-row (l :tulokset-aurinkosahko) omavarais kokonaistuotanto :aurinkosahko)
       (uusiutuva-row (l :tulokset-aurinkolampo) omavarais kokonaistuotanto :aurinkolampo)
       (uusiutuva-row (l :tulokset-tuulisahko) omavarais kokonaistuotanto :tuulisahko)
       (uusiutuva-row (l :tulokset-lampopumppu) omavarais kokonaistuotanto :lampopumppu)
       (uusiutuva-row (l :tulokset-muusahko) omavarais kokonaistuotanto :muusahko)
       (uusiutuva-row (l :tulokset-muulampo) omavarais kokonaistuotanto :muulampo)]]]))

(defn- tekniset-cell
  ([value] (tekniset-cell value 0))
  ([value decimals]
   [:td {:class "num"} (if (some? value) (fmt value decimals) "")]))

(defn- tekniset-row
  [label & {:keys [sahko lampo kaukojaahdytys class]}]
  [:tr
   [:td {:class (str "tulokset-label" (when class (str " " class)))} label]
   (tekniset-cell sahko 1)
   (tekniset-cell lampo 1)
   (tekniset-cell kaukojaahdytys 1)])

(defn- tekniset-section
  [energiatodistus l]
  (let [tj (get-in energiatodistus [:tulokset :tekniset-jarjestelmat])]
    [:div {:class "tulokset-section"}
     [:h3 (l :tulokset-tekniset-jarjestelmat)]
     [:table {:class "tulokset-table tulokset-4col-table tulokset-tekniset-table"}
      [:colgroup
       [:col ]
       [:col ]
       [:col ]
       [:col ]]
      [:thead
       [:tr
        [:th {:class "tulokset-th" :style "text-align:left;"} "\u00a0"]
        [:th {:class "tulokset-th"}
         [:span (l :sahko-table)]
         [:br]
         [:span {:class "tulokset-th-unit"} (l :kwh-m2-vuosi)]]
        [:th {:class "tulokset-th"}
         [:span (l :tulokset-lampo)]
         [:br]
         [:span {:class "tulokset-th-unit"} (l :kwh-m2-vuosi)]]
        [:th {:class "tulokset-th"}
         [:span (l :kaukojaahdytys-table-tulokset)]
         [:br]
         [:span {:class "tulokset-th-unit"}
          (l :kwh-m2-vuosi)]]]]
      [:tbody
       (tekniset-row (l :tulokset-lammitysjarjestelma) :class "tulokset-subgroup")
       (tekniset-row (l :tulokset-tilojen-lammitys)
                     :sahko (get-in tj [:tilojen-lammitys :sahko])
                     :lampo (get-in tj [:tilojen-lammitys :lampo])
                     :class "tulokset-indent")
       (tekniset-row (l :tulokset-tuloilman-lammitys)
                     :sahko (get-in tj [:tuloilman-lammitys :sahko])
                     :lampo (get-in tj [:tuloilman-lammitys :lampo])
                     :class "tulokset-indent")
       (tekniset-row (l :tulokset-kayttoveden-valmistus)
                     :sahko (get-in tj [:kayttoveden-valmistus :sahko])
                     :lampo (get-in tj [:kayttoveden-valmistus :lampo])
                     :class "tulokset-indent")
       (tekniset-row (l :tulokset-iv-sahko)
                     :sahko (:iv-sahko tj)
                     :class "tulokset-subgroup")
       (tekniset-row (l :tulokset-jaahdytysjarjestelma)
                     :sahko (get-in tj [:jaahdytys :sahko])
                     :lampo (get-in tj [:jaahdytys :lampo])
                     :kaukojaahdytys (get-in tj [:jaahdytys :kaukojaahdytys])
                     :class "tulokset-subgroup")
       (tekniset-row (l :tulokset-kuluttajalaitteet-ja-valaistus)
                     :sahko (:kuluttajalaitteet-ja-valaistus-sahko tj)
                     :class "tulokset-subgroup")
       [:tr
        [:td {:class "tulokset-label"} (l :tulokset-yhteensa)]
        [:td {:class "num"} (fmt-summa (:sahko-summa tj) 1)]
        [:td {:class "num"} (fmt-summa (:lampo-summa tj) 1)]
        [:td {:class "num"} (fmt-summa (:kaukojaahdytys-summa tj) 1)]]]]]))

(defn- nettotarve-row [label vuosikulutus nettoala]
  [:tr
   [:td {:class "tulokset-label"} label]
   [:td {:class "num"} (fmt vuosikulutus)]
   [:td {:class "num"} (fmt nettoala)]])

(defn- nettotarve-section
  [energiatodistus l]
  (let [nt (get-in energiatodistus [:tulokset :nettotarve])]
    [:div {:class "tulokset-section"}
     [:h3 (l :tulokset-nettotarve)]
     [:table {:class "tulokset-table tulokset-3col-table tulokset-nettotarve-table"}
      [:colgroup
       [:col ]
       [:col ]
       [:col ]]
      [:thead
       [:tr
        [:th {:class "tulokset-th" :style "text-align:left;"} "\u00a0"]
        [:th {:class "tulokset-th"}
         [:span {:class "tulokset-th-unit"} (l :kwh-vuosi)]]
        [:th {:class "tulokset-th"}
         [:span {:class "tulokset-th-unit"} (l :kwh-m2-vuosi)]]]]
      [:tbody
       (nettotarve-row (l :tulokset-tilojen-lammitys)
                       (:tilojen-lammitys-vuosikulutus nt)
                       (:tilojen-lammitys-vuosikulutus-nettoala nt))
       (nettotarve-row (l :tulokset-ilmanvaihdon-lammitys)
                       (:ilmanvaihdon-lammitys-vuosikulutus nt)
                       (:ilmanvaihdon-lammitys-vuosikulutus-nettoala nt))
       (nettotarve-row (l :tulokset-kayttoveden-valmistus)
                       (:kayttoveden-valmistus-vuosikulutus nt)
                       (:kayttoveden-valmistus-vuosikulutus-nettoala nt))
       (nettotarve-row (l :tulokset-jaahdytys)
                       (:jaahdytys-vuosikulutus nt)
                       (:jaahdytys-vuosikulutus-nettoala nt))]]]))

(defn- lampokuormat-row [label vuosikulutus nettoala]
  [:tr
   [:td {:class "tulokset-label"} label]
   [:td {:class "num"} (fmt vuosikulutus)]
   [:td {:class "num"} (fmt nettoala)]])

(defn- lampokuormat-section
  [energiatodistus l]
  (let [lk (get-in energiatodistus [:tulokset :lampokuormat])]
    [:div {:class "tulokset-section"}
     [:h3 (l :tulokset-lampokuormat)]
     [:table {:class "tulokset-table tulokset-3col-table tulokset-lampokuormat-table"}
      [:colgroup
       [:col ]
       [:col ]
       [:col ]]
      [:thead
       [:tr
        [:th {:class "tulokset-th" :style "text-align:left;"} "\u00a0"]
        [:th {:class "tulokset-th"}
         [:span {:class "tulokset-th-unit"} (l :kwh-vuosi)]]
        [:th {:class "tulokset-th"}
         [:span {:class "tulokset-th-unit"} (l :kwh-m2-vuosi)]]]]
      [:tbody
       (lampokuormat-row (l :tulokset-aurinko)
                         (:aurinko lk) (:aurinko-nettoala lk))
       (lampokuormat-row (l :tulokset-henkilot)
                         (:ihmiset lk) (:ihmiset-nettoala lk))
       (lampokuormat-row (l :lahtotiedot-kuluttajalaitteet)
                         (:kuluttajalaitteet lk) (:kuluttajalaitteet-nettoala lk))
       (lampokuormat-row (l :lahtotiedot-valaistus)
                         (:valaistus lk) (:valaistus-nettoala lk))
       (lampokuormat-row (l :tulokset-kvesi-haviot)
                         (:kvesi lk) (:kvesi-nettoala lk))]]]))

(defn- e-luku
  [energiatodistus l]
  (let [e-luku (get-in energiatodistus [:tulokset :e-luku])]
    [:div {:class "tulokset-eluku-row"}
     [:h3
      (l :eluku-otsikko)
      [:span {:class "tulokset-eluku-value"} (fmt e-luku)]
      [:span {:class "tulokset-eluku-unit"} (loc/with-subscript (l :kwhE-m2-vuosi))]]]))

(defn tulokset-page-content
  [{:keys [energiatodistus kieli]}]
  (let [l (kieli loc/et-pdf-localization)]
    [:div {:class "tulokset-page"}
     [:h2 {:class "top-of-page"} (l :tulokset-title)]
     (e-luku energiatodistus l)
     [:div {:class "tulokset-content"}
      (ostoenergia-section energiatodistus l)
      (uusiutuva-section energiatodistus l)
      (tekniset-section energiatodistus l)
      (nettotarve-section energiatodistus l)
      (lampokuormat-section energiatodistus l)]]))
