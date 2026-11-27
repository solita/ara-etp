(ns solita.etp.service.complete-perusparannuspassi-test
  (:require [clojure.test :as t]
            [clojure.set :as set]
            [solita.etp.service.complete-perusparannuspassi :as service]
            [solita.etp.service.perusparannuspassi :as perusparannuspassi-service]
            [solita.etp.test-system :as ts]
            [solita.etp.test-data.energiatodistus :as energiatodistus-test-data]
            [solita.etp.test-data.laatija :as laatija-test-data]))

(t/use-fixtures :each ts/fixture)

(t/deftest find-complete-perusparannuspassi-test
  (let [laatija-id (laatija-test-data/insert-suomifi-laatija!
                     (-> (laatija-test-data/generate-adds 1)
                         first
                         (merge {:patevyystaso 4})))
        whoami {:id laatija-id :rooli 0 :patevyystaso 4}
        [et-id _] (energiatodistus-test-data/generate-and-insert! 2027 true laatija-id)
        ;; Create minimal PPP manually instead of using the generator
        ppp-add {:energiatodistus-id      et-id
                 :valid                   true
                 :passin-perustiedot      {}
                 :rakennuksen-perustiedot {}
                 :tulokset                {:kaukolampo-hinta      6.5
                                           :sahko-hinta           15.0
                                           :uusiutuvat-pat-hinta  5.0
                                           :fossiiliset-pat-hinta 8.0
                                           :kaukojaahdytys-hinta  4.0}
                 :vaiheet                 [{:vaihe-nro                 1
                                            :valid                     true
                                            :tayttaa-aplus-vaatimukset false
                                            :toimenpiteet              {:toimenpide-ehdotukset []}
                                            :tulokset                  {:ostoenergian-tarve-kaukolampo      50000
                                                                        :ostoenergian-tarve-sahko           30000
                                                                        :ostoenergian-tarve-uusiutuvat-pat  0
                                                                        :ostoenergian-tarve-fossiiliset-pat 0
                                                                        :ostoenergian-tarve-kaukojaahdytys  0}}]}
        ppp-id (:id (perusparannuspassi-service/insert-perusparannuspassi!
                      (ts/db-user laatija-id)
                      whoami
                      ppp-add))
        completed (service/find-complete-perusparannuspassi
                    ts/*db*
                    whoami
                    ppp-id)]

    (t/is (some? completed))
    (t/is (= ppp-id (:id completed)))
    (t/is (vector? (:vaiheet completed)))

    ;; Check that lahtotilanne and vaiheet are present and have
    ;; the expected structure
    (t/is (= #{:valid :tayttaa-aplus-vaatimukset :tulokset}
             (-> (:lahtotilanne completed) keys set)))

    (doseq [vaihe (:vaiheet completed)]
      ;; No unexpected stuff on PPP vaihe top-level
      (t/is (= #{:valid :vaihe-nro :tayttaa-aplus-vaatimukset :tulokset :toimenpiteet}
               (-> vaihe keys set))))

    (doseq [{:keys [tulokset] :as vaihe} (cons (:lahtotilanne completed) (:vaiheet completed))]
      (t/is (map? tulokset))
      (t/is (boolean? (:valid vaihe)))
      (t/is (or (nil? (:vaihe-nro vaihe))
                (integer? (:vaihe-nro vaihe))))
      (t/is (contains? tulokset :e-luku))
      (t/is (contains? tulokset :e-luokka))

      (t/is (contains? tulokset :ostoenergia))
      (t/is (contains? tulokset :painotettu-ostoenergia))
      (t/is (contains? tulokset :energia-kustannukset))

      (t/is (contains? tulokset :toteutunut-ostoenergia))
      (t/is (contains? tulokset :toteutunut-energia-kustannukset))

      (t/is (contains? tulokset :co2-paastot)))

    ;; Some specific checks for lahtotilanne
    (let [lahtotilanne (:lahtotilanne completed)
          first-vaihe (first (:vaiheet completed))]
      (t/is (:valid lahtotilanne))

      ;; No keys in lahtotilanne.tulokset that are not in first-vaihe.tulokset
      (t/is (empty? (set/difference (set (keys (:tulokset lahtotilanne)))
                                    (set (keys (:tulokset first-vaihe)))))))))

(t/deftest find-complete-perusparannuspassi-not-found-test
  (t/is (nil? (service/find-complete-perusparannuspassi
                ts/*db*
                {:id -1 :rooli 0 :patevyystaso 4}
                -1))))



(defn- make-ppp-add
  "Creates a PPP add map with the given ET id, pass-level details and phase A+ details.
   vaihe-valid? defaults to true."
  ([et-id passin-perustiedot aplus-tiedot]
   (make-ppp-add et-id passin-perustiedot aplus-tiedot true))
  ([et-id passin-perustiedot aplus-tiedot vaihe-valid?]
   {:energiatodistus-id et-id
    :valid true
    :passin-perustiedot passin-perustiedot
    :rakennuksen-perustiedot {}
    :tulokset {:kaukolampo-hinta 6.5
               :sahko-hinta 15.0
               :uusiutuvat-pat-hinta 5.0
               :fossiiliset-pat-hinta 8.0
               :kaukojaahdytys-hinta 4.0}
    :vaiheet [{:vaihe-nro 1
               :valid vaihe-valid?
               :tayttaa-aplus-vaatimukset (boolean (:tayttaa-aplus-vaatimukset aplus-tiedot))
               :toimenpiteet {:toimenpide-ehdotukset []}
               :tulokset {:ostoenergian-tarve-kaukolampo 1
                          :ostoenergian-tarve-sahko 1
                          :ostoenergian-tarve-uusiutuvat-pat 0
                          :ostoenergian-tarve-fossiiliset-pat 0
                          :ostoenergian-tarve-kaukojaahdytys 0}}]}))

(defn- insert-and-complete-ppp!
  "Inserts a PPP and returns the completed PPP."
  [laatija-id whoami ppp-add]
  (let [ppp-id (:id (perusparannuspassi-service/insert-perusparannuspassi!
                      (ts/db-user laatija-id)
                      whoami
                      ppp-add))]
    (service/find-complete-perusparannuspassi ts/*db* whoami ppp-id)))

(defn- first-vaihe-e-luokka
  "Returns the e-luokka of the first vaihe in a completed PPP."
  [completed]
  (get-in (first (:vaiheet completed)) [:tulokset :e-luokka]))

(t/deftest find-complete-perusparannuspassi-downgrade-test
  (let [laatija-id (laatija-test-data/insert-suomifi-laatija!
                     (-> (laatija-test-data/generate-adds 1)
                         first
                         (merge {:patevyystaso 4})))
        whoami {:id laatija-id :rooli 0 :patevyystaso 4}
        new-et-id! #(first (energiatodistus-test-data/generate-and-insert! 2027 true laatija-id))]

    (t/testing "PPP with A+ flag and A0 marking → e-luokka NOT downgraded"
      (let [ppp-add (make-ppp-add (new-et-id!)
                                  {:a0-merkinta-id 1}
                                  {:tayttaa-aplus-vaatimukset true})
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (= "A+" (first-vaihe-e-luokka completed)))))

    (t/testing "PPP without A+ flag and A0 marking Ei → e-luokka downgraded to A"
      (let [ppp-add (make-ppp-add (new-et-id!)
                                  {:a0-merkinta-id 0}
                                  {:tayttaa-aplus-vaatimukset false})
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (= "A" (first-vaihe-e-luokka completed)))))

    (t/testing "PPP with aplus=false, A0 marking A0 → e-luokka downgraded to A"
      (let [ppp-add (make-ppp-add (new-et-id!)
                                  {:a0-merkinta-id 1}
                                  {:tayttaa-aplus-vaatimukset false})
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (= "A" (first-vaihe-e-luokka completed)))))
    (t/testing "PPP with aplus=true, A0 marking A0_MPR → e-luokka NOT downgraded"
      (let [ppp-add (make-ppp-add (new-et-id!)
                                  {:a0-merkinta-id 3}
                                  {:tayttaa-aplus-vaatimukset true})
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (= "A+" (first-vaihe-e-luokka completed)))))
    (t/testing "PPP with aplus=true, A0 marking A0_korjattu → e-luokka NOT downgraded"
      (let [ppp-add (make-ppp-add (new-et-id!)
                                  {:a0-merkinta-id 2}
                                  {:tayttaa-aplus-vaatimukset true})
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (= "A+" (first-vaihe-e-luokka completed)))))

    (t/testing "PPP with aplus=true, A0 marking Ei → e-luokka downgraded to A"
      (let [ppp-add (make-ppp-add (new-et-id!)
                                  {:a0-merkinta-id 0}
                                  {:tayttaa-aplus-vaatimukset true})
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (= "A" (first-vaihe-e-luokka completed)))))

    (t/testing "PPP uses the phase A+ value and pass-level A0 marking, not energiatodistus perustiedot"
      (let [completed-true (insert-and-complete-ppp!
                             laatija-id whoami
                             (make-ppp-add (new-et-id!)
                                           {:a0-merkinta-id 1}
                                           {:tayttaa-aplus-vaatimukset true}))
            completed-false (insert-and-complete-ppp!
                              laatija-id whoami
                              (make-ppp-add (new-et-id!)
                                            {:a0-merkinta-id 0}
                                            {:tayttaa-aplus-vaatimukset false}))]
        (t/is (= "A+" (first-vaihe-e-luokka completed-true)))
        (t/is (= "A" (first-vaihe-e-luokka completed-false)))))

    (t/testing "Each PPP phase uses its own A+ value"
      (let [base-ppp (make-ppp-add (new-et-id!)
                                   {:a0-merkinta-id 1}
                                   {:tayttaa-aplus-vaatimukset true})
            first-vaihe (first (:vaiheet base-ppp))
            ppp-add (assoc base-ppp :vaiheet
                           [first-vaihe
                            (assoc first-vaihe
                                   :vaihe-nro 2
                                   :tayttaa-aplus-vaatimukset false)])
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (= ["A+" "A"]
                 (mapv #(get-in % [:tulokset :e-luokka])
                       (take 2 (:vaiheet completed)))))))

    (t/testing "Invalid vaihe does not run downgrade logic"
      (let [ppp-add (make-ppp-add (new-et-id!)
                                  {:a0-merkinta-id 0}
                                  {:tayttaa-aplus-vaatimukset false}
                                  false)
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (nil? (first-vaihe-e-luokka completed)))))

    (t/testing "PPP phase with no A+ value defaults to false → A+ downgraded to A"
      (let [ppp-add (make-ppp-add (new-et-id!) {} {})
            completed (insert-and-complete-ppp! laatija-id whoami ppp-add)]
        (t/is (= "A" (first-vaihe-e-luokka completed)))))))
