import * as R from 'ramda';

import * as deep from '@Utility/deep-objects';
import * as Maybe from '@Utility/maybe-utils';
import * as Either from '@Utility/either-utils';
import * as EitherMaybe from '@Utility/either-maybe.js';
import * as objects from '@Utility/objects';
import * as fxmath from '@Utility/fxmath';

export const breadcrumb1stLevel = i18n => ({
  label: i18n('navigation.energiatodistukset'),
  url: '/#/energiatodistus/all'
});

export const selectFormat = (label, items) =>
  R.compose(Maybe.orSome(''), R.map(label), Maybe.findById(R.__, items));

export const findKayttotarkoitusluokkaId = (
  alakayttotarkoitusluokkaId,
  alakayttotarkoitusluokat
) =>
  R.compose(
    Maybe.map(R.prop('kayttotarkoitusluokka-id')),
    Maybe.chain(Maybe.findById(R.__, alakayttotarkoitusluokat))
  )(alakayttotarkoitusluokkaId);

export const filterAlakayttotarkoitusLuokat = R.curry(
  (kayttotarkoitusluokkaId, alakayttotarkoitusluokat) =>
    R.filter(
      Maybe.map(
        R.propEq(R.__, 'kayttotarkoitusluokka-id'),
        kayttotarkoitusluokkaId
      ).orSome(R.T),
      alakayttotarkoitusluokat
    )
);

export const findAlakayttotarkoitusluokkaId = (
  kayttotarkoitusluokkaId,
  alakayttotarkoitusluokat
) => {
  const alaluokat = filterAlakayttotarkoitusLuokat(
    kayttotarkoitusluokkaId,
    alakayttotarkoitusluokat
  );
  return R.length(alaluokat) === 1 ? Maybe.Some(alaluokat[0].id) : Maybe.None();
};

export const validators = deep.map(
  R.compose(R.complement(R.isNil), R.prop('validators')),
  R.prop('validators')
);

export const unnestValidation = R.compose(
  R.when(Either.isEither, Maybe.None),
  R.when(R.allPass([Either.isEither, Either.isRight]), Either.right)
);

export const energiatodistusPath = R.curry((path, et) =>
  R.compose(unnestValidation, R.path(path))(et)
);

export const calculatePaths = R.curry((calcFn, firstPath, secondPath, et) =>
  R.converge(R.lift(calcFn), [
    energiatodistusPath(firstPath),
    energiatodistusPath(secondPath)
  ])(et)
);

const rakennusvaippa = R.path(['lahtotiedot', 'rakennusvaippa']);

const fieldsWithUA = [
  'ulkoseinat',
  'ylapohja',
  'alapohja',
  'ikkunat',
  'ulkoovet'
];

export const rakennusvaippaUA = R.compose(
  R.converge(R.mergeRight, [
    R.compose(R.map(unnestValidation), R.pick(['kylmasillat-UA'])),
    R.compose(
      R.map(
        R.compose(
          R.apply(R.lift(R.multiply)),
          R.map(unnestValidation),
          R.props(['ala', 'U'])
        )
      ),
      R.pick(fieldsWithUA)
    )
  ]),
  rakennusvaippa
);

const teknisetJarjestelmat = R.path(['tulokset', 'tekniset-jarjestelmat']);

const fieldsWithSahko = [
  'jaahdytys',
  'kayttoveden-valmistus',
  'tilojen-lammitys',
  'tuloilman-lammitys'
];

const fieldsWithLampo = [
  'jaahdytys',
  'kayttoveden-valmistus',
  'tilojen-lammitys',
  'tuloilman-lammitys'
];

export const teknistenJarjestelmienSahkot = R.compose(
  R.map(unnestValidation),
  R.converge(R.mergeRight, [
    R.pick(['iv-sahko', 'kuluttajalaitteet-ja-valaistus-sahko']),
    R.compose(R.map(R.prop('sahko')), R.pick(fieldsWithSahko))
  ]),
  teknisetJarjestelmat
);

export const teknistenJarjestelmienLammot = R.compose(
  R.map(R.compose(unnestValidation, R.prop('lampo'))),
  R.pick(fieldsWithLampo),
  teknisetJarjestelmat
);

export const teknistenJarjestelmienKaukojaahdytys = R.compose(
  R.map(R.compose(unnestValidation, R.prop('kaukojaahdytys'))),
  R.pick(['jaahdytys']),
  teknisetJarjestelmat
);

export const sumEtValues = R.compose(
  R.reduce(R.lift(R.add), Maybe.of(0)),
  R.filter(Maybe.isSome),
  R.values
);

export const partOfSum = R.curry((sum, value) => R.lift(R.divide)(value, sum));

const kaukolampoKerroinPath = [
  'tulokset',
  'kaytettavat-energiamuodot-kertoimet',
  'kaukolampo'
];

const isOlemassaOlevaRakennus = R.compose(
  Maybe.exists(R.equals(2)),
  R.pathOr(Maybe.None(), ['perustiedot', 'laatimisvaihe'])
);

/**
 * The energiatodistus specific kaukolämpö kerroin is applicable only for
 * versio 2027 and laatimisvaihe olemassa oleva rakennus.
 * NOTE: Backend has a parallel implementation:
 * solita.etp.service.e-luokka/tehollinen-kaukolampo-kerroin.
 * @returns {Maybe<number>}
 */
export const tehollinenKaukolampoKerroin = R.ifElse(
  R.both(R.propEq(2027, 'versio'), isOlemassaOlevaRakennus),
  R.compose(unnestValidation, R.pathOr(Maybe.None(), kaukolampoKerroinPath)),
  Maybe.None
);

/**
 * Effective (tehollinen) energiamuotokertoimet for the energiatodistus.
 * @param oletukset - default kertoimet by versio from backend
 *   (api.luokittelut.energiamuotokertoimet)
 * @returns map of energiamuoto -> Maybe<number>
 */
export const energiamuotokertoimet = R.curry((oletukset, energiatodistus) => {
  const versionOletukset = R.propOr({}, energiatodistus.versio, oletukset);
  const kertoimet = R.fromPairs(
    R.map(
      energiamuoto => [
        energiamuoto,
        Maybe.fromNull(versionOletukset[energiamuoto])
      ],
      fieldsWithErittelyOstoenergia
    )
  );
  return R.compose(
    Maybe.orSome(kertoimet),
    R.map(R.assoc('kaukolampo', R.__, kertoimet)),
    R.map(Maybe.Some),
    tehollinenKaukolampoKerroin
  )(energiatodistus);
});

const fieldsWithErittelyOstoenergia = [
  'kaukolampo',
  'sahko',
  'uusiutuva-polttoaine',
  'fossiilinen-polttoaine',
  'kaukojaahdytys'
];

const kaytettavatEnergiamuodot = R.path([
  'tulokset',
  'kaytettavat-energiamuodot'
]);

export const ostoenergiat = R.compose(
  R.map(unnestValidation),
  R.pick(fieldsWithErittelyOstoenergia),
  kaytettavatEnergiamuodot
);

export const muutOstoenergiat = R.compose(
  objects.mapKeys(key => 'muu-' + key),
  R.map(unnestValidation),
  R.map(R.prop('ostoenergia')),
  R.defaultTo([]),
  R.path(['tulokset', 'kaytettavat-energiamuodot', 'muu'])
);

export const muutEnergiamuotokertoimet = R.compose(
  objects.mapKeys(key => 'muu-' + key),
  R.map(unnestValidation),
  R.map(R.prop('muotokerroin')),
  R.defaultTo([]),
  R.path(['tulokset', 'kaytettavat-energiamuodot', 'muu'])
);

export const multiplyWithKerroin = R.curry((kerroin, ostoenergiamaara) =>
  R.lift(R.multiply)(kerroin, ostoenergiamaara)
);

export const perLammitettyNettoala = R.curry((energiatodistus, values) =>
  R.compose(
    R.map(R.__, values),
    R.lift(R.flip(R.divide)),
    energiatodistusPath(['lahtotiedot', 'lammitetty-nettoala'])
  )(energiatodistus)
);

export const energiaPerLammitettyNettoala = energiaPath =>
  R.compose(
    R.map(fxmath.round(1)),
    R.converge(R.lift(R.divide), [
      energiatodistusPath(energiaPath),
      energiatodistusPath(['lahtotiedot', 'lammitetty-nettoala'])
    ])
  );

const fieldsWithUusiutuvaOmavaraisenergia = [
  'aurinkosahko',
  'tuulisahko',
  'aurinkolampo',
  'muulampo',
  'muusahko',
  'lampopumppu'
];

const uusiutuvatOmavaraisenergiat = R.path([
  'tulokset',
  'uusiutuvat-omavaraisenergiat'
]);

export const omavaraisenergiat = R.compose(
  R.map(unnestValidation),
  R.pick(fieldsWithUusiutuvaOmavaraisenergia),
  uusiutuvatOmavaraisenergiat
);

const fieldsWithNettotarve = [
  'tilojen-lammitys-vuosikulutus',
  'ilmanvaihdon-lammitys-vuosikulutus',
  'kayttoveden-valmistus-vuosikulutus',
  'jaahdytys-vuosikulutus'
];

const nettotarve = R.path(['tulokset', 'nettotarve']);

export const nettotarpeet = R.compose(
  R.map(unnestValidation),
  R.pick(fieldsWithNettotarve),
  nettotarve
);

const fieldsWithLampokuorma = [
  'aurinko',
  'ihmiset',
  'kuluttajalaitteet',
  'valaistus',
  'kvesi'
];

const lampokuormat = R.path(['tulokset', 'lampokuormat']);

export const kuormat = R.compose(
  R.map(unnestValidation),
  R.pick(fieldsWithLampokuorma),
  lampokuormat
);

const fieldsWithOstoenergia = [
  'kaukolampo-vuosikulutus',
  'kokonaissahko-vuosikulutus',
  'kiinteistosahko-vuosikulutus',
  'kayttajasahko-vuosikulutus',
  'kaukojaahdytys-vuosikulutus'
];

const ostettuEnergia = R.path([
  'toteutunut-ostoenergiankulutus',
  'ostettu-energia'
]);

export const ostetutEnergiamuodot = R.compose(
  R.map(unnestValidation),
  R.pick(fieldsWithOstoenergia),
  ostettuEnergia
);

/**
 * @param kertoimet - map of energiamuoto -> Maybe<number>
 *   see energiamuotokertoimet
 */
export const eluku = (kertoimet, nettoala, energiamuodot) =>
  R.compose(
    R.lift(Math.ceil),
    R.lift(R.flip(R.divide))(unnestValidation(nettoala)),
    Maybe.of,
    R.sum,
    Maybe.findAllSome,
    R.values,
    R.evolve(R.map(R.lift(R.multiply), kertoimet)),
    R.map(unnestValidation)
  )(energiamuodot);

/**
 * Classify e-luku into an e-luokka letter (A–G) using raja-asteikko limits.
 * raja-asteikko is [[limit, letter], ...] sorted ascending by limit.
 * Returns the letter of the first entry where eLuku <= limit, or 'G' if none match.
 */
export const eluokkaFromRajaAsteikko = (rajaAsteikko, eLuku) => {
  const match = rajaAsteikko.find(([limit]) => eLuku <= limit);
  return match ? match[1] : 'G';
};

/**
 * Ids of the a0_merkinta classification.
 */
export const a0Merkinta = {
  EI: 0,
  A0: 1,
  A0_KORJATTU: 2,
  A0_MPR: 3
};

const a0MerkinnatAllowingAplus = [
  a0Merkinta.A0,
  a0Merkinta.A0_KORJATTU,
  a0Merkinta.A0_MPR
];

/**
 * Format an A0 marking id as a select option text.
 * The texts are localized in the frontend (energiatodistus.perustiedot.a0-merkinta.<id>).
 */
export const a0MerkintaFormat = R.curry((i18n, id) =>
  i18n(`energiatodistus.perustiedot.a0-merkinta.${id}`)
);

/**
 * Downgrade A+ e-luokka based on tayttaa-aplus-vaatimukset and a0-merkinta-id.
 * A+ requires the A+ flag and an A0 marking of A0, A0_korjattu or A0_MPR,
 * otherwise A+ is downgraded to A. Other classes are returned unchanged.
 * NOTE: Backend has a parallel implementation: solita.etp.service.e-luokka/downgrade-e-luokka.
 * @param {string} rawEluokka - The raw e-luokka from raja-asteikko lookup
 * @param {boolean} tayttaaAplusVaatimukset - Whether A+ requirements are met
 * @param {Maybe<number>} a0MerkintaId - Id of the chosen A0 marking, None if not chosen
 * @returns {string} The (possibly downgraded) e-luokka
 */
export const applyEluokkaDowngrade = (
  rawEluokka,
  tayttaaAplusVaatimukset,
  a0MerkintaId
) => {
  if (rawEluokka !== 'A+') return rawEluokka;
  const id = Maybe.orSome(null, R.defaultTo(Maybe.None(), a0MerkintaId));
  return tayttaaAplusVaatimukset && R.includes(id, a0MerkinnatAllowingAplus)
    ? 'A+'
    : 'A';
};

/**
 * Whether A+ requirements can be claimed: the raw e-luokka (before downgrade)
 * must be A+ and the A0 marking must be one of the eligible markings.
 */
export const canFulfillAplus = (rawEluokka, a0MerkintaId) =>
  rawEluokka === 'A+' &&
  R.includes(
    Maybe.orSome(null, R.defaultTo(Maybe.None(), a0MerkintaId)),
    a0MerkinnatAllowingAplus
  );

const energiamuodotUntil2018 = [
  'sahko-vuosikulutus-yhteensa',
  'kaukolampo-vuosikulutus-yhteensa',
  'polttoaineet-vuosikulutus-yhteensa',
  'kaukojaahdytys-vuosikulutus-yhteensa'
];

const energiamuodot2027 = [
  'kaukolampo-vuosikulutus-yhteensa',
  'sahko-vuosikulutus-yhteensa',
  'uusiutuvat-polttoaineet-vuosikulutus-yhteensa',
  'fossiiliset-polttoaineet-vuosikulutus-yhteensa',
  'kaukojaahdytys-vuosikulutus-yhteensa',
  'uusiutuva-energia-vuosituotto-yhteensa'
];

export const fieldsWithToteutunutOstoenergia = {
  2013: energiamuodotUntil2018,
  2018: energiamuodotUntil2018,
  2027: energiamuodot2027
};

const toteutunutOstoenergia = R.path(['toteutunut-ostoenergiankulutus']);

export const toteutuneetOstoenergiat = versio =>
  R.compose(
    R.map(unnestValidation),
    R.pick(fieldsWithToteutunutOstoenergia[versio]),
    toteutunutOstoenergia
  );

const fieldsWithOstettuPolttoaine = [
  'kevyt-polttooljy',
  'pilkkeet-havu-sekapuu',
  'pilkkeet-koivu',
  'puupelletit'
];

const ostetutPolttoaineet = R.path([
  'toteutunut-ostoenergiankulutus',
  'ostetut-polttoaineet'
]);

export const polttoaineet = R.compose(
  R.map(unnestValidation),
  R.pick(fieldsWithOstettuPolttoaine),
  ostetutPolttoaineet
);

const vapaaPolttoaine = R.path([
  'toteutunut-ostoenergiankulutus',
  'ostetut-polttoaineet',
  'muu'
]);

export const vapaatPolttoaineet = R.compose(
  R.map(unnestValidation),
  R.map(R.prop('maara-vuodessa')),
  vapaaPolttoaine
);

export const vapaatKertoimet = R.compose(
  R.map(unnestValidation),
  R.map(R.prop('muunnoskerroin')),
  vapaaPolttoaine
);

export const tilat = [
  'draft',
  'in-signing',
  'signed',
  'discarded',
  'replaced',
  'deleted',
  'destroyed',
  'expired'
];

export const tila = R.compose(R.map(parseInt), R.invertObj)(tilat);

export const tilaKey = id => tilat[id];

export const isTilaInTilat = tilat =>
  R.compose(R.includes(R.__, tilat), R.prop('tila-id'));

export const isDraft = R.propEq(tila.draft, 'tila-id');
export const isSigned = R.propEq(tila.signed, 'tila-id');
export const shouldSaveBeforeCopy = R.anyPass([isDraft]);

const kielisyydet = ['fi', 'sv', 'bilingual'];

export const kielisyys = R.compose(R.map(parseInt), R.invertObj)(kielisyydet);

export const kielisyysKey = id => kielisyydet[id];

export const isLaskutettu = R.propSatisfies(Maybe.isSome, 'laskutusaika');

/**
 * Coefficients for renewable energy share calculation.
 * These are defined independently in the spec and happen to coincide with
 * energiamuotokerroin 2027 values but are separate concepts.
 */
const uusiutuvaKerroin = {
  aurinkosahko: 0.9,
  tuulisahko: 0.9,
  aurinkolampo: 0.38
};

const painotettuUusiutuvaSumma = energyMap =>
  Object.entries(uusiutuvaKerroin).reduce((acc, [k, coeff]) => {
    const val = energyMap?.[k];
    const num = val != null ? EitherMaybe.orSome(0)(val) : 0;
    return acc + coeff * num;
  }, 0.0);

/**
 * Calculate the percentage of on-site renewable energy production relative to energy consumption.
 * Returns a rounded integer percentage or null if the calculation cannot be performed.
 *
 * Formula: round((Σ(E_tuotto × k) / A_netto) / (E_luku + Σ(E_hyödynnetty × k) / A_netto) × 100)
 */
export const uusiutuvanEnergianOsuus = (oletusKertoimet, energiatodistus) => {
  const nettoala = EitherMaybe.orSome(null)(
    energiatodistus?.lahtotiedot?.['lammitetty-nettoala']
  );
  const eLuku = Maybe.orSome(null)(
    eluku(
      energiamuotokertoimet(oletusKertoimet, energiatodistus),
      energiatodistus.lahtotiedot['lammitetty-nettoala'],
      energiatodistus.tulokset['kaytettavat-energiamuodot']
    )
  );
  if (!nettoala || nettoala <= 0 || eLuku == null) return null;

  const tuotto =
    energiatodistus.tulokset['uusiutuvat-omavaraisenergiat-kokonaistuotanto'];
  const hyodynnetty = energiatodistus.tulokset['uusiutuvat-omavaraisenergiat'];

  const numerator = painotettuUusiutuvaSumma(tuotto) / nettoala;
  const denominator = eLuku + painotettuUusiutuvaSumma(hyodynnetty) / nettoala;
  if (denominator <= 0) return null;

  return Math.round((numerator / denominator) * 100);
};
