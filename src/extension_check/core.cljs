(ns extension-check.core
  (:require ["node:fs" :as fs]
            ["node:path" :as path]))

(defn asset-references [manifest]
  (let [action (:action manifest)
        icons (:default_icon action)]
    (concat
     (vals (:icons manifest))
     (if (string? icons) [icons] (vals icons))
     (keep identity [(:default_popup action)
                     (get-in manifest [:background :service_worker])
                     (get-in manifest [:options_ui :page])
                     (:options_page manifest)])
     (mapcat #(concat (:js %) (:css %)) (:content_scripts manifest))
     (when-let [locale (:default_locale manifest)]
       [(str "_locales/" locale "/messages.json")]))))

(defn findings [manifest package-files]
  (->> (asset-references manifest)
       distinct
       (remove package-files)
       sort
       vec))

(defn package-files
  ([root] (package-files root ""))
  ([root prefix]
   (mapcat
    (fn [entry]
      (let [filename (.-name entry)
            relative (str prefix filename)]
        (cond
          (.isDirectory entry) (package-files root (str relative "/"))
          (.isFile entry) [relative])))
    (fs/readdirSync (path/join root prefix) #js {:withFileTypes true}))))

(defn -main [& args]
  (if-let [root (first args)]
    (try
      (let [manifest (-> (fs/readFileSync (path/join root "manifest.json") "utf8")
                         js/JSON.parse
                         (js->clj :keywordize-keys true))]
        (when (not= 3 (:manifest_version manifest))
          (throw (js/Error. "Expected Manifest V3")))
        (let [missing (findings manifest (set (package-files root)))]
          (if (empty? missing)
            (println "Checked Manifest V3 asset paths are present")
            (do
              (doseq [asset missing] (js/console.error (str "Missing asset: " asset)))
              (set! (.-exitCode js/process) 1)))))
      (catch :default error
        (js/console.error (.-message error))
        (set! (.-exitCode js/process) 2)))
    (do
      (js/console.error "Usage: nbb -cp src -m extension-check.core <unpacked-extension>")
      (set! (.-exitCode js/process) 2))))
