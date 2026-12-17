(ns solita.etp.service.energiatodistus-pdf.etusivu-grafiikka
  (:require
    [clojure.string :as str]
    [solita.etp.service.localization :as loc]
    [solita.etp.service.e-luokka :as e-luokka]))

(defn arrow
  [{:keys [x y height body-width tip-width color letter numbers text-color]}]
  (let [h height
        bw body-width
        tw tip-width
        cy (+ y (/ h 2))
        text-y cy
        text-transform (str "translate(0 " text-y ") scale(1.25 1.25) translate(0 -" text-y ")")
        letter-padding 5
        numbers-x 22]
    [:g
     [:polygon
      {:points (str
                 x "," y " "
                 (+ x bw) "," y " "
                 (+ x bw tw) "," cy " "
                 (+ x bw) "," (+ y h) " "
                 x "," (+ y h))
       :fill color}]

     [:text
      {:x (+ x letter-padding)
       :y text-y
       :dy "0.35em"
       :text-anchor "start"
       :font-size 12
       :transform text-transform
       :font-family "carlito"
       :font-weight "bold"
       :fill text-color}
      letter]

     [:text
      {:x (+ x numbers-x)
       :y text-y
       :dy "0.35em"
       :text-anchor "start"
       :font-size 12
       :transform text-transform
       :font-family "carlito"
       :font-weight "bold"
       :fill text-color}
      numbers]]))

(def arrows
  [{:letter "A+" :color "#2da348" :text-color "#ffffff" :luokka "A+"}
   {:letter "A" :color "#4dbd38" :luokka "A"}
   {:letter "B" :color "#fff200" :luokka "B"}
   {:letter "C" :color "#fab20b" :luokka "C"}
   {:letter "D" :color "#f25c19" :luokka "D"}
   {:letter "E" :color "#ed1d24" :text-color "#ffffff" :luokka "E"}
   {:letter "F" :color "#ed1d24" :text-color "#ffffff" :luokka "F"}
   {:letter "G" :color "#ed1d24" :text-color "#ffffff" :luokka "G"}])

(def en-dash "–")

(defn build-ranges [raja-asteikko]
  (into {}
        (map-indexed
          (fn [idx [value letter]]
            (let [[prev _] (get raja-asteikko (dec idx))]
              [letter
               (if prev
                 (str (inc prev) en-dash value)
                 (str "&lt; " value))]))
          raja-asteikko)))

(defn- raja-asteikko-upper-bound [raja-asteikko letter]
  (some (fn [[value l]] (when (= l letter) value)) raja-asteikko))

(defn set-arrow-thresholds [rajat]
  (let [ranges   (build-ranges (:raja-asteikko rajat))
        last-val (-> rajat :raja-asteikko last first)]
    (map
      (fn [{:keys [letter] :as arrow}]
        (assoc arrow :numbers
                     (case letter
                     "A+" (str "&#8804; " (raja-asteikko-upper-bound (:raja-asteikko rajat) "A+"))
                     "A"  (str "&#8804; " (raja-asteikko-upper-bound (:raja-asteikko rajat) "A"))
                     "G"  (str "&gt; " last-val)
                     (get ranges letter))))
      arrows)))

(def arrow-height 26)
(def e-luku-arrow-height 30)
(def arrow-spacing 5)
(def indicator-line-length 370)
(def e-luokka-indicator-margin 215)
(def svg-width (+ indicator-line-length e-luokka-indicator-margin))

(def arrow-body-widths
  (let [arrow-widths-in-px [141.373
                            155.511
                            171.063
                            188.944
                            226.288
                            256.460
                            289.649
                            332.373]
        tip-width-in-px (fn [x] (* 0.1 x))]
    (->> arrow-widths-in-px
         (mapv #(- % (tip-width-in-px %))))))

(defn e-luokka-indicator
  [{:keys [e-luokka e-luku arrows]}]
  (let [row-height (+ arrow-height arrow-spacing)
        arrow-index (first (keep-indexed (fn [i a] (when (= (:luokka a) e-luokka) i)) arrows))
        arrow-y-offset (/ (- arrow-height e-luku-arrow-height) 2)
        arrow-y (when arrow-index (+ (* arrow-index row-height) arrow-y-offset))
        indicator-width 171
        indicator-tip-width 17
        x-end (+ indicator-line-length e-luokka-indicator-margin)
        x-start (- x-end indicator-width)
        x-tip (- x-start indicator-tip-width)
        h e-luku-arrow-height
        cy (when arrow-y (+ arrow-y (/ h 2)))
        text-y (- cy 3)
        luokka-x (+ x-tip 48)
        luku-x (+ luokka-x 40)]
    (when arrow-index
      [:g
       [:polygon
        {:points (str
                   x-end "," arrow-y " "
                   x-start "," arrow-y " "
                   x-tip "," cy " "
                   x-start "," (+ arrow-y h) " "
                   x-end "," (+ arrow-y h))
         :fill "#000000"}]
       [:text
        {:x luokka-x
         :y text-y
         :dy "0.35em"
         :text-anchor "start"
         :font-size 20
         :font-family "carlito"
         :font-weight "bold"
         :fill "#ffffff"}
        e-luokka
        [:tspan {:baseline-shift "sub" :font-size 11} "2027"]]
       [:text
        {:x luku-x
         :y text-y
         :dy "0.35em"
         :dx 2
         :text-anchor "start"
         :font-size 20
         :font-family "carlito"
         :font-weight "bold"
         :fill "#ffffff"}
        e-luku]])))

(defn- limits-alt [l arrows]
  (->> arrows
       (filter :numbers)
       (map (fn [{:keys [letter numbers]}]
              (str letter ": "
                   (-> numbers
                       (str/replace (re-pattern (str "^(\\d+)" en-dash "(\\d+)$"))
                                    (str (l :luokka-valilla-teksti) " $1 " (l :luokka-ja-teksti) " $2"))
                       (str/replace "&#8804;" "≤")
                       (str/replace "&lt;" "<")
                       (str/replace "&gt;" ">")))))
       (str/join ", ")))

(defn- stacked-arrows-alt [kieli e-luokka e-luku arrows]
  (let [l (kieli loc/et-pdf-localization)
        limits (limits-alt l arrows)]
    (str
      (l :energialuokka-teksti) " " e-luokka ". "
      (l :energialuku-teksti) " " e-luku  " " (l :kwh-m2-vuosi) ". "
      (l :asteikko-teksti)
      (when (seq limits)
        (str " " (l :luokkien-rajat-teksti) " " limits ".")))))

(defn stacked-arrows [{:keys [kieli e-luokka e-luku rajat]}]
  (let [l (kieli loc/et-pdf-localization)
        arrows (if rajat (set-arrow-thresholds rajat) arrows)
        num-arrows (count arrows)
        row-height (+ arrow-height arrow-spacing)
        total-height (* row-height num-arrows)

        alt-text (stacked-arrows-alt kieli e-luokka e-luku arrows)

        arrow-elements (for [[i {:keys [letter numbers color text-color]}](map-indexed vector arrows)]
          (let [body-width (get arrow-body-widths i)
                tip-w (* 0.1 body-width)]
            (arrow
              {:x 0
               :y (* i row-height)
               :height arrow-height
               :body-width body-width
               :tip-width tip-w
               :color color
               :letter letter
               :numbers numbers
               :text-color (or text-color "#000000")})))]
    [:svg
     {:xmlns "http://www.w3.org/2000/svg"
      :viewBox (str "0 0 " svg-width " " total-height)
      :width "100%"
      :height total-height
      :preserveAspectRatio "xMinYMin meet"
      :role "img"
      :aria-label alt-text
      :alt alt-text}
      (concat
        arrow-elements
        [(e-luokka-indicator {:e-luokka e-luokka :e-luku e-luku :arrows arrows :pdf-localization l})])]))

(defn et-etusivu-grafiikka [{:keys [kieli energiatodistus kayttotarkoitukset alakayttotarkoitukset]}]
  (let [l (kieli loc/et-pdf-localization)
        e-luokka (get-in energiatodistus [:tulokset :e-luokka])
        e-luku (get-in energiatodistus [:tulokset :e-luku])
        versio (get-in energiatodistus [:versio])
        alakayttotarkoitus-id (get-in energiatodistus [:perustiedot :kayttotarkoitus])
        nettoala (get-in energiatodistus [:lahtotiedot :lammitetty-nettoala])
        rajat (when nettoala
                (e-luokka/e-luokka-rajat kayttotarkoitukset alakayttotarkoitukset versio alakayttotarkoitus-id nettoala))]
    [:div {:class "etusivu-grafiikka"}
     [:div {:class "etusivu-grafiikka-otsikko"} (l :energiatehokkuusluokka-otsikko) " (" (l :e-luku) ", " (loc/with-subscript (l :kwhE-m2-vuosi)) ")"]
     (stacked-arrows {:kieli kieli :e-luokka e-luokka :e-luku e-luku :rajat rajat})]))
