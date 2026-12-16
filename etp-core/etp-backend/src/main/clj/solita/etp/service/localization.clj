(ns solita.etp.service.localization
  (:require
    [solita.etp.service.luokittelu :as luokittelu-service]))

(defn with-subscripts [text]
  (let [matcher (re-matcher #"_([\p{L}\p{N}]+)" text)]
    (loop [start 0
           children []]
      (if (.find matcher)
        (recur (.end matcher)
               (cond-> children
                 (< start (.start matcher))
                 (conj (subs text start (.start matcher)))

                 true
                 (conj [:sub (.group matcher 1)])))
        (if (seq children)
          (cond-> (into [:span] children)
            (< start (count text))
            (conj (subs text start)))
          text)))))

  (defn with-subscript [text]
      (when text
        (let [matcher (re-matcher #"<sub>([^<]*)</sub>" text)]
          (loop [start 0
                 children []]
            (if (.find matcher)
              (recur (.end matcher)
                     (cond-> children
                       (< start (.start matcher))
                       (conj (subs text start (.start matcher)))

                       true
                       (conj [:span.unit-subscript (.group matcher 1)])))
              (if (seq children)
                (cond-> (into [:span] children)
                  (< start (count text))
                  (conj (subs text start)))
                text))))))

(def ppp-pdf-localization
  {:fi {:rakennuksen-nimi                  "Rakennuksen nimi"
        :rakennuksen-osoite                "Rakennuksen osoite"
        :pysyva-rakennustunnus             "Pysyvä rakennustunnus"
        :energiatodistuksen-todistustunnus "Energiatodistuksen todistustunnus"
        :perusparannuspassin-tunnus        "Perusparannuspassin tunnus"
        :havainnointikaynnin-paivamaara    "Havainnointikäynnin päivämäärä"
        :passin-esittelyn-paivamaara       "Passin esittelyn päivämäärä"
        :rakennuksen-kayttotarkoitusluokka "Rakennuksen käyttötarkoitusluokka"
        :perusparannuspassin-laatija       "Perusparannuspassin laatija"
        :allekirjoituspaiva                 "Allekirjoituspäivä"

        ;; Toimenpiteiden vaikutukset
        :energiatehokkuusluokan-muutos     "Energiatehokkuusluokan ja E-luvun muutos"
        :toimenpiteiden-kohdistuminen      "Toimenpiteiden kohdistuminen rakennuksen osa-alueisiin"
        :rakennus-toimenpiteiden-jalkeen   "Rakennus ehdotettujen toimenpiteiden jälkeen"
        :lahtotilanne                      "Lähtötilanne"
        :lahtotilanne-tavutettu            "Lähtö-tilanne"
        :vaihe                             "Vaihe"
        :energiatehokkuuden-kehitys        "Energiatehokkuuden kehitys"
        :energialuokka                     "energialuokka"
        :e-luku                            "E-luku"

        ;; Building parts
        :ylapohja                          "yläpohja"
        :julkisivu                         "julkisivu"
        :ikkunat                           "ikkunat"
        :ulko-ovet                         "ulko-ovet"
        :alapohja                          "alapohja"

        ;; Systems
        :lammitys                          "lämmitys"
        :lammin-kayttovesi                 "lämmin käyttövesi"
        :ilmanvaihto                       "ilmanvaihto"
        :jaahdytys                         "jäähdytys"
        :valaistus                         "valaistus"
        :uusiutuva-energia                 "uusiutuva energia"

        ;; Status
        :kohdistuu                         "kohdistuu"
        :ei-kohdistu                       "ei kohdistu"
        :kohdistuu-muutoksia               "Kohdistuu muutoksia"
        :ei-kohdistu-muutoksia             "Ei kohdistu muutoksia"

        ;; Page titles and headings
        :perusparannuspassi                "Perusparannuspassi"
        :perusparannuspassissa-ehdotettujen-toimenpiteiden-vaikutukset "Perusparannuspassissa ehdotettujen toimenpiteiden vaikutukset"
        :vaiheessa-n-toteutettavat-toimenpiteet "Vaiheessa %s toteutettavat toimenpiteet"
        :vaihe-arrow-alt-text              "Vaiheen %s energialuokka on %s. Vaiheen %s E-luku on %s."
        :vaiheistuksen-yhteenveto          "Vaiheistuksen yhteenveto"
        :laskennan-taustatiedot            "Laskennan taustatiedot"
        :lisatietoja                       "Lisätietoja"
        :perusparannuspassin-tunnus-footer "Perusparannuspassin tunnus"

        ;; Requirements fulfillment
        :tayttaa-a0-korjattu-vaatimukset   "Täyttää A0_korjattu vaatimukset"
        :tayttaa-a-plus-luokan-vaatimukset "Täyttää A+ -luokan vaatimukset"
        :kylla                             "Kyllä"
        :ei                                "Ei"
        :a0-korjattu-selite                "A0_korjattu on päästötön rakennus"
        :a-plus-selite                     "A+ rakennus on erittäin energiatehokas, päästötön ja energiapositiivinen"
        :toimenpide-ehdotukset             "Toimenpide-ehdotukset"

        :laskennan-taustatiedot-otsikko    "Laskennan taustatiedot"
        :lt-otsikko                        "Lähtötilanteen ja perusparannuksen tavoitetilanteen tiedot voimassa olevan lainsäädännön mukaisesti:"
        :U-arvot-lt                         "U-arvot [W/m2K]"
        :ulkoseinat-lt                     "Ulkoseinät"
        :ylapohja-lt                       "Yläpohja"
        :alapohja-lt                       "Alapohja"
        :ikkunat-lt                        "Ikkunat"
        :ulko-ovet-lt                      "Ulko-ovet"
        :lahtotilanne-lt                   "Lähtötilanne"
        :vahimmaisvaatimus                 "Vähimmäisvaatimus***"
        :ehdotettu-taso                    "Ehdotettu taso"
        :mahdollisuus-liittya-otsikko      "Kohteen on mahdollista liittyä energiatehokkaaseen kaukolämpöön tai kaukojäähdytykseen:"
        :mahdollisuus-liittya              "Mahdollisuus liittyä energiatehokkaaseen kaukolämpöön tai kaukojaahdytykseen"
        :lisatietoja-lt                    "Lisätietoja"
        :paalammitysjarjestelma            "Lämmitysjärjestelmän kuvaus"
        :ilmanvaihto-lt                    "Ilmanvaihtojärjestelmän kuvaus"
        :uusiutuva-energia-lt              "Uusiutuva energia"
        :vahimmaisvaatimustaso             "Korjausrakentamisen säädösten mukainen E-luvun vähimmäistavoitetaso***"
        :korjausrakentamisen-saadokset     "***Korjausrakentamisen energiatehokkuudesta määrätään ympäristöministeriön asetuksessa
                                            4/13, jota noudatetaan perusparannuspassin toteutuksessa sekä vähimmäisvaatimuksissa.
                                            Suunnitelmallinen kiinteistönpito\nedistää rakennuksen turvallisuutta, terveellisyyttä
                                            sekä asukkaiden viihtyvyyttä. Oikea-aikaisesti toteutetut ja\nhyvin suunnitellut korjaukset
                                            ja remontit auttavat rakennusta mukautumaa ilmastonmuutokseen sekä pien\nentävät energiankulutusta.
                                            Parantunut energiatehokkuus ja uusiutuvan energian hyödyntäminen vähentävät\n rakennuksen käytöstä
                                            aiheutuvia kasvihuonekaasupäästöjä. Rakennusmateriaalien uudelleenkäyttö ja kierrätys
                                            säästävät luonnonvaroja ja vähentävät uusien tuotteiden valmistuksessa syntyviä päästöjä."
        :yksikko                           "kWhE/m2vuosi"
        :lisatietoja-saatavilla            "Lisätietoja saatavilla"
        :lisatietoja1                      "Korjausrakentamisen lainsäädäntö: www.ym.fi/rakentamismaaraykset"
        :lisatietoja2                      "Lisätietoa rahoituksesta rahoituksen tietopalvelusta: www.motiva.fi"
        :lisatietoja3                      "Lisätietoa rakennusten energiatehokkuudesta: www.motiva.fi"
        :lisatietoja4                      "Perusparannuspassin digiversio saatavilla osoitteesta www.energiatodistusrekisteri.fi"
        :lisatietoja5                      "Laskentatyökalun nimi ja versionumero: www.laskentapalvelut.fi, versio 1.5"
        :voimassa-olo                      "Perusparannuspassi on voimassa 1.1.2050 asti tai voimassa olevan lainsäädännön mukaisesti"
        :lisatietoja-otsikko               "Lisätietoja"
        :perusparannuspassi-info           "Perusparannuspassi on tilaajalle vapaaehtoinen. Energiatodistus voidaan laatia ilman perusparannuspassia.\n
                                            Perusparannuspassissa esitetyt eri vaiheiden toteutuneet kulutukset ja kustannukset ovat arvioita. Laskel-\n
                                            missa ei oteta huomioon kuluttajan käyttötottumusten tai energian hintojen muutoksia nykytilanteeseen\nverrattuna."

        :toimenpideseloste                 "Toimenpideseloste"
        :energiankulutus-vaiheen-jalkeen   "Energiankulutus vaiheen jälkeen, laskennallinen [kWh/vuosi]"
        :kaukolampo                        "Kaukolämpö"
        :sahko                             "Sähkö"
        :uusiutuvat-pat                    "Uusiutuvat PA:t"
        :fossiiliset-pat                   "Fossiiliset PA:t"
        :kaukojaahdytys                    "Kaukojäähdytys"
        :energiankulutus-kustannukset-ja-co2-paastot-vaiheen-jalkeen "Energiankulutus, kustannukset ja kasvihuonepäästöt vaiheen jälkeen"
        :ostoenergian-kokonaistarve-vaiheen-jalkeen-laskennallinen "Ostoenergian kokonaiskulutus, laskennallinen"
        :ostoenergian-kokonaistarve-vaiheen-jalkeen-toteutunut-kulutus "Ostoenergian kokonaiskulutus, toteutunut kulutus"
        :toteutuneen-ostoenergian-vuotuinen-energiakustannus-arvio "Toteutuneen ostoenergian vuotuinen energiakustannus, arvio*"
        :energiankaytosta-aiheutuvat-hiilidioksidipaastot-laskennallinen "Energiankäytöstä syntyvät kasvihuonekaasupäästöt, laskennallinen"
        :kwh-vuosi                         "kWh/vuosi"
        :prosenttia                        "%"
        :euroa-vuosi                       "€/vuosi"
        :tco2ekv-vuosi                     "tCO<sub>2</sub>ekv/vuosi"
        :katso-hinnat-info                 "* Katso Vaiheistuksen yhteenveto -sivulta laskennassa käytetyt energian hinnat."

        ;; Vaiheistuksen yhteenveto
        :laskennallinen-kokonaisenergiankulutus-e-luku "Laskennallinen energiatehokkuuden vertailuluku (E-luku)"
        :energiatehokkuusluokka            "Energiatehokkuusluokka"
        :vakioidun-ostoenergian-muutokset  "Vakioidulla käytöllä lasketun ostoenergian muutokset edelliseen vaiheeseen verrattuna"
        :ostoenergian-muutos-kwh-vuosi     "Ostoenergian muutos [kWh/vuosi]"
        :ostoenergian-muutos-prosentti     "Ostoenergian muutos [%]"
        :painotetun-energiankulutuksen-muutos-kwh "Painotetun energiankulutuksen muutos [kWh/vuosi]"
        :painotetun-energiankulutuksen-muutos-prosentti "Painotetun energiankulutuksen muutos [%]"
        :saasto-energialaskussa            "Muutos energiakustannuksessa [€/vuosi]*"
        :toteutuneen-mitatun-ostoenergian-muutokset "Toteutuneen mitatun ostoenergian muutokset edelliseen vaiheeseen verrattuna"
        :uusiutuvan-energian-laskennalliset-maarat "Uusiutuvan energian laskennalliset määrät vaiheittain"
        :uusiutuvan-energian-kokonaistuotto "Paikan päällä tuotettu uusiutuva energia [kWh/m^2, vuosi]"
        :rakennuksen-hyodyntama-osuus      "Paikan päällä tuotetun uusiutuvan energian osuus energiankäytöstä [%]"
        :hiilidioksidipaastojen-muutokset  "Hiilidioksidipäästöjen laskennalliset muutokset edelliseen vaiheeseen verrattuna"
        :hiilidioksidipaastojen-vahenema   "Energiankäytöstä aiheutuvien hiilidioksidipäästöjen vähenemä \n[tCO2ekv/vuosi]**"
        :energialaskuissa-kaytetyt-hinnat  "*Energialaskuissa käytetyt energian hinnat, sis. siirto- ja perusmaksut"
        :snt-kwh                           "snt/kWh"
        :uusiutuvat-polttoaineet           "Uusiutuvat polttoaineet"
        :fossiiliset-polttoaineet          "Fossiiliset polttoaineet"
        :co2ekv-vahenema-huomautus         "** Laskennallisen ostoenergian mukaisesti laskettava CO2ekv vähenemä"}
   :sv {:rakennuksen-nimi                  "Byggnadens namn"
        :rakennuksen-osoite                "Byggnadens adress"
        :pysyva-rakennustunnus             "Permanent byggnadsbeteckning"
        :energiatodistuksen-todistustunnus "Energicertifikatets beteckningsnummer"
        :perusparannuspassin-tunnus        "Grundrenoveringspassets beteckning"
        :havainnointikaynnin-paivamaara    "Datum för observationsbesök"
        :passin-esittelyn-paivamaara       "Datum för passens presentation"
        :rakennuksen-kayttotarkoitusluokka "Byggnadens användningsändamålsklass"
        :perusparannuspassin-laatija       "Perusparannuspassin laatija (sv)"


        ;; Toimenpiteiden vaikutukset
        :energiatehokkuusluokan-muutos     "Förändring av energieffektivitetsklass och E-tal"
        :toimenpiteiden-kohdistuminen      "Åtgärdernas inriktning på byggnadens delområden"
        :rakennus-toimenpiteiden-jalkeen   "Byggnaden efter föreslagna åtgärder"
        :lahtotilanne                      "Utgångsläge"
        :lahtotilanne-tavutettu            "Utgångs-läge"
        :vaihe                             "Fas"
        :energiatehokkuuden-kehitys        "Utveckling av energieffektivitet"
        :energialuokka                     "energiklass"
        :e-luku                            "E-tal"
        :allekirjoituspaiva                "Allekirjoituspäivä (sv)"

        ;; Building parts
        :ylapohja                          "överbjälklag"
        :julkisivu                         "fasad"
        :ikkunat                           "fönster"
        :ulko-ovet                         "ytterdörrar"
        :alapohja                          "bottenbjälklag"

        ;; Systems
        :lammitys                          "uppvärmning"
        :lammin-kayttovesi                 "varmvatten"
        :ilmanvaihto                       "ventilation"
        :jaahdytys                         "kylning"
        :valaistus                         "belysning"
        :uusiutuva-energia                 "förnybar energi"

        ;; Status
        :kohdistuu                         "riktas"
        :ei-kohdistu                       "riktas inte"
        :kohdistuu-muutoksia               "Förändringar riktas"
        :ei-kohdistu-muutoksia             "Inga förändringar riktas"

        ;; Page titles and headings
        :perusparannuspassi                "Grundrenoveringspass"
        :perusparannuspassissa-ehdotettujen-toimenpiteiden-vaikutukset "Effekterna av de åtgärder som föreslås i grundrenoveringspasset"
        :vaiheessa-n-toteutettavat-toimenpiteet "Åtgärder som ska genomföras i fas %s"
        :vaihe-arrow-alt-text              "Vaiheen %s energialuokka on %s. Vaiheen %s E-luku on %s. (sv)"
        :vaiheistuksen-yhteenveto          "Sammanfattning av fasindelningen"
        :laskennan-taustatiedot            "Bakgrundsinformation om beräkningen"
        :lisatietoja                       "Ytterligare information"
        :perusparannuspassin-tunnus-footer "Grundrenoveringspassets beteckning"

        ;; Requirements fulfillment
        :tayttaa-a0-korjattu-vaatimukset   "Täyttää A0_korjattu vaatimukset (sv)"
        :tayttaa-a-plus-luokan-vaatimukset "Uppfyller A+-klassens krav"
        :kylla                             "Ja"
        :ei                                "Nej"
        :a0-korjattu-selite                "A0_korjattu on päästötön rakennus (sv)"
        :a-plus-selite                     "A+ byggnad är mycket energieffektiv, utsläppsfri och energipositiv"
        :toimenpide-ehdotukset             "Åtgärdsförslag"

        :laskennan-taustatiedot-otsikko    "Laskennan taustatiedot (sv)"
        :lt-otsikko                        "Lähtötilanteen ja perusparannuksen tavoitetilanteen tiedot voimassa olevan lainsäädännön mukaisesti: (sv)"
        :U-arvot-lt                        "U-arvot [W/m2K] (sv)"
        :ulkoseinat-lt                     "Ulkoseinät (sv)"
        :ylapohja-lt                       "Yläpohja (sv)"
        :alapohja-lt                       "Alapohja (sv)"
        :ikkunat-lt                        "Ikkunat (sv)"
        :ulko-ovet-lt                      "Ulko-ovet (sv)"
        :lahtotilanne-lt                   "Lähtötilanne (sv)"
        :vahimmaisvaatimus                 "Vähimmäisvaatimus*** (sv)"
        :ehdotettu-taso                    "Ehdotettu taso (sv)"
        :mahdollisuus-liittya-otsikko      "Kohteen on mahdollista liittyä energiatehokkaaseen kaukolämpöön tai kaukojäähdytykseen: (sv)"
        :mahdollisuus-liittya              "Mahdollisuus liitty' energiatehokkaaseen kaukolämpöön tai kaukojaahdytyksee (sv)"
        :lisatietoja-lt                    "Lisätietoja (SV)"
        :paalammitysjarjestelma            "Lämmitysjärjestelmän kuvaus (sv)"
        :ilmanvaihto-lt                    "Ilmanvaihtojärjestelmän kuvaus (sv)"
        :uusiutuva-energia-lt              "Uusiutuva energia (sv)"
        :korjausrakentamisen-saadokset     "***Korjausrakentamisen energiatehokkuudesta määrätään ympäristöministeriön asetuksessa
                                            4/13, jota noudatetaan perusparannuspassin toteutuksessa sekä vähimmäisvaatimuksissa.
                                            Suunnitelmallinen kiinteistönpito\nedistää rakennuksen turvallisuutta, terveellisyyttä
                                            sekä asukkaiden viihtyvyyttä. Oikea-aikaisesti toteutetut ja\nhyvin suunnitellut korjaukset
                                            ja remontit auttavat rakennusta mukautumaa ilmastonmuutokseen sekä pien\nentävät energiankulutusta.
                                            Parantunut energiatehokkuus ja uusiutuvan energian hyödyntäminen vähentävät\n rakennuksen käytöstä
                                            aiheutuvia kasvihuonekaasupäästöjä. Rakennusmateriaalien uudelleenkäyttö ja kierrä\ntys
                                            säästävät luonnonvaroja ja vähentävät uusien tuotteiden valmistuksessa syntyviä päästöjä. (sv)"
        :yksikko                           "kWhE/m2vuosi (sv)"
        :lisatietoja-saatavilla            "Lisätietoja saatavilla (sv)"
        :lisatietoja1                      "Korjausrakentamisen lainsäädäntö: www.ym.fi/rakentamismaaraykset (sv)"
        :lisatietoja2                      "Lisätietoa rahoituksesta rahoituksen tietopalvelusta: www.motiva.fi (sv)"
        :lisatietoja3                      "Lisätietoa rakennusten energiatehokkuudesta: www.motiva.fi (sv)"
        :lisatietoja4                      "Perusparannuspassin digiversio saatavilla osoitteesta www.energiatodistusrekisteri.fi (sv)"
        :lisatietoja5                      "Laskentatyökalun nimi ja versionumero: www.laskentapalvelut.fi, versio 1.5 (sv)"
        :voimassa-olo                      "Perusparannuspassi on voimassa 1.1.2050 asti tai voimassa olevan lainsäädännön mukaisesti (sv)"
        :lisatietoja-otsikko               "Lisätietoja (sv)"
        :perusparannuspassi-info           "Perusparannuspassi on tilaajalle vapaaehtoinen. Energiatodistus voidaan laatia ilman perusparannuspassia.\n
                                            Perusparannuspassissa esitetyt eri vaiheiden toteutuneet kulutukset ja kustannukset ovat arvioita. Laskel-\n
                                            missa ei oteta huomioon kuluttajan käyttötottumusten tai energian hintojen muutoksia nykytilanteeseen\nverrattuna.(sv)"

        :toimenpideseloste                 "Åtgärdsbeskrivning"
        :energiankulutus-vaiheen-jalkeen   "Förändring av energiförbrukning från utgångsläget, beräknad [kWh/år]"
        :kaukolampo                        "Fjärrvärme"
        :sahko                             "El"
        :uusiutuvat-pat                    "Förnybara bränslen"
        :fossiiliset-pat                   "Fossila bränslen"
        :kaukojaahdytys                    "Fjärrkyla"
        :energiankulutus-kustannukset-ja-co2-paastot-vaiheen-jalkeen "Energiankulutus, kustannukset ja kasvihuonepäästöt vaiheen jälkeen (sv)"
        :ostoenergian-kokonaistarve-vaiheen-jalkeen-laskennallinen "Ostoenergian kokonaiskulutus, laskennallinen (sv)"
        :ostoenergian-kokonaistarve-vaiheen-jalkeen-toteutunut-kulutus "Ostoenergian kokonaiskulutus, toteutunut kulutus (sv)"
        :toteutuneen-ostoenergian-vuotuinen-energiakustannus-arvio "Årlig energikostnad för faktisk energiförbrukning, uppskattning*"
        :energiankaytosta-aiheutuvat-hiilidioksidipaastot-laskennallinen "Energiankäytöstä syntyvät kasvihuonekaasupäästöt, laskennallinen (sv)"
        :kwh-vuosi                         "kWh/år"
        :prosenttia                        "%"
        :euroa-vuosi                       "€/år"
        :tco2ekv-vuosi                     "tCO2ekv/år"
        :katso-hinnat-info                 "* Katso Vaiheistuksen yhteenveto -sivulta laskennassa käytetyt energian hinnat. (sv)"

        ;; Vaiheistuksen yhteenveto
        :laskennallinen-kokonaisenergiankulutus-e-luku "Laskennallinen energiatehokkuuden vertailuluku (E-luku) (sv)"
        :energiatehokkuusluokka            "Energieffektivitetsklass"
        :vakioidun-ostoenergian-muutokset  "Förändringar i köpt energi beräknad med standardiserad användning jämfört med föregående fas"
        :ostoenergian-muutos-kwh-vuosi     "Förändring i köpt energi [kWh/år]"
        :ostoenergian-muutos-prosentti     "Förändring i köpt energi [%]"
        :painotetun-energiankulutuksen-muutos-kwh "Förändring i viktad energiförbrukning [kWh/år]"
        :painotetun-energiankulutuksen-muutos-prosentti "Förändring i viktad energiförbrukning [%]"
        :saasto-energialaskussa            "Muutos energiakustannuksessa [€/vuosi]* (sv)"
        :toteutuneen-mitatun-ostoenergian-muutokset "Förändringar i faktisk uppmätt köpt energi jämfört med föregående fas"
        :uusiutuvan-energian-laskennalliset-maarat "Beräknade mängder förnybar energi per fas"
        :uusiutuvan-energian-kokonaistuotto "Paikan päällä tuotettu uusiutuva energia [kWh/m^2, vuosi] (sv)"
        :rakennuksen-hyodyntama-osuus      "Paikan päällä tuotetun uusiutuvan energian osuus energiankäytöstä [%] (sv)"
        :hiilidioksidipaastojen-muutokset  "Beräknade förändringar i koldioxidutsläpp jämfört med föregående fas"
        :hiilidioksidipaastojen-vahenema   "Minskning av koldioxidutsläpp från energianvändning \n[tCO2ekv/år]**"
        :energialaskuissa-kaytetyt-hinnat  "*Energipriser som används i energiräkningarna, inkl. överföring och grundavgifter"
        :snt-kwh                           "cnt/kWh"
        :uusiutuvat-polttoaineet           "Förnybara bränslen"
        :fossiiliset-polttoaineet          "Fossila bränslen"
        :co2ekv-vahenema-huomautus         "** CO2ekv-minskning beräknad enligt beräknad köpt energi"}})
(def et-pdf-localization
  {:fi {:kylla                                      "Kyllä"
        :ei                                         "Ei"
        :no-selection                               "Ei valintaa"
        :energiatodistus                            "Energiatodistus"
        :energiatodistus-2027-subtitle              "Vuoden 2027 lainsäädännön mukainen energiatodistus"
        :rakennuksen-nimi-ja-osoite                 "Rakennuksen nimi ja osoite"
        :pysyva-rakennustunnus                      "Pysyvä rakennustunnus"
        :rakennuksen-valmistumisvuosi               "Rakennuksen valmistumisvuosi"
        :rakennuksen-kayttotarkoitusluokka          "Rakennuksen käyttötarkoitusluokka"
        :energiatodistuksen-tunnus                  "Energiatodistuksen tunnus"
        :energiatodistus-laadittu                   "Energiatodistus on laadittu"
        :todistuksen-laatimispaiva                  "Todistuksen laatimispäivä"
        :todistuksen-voimassaolopaiva               "Todistuksen voimassaolopäivä"
        :todistustunnus-label                       "Todistustunnus"

        :kaukolampo                                 "Kauko-\nlämpö"
        :sahko                                      "Sähkö"
        :uusiutuva-polttoaine                       "Uusiutuva\npolttoaine"
        :fossiilinen-polttoaine                     "Fossiilinen\npolttoaine"
        :kaukojaahdytys                             "Kauko-\njäähdytys"
        :laskennallinen-ostoenergia                 "Laskennallinen ostoenergia"
        :energimuodon-kerroin                       "Energiamuodon kerroin"
        :energiakulutus                             "Energiamuodon\nkertoimella painotettu\nenergiakulutus"

        :energiakaytosta-syntyvat-kasvihuonepaastot "Energiakäytöstä syntyvät kasvihuonekaasupäästöt"
        :uusiutuva-energian-osuus                   "Paikan päällä tuotetun uusiutuvan energian osuus energiankäytöstä"
        :kasvihuonepaastot                          "Rakennuksen elinkaaren aikaiset kasvihuonekaasupäästöt (GWP)"
        :energiatehokkuusluokka-otsikko             "Rakennuksen laskennallinen energiatehokkuusluokka ja vertailuluku"
        :paastoton-rakennus                         "Päästötön rakennus"
        :vuosi                                      "vuosi"
        :a+luokka-otsikko                           "A+-luokka"
        :a+luokka-teksti                            "Rakennus täyttää uuden päästöttömän rakennuksen\n
                                                     vaatimukset, on A-luokkaa 20 % energiatehokkaampi ja tuottaa\n
                                                     uusiutuvaa energiaa yli oman tarpeensa."
        :a0luokka-otsikko                           "Päästötön rakennus, A0"
        :a0luokka-teksti                            "E-lukuvaatimuksen lisäksi rakennus ei aiheuta fossiilisten polttoaineiden hiilidioksidipäästöjä paikan päällä ja kykenee\n
                                                    reagoimaan ulkoisiin signaaleihin mukauttaen energiankäyttöään, tuotantoaan ja varastointiaan."
        :a0-merkinta-ei-teksti                     "Rakennus ei täytä päästöttömälle rakennukselle asetettuja vaatimuksia"
        :a0-merkinta-a0-teksti                     "Rakennus täyttää uuden päästöttömän rakennuksen vaatimukset, A0"
        :a0-merkinta-a0-korjattu-teksti             "Rakennus täyttää korjatun päästöttömän rakennuksen vaatimukset, A0_korjattu"
        :a0-merkinta-a0-mpr-teksti                 "Rakennus täyttää uuden päästöttömän massiivipuurakennuksen vaatimukset, A0_MPR"
        :eluku-otsikko                              "E-luku"
        :e-luku                                     "E-luku"
        :eluku-teksti                               "Perustuu rakennuksen laskennalliseen energiankulutukseen ja energiamuotojen kertoimiin.\n
                                                    Vakioituun käyttöön perustuva laskenta huomioi lämmitys-, ilmanvaihto- ja jäähdytysjärjestelmät sekä\n
                                                    kuluttajalaitteet ja valaistuksen. Vakioitu käyttö mahdollistaa\n
                                                    rakennusten E-lukujen vertailun, muttei vertailua toteutuneeseen\n
                                                    kulutukseen."
        :lahtotiedot-title                          "E-luvun laskennan lähtötiedot"
        :lahtotiedot-rakennusvaippa                 "Rakennusvaippa"
        :lahtotiedot-ilmanvuotoluku                 "Ilmanvuotoluku q"
        :lahtotiedot-ulkoseinat                     "Ulkoseinät"
        :lahtotiedot-ylapohja                       "Yläpohja"
        :lahtotiedot-alapohja                       "Alapohja"
        :lahtotiedot-ikkunat                        "Ikkunat"
        :lahtotiedot-ulkoovet                       "Ulko-ovet"
        :lahtotiedot-kylmasillat                    "Kylmäsillat"
        :lahtotiedot-osuus-lampohavioista           "Osuus lämpöhäviöistä"
        :lahtotiedot-ilmanvaihtojarjestelma         "Ilmanvaihtojärjestelmä"
        :lahtotiedot-ilmanvaihto-kuvaus             "Ilmanvaihtojärjestelmän kuvaus:"
        :lahtotiedot-ilmavirta                      "Ilmavirta"
        :lahtotiedot-sfp-luku                       "SFP-luku"
        :lahtotiedot-lto-vuosihyotysuhde            "LTO:n vuosihyötysuhde"
        :lahtotiedot-lammitysjarjestelma            "Lämmitysjärjestelmä"
        :lahtotiedot-lammitys-kuvaus                "Lämmitysjärjestelmä kuvaus:"
        :lahtotiedot-lammonjako                     "Lämmönjako:"
        :lahtotiedot-jaon-luovutuksen-hyotysuhde    "Jaon ja luovutuksen hyötysuhde"
        :lahtotiedot-tuoton-hyotysuhde              "Tuoton hyötysuhde"
        :lahtotiedot-lampokerroin-tuotto-osuus      "Lämpökerroin/ Tuotto-osuus"
        :lahtotiedot-apulaitteiden-sahkonkaytto     "Apulaitteiden sähkönkäyttö"
        :lahtotiedot-tilojen-iv-lammitys            "Tilojen ja ilmanvaihdon lämmitys"
        :lahtotiedot-lampiman-kayttoveden-valmistus "Lämpimän käyttöveden valmistus"
        :lahtotiedot-varaava-tulisija               "Varaava tulisija"
        :lahtotiedot-ilmalampopumppu                "Ilmalämpöpumppu"
        :lahtotiedot-maara                          "Määrä"
        :lahtotiedot-tuotto                         "Tuotto"
        :lahtotiedot-jaahdytysjarjestelma           "Jäähdytysjärjestelmä"
        :lahtotiedot-kylmakerroin                   "Jäähdytyskauden painotettu kylmäkerroin"
        :lahtotiedot-sisaiset-lampokuormat          "Sisäiset lämpökuormat eri käyttöasteilla"
        :lahtotiedot-henkilot                       "Henkilöt"
        :lahtotiedot-kuluttajalaitteet              "Kuluttajalaitteet"
        :lahtotiedot-valaistus                      "Valaistus"
        :lahtotiedot-kayttoaste                     "Käyttöaste"
        :lahtotiedot-lampokuorma                    "Lämpökuorma"

        ;; Tulokset page
        :tulokset-title                             "E-luvun laskennan tulokset"
        :tulokset-laskennallinen-ostoenergia        "Laskennallinen \nostoenergia"
        :tulokset-energiamuodon-kerroin             "Energia-\nmuodon\nkerroin"
        :tulokset-painotettu-energiankulutus        "Energiamuodon kertoimella painotettu energiankulutus"
        :tulokset-yhteensa                          "YHTEENSÄ"
        :tulokset-uusiutuva-energia                 "Rakennuksen hyödyntämä ja tuottama uusiutuva energia"
        :tulokset-hyodynnetty-osuus                 "Rakennuksen hyödyntämä osuus"
        :tulokset-kokonaistuotanto                   "Kokonaistuotanto"
        :tulokset-aurinkosahko                       "Aurinkosähkö"
        :tulokset-aurinkolampo                       "Aurinkolämpö"
        :tulokset-tuulisahko                         "Tuulisähkö"
        :tulokset-lampopumppu                        "Lämpöpumpun lämmönlähteestä ottama energia"
        :tulokset-muusahko                           "Muu ympäristöstä otettu energia, sähkö"
        :tulokset-muulampo                           "Muu ympäristöstä otettu energia, lämpö"
        :tulokset-tekniset-jarjestelmat              "Rakennuksen teknisten järjestelmien energiankulutus"
        :tulokset-lampo                              "Lämpö"
        :tulokset-lammitysjarjestelma                "Lämmitysjärjestelmä"
        :tulokset-tilojen-lammitys                   "Tilojen lämmitys"
        :tulokset-tuloilman-lammitys                 "Tuloilman lämmitys"
        :tulokset-kayttoveden-valmistus              "Lämpimän käyttöveden valmistus"
        :tulokset-iv-sahko                           "Ilmanvaihtojärjestelmän sähköenergian kulutus"
        :tulokset-jaahdytysjarjestelma               "Jäähdytysjärjestelmä"
        :tulokset-kuluttajalaitteet-ja-valaistus     "Kuluttajalaitteet ja valaistus"
        :tulokset-nettotarve                         "Energian nettotarve"
        :tulokset-ilmanvaihdon-lammitys              "Ilmanvaihdon lämmitys"
        :tulokset-jaahdytys                          "Jäähdytys"
        :tulokset-lampokuormat                       "Lämpökuormat"
        :tulokset-aurinko                            "Aurinko"
        :tulokset-henkilot                           "Henkilöt"
        :tulokset-kvesi-haviot                       "Lämpimän käyttöveden kierron ja varastoinnin häviöt"
        :te-rakennusvaippa-otsikko                  "Toimenpide-ehdotukset: Rakennuksen vaippa"
        :rakennusvaippa-teksti                      "Toimenpide-ehdotusten tavoitteena on parantaa rakennuksen energiatehokkuutta, sisäympäristön laatua ja\n
                                                     vähentää energiankäytön kasvihuonekaasupäästöjä. Vaikutukset arvioidaan rakennuksen vakioidulla käytöllä."
        :huomiot-ymparys-otsikko                    "Huomiot – ulkoseinät, ulko-ovet ja ikkunat"
        :te-toimenpide-muutokset                    "Toimenpide-ehdotukset ja arvioidut muutokset"
        :kwhE-m2-vuosi                              "kWh<sub>E</sub>/m²/vuosi"
        :kgCO2ekv/vuosi                             "kgCO<sub>2</sub>ekv/vuosi"
        :kgCO2ekv-m2/vuosi                          "kgCO<sub>2</sub>ekv/m²/vuosi"
        :kgCO2ekv-m2                                "kgCO<sub>2</sub>ekv/m²"
        :te-lampo-muutos                            "Lämpö,\nostoenergian\nmuutos"
        :te-sahko-muutos                            "Sähkö,\nostoenergian\nmuutos"
        :te-jaahdytyden-muutos                      "Jäähdytys,\nostoenergian\nmuutos"
        :eluvun-muutos                              "E-luvun \nmuutos"
        :kasvihuonepaastojen-muutos                 "Energiankäytön\nkasvihuonekaasu-\npäästöjen muutos"
        :huomiot-pohjat-otsikko                     "Huomiot – ylä- ja alapohja"
        :te-lammitys-ilmanvaihto-otsikko            "Toimenpide-ehdotukset: Lämmitys-, ilmastointi- ja ilmanvaihtojärjestelmät"
        :lammitys-ilmanvaihto-teksti                "Toimenpide-ehdotusten tavoitteena on parantaa rakennuksen energiatehokkuutta,
                                                    sisäympäristön laatua ja vähen-\ntää energiankäytöstä johtuvia kasvihuonekaasupäästöjä.
                                                    Vaikutukset arvioidaan rakennuksen vakioidulla käytöllä.\n
                                                    LVI-järjestelmien osalta on arvioitava voidaanko ne mukauttaa toimimaan tehokkaammilla
                                                    lämpötila-asetuksilla"
        :huomiot-lammitys-otsikko                   "Huomiot - tilojen ja käyttöveden lämmitysjärjestelmät"
        :te-arvio-teknisesta-kayttoiasta-otsikko    "Arvio lämmitysjärjestelmän jäljellä olevasta teknisestä käyttöiästä"
        :vuotta                                     "vuotta"
        :huomiot-ilmanvaihto-otsikko                "Huomiot - ilmanvaihto- ja ilmastointijärjestelmät"
        :te-muut-otsikko                            "Toimenpide-ehdotukset: muut"
        :te-muut-teksti                             "Toimenpide-ehdotusten tavoitteena on parantaa rakennuksen energiatehokkuutta,
                                                     sisäympäristön laatua ja vähen-\ntää energiankäytöstä johtuvia kasvihuonekaasupäästöjä.
                                                     Vaikutukset arvioidaan rakennuksen vakioidulla käytöllä."
        :te-muut-valaistus-otsikko                  "Huomiot – valaistus, jäähdytysjärjestelmät, sähköiset erillislämmitykset ja muut järjestelmät"
        :te-suositukset-otsikko                     "Suosituksia rakennuksen käyttöön ja ylläpitoon (ei vaikuta E-lukuun)"

        :lisamerkintoja-otsikko                     "Lisämerkintöjä"
        :lisatietoja-otsikko                        "Lisätietoja energiatehokkuudesta"
        :lisatietoja-ehto                           "Jos rakennuksen energialuokka on C- tai sitä huonompi, ota yhteyttä energianeuvontaan:"
        :lisatietoja-energia-tiedot                 "Tietoa toimista parantaa energiatehokkuutta ja lisätä uusiutuvan energiankäyttöä sekä neuvoja asiantuntijoilta:"
        :lisatietoja-rahoitus-info                  "Tietoa energiatehokkuuden parantamiseen tarkoitetuista tuista ja muista rahoitusmuodoista:"
        :motiva                                     "www.motiva.fi"

        ;; Koontisivu
        :vertailupinta-ala                          "Vertailupinta-ala:"
        :m2                                         "m²"
        :lammin-ilmatilavuus                        "Lämmin ilmatilavuus:"
        :m3                                         "m³"
        :rakennus-kykenee-reagoimaan                "Rakennus kykenee reagoimaan ulkoisiin signaaleihin ja mukauttamaan energiankulutusta: "
        :lammitysjarjestelma-kuvaus                 "Lämmitysjärjestelmän kuvaus"
        :lammitysjarjestelma                        "Lämmitysjärjestelmä"
        :lammonjako                                 "Lämmönjako"
        :lammonjakojarjestelma-lampotila            "Rakennuksen sisäinen lämmönjakojärjestelmä kykenee toimimaan alhaisissa tai tapauksen mukaan tehokkaammassa lämpötilassa: "
        :ilmanvaihtojärjestelmän-kuvaus             "Ilmanvaihtojärjestelmän kuvaus"
        :ilmanvaihtojärjestelmä                     "Ilmanvaihtojärjestelmä"
        :toteutunut-ostoenergy-ja-uusiutuva         "Toteutunut ostoenergiankulutus ja tuotettu uusiutuva energia"
        :tiedot-ovat-vuodelta                       "Tiedot ovat vuodelta"
        :kaukolampo-table                           "Kaukolämpö"
        :sahko-table                                "Sähkö"
        :uusiutuva-polttoaine-table                 "Uusiutuva polttoaine"
        :fossiilinen-polttoaine-table               "Fossiilinen polttoaine"
        :kaukojaahdytys-table                       "Kauko-\njäähdytys"
        :kaukojaahdytys-table-tulokset              "Kaukojäähdytys"
        :uusiutuva-energia-table                    "Uusiutuva energia"
        :kwh-vuosi                                  "kWh/vuosi"
        :kwh-m2-vuosi                               "kWh/m²/vuosi"
        :toteutunut-ostoenergia-info                "Toteutunutta ostoenergiankulutusta ei voi verrata laskennalliseen ostoenergiankulutukseen. Toteutunut kulutus perustuu rakennuksen todellisiin energialaskuihin ja vaihtelee mm. rakennuksen sijainnin, käyttäjämäärän, käyttötottumusten ja sääolojen mukaan. Se voi myös sisältää kulutuksia, joita ei huomioida laskennallisessa tarkastelussa. Uusiutuvan energian osalta on ilmoitettu koko vuosituotanto."
        :keskeiset-toimenpiteet-otsikko             "Keskeiset toimenpiteet rakennuksen E-luvun parantamiseksi"
        :ei-koske-teksti                            "Ei koske uutta rakennusta, laajamittaisesti perusparannettavaa rakennusta, vähintään A-luokkaan kuuluvaa rakennusta tai rakennusta, jolla on perusparannuspassi."
        :perusparannuspassi-laadinta                "Rakennuksella on laadittu perusparannuspassi, johon on koottu vaiheittain toimenpide-ehdotukset rakennuksen muuttamiseksi päästöttömäksi. Rakennuksen perusparannuspassin tunnus"
        :toimenpiteet-yksityiskohtaisemmin           "Toimenpiteet on esitetty yksityiskohtaisemmin kohdassa \"Toimenpide-ehdotukset\"."
        :toimenpiteet-ei-koske-uudisrakennusta      "Toimenpide-ehdotukset eivät koske uusirakennusta tai laajamittaisesti perusparannettavaa rakennusta."
        :toimenpiteet-ei-koske-a-luokkaa            "Toimenpide-ehdotukset eivät koske rakennusta, jonka energiatehokkuusluokka on A, A0, tai A+."
        :havainnointikaynti-ajankohta               "Havainnointikäynnin ajankohta:"
        :havainnointikayntityyppi-ei-asetettu       "(Havainnointikäyntityyppiä ei ole asetettu)"
        :laskentatyokalu-nimi-versio                "Laskentatyökalun nimi ja versionumero:"
        :yritys                                     "Yritys"
        :sahkoinen-allekirjoitus                    "Sähköinen allekirjoitus"
        :energialuokka-teksti                       "Energiatehokkuusluokka on"
        :energialuku-teksti                         "E-luku on"
        :asteikko-teksti                            "Asteikko on A+-luokasta G-luokkaan, jossa A+-luokka on energiatehokkain ja G-luokka tehottomin."
        :luokkien-rajat-teksti                      "Luokkien rajat:"
        :luokka-valilla-teksti                      "välillä"
        :luokka-ja-teksti                           "ja"

        ;; Ilmastoselvitys
        :ilmastoselvitys-otsikko                    "Hiilijalanjälki ja hiilikädenjälki (GWP*)"
        :is-hiilijalanjalki-otsikko                 "Hiilijalanjälki"
        :is-rakennustuotteiden-valmistus            "Rakennus-\ntuotteiden \nvalmistus \nA1-A3"
        :is-kuljetukset-tyomaavaihe                 "Kuljetukset ja työmaa\u00adtoiminnot\nA4-A5"
        :is-rakennustuotteiden-vaihdot              "Tuotteiden käyttö rakennuksessa, kunnossapito, korjaukset ja rakennustuot\u00ADteiden vaihdot\nB1-B4"
        :is-energiankaytto                          "Energian\nkäyttö \nB6"
        :is-purkuvaihe                              "Purkuvaihe \nC1-C4"
        :is-yhteensa                                "Yhteensä"
        :is-hiilikadenjalki-otsikko                 "Hiilikädenjälki"
        :is-uudelleenkaytto                         "Uudelleen-\nkäyttö"
        :is-kierratys                               "Kierrätys"
        :is-hyodyntaminen-energiana                 "Hyödyntämi-\nnen energiana"
        :is-ylimaarainen-uusiutuvaenergia           "Ylimääräinen uusiutuva energia"
        :is-hiilivarastovaikutus                    "Tuotteiden \nhiilivarasto-\nvaikutus"
        :is-karbonatisoituminen                     "Karbonati-\nsoituminen"
        :is-rakennus                                "Rakennus"
        :is-rakennuspaikka                          "Rakennuspaikka"
        :is-laatimisajankohta                       "Ilmastoselvityksen laatimisajankohta"
        :is-laatija                                 "Ilmastoselvityksen laatija"
        :is-laadintaperuste                         "Ilmastoselvitys koskee"
        :is-yksikko                                 "kgCO2e/m²"
        :is-intro-teksti                            "Tarkemmat hiilijalanjälki- ja hiilikädenjälkitiedot löytyvät ilmastoselvityksestä. Ilmastoselvitys koskee uusia rakennuksia. Rakennuksille, jotka perusparannetaan A+ -luokkaan on suositeltavaa laatia ilmastoselvitys, koska niistä on ilmoitettava vastaavat tiedot. Ilmastoselvityksen laatija vastaa tietojen oikeellisuudesta."
        :is-hiilijalanjalki-teksti                  "Rakennuksen ja rakennuspaikan hiilijalanjälki kuvaa negatiiviset ilmastovaikutukset. Hiilijalanjäljessä otetaan huomioon rakentaminen, käyttö ja käytön jälkeinen aika ja kuvataan niiden aikana aiheutuneet kasvihuonekaasupäästöt."
        :is-hiilikadenjalki-teksti                  "Rakennuksen ja rakennuspaikan hiilikädenjälki kuvaa positiiviset ilmastovaikutukset. Hiilikädenjäljessä otetaan huomioon rakentaminen, käyttö ja käytön jälkeinen aika ja kuvataan niiden aikana vältetyt ja poistetut kasvihuonekaasupäästöt. Hiilikädenjälkeä ei voi summata hiilijalanjäljen kanssa."
        :is-gwp-selite                              "*GWP = Elinkaarenaikainen ilmakehän lämmitysvaikutuspotentiaali."
   }

   :sv {:kylla                                      "Ja"
        :ei                                         "Nej"
        :no-selection                               "Inget val"
        :energiatodistus                            "Energicertifikat"
        :rakennuksen-nimi-ja-osoite                 "Rakennuksen nimi ja osoite (sv)"
        :energiatodistus-2027-subtitle              "Energicertifikat i enlighet med 2027 års lagstiftning"
        :pysyva-rakennustunnus                      "Pysyvä rakennustunnus (sv)"
        :rakennuksen-valmistumisvuosi               "Rakennuksen valmistumisvuosi (sv)"
        :rakennuksen-kayttotarkoitusluokka          "Rakennuksen käyttötarkoitusluokka (sv)"
        :energiatodistuksen-tunnus                  "Energiatodistuksen tunnus (sv)"
        :energiatodistus-laadittu                   "Energiatodistus on laadittu (sv)"
        :todistuksen-laatimispaiva                  "Todistuksen laatimispäivä (sv)"
        :todistuksen-voimassaolopaiva               "Todistuksen voimassaolopäivä (sv)"
        :todistustunnus-label                       "Certifikatnumret"

        :kaukolampo                                 "Kauko-\nlämpö (sv)"
        :sahko                                      "Sähkö (sv)"
        :uusiutuva-polttoaine                       "Uusiutuva\npolttoaine (sv)"
        :fossiilinen-polttoaine                     "Fossiilinen\npolttoaine (sv)"
        :kaukojaahdytys                             "Kauko-\njäähdytys (sv)"
        :laskennallinen-ostoenergia                 "Laskennallinen ostoenergia (sv)"
        :energimuodon-kerroin                       "Energiamuodon kerroin (sv)"
        :energiakulutus                             "Energiamuodon\nkertoimella painotettu\nenergiakulutus (sv)"

        :energiakaytosta-syntyvat-kasvihuonepaastot "Energiakäytöstä syntyvät kasvihuonekaasupäästöt (sv)"
        :uusiutuva-energian-osuus                   "Paikan päällä tuotetun uusiutuvan energian osuus energiankäytöstä (sv)"
        :kasvihuonepaastot                          "Rakennuksen elinkaaren aikaiset kasvihuonekaasupäästöt (GWP) (sv)"
        :energiatehokkuusluokka-otsikko             "Rakennuksen laskennallinen energiatehokkuusluokka ja vertailuluku (sv)"
        :paastoton-rakennus                         "Päästötön rakennus (sv)"
        :vuosi                                      "år"
        :a+luokka-otsikko                           "A+-luokka"
        :a+luokka-teksti                            "Rakennus täyttää uuden päästöttömän rakennuksen\n
                                                     vaatimukset, on A-luokkaa 20 % energiatehokkaampi ja tuottaa\n
                                                     uusiutuvaa energiaa yli oman tarpeensa. (sv)"
        :a0luokka-otsikko                           "Päästötön rakennus, A0 (sv)"
        :a0luokka-teksti                            "E-lukuvaatimuksen lisäksi rakennus ei aiheuta fossiilisten polttoaineiden hiilidioksidipäästöjä paikan päällä ja kykenee\n
                                                     reagoimaan ulkoisiin signaaleihin mukauttaen energiankäyttöään, tuotantoaan ja varastointiaan. (sv)"
        :a0-merkinta-ei-teksti                     "Rakennus ei täytä päästöttömälle rakennukselle asetettuja vaatimuksia (sv)"
        :a0-merkinta-a0-teksti                     "Rakennus täyttää uuden päästöttömän rakennuksen vaatimukset, A0 (sv)"
        :a0-merkinta-a0-korjattu-teksti             "Rakennus täyttää korjatun päästöttömän rakennuksen vaatimukset, A0_korjattu (sv)"
        :a0-merkinta-a0-mpr-teksti                 "Rakennus täyttää uuden päästöttömän massiivipuurakennuksen vaatimukset, A0_MPR (sv)"
        :eluku-otsikko                              "E-luku (sv)"
        :e-luku                                     "E-luku (sv)"
        :eluku-teksti                               "Perustuu rakennuksen laskennalliseen energiankulutukseen ja energiamuotojen kertoimiin.\n
                                                     Vakioituun käyttöön perustuva laskenta huomioi lämmitys-, ilmanvaihto- ja jäähdytysjärjestelmät sekä\n
                                                     kuluttajalaitteet ja valaistuksen. Vakioitu käyttö mahdollistaa\n
                                                     rakennusten E-lukujen vertailun, muttei vertailua toteutuneeseen\n
                                                     kulutukseen. (sv)"
        :lahtotiedot-title                          "E-talets beräkningsgrunddata"
        :lahtotiedot-rakennusvaippa                 "Byggnadsskal"
        :lahtotiedot-ilmanvuotoluku                 "Luftläckagetal q"
        :lahtotiedot-ulkoseinat                     "Ytterväggar"
        :lahtotiedot-ylapohja                       "Överbjälklag"
        :lahtotiedot-alapohja                       "Underbjälklag"
        :lahtotiedot-ikkunat                        "Fönster"
        :lahtotiedot-ulkoovet                       "Ytterdörrar"
        :lahtotiedot-kylmasillat                    "Köldbryggor"
        :lahtotiedot-osuus-lampohavioista           "Andel av värmeförluster"
        :lahtotiedot-ilmanvaihtojarjestelma         "Ventilationssystem"
        :lahtotiedot-ilmanvaihto-kuvaus             "Beskrivning av ventilationssystem:"
        :lahtotiedot-ilmavirta                      "Luftflöde"
        :lahtotiedot-sfp-luku                       "SFP-tal"
        :lahtotiedot-lto-vuosihyotysuhde            "FTX årsverkningsgrad"
        :lahtotiedot-lammitysjarjestelma            "Värmesystem"
        :lahtotiedot-lammitys-kuvaus                "Beskrivning av värmesystem:"
        :lahtotiedot-lammonjako                     "Värmedistribution:"
        :lahtotiedot-jaon-luovutuksen-hyotysuhde    "Distributions- och överlämningsverkningsgrad"
        :lahtotiedot-tuoton-hyotysuhde              "Produktionsverkningsgrad"
        :lahtotiedot-lampokerroin-tuotto-osuus      "Värmefaktor/ Produktionsandel"
        :lahtotiedot-apulaitteiden-sahkonkaytto     "Elförbrukning för hjälpanordningar"
        :lahtotiedot-tilojen-iv-lammitys            "Uppvärmning av utrymmen och ventilation"
        :lahtotiedot-lampiman-kayttoveden-valmistus "Beredning av varmvatten"
        :lahtotiedot-varaava-tulisija               "Ackumulerande eldstad"
        :lahtotiedot-ilmalampopumppu                "Luft-luftvärmepump"
        :lahtotiedot-maara                          "Antal"
        :lahtotiedot-tuotto                         "Produktion"
        :lahtotiedot-jaahdytysjarjestelma           "Kylsystem"
        :lahtotiedot-kylmakerroin                   "Viktad köld faktor för kylsäsongen"
        :lahtotiedot-sisaiset-lampokuormat          "Interna värmelaster vid olika användningsgrader"
        :lahtotiedot-henkilot                       "Personer"
        :lahtotiedot-kuluttajalaitteet              "Konsumentutrustning"
        :lahtotiedot-valaistus                      "Belysning"
        :lahtotiedot-kayttoaste                     "Användningsgrad"
        :lahtotiedot-lampokuorma                    "Värmelast"

        ;; Tulokset page
        :tulokset-title                             "E-talets beräkningsresultat"
        :tulokset-laskennallinen-ostoenergia        "Beräknad köpt energi"
        :tulokset-energiamuodon-kerroin             "Energi-\nforms-\nfaktor"
        :tulokset-painotettu-energiankulutus        "Energiförbrukning viktad med energiformsfaktor"
        :tulokset-yhteensa                          "TOTALT"
        :tulokset-uusiutuva-energia                 "Förnybar energi som byggnaden utnyttjar och producerar"
        :tulokset-hyodynnetty-osuus                 "Andel som byggnaden utnyttjar"
        :tulokset-kokonaistuotanto                   "Total produktion"
        :tulokset-aurinkosahko                       "Solel"
        :tulokset-aurinkolampo                       "Solvärme"
        :tulokset-tuulisahko                         "Vindel"
        :tulokset-lampopumppu                        "Energi från värmepumpens värmekälla"
        :tulokset-muusahko                           "Annan energi från omgivningen, el"
        :tulokset-muulampo                           "Annan energi från omgivningen, värme"
        :tulokset-tekniset-jarjestelmat              "Byggnadens tekniska systems energiförbrukning"
        :tulokset-lampo                              "Värme"
        :tulokset-lammitysjarjestelma                "Värmesystem"
        :tulokset-tilojen-lammitys                   "Uppvärmning av utrymmen"
        :tulokset-tuloilman-lammitys                 "Uppvärmning av tilluft"
        :tulokset-kayttoveden-valmistus              "Beredning av varmvatten"
        :tulokset-iv-sahko                           "Ventilationssystemets elförbrukning"
        :tulokset-jaahdytysjarjestelma               "Kylsystem"
        :tulokset-kuluttajalaitteet-ja-valaistus     "Konsumentapparater och belysning"
        :tulokset-nettotarve                         "Energins nettobehov"
        :tulokset-ilmanvaihdon-lammitys              "Ventilationsuppvärmning"
        :tulokset-jaahdytys                          "Kylning"
        :tulokset-lampokuormat                       "Värmelaster"
        :tulokset-aurinko                            "Sol"
        :tulokset-henkilot                           "Personer"
        :tulokset-kvesi-haviot                       "Förluster från varmvattencirkulation och lagring"
        :te-rakennusvaippa-otsikko                  "Toimenpide-ehdotukset: Rakennuksen vaippa (sv)"
        :rakennusvaippa-teksti                      "Toimenpide-ehdotusten tavoitteena on parantaa rakennuksen energiatehokkuutta, sisäympäristön laatua ja\n
                                                     vähentää energiankäytön kasvihuonekaasupäästöjä. Vaikutukset arvioidaan rakennuksen vakioidulla käytöllä. (sv)"
        :huomiot-ymparys-otsikko                    "Huomiot – ulkoseinät, ulko-ovet ja ikkunat (sv)"
        :te-toimenpide-muutokset                    "Toimenpide-ehdotukset ja arvioidut muutokset (sv)"
        :te-lampo-muutos                            "Lämpö,\nostoenergian\nmuutos (sv)"
        :te-sahko-muutos                            "Sähkö,\nostoenergian\nmuutos (sv)"
        :te-jaahdytyden-muutos                      "Jäähdytys,\nostoenergian\nmuutos (sv)"
        :eluvun-muutos                              "E-luvun \nmuuutos (sv)"
        :kasvihuonepaastojen-muutos                 "Energiankäytön\nkasvihuonekaasu-\npäästöjen muutos (sv)"
        :huomiot-pohjat-otsikko                     "Huomiot – ylä- ja alapohja"

        :te-lammitys-ilmanvaihto-otsikko            "Toimenpide-ehdotukset: Lämmitys-, ilmastointi- ja ilmanvaihtojärjestelmät (sv)"
        :lammitys-ilmanvaihto-teksti                "Toimenpide-ehdotusten tavoitteena on parantaa rakennuksen energiatehokkuutta,
                                                    sisäympäristön laatua ja vähen-\ntää energiankäytöstä johtuvia kasvihuonekaasupäästöjä.
                                                    Vaikutukset arvioidaan rakennuksen vakioidulla käytöllä.\n
                                                    LVI-järjestelmien osalta on arvioitava voidaanko ne mukauttaa toimimaan tehokkaammilla
                                                    lämpötila-asetuksilla (sv)"
        :huomiot-lammitys-otsikko                   "Huomiot - tilojen ja käyttöveden lämmitysjärjestelmät (sv)"
        :te-arvio-teknisesta-kayttoiasta-otsikko    "Arvio lämmitysjärjestelmän jäljellä olevasta teknisestä käyttöiästä (sv)"
        :vuotta                                     "vuotta (sv)"
        :huomiot-ilmanvaihto-otsikko                "Huomiot - ilmanvaihto- ja ilmastointijärjestelmät (sv)"
        :te-muut-otsikko                            "Huomiot – muut (sv)"
        :te-muut-teksti                             "Toimenpide-ehdotusten tavoitteena on parantaa rakennuksen energiatehokkuutta,
                                                     sisäympäristön laatua ja vähen-\ntää energiankäytöstä johtuvia kasvihuonekaasupäästöjä.
                                                     Vaikutukset arvioidaan rakennuksen vakioidulla käytöllä.(sv)"
        :te-muut-valaistus-otsikko                  "Huomiot – valaistus, jäähdytysjärjestelmät, sähköiset erillislämmitykset ja muut järjestelmät (sv)"
        :te-suositukset-otsikko                     "Suosituksia rakennuksen käyttöön ja ylläpitoon (ei vaikuta E-lukuun) (sv)"

        :lisamerkintoja-otsikko                     "Lisämerkintöjä (sv)"
        :lisatietoja-otsikko                        "Lisätietoja energiatehokkuudesta (sv)"
        :lisatietoja-ehto                           "Jos rakennuksen energialuokka on C- tai sitä huonompi, ota yhteyttä energianeuvontaan: (sv)"
        :lisatietoja-energia-tiedot                 "Tietoa toimista parantaa energiatehokkuutta ja lisätä uusiutuvan energiankäyttöä sekä neuvoja asiantuntijoilta: (sv)"
        :lisatietoja-rahoitus-info                  "Tietoa energiatehokkuuden parantamiseen tarkoitetuista tuista ja muista rahoitusmuodoista: (sv)"
        :motiva                                     "www.motiva.fi (sv)"

        ;; Koontisivu
        :vertailupinta-ala                          "Vertailupinta-ala: (sv)"
        :m2                                         "m² (sv)"
        :lammin-ilmatilavuus                        "Lämmin ilmatilavuus: (sv)"
        :m3                                         "m³ (sv)"
        :rakennus-kykenee-reagoimaan                "Rakennus kykenee reagoimaan ulkoisiin signaaleihin ja mukauttamaan energiankulutusta: (sv)"
        :lammitysjarjestelma-kuvaus                 "Lämmitysjärjestelmän kuvaus (sv)"
        :lammitysjarjestelma                        "Lämmitysjärjestelmä (sv)"
        :lammonjako                                 "Lämmönjako (sv)"
        :lammonjakojarjestelma-lampotila            "Rakennuksen sisäinen lämmönjakojärjestelmä kykenee toimimaan alhaisissa tai tapauksen mukaan tehokkaammassa lämpötilassa (sv)"
        :ilmanvaihtojärjestelmän-kuvaus             "Ilmanvaihtojärjestelmän kuvaus (sv)"
        :ilmanvaihtojärjestelmä                     "Ilmanvaihtojärjestelmä (sv)"
        :toteutunut-ostoenergy-ja-uusiutuva         "Toteutunut ostoenergiankulutus ja tuotettu uusiutuva energia (sv)"
        :tiedot-ovat-vuodelta                       "Tiedot ovat vuodelta (sv)"
        :kaukolampo-table                           "Kaukolämpö (sv)"
        :sahko-table                                "Sähkö (sv)"
        :uusiutuva-polttoaine-table                 "Uusiutuva polttoaine (sv)"
        :fossiilinen-polttoaine-table               "Fossiilinen polttoaine (sv)"
        :kaukojaahdytys-table                       "Kauko-\njäähdytys (sv)"
        :kaukojaahdytys-table-tulokset              "Kaukojäähdytys (sv)"
        :uusiutuva-energia-table                    "Uusiutuva energia (sv)"
        :kwh-vuosi                                  "kWh/vuosi (sv)"
        :kwh-m2-vuosi                               "kWh/m²/vuosi (sv)"
        :kwhE-m2-vuosi                              "kWh<sub>E</sub>/m²/år"
        :kgCO2ekv/vuosi                             "kgCO<sub>2</sub>ekv/år"
        :toteutunut-ostoenergia-info                "Toteutunutta ostoenergiankulutusta ei voi verrata laskennalliseen ostoenergiankulutukseen. Toteutunut kulutus perustuu rakennuksen todellisiin energialaskuihin ja vaihtelee mm. rakennuksen sijainnin, käyttäjämäärän, käyttötottumusten ja sääolojen mukaan. Se voi myös sisältää kulutuksia, joita ei huomioida laskennallisessa tarkastelussa. Uusiutuvan energian osalta on ilmoitettu koko vuosituotanto. (sv)"
        :keskeiset-toimenpiteet-otsikko             "Keskeiset toimenpiteet rakennuksen E-luvun parantamiseksi (sv)"
        :ei-koske-teksti                            "Ei koske uutta rakennusta, laajamittaisesti perusparannettavaa rakennusta, vähintään A-luokkaan kuuluvaa rakennusta tai rakennusta, jolla on perusparannuspassi. (sv)"
        :perusparannuspassi-laadinta                "Rakennuksella on laadittu perusparannuspassi, johon on koottu vaiheittain toimenpide-ehdotukset rakennuksen muuttamiseksi päästöttömäksi. Rakennuksen perusparannuspassin tunnus (sv)"
        :toimenpiteet-yksityiskohtaisemmin           "Toimenpiteet on esitetty yksityiskohtaisemmin kohdassa \"Toimenpide-ehdotukset\". (sv)"
        :toimenpiteet-ei-koske-uudisrakennusta      "Toimenpide-ehdotukset eivät koske uusirakennusta tai laajamittaisesti perusparannettavaa rakennusta. (sv)"
        :toimenpiteet-ei-koske-a-luokkaa            "Toimenpide-ehdotukset eivät koske rakennusta, jonka energiatehokkuusluokka on A, A0, tai A+. (sv)"
        :havainnointikaynti-ajankohta               "Havainnointikäynnin ajankohta: (sv)"
        :havainnointikayntityyppi-ei-asetettu       "(Havainnointikäyntityyppiä ei ole asetettu) (sv)"
        :laskentatyokalu-nimi-versio                "Laskentatyökalun nimi ja versionumero: (sv)"
        :yritys                                     "Yritys (sv)"
        :sahkoinen-allekirjoitus                    "Sähköinen allekirjoitus (sv)"
        :energialuokka-teksti                       "Energiatehokkuusluokka on (sv)"
        :energialuku-teksti                         "E-luku on (sv)"
        :asteikko-teksti                            "Asteikko on A+-luokasta G-luokkaan, jossa A+-luokka on energiatehokkain ja G-luokka tehottomin. (sv)"
        :luokkien-rajat-teksti                      "Luokkien rajat: (sv)"
        :luokka-valilla-teksti                      "välillä (sv)"
        :luokka-ja-teksti                           "ja (sv)"

        ;; Ilmastoselvitys page
        :ilmastoselvitys-otsikko                    "Hiilijalanjälki ja hiilikädenjälki (GWP*) (sv)"
        :is-hiilijalanjalki-otsikko                 "Hiilijalanjälki (sv)"
        :is-rakennustuotteiden-valmistus            "Rakennustuotteiden valmistus (sv)"
        :is-kuljetukset-tyomaavaihe                 "Kuljetukset ja työmaa (sv)"
        :is-rakennustuotteiden-vaihdot              "Tuotteiden käyttö rakennuksessa, kunnossapito, korjaukset ja rakennustuot\u00ADteiden vaihdot\nB1-B4 (sv)"
        :is-energiankaytto                          "Energiankäyttö (sv)"
        :is-purkuvaihe                              "Purkuvaihe (sv)"
        :is-yhteensa                                "Yhteensä (sv)"
        :is-hiilikadenjalki-otsikko                 "Hiilikädenjälki (sv)"
        :is-uudelleenkaytto                         "Uudelleenkäyttö (sv)"
        :is-kierratys                               "Kierrätys (sv)"
        :is-hyodyntaminen-energiana                 "Hyödyntäminen energiana (sv)"
        :is-ylimaarainen-uusiutuvaenergia           "Ylimääräinen uusiutuva energia (sv)"
        :is-hiilivarastovaikutus                    "Hiilivarastovaikutus (sv)"
        :is-karbonatisoituminen                     "Karbonatisoituminen (sv)"
        :is-rakennus                                "Rakennus (sv)"
        :is-rakennuspaikka                          "Rakennuspaikka (sv)"
        :is-laatimisajankohta                       "Ilmastoselvityksen laatimisajankohta (sv)"
        :is-laatija                                 "Ilmastoselvityksen laatija (sv)"
        :is-yritys                                  "Yritys (sv)"
        :is-yritys-osoite                           "Yrityksen osoite (sv)"
        :is-yritys-postinumero                      "Postinumero (sv)"
        :is-yritys-postitoimipaikka                 "Postitoimipaikka (sv)"
        :is-laadintaperuste                         "Ilmastoselvitys koskee (sv)"
        :is-yksikko                                 "kgCO2e/m² (sv)"
        :is-intro-teksti                            "Tarkemmat hiilijalanjälki- ja hiilikädenjälkitiedot löytyvät ilmastoselvityksestä. Ilmastoselvitys koskee uusia rakennuksia. Rakennuksille, jotka perusparannetaan A+ -luokkaan on suositeltavaa laatia ilmastoselvitys, koska niistä on ilmoitettava vastaavat tiedot. Ilmastoselvityksen laatija vastaa tietojen oikeellisuudesta. (sv)"
        :is-hiilijalanjalki-teksti                  "Rakennuksen ja rakennuspaikan hiilijalanjälki kuvaa negatiiviset ilmastovaikutukset. Hiilijalanjäljessä otetaan huomioon rakentaminen, käyttö ja käytön jälkeinen aika ja kuvataan niiden aikana aiheutuneet kasvihuonekaasupäästöt. (sv)"
        :is-hiilikadenjalki-teksti                  "Rakennuksen ja rakennuspaikan hiilikädenjälki kuvaa positiiviset ilmastovaikutukset. Hiilikädenjäljessä otetaan huomioon rakentaminen, käyttö ja käytön jälkeinen aika ja kuvataan niiden aikana vältetyt ja poistetut kasvihuonekaasupäästöt. Hiilikädenjälkeä ei voi summata hiilijalanjäljen kanssa. (sv)"
        :is-gwp-selite                              "*GWP = Elinkaarenaikainen ilmakehän lämmitysvaikutuspotentiaali. (sv)"
        }})




(defn et-perustiedot-kayttotarkoitus->description
  "To use this you must provide the list of alakayttotarkoitukset as fetched from the DB for the correct version. At the
  time of writing the alakayttotarkoitukset can be fetched with `solita.etp.service.kayttotarkoitus/find-alakayttotarkoitukset`"
  [luokka alakayttotarkoitukset kieli]
  (let [kayttotarkoitus (luokittelu-service/find-luokka luokka alakayttotarkoitukset)]
    (case kieli
      :fi (:label-fi kayttotarkoitus)
      :sv (:label-sv kayttotarkoitus))))

