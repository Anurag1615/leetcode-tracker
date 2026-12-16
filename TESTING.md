# Validation report

Design guide revision. Results are stored in [tests/results](tests/results) and 17 real Chromium captures in [tests/screenshots](tests/screenshots). Browser tests serve the extracted static files on loopback. They block unrelated HTTPS traffic, so a local-mode Firebase notice in screenshots is expected. Production systems were not contacted by the test suites.

## Guide revision

Rechecked local links, JavaScript and CSS parsing, inventory, Java compilation and output, browser journeys and the 145-page responsive sweep. After adding practice result explanations, repeated the 23-guide browser checks at 390 and 1440 px and the static and Java lab checks. The focused test verifies the three category counts, 12 comparisons, filtering, one-click navigation, visible sections, SVG horizontal text bounds, active heading, clipboard contents, dark theme and study persistence. Interactive controls are sampled on Decorator. Wide diagrams and tables scroll inside their containers. See catalog, tutorial, UML and dark sequence captures in tests/screenshots.

The following table also includes prior release checks on unchanged features. In particular the Firestore emulator, SQL, profile, HLD diagram and LLD scenario results are retained from the previous release. Production Google sign-in, deployed Firestore permissions and an actual GitHub Pages publication were not tested. Browser checks used Chromium. No leaderboard is included.

## Checks performed

| Check | Observed result |
|---|---|
| Static site and links | 146 HTML files including one footer fragment, 142 sitemap entries, 678 unique study keys. Zero broken local references or duplicate HTML IDs in the link audit. |
| Parsing | 26 JavaScript files and 31 inline scripts passed Node syntax checks. All 11 external stylesheets parsed with Prettier. JSON-LD parsed. |
| Question inventory | 610 expanded questions on nine pages. Counts, order, question keys, unique headings, study controls, code/result fixtures and index coverage checked. |
| Chromium sweep | 145 standalone pages at 390, 768, 1280 and 1920 px, 580 page visits. No horizontal page overflow or uncaught page errors in this sweep. Additional mobile journeys passed at 320 px. |
| Reading and roadmap | Search, topic selection, anchor navigation, same-tab position recovery, notes, progress persistence, mock timing and all 168 default days including six monthly assessments passed. Checked legacy durations as well. |
| DSA and profile | Combined filters, LeetCode solution URL, saved notes and solves, DP, two pointers, sliding window and backtracking persistence passed. 447 positions mapped to 421 distinct LeetCode numbers. Tested unknown history, duplicate dates, streaks and 365 displayed date cells. |
| Design content | The final 125 HLD SVGs passed text bounds checks in both themes at four widths. Local diagram scrolling was tested. All pattern links and copying the decorator example passed at 390 and 1440 px. |
| Java | Eclipse compiler for Java 17 and a Java 17 runtime compiled and ran 20 Main programs, 20 additional Scenario tests, 23 PatternDemo programs and BoundedQueue with assertions. Checked output against published examples for the 63 design programs. The revised suite compiles all 23 Before, 23 PatternDemo and 23 Practice programs together by folder and verifies all 69 listings and outputs. |
| SQL | All 50 published queries executed against the included fictional fixtures using PGlite 0.6.3. Repeated runs differed only for the measured EXPLAIN timing. Database changes are isolated between examples. |
| Firebase | Local Firestore emulator with supplied security rules, real client SDK and mock Auth identities. Verified two client contexts, offline interview queue replay, owner writes, cross-account and anonymous read/write denial, simulated sign-in/sign-out transitions, guest separation, DSA-to-profile propagation and concurrent independent DSA edits. |
| Hosting model | Static loopback serving with remote connections blocked exercises direct nested URLs and guest use. No runtime application server or paid service was required. |

During testing, duplicate HLD heading anchors, narrow header overflow, collapsed mobile select widths and a reading-position shift were corrected. The affected checks were rerun. The final HLD architecture drawing revision received a separate all-chapter browser sweep.

## Reproduce locally

Run from the extracted root in a disposable development environment. Test-only dependencies are intentionally excluded. Install Python with Beautiful Soup 4 and Playwright, Chromium at /usr/bin/chromium, Node.js and a JDK 17. The Java scripts also support setting ECJ to an Eclipse compiler JAR on the test machine. The browser scripts create and stop local HTTP listeners.

```sh
python tests/content.py
python tests/inline.py
python tests/quality.py
TZ=America/New_York node tests/profile.js
python tests/java.py
python tests/scenarios.py
python tests/pattern_examples.py
python tests/pattern_labs.py
python tests/regression.py
python tests/journeys.py
python tests/experience.py
python tests/diagrams.py
python tests/pattern_browser.py
```

For the two additional Node checks install prettier 3 and @electric-sql/pglite 0.6.3 in a temporary development copy, then run node tests/css.mjs and node tests/sql.mjs. No npm command is needed for deployment.

For tests/emulator.py, start an empty Firestore emulator bound to 127.0.0.1 port 8799 using project ID leetcode-pattern and the bundled firestore.rules. Set SDK_DIR to a local folder containing the unmodified firebase-app.js and firebase-firestore.js browser modules for 10.12.2 from gstatic. Run python tests/emulator.py. The test routes Auth to a simulated identity module and connects the Firestore SDK to the emulator. Shut down the emulator after the test.

## Unverified in production

- Real Google popup authentication, authorized domains, live Firestore rules and data, Spark quota headroom, GitHub Pages, DNS and TLS require the checks in DEPLOYMENT.md.
- Chromium tests do not establish Safari, Firefox, every device, screen reader or whole-site contrast compliance. Some legacy DSA components retain their original styling. External solution pages and third-party availability were not crawled.
- Java fragments, Spring, Redis, Kafka, infrastructure examples and individual behavioral claims were not run as external services. Full standalone Java programs and the SQL exercise set were tested separately.
- Same-item writes can conflict. Account caches persist on the device and undated historical completions cannot populate past heatmap days. Real traffic latency, search rankings and AdSense approval are unverified.
- See CONTENT-AUDIT.md for chapter scope, shorter-than-target text and intentionally simplified domain models.
