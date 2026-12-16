# LeetCodePattern V2

The release root is the static website for leetcodepattern.com. Extract it at the publishing root. No installation, build, paid plan, application server or database server is required to read the material. See [deployment](DEPLOYMENT.md), [test results](TESTING.md), [content audit](CONTENT-AUDIT.md) and [changes](CHANGELOG.md).

## Study flow

- Start with the [roadmap](interview.html). The default schedule covers 24 weeks at 11 hours 15 minutes per week. Choose a role and company, work through one day at a time and add difficult questions to revision. Employer priorities are practice suggestions, not recruiting data.
- [Java](java/index.html), [Spring and microservices](backend/index.html), [CS fundamentals](fundamentals/index.html) and [behavioral practice](behavioral/index.html) have continuous answers. Search within a subject, select a topic or copy the question’s # link. The reading bar marks the current question explicitly. Scrolling never marks it complete. Reload without a fragment in the same tab to restore an unfiltered reading position.
- [High-level design](system-design/index.html) covers requirements through recovery. [Low-level design](low-level-design/index.html) includes Java 17 examples and scenario tests. [Patterns](java/design-patterns/index.html) includes 23 guides, 12 comparisons and 69 runnable Java 17 examples. Compile all three Java files in one pattern directory together because some practice solutions reuse the demo types. Scroll inside diagrams or tables on narrow screens.
- The [tracker](index.html) counts positions in the study list. The [profile](profile.html) deduplicates solved problems. Solves are self-reported. Checking a task cannot verify a submission on another website.
- Use My Profile for sign-in and theme selection. Guest progress belongs to this browser and origin. Signing in selects the account’s own progress. Signing out returns to the local guest profile. Private browsing, clearing data or changing domains can remove access to guest work.

## Directory guide

All content, diagrams and code listings are static. Each nested URL has an index.html. Common behavior lives in v2-layout.js, design-study.js and java/book.js. The original DSA catalog remains in data.js and dp-data.js. firebase.js handles DSA synchronization. interview-sync.js loads the account-scoped interview store. The test directory contains development-only checks, results and screenshots. The site does not import these scripts as application dependencies. The SQL lessons link to the sample data in tests/fixtures.sql.

## Privacy and limits

Use fictional or sanitized study notes. Browser caches, including pending changes, may remain on a shared device after sign-out. Wait for outstanding saves before clearing site data. No administrative credentials belong in the website. Firestore rules must be published separately. Google OAuth and live hosting require the project owner's configuration.
