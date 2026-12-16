// ── CONFIG ──────────────────────────────────────────────────────────────────
// Replace these values with your own Firebase project credentials.
const firebaseConfig = {
  apiKey: "AIzaSyBevldwybVUP99SURrfj-Sdb2vEJy6AhVU",
  authDomain: "leetcode-pattern.firebaseapp.com",
  projectId: "leetcode-pattern",
  storageBucket: "leetcode-pattern.firebasestorage.app",
  messagingSenderId: "217202927198",
  appId: "1:217202927198:web:9525938dfbd3484b2336cf",
};
// ─────────────────────────────────────────────────────────────────────────────

const isConfigured =
  firebaseConfig.apiKey &&
  firebaseConfig.apiKey !== "YOUR_API_KEY" &&
  firebaseConfig.projectId !== "YOUR_PROJECT_ID";

let auth,
  db,
  provider,
  signOut,
  signInWithPopup,
  doc,
  setDoc,
  onSnapshot,
  FieldPath;
let previous = {};
function remember() {
  previous = structuredClone(window.state || {});
}
async function loadSDK() {
  const base = "https://www.gstatic.com/firebasejs/10.12.2/firebase-";
  return Promise.all(
    ["app", "auth", "firestore"].map((name) => import(base + name + ".js")),
  );
}

let currentUser = null;
let firestoreUnsub = null;

// ── INIT ─────────────────────────────────────────────────────────────────────
async function init() {
  if (isConfigured) {
    try {
      const [appSDK, authSDK, storeSDK] = await Promise.race([
        loadSDK(),
        new Promise((_, reject) =>
          setTimeout(() => reject(Error("Firebase timeout")), 6000),
        ),
      ]);
      const app = appSDK.getApps().length
        ? appSDK.getApp()
        : appSDK.initializeApp(firebaseConfig);
      const { getAuth, GoogleAuthProvider, onAuthStateChanged } = authSDK;
      const { getFirestore } = storeSDK;
      ({ signOut, signInWithPopup } = authSDK);
      ({ doc, setDoc, onSnapshot, FieldPath } = storeSDK);
      auth = getAuth(app);
      db = getFirestore(app);
      // Persist unacknowledged writes across navigation where IndexedDB is available.
      try {
        await storeSDK.enableMultiTabIndexedDbPersistence(db);
      } catch {
        // Another module may already have started Firestore. The memory cache still works.
      }
      provider = new GoogleAuthProvider();
      provider.setCustomParameters({ prompt: "select_account" });

      onAuthStateChanged(auth, (user) => {
        _cleanup();
        currentUser = user;
        window.state = {};
        remember();
        window.dispatchEvent(new CustomEvent("lp-auth", { detail: user }));
        if (user) {
          _updateAuthUI(user);
          _loadFirestoreState(user.uid);
        } else {
          _updateAuthUI(null);
          _loadLocalState();
        }
      });
    } catch (err) {
      console.error("LCPattern Firebase init failed:", err);
      _showBanner("Firebase initialization failed. Running in local mode.");
      _loadLocalState();
      const btn = document.getElementById("auth-btn");
      if (btn) {
        btn.disabled = true;
        btn.textContent = "Offline · reload to sign in";
      }
    }
  } else {
    console.info("LCPattern: Firebase not configured — running in local mode.");
    document.addEventListener("DOMContentLoaded", () => {
      _showBanner(
        "Cloud sync disabled — configure Firebase to enable Google sign-in.",
      );
      _loadLocalState();
    });
  }
}
// Show/hide auth button once DOM is ready
document.addEventListener("DOMContentLoaded", () => {
  const btn = document.getElementById("auth-btn");
  if (btn) btn.style.display = isConfigured ? "flex" : "none";
});

// Cleanup listener on unload to prevent memory leaks
window.addEventListener("beforeunload", _cleanup);

// ── PUBLIC SIGN-IN / SIGN-OUT ─────────────────────────────────────────────
window.signInWithGoogle = async () => {
  if (!isConfigured || !auth) return;
  const btn = document.getElementById("auth-btn");
  if (btn) {
    btn.textContent = "Signing in…";
    btn.disabled = true;
  }
  try {
    await signInWithPopup(auth, provider);
  } catch (e) {
    if (e.code !== "auth/popup-closed-by-user") {
      _showBanner("Sign-in failed. Please try again.");
      console.error("Sign-in error:", e);
    }
  } finally {
    if (btn) btn.disabled = false;
  }
};

window.signOutUser = async () => {
  if (!isConfigured || !auth) return;
  try {
    await signOut(auth);
    // onAuthStateChanged will fire next and call _loadLocalState()
  } catch (e) {
    console.error("Sign-out error:", e);
  }
};

// ── PERSIST STATE (overrides shared.js localStorage-only version) ──────────
window.persistState = async () => {
  // Always write to localStorage as a cache to prevent blank-state flash on reload
  if (!currentUser) _saveLocal();
  if (isConfigured && currentUser && db) {
    try {
      const uid = currentUser.uid;
      const state = structuredClone(window.state);
      const fields = [];
      for (const [group, value] of Object.entries(state)) {
        if (value && typeof value === "object" && !Array.isArray(value)) {
          for (const [key, v] of Object.entries(value)) {
            if (JSON.stringify(previous[group]?.[key]) !== JSON.stringify(v))
              fields.push(new FieldPath("state", group, key));
          }
        } else if (value !== previous[group])
          fields.push(new FieldPath("state", group));
      }
      const reset = !Object.keys(state).length && Object.keys(previous).length;
      if (!fields.length && !reset) return;
      remember();
      await setDoc(
        doc(db, "users", uid),
        { state },
        { mergeFields: reset ? ["state"] : fields },
      );
    } catch (e) {
      console.error("Firestore save error:", e);
      _showBanner("Cloud save failed. Retry after checking your connection.");
    }
  }
};

// ── PRIVATE HELPERS ───────────────────────────────────────────────────────
function _loadFirestoreState(uid) {
  if (!db) {
    _loadLocalState();
    return;
  }
  _cleanup();
  try {
    firestoreUnsub = onSnapshot(
      doc(db, "users", uid),
      { includeMetadataChanges: true },
      (snap) => {
        if (currentUser?.uid !== uid) return;
        const remote = snap.exists() ? snap.data().state || {} : {};
        // Snapshots include local pending mutations for this authenticated client.
        window.state = remote;
        remember();
        const badge = document.getElementById("sync-badge");
        if (badge)
          badge.textContent = snap.metadata?.hasPendingWrites
            ? "Saving…"
            : snap.metadata?.fromCache
              ? "Cached"
              : "Synced";
        _refreshUI();
      },
      (err) => {
        if (currentUser?.uid !== uid) return;
        console.error("Firestore read error:", err);
        _showBanner("Cloud unavailable. Reload to reconnect.");
        _refreshUI();
      },
    );
  } catch (e) {
    console.error("Firestore setup error:", e);
    _showBanner("Account storage unavailable.");
  }
}

function _loadLocalState() {
  try {
    const raw = localStorage.getItem("lc_tracker_v2");
    window.state = raw ? JSON.parse(raw) : {};
    if (!currentUser) {
      window.state.backtracking = {
        ...JSON.parse(localStorage.getItem("bt_v2_done") || "{}"),
        ...window.state.backtracking,
      };
      window.state._profileDates = {
        ...JSON.parse(localStorage.getItem("bt_profile_dates") || "{}"),
        ...window.state._profileDates,
      };
    }
  } catch {
    window.state = {};
  }
  _refreshUI();
}

function _saveLocal() {
  try {
    localStorage.setItem("lc_tracker_v2", JSON.stringify(window.state || {}));
  } catch (e) {
    console.error("localStorage save error:", e);
  }
}

function _cleanup() {
  if (firestoreUnsub) {
    firestoreUnsub();
    firestoreUnsub = null;
  }
}

function _refreshUI() {
  window.dispatchEvent(new Event("lp-progress"));
  if (typeof window.refreshAllUI === "function") window.refreshAllUI();
  if (typeof window.refreshPageUI === "function") window.refreshPageUI();
}

function _showBanner(msg) {
  const b = document.getElementById("firebase-banner");
  if (!b) return;
  b.textContent = "☁️ " + msg;
  b.style.display = "block";
  b.style.opacity = "1";
  setTimeout(() => {
    b.style.opacity = "0";
    setTimeout(() => {
      b.style.display = "none";
    }, 500);
  }, 6000);
}

function _updateAuthUI(user) {
  const btn = document.getElementById("auth-btn");
  const avatar = document.getElementById("auth-avatar");
  const nameEl = document.getElementById("auth-name");
  const syncBadge = document.getElementById("sync-badge");
  if (!btn) return;

  if (user) {
    btn.setAttribute("aria-label", "Sign out");
    btn.innerHTML = "Sign Out";
    btn.onclick = window.signOutUser;
    btn.classList.add("signed-in");
    btn.disabled = false;
    if (avatar) {
      avatar.src = user.photoURL || "";
      avatar.style.display = "block";
    }
    if (nameEl) nameEl.textContent = user.displayName || user.email;
    if (syncBadge) {
      syncBadge.textContent = "Connecting…";
      syncBadge.style.color = "#10b981";
    }
  } else {
    btn.setAttribute("aria-label", "Sign in with Google");
    btn.innerHTML =
      '<span class="google-icon" aria-hidden="true"></span>Sign in with Google';
    btn.onclick = window.signInWithGoogle;
    btn.classList.remove("signed-in");
    btn.disabled = false;
    if (avatar) avatar.style.display = "none";
    if (nameEl) nameEl.textContent = "Guest";
    if (syncBadge) {
      syncBadge.textContent = "💾 Local only";
      syncBadge.style.color = "#f59e0b";
    }
  }
}

_loadLocalState();
init();
