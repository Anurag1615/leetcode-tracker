# GitHub Pages release

## Publish the static files

1. Preserve a copy of the existing publishing branch and its workflows, domain settings and Firebase rules. Use the same HTTPS origin to retain guest progress. No destructive data migration is part of this release.
2. Extract the ZIP. Place index.html, .nojekyll, CNAME and the subject folders directly at the publishing root. Keep file names and capitalization intact. Commit the extracted contents, including the hidden .nojekyll file, to the chosen branch. Do not publish the archive as a single file or place the site inside an extra directory.
3. In repository Settings → Pages choose Deploy from a branch, the release branch and /(root). Keep the custom domain leetcodepattern.com. Root-relative links assume this domain or another root-mounted site. A repository subpath needs URL changes.
4. Retain working DNS. For a new apex configuration use GitHub's current [custom domain instructions](https://docs.github.com/en/pages/configuring-a-custom-domain-for-your-github-pages-site). Verify domain ownership, DNS checks and certificate issuance, then enable Enforce HTTPS. Check that CNAME contains only leetcodepattern.com.
5. Visit /, /java/, /fundamentals/sql/, /low-level-design/chess/, /system-design/url-shortener/ and /profile.html directly and reload each page. Check the sitemap and robots file on the live host. Test nested assets, the custom domain, both themes and one mobile browser.
6. Keep tests/fixtures.sql if choosing to omit optional reports or test tooling from a separate publishing branch. Test fixtures are fictional. The included AdSense client and ads.txt are retained from the supplied source. Validate ownership and advertising requirements separately.

For an optional local smoke test, serve the extracted folder with the following command and visit http://127.0.0.1:8080/. Stop it with Ctrl+C. Opening a file URL does not reproduce the production origin.

```sh
python -m http.server 8080 --bind 127.0.0.1
```

## Configure the supplied Firebase project

The application uses Firebase web SDK 10.12.2 and the public web app configuration for leetcode-pattern in firebase.js and interview-sync.js. Keep both aligned. Do not put a service account, private key or CLI token into HTML, JavaScript or the repository.

1. Confirm the project remains on Spark. In Authentication → Sign-in method, enable Google, select a support email and save. Under Authentication → Settings → Authorized domains verify leetcodepattern.com. Include a local test host only when needed. Check the web app's authDomain against the supplied project.
2. Confirm the default Firestore database exists. Do not replace an existing database. For a new project choose its location deliberately and start with restricted access.
3. In Firestore Database → Rules save the deployed text privately. Compare it with firestore.rules in this release. Preserve any unrelated collections while checking for broader matches that grant overlapping access. Firestore permits a request if any matching allow rule grants access.
4. Publish the owner-scoped rules through the Firebase console after reviewing differences. GitHub Pages cannot activate them. Check a signed-in owner read and update, a different user's denied read and write, and an anonymous denial. Do not test with real private records. Use fresh test accounts.
5. Sign in on two devices, record a solve and a study item, wait for saves, refresh the other browser, verify profile totals and sign out. Check that the guest store returns. Repeat with a second account. Review the Firestore usage panel before directing substantial traffic to the site.

## Data compatibility and operational limits

No collection or progress-key migration is required. users/{uid} contains a state map. DSA uses field-level merges for independent edits, except an explicit reset. The SDK attempts persistent multi-tab caching where supported. The tracker document must fit Firestore's 1 MiB document limit. Long notes consume part of that budget. Persistent browser storage is best effort.

interviewSync/{uid}/items/{encodedKey} contains key, value and server-generated updatedAt. A null value represents deletion. Existing keys include design-study:, lc-star:, lc_interview_v1, lc-activity-v1 and lc-readiness-v1. The first load includes legacy records. Subsequent reads use an inclusive timestamp watermark with nanosecond precision and a 30-second browser freshness window. Reload bypasses that window. Keep the automatic updatedAt index. External edits must maintain the timestamp. Hard deletes made outside this client are not synchronized by this incremental protocol.

The client coalesces changes for 800 ms, writes batches of at most 12 records and retains a UID-scoped retry queue. Repeated edits to the same item, including a whole plan or activity map, have last-writer semantics. Changes to independent keys can sync separately. Guest keys such as lc_tracker_v2, bt_v2_done and bt_profile_dates are preserved. No guest data is silently merged into an account.

Free quotas depend on actual traffic. Monitor reads, writes and document sizes. Do not enable billing to resolve application errors. If authentication is unavailable, lessons still render and guest mode remains available. If a rollout fails, restore the previous static release and review the rules separately. Rolling back a client does not undo database writes.
