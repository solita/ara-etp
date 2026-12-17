(ns solita.etp.service.localization-test
  (:require [clojure.test :as t]
            [solita.etp.service.localization :as localization]))

(t/deftest with-subscript-test
  (t/is (= [:span "Täyttää A0" [:sub.unit-subscript "korjattu"] " vaatimukset"]
           (localization/with-subscript
             "Täyttää A0_{korjattu} vaatimukset")))
  (t/is (= [:span "A0" [:sub.unit-subscript "korjattu"] ", A0" [:sub.unit-subscript "MPR"] "."]
           (localization/with-subscript "A0_{korjattu}, A0_{MPR}.")))
  (t/is (= "Ei alaindeksiä"
           (localization/with-subscript "Ei alaindeksiä"))))
