(ns solita.etp.service.pdf
  (:require
    [clojure.java.io :as io]
    [clostache.parser :as clostache])
  (:import
    [com.openhtmltopdf.pdfboxout PdfRendererBuilder PdfRendererBuilder$PdfAConformance]
    [com.openhtmltopdf.svgsupport BatikSVGDrawer]
    (com.openhtmltopdf.outputdevice.helper BaseRendererBuilder$FontStyle BaseRendererBuilder$FSFontUseCase)
    (java.io ByteArrayOutputStream InputStream)
    (com.openhtmltopdf.extend FSSupplier)
    (java.util EnumSet)
    (org.apache.pdfbox.multipdf PDFMergerUtility)
    (org.apache.pdfbox.pdmodel PDDocument)
    (org.apache.pdfbox.pdmodel.font PDType0Font)
    (org.apache.fontbox.ttf TTFParser)
    (org.apache.pdfbox.io IOUtils RandomAccessReadBuffer)))

(defn- add-font-gsub-disabled [builder ^PDDocument doc family font-resource font-weight font-style]
  (let [ttf (with-open [in (io/input-stream (io/resource font-resource))]
              (doto (.parse (TTFParser.) (RandomAccessReadBuffer. ^InputStream in))
                (.setEnableGsub false)))
        font (PDType0Font/load doc ttf true)]
    (.useFont builder (com.openhtmltopdf.pdfboxout.PDFontSupplier. font)
              family (int font-weight) font-style true)))

(defn- add-font-for-use-cases [builder family font-resource font-weight font-style use-cases]
  (.useFont builder (reify FSSupplier
                      (supply [^InputStream _]
                        (-> font-resource io/resource io/input-stream)))
             family
             (int font-weight)
             font-style
             true
             (EnumSet/copyOf ^java.util.Collection use-cases)))

(defn- add-font [builder family font-resource font-weight font-style]
  (add-font-for-use-cases builder family font-resource font-weight font-style
                          [BaseRendererBuilder$FSFontUseCase/DOCUMENT
                           BaseRendererBuilder$FSFontUseCase/SVG]))

(defn- render-template-with-content [template data layout]
  (if-let [content (when template
                     (clostache/render template data))]
    (clostache/render-resource layout {:content content})
    (clostache/render-resource layout data)))

(defn ^:dynamic html->pdf
  [html-doc output-stream]
  (let [builder (PdfRendererBuilder.)
        doc (PDDocument.)]
    (.useFastMode builder)
    (.withHtmlContent builder html-doc nil)
    (.usePDDocument builder doc)

    (.usePdfAConformance builder PdfRendererBuilder$PdfAConformance/PDFA_1_A)
    (.usePdfUaAccessbility builder true)

    (add-font builder "roboto" "fonts/roboto/Roboto-Bold.ttf" 700 BaseRendererBuilder$FontStyle/NORMAL)
    (add-font builder "roboto" "fonts/roboto/Roboto-BoldItalic.ttf" 700 BaseRendererBuilder$FontStyle/ITALIC)
    (add-font builder "roboto" "fonts/roboto/Roboto-Italic.ttf" 400 BaseRendererBuilder$FontStyle/ITALIC)
    (add-font builder "roboto" "fonts/roboto/Roboto-Regular.ttf" 400 BaseRendererBuilder$FontStyle/NORMAL)

    (doseq [[resource weight style] [["fonts/carlito/Carlito-Bold.ttf" 700 BaseRendererBuilder$FontStyle/NORMAL]
                                     ["fonts/carlito/Carlito-BoldItalic.ttf" 700 BaseRendererBuilder$FontStyle/ITALIC]
                                     ["fonts/carlito/Carlito-Italic.ttf" 400 BaseRendererBuilder$FontStyle/ITALIC]
                                     ["fonts/carlito/Carlito-Regular.ttf" 400 BaseRendererBuilder$FontStyle/NORMAL]]]
      (add-font-gsub-disabled builder doc "carlito" resource weight style)
      (add-font-for-use-cases builder "carlito" resource weight style
                              [BaseRendererBuilder$FSFontUseCase/SVG]))

    (.useSVGDrawer builder (BatikSVGDrawer.))

    (.toStream builder output-stream)
    (.run builder)))

(defn generate-pdf->bytes [{:keys [layout template data]
                            :or {layout "pdf/template.html"}}]
   (with-open [baos (ByteArrayOutputStream.)]
     (-> template
         (render-template-with-content data layout)
         (html->pdf baos))
     (.toByteArray baos)))


(defn generate-pdf->input-stream [opts]
  (io/input-stream (generate-pdf->bytes opts)))

(defn merge-pdf [pdfs]
  (with-open [baos (ByteArrayOutputStream.)]
    (let [pmu (PDFMergerUtility.)]
      (doseq [pdf pdfs]
        (.addSource pmu (RandomAccessReadBuffer. ^InputStream pdf)))
      (.setDestinationStream pmu baos)
      (.mergeDocuments pmu (IOUtils/createMemoryOnlyStreamCache)))
    (.toByteArray baos)))
