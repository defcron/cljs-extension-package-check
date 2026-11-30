(ns check
  (:require [cljs.test :refer [deftest is run-tests]]
            [extension-check.core :as package]))

(def manifest
  {:manifest_version 3
   :background {:service_worker "worker.js"}
   :action {:default_popup "ui/popup.html" :default_icon {"16" "icon.png"}}
   :icons {"32" "icon.png"}
   :content_scripts [{:js ["content/app.js"] :css ["content/site.css"]}]
   :default_locale "en"})

(deftest reports-missing-assets-once
  (is (= ["_locales/en/messages.json" "content/site.css" "icon.png"]
         (package/findings manifest #{"worker.js" "ui/popup.html" "content/app.js"}))))

(deftest recognizes-complete-package
  (is (empty? (package/findings manifest (set (package/asset-references manifest))))))

(deftest compares-case-sensitively
  (is (= ["Icon.png"] (package/findings {:action {:default_icon "Icon.png"}} #{"icon.png"}))))

(defmethod cljs.test/report [:cljs.test/default :end-run-tests] [summary]
  (when-not (cljs.test/successful? summary)
    (set! (.-exitCode js/process) 1)))

(run-tests)
