(ns solita.etp.service.signing.pdf-sign
  "Encapsulates the usage of ESIG/DSS library"
  (:require
    [clojure.java.io :as io]
    [clojure.tools.logging :as log]
    [solita.common.time :as time]
    [solita.etp.config :as config])
  (:import (eu.europa.esig.dss.alert ExceptionOnStatusAlert)
           (eu.europa.esig.dss.alert.exception AlertException)
           (eu.europa.esig.dss.cms CMSSignedDocument)
           (eu.europa.esig.dss.enumerations DigestAlgorithm MimeType SignatureAlgorithm SignatureLevel)
           (eu.europa.esig.dss.model DSSMessageDigest FileDocument InMemoryDocument SignatureValue)
           (eu.europa.esig.dss.model.x509 CertificateToken)
           (eu.europa.esig.dss.pades PAdESSignatureParameters SignatureFieldParameters SignatureImageParameters)
           (eu.europa.esig.dss.pades.signature ExternalCMSService PAdESService PAdESWithExternalCMSService)
           (eu.europa.esig.dss.service SecureRandomNonceSource)
           (eu.europa.esig.dss.service.http.commons CommonsDataLoader)
           (eu.europa.esig.dss.service.ocsp OnlineOCSPSource)
           (eu.europa.esig.dss.service.tsp OnlineTSPSource)
           (eu.europa.esig.dss.spi DSSUtils)
           (eu.europa.esig.dss.spi.validation CommonCertificateVerifier RevocationDataVerifier)
           (eu.europa.esig.dss.spi.x509 CertificateSource CommonCertificateSource CommonTrustedCertificateSource)
           (eu.europa.esig.dss.spi.x509.tsp KeyEntityTSPSource)
           (java.io ByteArrayInputStream ByteArrayOutputStream File InputStream ObjectInputStream ObjectOutputStream)
           (java.security KeyPair KeyPairGenerator KeyStore PrivateKey SecureRandom Security)
           (java.security.cert X509Certificate)
           (java.time Duration Instant)
           (java.util ArrayList Collection Date List)
           (java.util ArrayList Date List)
           (java.util Date)
           (org.bouncycastle.asn1.x500 X500Name)
           (org.bouncycastle.asn1.x509 ExtendedKeyUsage Extension KeyPurposeId)
           (org.bouncycastle.cert X509v3CertificateBuilder)
           (org.bouncycastle.cert.jcajce JcaX509CertificateConverter JcaX509v3CertificateBuilder)
           (org.bouncycastle.cms CMSSignedData)
           (org.bouncycastle.jce.provider BouncyCastleProvider)
           (org.bouncycastle.operator ContentSigner)
           (org.bouncycastle.operator.jcajce JcaContentSignerBuilder)))

(defn pem->CertificateToken [cert-pem]
  ^CertificateToken (-> cert-pem
                        (DSSUtils/convertToDER)
                        (DSSUtils/loadCertificate)))

(def tsp-key-and-cert
  (let [_ (Security/addProvider (BouncyCastleProvider.))
        ^KeyPairGenerator keyPairGenerator (doto (KeyPairGenerator/getInstance "RSA")
                                             (.initialize 2048))
        ^KeyPair keyPair (-> keyPairGenerator .generateKeyPair)

        subjectDN "CN=Self-Signed, O=Example, C=FI"
        issuerDN subjectDN
        serialNumber (BigInteger. 64 (SecureRandom.))
        ^Date notBefore (Date/from (-> (time/now) (.minus (Duration/ofDays 1))))
        ^Date notAfter (Date/from (-> (time/now) (.plus (Duration/ofDays 1))))

        ^X509v3CertificateBuilder certBuilder (doto (JcaX509v3CertificateBuilder.
                                                      (X500Name. issuerDN)
                                                      serialNumber
                                                      notBefore
                                                      notAfter
                                                      (X500Name. subjectDN)
                                                      (-> keyPair .getPublic))
                                                (.addExtension Extension/extendedKeyUsage
                                                               true
                                                               (ExtendedKeyUsage. KeyPurposeId/id_kp_timeStamping)))

        ^ContentSigner signer (-> (JcaContentSignerBuilder. "SHA256withRSA") (.build (-> keyPair .getPrivate)))
        ^X509Certificate certificate (-> (doto (JcaX509CertificateConverter.) (.setProvider "BC"))
                                         (.getCertificate (-> certBuilder (.build signer))))]
    {:private-key (-> keyPair .getPrivate)
     :public-key  (-> keyPair .getPublic)
     :certificate certificate}))

;; TODO: We could just usa a TSA with openssl instead
(defn default-tsp []
  (doto (KeyEntityTSPSource. ^PrivateKey (:private-key tsp-key-and-cert)
                             ^X509Certificate (:certificate tsp-key-and-cert)
                             ^List (doto (ArrayList.) (.add (:certificate tsp-key-and-cert))))
    (.setTsaPolicy "1.2.3.4")))

;; The DVV test service responds with Content-Encoding: binary, which HttpClient 5.6 rejects.
(defn- data-loader-with-disabled-content-compression []
  (proxy [CommonsDataLoader] []
    (getHttpClientBuilder [url]
      (doto (proxy-super getHttpClientBuilder url)
        (.disableContentCompression)))))

;; We add the root certificate as trusted in order to trust the timestamping service's SSL certificate.
(defn get-data-loader-for-https []
  (let [cert-token (pem->CertificateToken config/dvv-timestamp-service-root-cert)
        password (-> (random-uuid) .toString .toCharArray)
        key-store (doto (KeyStore/getInstance (KeyStore/getDefaultType))
                    (.load nil nil)
                    (.setCertificateEntry "dvv-root-cert" (.getCertificate cert-token)))
        key-store-document (with-open [baos (ByteArrayOutputStream.)]
                             (-> key-store (.store baos password))
                             (InMemoryDocument. (ByteArrayInputStream. (.toByteArray baos))))]
    (doto (data-loader-with-disabled-content-compression)
      (.setSslTruststorePassword password)
      (.setSslTruststore key-store-document))))

(defn- ^:dynamic get-tsp-source []
  (if-let [tsa-url config/tsa-endpoint-url]
    (doto (OnlineTSPSource. tsa-url)
      (.setDataLoader (get-data-loader-for-https)))
    (default-tsp)))

(defn- get-ocsp-source []
  (doto (OnlineOCSPSource.)
    (.setNonceSource (SecureRandomNonceSource.))
    (.setAlertOnInvalidUpdateTime (ExceptionOnStatusAlert.))))

(defn object->input-stream [^Object object]
  (let [baos (ByteArrayOutputStream.)
        _ (doto (ObjectOutputStream. baos)
            (.writeObject object))
        bais (ByteArrayInputStream. (.toByteArray baos))]
    bais))

(defn input-stream->object [^InputStream input-stream]
  (-> (ObjectInputStream. input-stream)
      .readObject))

(defn- signature-image-parameters [^File signature-png page origin-x origin-y zoom]
  (let [signature-png (doto (InMemoryDocument. (io/input-stream signature-png))
                        (.setMimeType (MimeType/fromFileExtension "png")))

        ^SignatureFieldParameters field-parameters (doto (SignatureFieldParameters.)
                                                     (.setPage page)
                                                     (.setOriginX origin-x)
                                                     (.setOriginY origin-y))]
    (doto (SignatureImageParameters.)
      (.setFieldParameters field-parameters)
      (.setImage signature-png)
      (.setZoom zoom))))

(defn ^:dynamic get-signature-parameters [{:keys [^File signature-png
                                                  page origin-x origin-y zoom]}]
  (let [^SignatureImageParameters image-parameters (signature-image-parameters signature-png
                                                                               page
                                                                               origin-x
                                                                               origin-y
                                                                               zoom)
        signature-parameters (doto (PAdESSignatureParameters.)
                               (.setSignatureLevel SignatureLevel/PAdES_BASELINE_B)
                               (.setImageParameters image-parameters)
                               (.setDigestAlgorithm DigestAlgorithm/SHA256))]
    signature-parameters))

(defn unsigned-document->digest-and-params
  "Given an unsigned pdf and signature options produces the digest and the stateful parameters.
  The digest should then be used to create a signature using an external cms service.
  Example of a cms service is a FINEID card reader producing \"cms-pades\" signature.

  Arguments:
  - `unsigned-pdf`: The PDF file to be signed.
  - `signature-options`: A map with the following required key-value pairs:
      - `:signature-png` - A file containing the image used for signature.
      - `:page` - An integer representing what page to put the signature on.
      - `:origin-x` - Where to position the signature-png respective to the x-axis.
      - `:origin-y` - Where to position the signature-png respective to the y-axis.
      - `:zoom` - Used for scaling the signature-png

  Returns:
  A map containing:
  - `:digest` - The digest that should be used to retrieve the pades-cms signature.
  - `:stateful-parameters` - Parameters needed to continue the process once the signature is retrieved"
  [^File unsigned-pdf signature-options]
  (let [service (PAdESWithExternalCMSService.)
        signature-parameters (get-signature-parameters signature-options)
        ^DSSMessageDigest message-digest (-> service (.getMessageDigest (doto (FileDocument. unsigned-pdf)
                                                                          (.setMimeType (MimeType/fromFileExtension "pdf"))) signature-parameters))]
    {:digest              (.getBase64Value message-digest)
     ;; At least the signature-png needs to be saved for use after getting the signature.
     ;; Parameters seem to also have some other state and differ somehow if recreated so
     ;; might as well save the whole SignatureParameters object.
     :stateful-parameters (object->input-stream signature-parameters)}))

(defn get-revocation-data-verifier
  "Relaxed when config/relaxed-revocation-verification? is set (e2e and integration tests): the
  test OCSP responder certificates lack the ocsp-nocheck extension, which DSS >= 6.2 requires
  for responders that have their own revocation access points."
  []
  (let [verifier (RevocationDataVerifier/createDefaultRevocationDataVerifier)]
    (when config/relaxed-revocation-verification?
      (doto verifier
        (.setRevocationSkipCertificateExtensions ["2.5.29.37"])
        (.setAcceptTimestampCertificatesWithoutRevocation true)))
    verifier))

(defn get-certificate-verifier-with-tsp-issuer []
  (let [cert-verifier (CommonCertificateVerifier.)
        issuer-cert-pem config/dvv-timestamp-service-issuer-cert
        root-cert-pem config/dvv-timestamp-service-root-cert]
    (when (and issuer-cert-pem root-cert-pem)
      ;; Alternatively could just set (.setCheckRevocationForUntrustedChains true)
      (.addTrustedCertSources cert-verifier (into-array
                                              CertificateSource
                                              [(doto (CommonTrustedCertificateSource.)
                                                 (.addCertificate (pem->CertificateToken root-cert-pem)))]))
      ;; The issuing cert from DVV is not available via AIA extensions for the timestamping service's certificate.
      (.addAdjunctCertSources cert-verifier (into-array
                                              CertificateSource
                                              [(doto (CommonCertificateSource.)
                                                 (.addCertificate (pem->CertificateToken issuer-cert-pem)))])))
    cert-verifier))

(defn unsigned-document-info-and-signature->t-level-signed-document
  "Given the unsigned pdf, stateful parameters and the cms-signature, all of which relate to the digest generated by
  `unsigned-document->digest-and-params` creates a signed document that is of level PAdES_BASELINE_T.

  T-level is achieved by using the timestamping from config/tsa-endpoint-url.

  Arguments:
  - `unsigned-pdf`: The file used previously to obtain the signature parameters
                    and the digest that was used to create the cms-signature.
  - `stateful-parameters`: Parameters obtained when getting the digest for the pdf.
  - `cms-signature`

  Returns:
  An InputStream of the T-level pdf."
  [^InputStream unsigned-pdf-is ^InputStream stateful-parameters ^bytes cms-signature]
  (let [^PAdESSignatureParameters signature-parameters (input-stream->object stateful-parameters)
        unsigned-pdf (InMemoryDocument. unsigned-pdf-is)
        tsp-source (get-tsp-source)
        service-external-cms (doto (PAdESWithExternalCMSService.))
        signed-pdf-b-level (-> service-external-cms (.signDocument unsigned-pdf
                                                                   signature-parameters
                                                                   (CMSSignedDocument. (CMSSignedData. cms-signature))))
        cert-verifier (get-certificate-verifier-with-tsp-issuer)
        service (doto (PAdESService. cert-verifier)
                  (.setTspSource tsp-source))
        extend-parameters (doto (PAdESSignatureParameters.)
                            (.setSignatureLevel SignatureLevel/PAdES_BASELINE_T))
        signed-pdf-t-level (-> service (.extendDocument signed-pdf-b-level extend-parameters))]
    (.openStream signed-pdf-t-level)))

(defn- revocation-data-missing? [^Throwable e]
  (and (instance? AlertException e)
       (boolean (some-> (.getMessage e) (.contains "Revocation data is missing")))))

(defn- t-level->lt-level-once [^bytes signed-t-level-pdf-bytes]
  (let [signed-t-level-pdf (InMemoryDocument. signed-t-level-pdf-bytes)
        tsp-source (get-tsp-source)
        ocsp-source (get-ocsp-source)
        parameters (doto (PAdESSignatureParameters.)
                     (.setSignatureLevel SignatureLevel/PAdES_BASELINE_LT))
        cert-verifier (get-certificate-verifier-with-tsp-issuer)
        service (doto (PAdESService. (doto cert-verifier
                                       (.setOcspSource ocsp-source)
                                       ;; We could trust DVV's root cert explicitly instead of this.
                                       ;; Like this, this is the same behaviour as before though (can sign with any cert).
                                       (.setCheckRevocationForUntrustedChains true)
                                       (.setRevocationDataVerifier (get-revocation-data-verifier))))
                  (.setTspSource tsp-source))
        lt-level-document (-> service (.extendDocument signed-t-level-pdf parameters))]
    (.openStream lt-level-document)))

(def ^:private lt-level-max-attempts 3)
(def ^:private lt-level-retry-delay-ms 1100)

(defn t-level->lt-level
  "Given a pdf signed to PAdES_BASELINE_T level augments it to PAdES-BASELINE_LT level.

  DSS requires the OCSP response's thisUpdate to be strictly after the timestamp time. Both have
  second-level precision, so the augmentation can fail with \"Revocation data is missing\" when they
  fall within the same second. In that case the augmentation is retried after the clock has advanced.

  Arguments:
  - `signed-t-leve-pdf`: The document to be augmented.

  Returns:
  An InputStream of the LT-level pdf."
  [^InputStream signed-t-level-pdf-is]
  (let [pdf-bytes (.readAllBytes signed-t-level-pdf-is)]
    (loop [attempt 1]
      (let [result (try
                     (t-level->lt-level-once pdf-bytes)
                     (catch AlertException e
                       (cond
                         (not (revocation-data-missing? e))
                         (throw e)

                         (< attempt lt-level-max-attempts)
                         (do (log/warn "LT-level augmentation failed because of missing revocation data"
                                       "(attempt" attempt "of" lt-level-max-attempts "), retrying:" (.getMessage e))
                             ::retry)

                         :else
                         (do (log/error "LT-level augmentation failed because of missing revocation data"
                                        "after" attempt "attempts, giving up")
                             (throw e)))))]
        (if (= ::retry result)
          (do (Thread/sleep ^long lt-level-retry-delay-ms)
              (recur (inc attempt)))
          (do (when (> attempt 1)
                (log/info "LT-level augmentation succeeded after" attempt "attempts"))
              result))))))

;; External cms using digest->signature function (same what the card reader does)

(defn get-parameters-for-external-cms-service
  "These parameters should produce similar results as FINEID card reader's \"cms-pades\" type signature."
  [{:keys [signing-cert cert-chain]}]
  (let [^List cert-chain (ArrayList. ^Collection (->> cert-chain
                                                      (mapv pem->CertificateToken)))]
    (doto (PAdESSignatureParameters.)
      (#(doto (.bLevel %)
          (.setSigningDate (-> (^Instant time/now) Date/from))))
      (.setSigningCertificate (pem->CertificateToken signing-cert))
      (.setDigestAlgorithm DigestAlgorithm/SHA256)
      (.setSignatureLevel SignatureLevel/PAdES_BASELINE_B)
      (.setCertificateChain cert-chain))))

(defn digest->cms-signature-with-system
  "Given the digest and information about the cms used for signing the digest produces
  what FINEID calls a \"cms-pades\" signature.

  Arguments:
  - `digest`: the digest obtained via `unsigned-document->digest-and-params`
  - `external-cms-info`: A map with the following required key-value pairs:
      - `:digest->signature` - The function used to sign the digest.
      - `:signing-cert` - The certificate that the `digest->signature` function uses to sign the digest.
      - `:cert-chain` - The certificates that leads up to the `signing-cert`.

  Returns:
  An InputStream of the LT-level pdf."
  [^bytes digest {:keys [digest->signature] :as external-cms-info}]
  (let [certificate-verifier (CommonCertificateVerifier.)
        signature-parameters (get-parameters-for-external-cms-service external-cms-info)
        ^DSSMessageDigest dss-digest (DSSMessageDigest. DigestAlgorithm/SHA256 digest)
        ^ExternalCMSService system-signature-cms-service (ExternalCMSService. certificate-verifier)
        data-to-sign (.getDataToSign system-signature-cms-service dss-digest signature-parameters)

        ^SignatureValue signature-value (SignatureValue.
                                          SignatureAlgorithm/RSA_SHA256
                                          (.readAllBytes
                                            (digest->signature
                                              (-> data-to-sign .getBytes))))
        cms-signature (-> system-signature-cms-service
                          (.signMessageDigest dss-digest signature-parameters signature-value))]
    (.getBytes cms-signature)))
