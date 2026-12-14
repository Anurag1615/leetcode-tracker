# LeetCodePattern V2

The archive root is the site root. The site uses static HTML, CSS and JavaScript with the Firebase web SDK. No bundler or Node server is required in production. No leaderboard was added.

## Release

1. Back up the current site, Firebase rules and data before replacing a deployment. Preserve repository workflows, DNS and any unrelated Firestore matches. A rollback of static files cannot roll back database writes.
2. Serve the extracted directory with `python -m http.server 8080 --bind 127.0.0.1` for local review. Open `http://127.0.0.1:8080/`. Use an HTTP origin because modules and absolute links require a web server.
3. Publish the site files at the root of an HTTPS host with directory index support. On GitHub Pages publish the root of the deployment branch. Keep CNAME for leetcodepattern.com. Exclude tests and documentation from public serving if desired. Use the original origin to retain browser storage. Changing scheme, host or port creates a separate guest store.
4. The bundled Firebase client configuration still points to the supplied leetcode-pattern project. In Firebase Authentication, enable Google and authorize the exact deployed hostname. Ensure the default Firestore database exists. Compare firestore.rules with the deployed rules. Merge the owner checks for users/{uid} and interviewSync/{uid}/items/{item} into existing rules, reviewing any overlapping wildcard permissions. Publish rules separately through Firebase Console. Uploading this ZIP to Pages does not activate database rules.
5. Use two test accounts and two browsers for a production smoke test. Confirm Google sign-in, a checkbox round trip, sign-out and account isolation. Verify HTTPS, sitemap.xml, robots.txt and the canonical domain after publishing. To rebrand, update CNAME, absolute metadata, the sitemap and robots together.

## Storage compatibility

The existing lc_tracker_v2, bt_v2_done, bt_profile_dates and interview keys remain readable. DSA sync still uses the users document's state map. Granular field writes preserve unrelated progress. Interview records use the existing encoded document IDs. Guest changes stay on the current browser. Account caches are scoped by UID and never automatically populated from guest data. The Dashboard JSON backup contains interview history and notes only. Restoring replaces that profile's interview records and syncs signed-in changes. Treat backups as personal data.

Existing plans retain their original task order. Creating a replacement plan uses the extended 444-entry catalog and resets plan task checks while retaining revision history. Old undated solves count in the profile without an invented date.

## Validation

See TESTING.md. The browser suites use an isolated local HTTP server. Production credentials, test accounts and emulator binaries are not bundled.
