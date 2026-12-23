(ns solita.etp.gha-cache-cleanup
  "Deletes BuildKit GitHub Actions cache entries that a PR's failing runs
   report as BlobNotFound. The index still lists these entries, but their
   blobs are gone, so every build that reads them fails instead of missing.
   Afterwards the failed jobs of those runs are re-run (not in dry-run mode).

   Usage (from etp-core/etp-backend):
     clojure -M:dev -m solita.etp.gha-cache-cleanup <pr-number> [--repo owner/name] [--dry-run]"
  (:require [clojure.java.shell :as shell]
            [clojure.string :as str]
            [jsonista.core :as json]))

(def ^:private default-repo "solita/ara-etp")

(defn- gh
  "Runs gh and returns stdout. Throws on a non-zero exit code."
  [& args]
  (let [{:keys [exit out err]} (apply shell/sh "gh" args)]
    (when-not (zero? exit)
      (throw (ex-info (str "gh " (str/join " " args) " failed: " (str/trim err))
                      {:exit exit})))
    out))

(defn- failing-run-ids
  "Ids of Actions runs behind the PR's failed checks, from `gh pr checks`."
  [pr repo]
  (let [{:keys [out]} (shell/sh "gh" "pr" "checks" pr "--repo" repo)]
    (->> (str/split-lines out)
         (keep (fn [line]
                 (let [cols (str/split line #"\t")
                       state (second cols)
                       link (str (last cols))]
                   (when (= "fail" state)
                     (second (re-find #"/actions/runs/(\d+)" link))))))
         distinct
         vec)))

(defn- missing-cache-ids
  "Cache entry ids from the blob URLs in a run's failed-step log. Such a URL
   looks like .../actions-cache/<shard>-<cache-id> and appears on the
   `failed to copy` line of a BlobNotFound error."
  [log]
  (->> (str/split-lines log)
       (filter #(and (str/includes? % "actions-cache/")
                     (or (str/includes? % "BlobNotFound")
                         (str/includes? % "failed to copy"))))
       (keep #(second (re-find #"actions-cache/[^\s/]*?-(\d+)" %)))
       (map parse-long)
       distinct
       vec))

(defn- cache-entries [repo]
  (json/read-value (gh "cache" "list" "--repo" repo "--limit" "1000" "--json" "id,key")
                   json/keyword-keys-object-mapper))

(defn- delete-entry! [repo {:keys [id key]} dry-run?]
  (let [args ["cache" "delete" (str id) "--repo" repo]]
    (if dry-run?
      (println "[dry-run] gh" (str/join " " args) "# key:" key)
      (do (apply gh args)
          (println "deleted" id key)))))

(defn cleanup!
  [{:keys [pr repo dry-run?]}]
  (let [run-ids (failing-run-ids pr repo)
        _ (println "PR" pr "failing runs:" (if (seq run-ids) (str/join ", " run-ids) "none"))
        ids-by-run (into {}
                         (map (fn [run-id]
                                [run-id (missing-cache-ids
                                         (apply gh ["run" "view" run-id "--repo" repo "--log-failed"]))]))
                         run-ids)
        cache-ids (->> (vals ids-by-run) (apply concat) distinct vec)
        _ (println "BlobNotFound cache ids:" (if (seq cache-ids) (str/join ", " cache-ids) "none"))
        by-id (into {} (map (juxt :id identity)) (cache-entries repo))]
    (doseq [id cache-ids]
      (if-let [entry (by-id id)]
        (if (str/starts-with? (:key entry) "buildkit-blob-")
          (delete-entry! repo entry dry-run?)
          (println "skipping" id "- not a buildkit-blob entry:" (:key entry)))
        (println "skipping" id "- no such cache entry (already removed?)")))
    (when-not dry-run?
      (doseq [run-id run-ids
              :when (seq (ids-by-run run-id))]
        (println "rerunning failed jobs in run" run-id)
        (apply gh ["run" "rerun" run-id "--failed" "--repo" repo])))))

(defn- parse-args [args]
  (let [pr (first (filter #(re-matches #"\d+" %) args))
        repo (or (second (drop-while #(not= "--repo" %) args)) default-repo)]
    (when-not pr
      (throw (ex-info "Usage: <pr-number> [--repo owner/name] [--dry-run]" {})))
    {:pr pr
     :repo repo
     :dry-run? (boolean (some #{"--dry-run"} args))}))

(defn -main [& args]
  (try
    (cleanup! (parse-args args))
    (finally
      (shutdown-agents))))
