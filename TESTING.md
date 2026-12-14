# LeetCodePattern V2 release validation

Test date 2026-12-14 UTC. Source archive leetcodepattern-v2-reading-unified.zip. The validation target was a fresh extraction of the release candidate. The final archive adds these notes, deployment instructions and test logs.

## Results

| Check | Observed result |
|---|---|
| Site inventory and SEO | 146 HTML files including the footer fragment. 142 unique sitemap entries match the indexable canonical URLs. Profile, dashboard and demo remain excluded. No missing local destinations or fragments in the checked links. |
| Content | 560 ordered book questions across Java, backend and six fundamentals topics. All have a visible study control and a code example, diagram or worked explanation. 50 behavioral examples, 25 HLD studies, 20 LLD studies and 23 pattern guides bring the total to 678 distinct existing study keys. |
| JavaScript | All 23 external scripts passed Node syntax checking. |
| Chromium | 145 full pages at both 360 × 850 and 1280 × 850. No uncaught page errors, horizontal document overflow, closed answer disclosures or disabled study checkboxes observed. Additional 320 px checks covered the menu and six representative routes. |
| Planner | All 16 duration and hour combinations produced nonempty daily assignments with no duplicate IDs. 444 current entries and 422 legacy entries. Checked study-day navigation, save and reload, task completion, review rating and mock start/stop. |
| Study and dashboard | Verified Java search and progress shared with the original topic route, HLD index and detail agreement, STAR note persistence, mock logging, JSON backup round trip and invalid mock data rejection. |
| DSA and profile | Confirmed seeded guest notes and legacy backtracking data survived tracker changes. Exercised DP, two pointers, sliding window, backtracking, profile total and 365-day heatmap. Compared data.js, dp-data.js, profile-bt.js, dashboard-data.js and CNAME byte-for-byte with the source ZIP. |
| Firestore | Used Firebase JS SDK 10.12.2 with the local Firestore emulator 1.19.8 and the bundled rules. Verified cross-device interview save/load, queued interview writes after disconnect/reconnect, DSA save and profile read, and distinct concurrent DSA changes. Anonymous and second-account reads and writes to another account were denied for both document families. |
| Java | Compiled 20 LLD programs and ran their assertions, including simultaneous parking requests. Compiled 23 standalone pattern examples. Compiled and ran BoundedQueue with assertions. LLD code on each page matched its download. |

## Reproduction

Run from the site root. Python 3.12, Beautiful Soup 4.15.0, Playwright 1.62.0, Chromium 156 at /usr/bin/chromium and Node 24 were used. Browser tests start ephemeral loopback servers and block public HTTPS. The Java suite accepts JDK 17 or a Java 17 runtime with the ECJ environment variable pointing to the Eclipse compiler jar. This run used Java 17.0.9 and ECJ 3.37.0.

```sh
python tests/content.py
python tests/regression.py
python tests/journeys.py
python tests/java.py
```

For the integration suite start an empty Firestore emulator with Java 17 in another terminal. Use the project ID below to match the existing web config. The test connects to 127.0.0.1 and uses simulated identities. It does not perform real Google OAuth.

```sh
java -jar cloud-firestore-emulator-v1.19.8.jar --host 127.0.0.1 --port 8799 --project_id leetcode-pattern --rules firestore.rules
```

Set SDK_DIR to a folder containing firebase-app.js and firebase-firestore.js downloaded from https://www.gstatic.com/firebasejs/10.12.2/ and run `python tests/emulator.py`. Restart the emulator empty for every run.

## Limitations and release checks

- No production deployment, live Google login, live rules change, DNS validation or Search Console submission was performed. Follow DEPLOYMENT.md. Firebase permissions and authorized domains require independent verification on the target host.
- Interview changes queue on the device. Other devices refresh interview records on page load. Concurrent updates to one interview record, including the roadmap, use last-write-wins. DSA uses a live listener with field-level writes. During a disconnect keep the DSA tab open until sync completes. Offline writes to that document are not guaranteed to survive closing the tab. Failed SDK loading falls back to separate guest storage.
- Guest progress is origin-specific. Account caches remain on the device after sign-out. Interview backup excludes DSA. Older solves without recorded dates contribute to totals but cannot reconstruct historical streaks.
- Browser coverage used headless Chromium with simulated viewport sizes. No real-device Safari or Firefox, Lighthouse, assistive technology, external practice URL availability or production throughput testing was performed.
- HLD estimates are illustrative. LLD examples demonstrate scoped core behavior, not entire commercial systems. Java interview fragments, SQL, shell commands and infrastructure examples have differing prerequisites and were not all executed. Preparation scores are heuristic. No code judge or leaderboard is included.

## Design pattern update

The 12 Markdown guides in Anurag1615/Java-Interviews under LLD were fetched and checked against GitHub blob hashes. Matching guides link to the originals and contain adapted lessons with new standalone code. Factory is covered under Factory Method. ChainOfResponsability is covered under Chain of Responsibility.

- tests/pattern_examples.py passed for all 12 Java 17 demos. The displayed code matches the download and actual output matches the guide. Use the Java setup above.
- tests/pattern_browser.py passed in Chromium at 390 and 1440 px. The index and all 12 pages fit both viewports. Search, copy and guest study persistence were exercised on Decorator.
- tests/content.py passed for site links, study keys, sitemap and script syntax.
