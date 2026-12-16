// Account-scoped interview storage. Existing DSA storage is not touched.
const loader = document.querySelector('script[src="/interview-sync.js"]');
const scripts = JSON.parse(loader.dataset.scripts);
const bar = document.createElement("section");
bar.className = "panel";
bar.setAttribute("aria-label", "Interview account");
const status = document.createElement("p");
status.setAttribute("role", "status");
bar.append(status);
const login = document.createElement("button"),
  logout = document.createElement("button");
login.textContent = "Sign in with Google";
logout.textContent = "Sign out";
login.disabled = logout.disabled = true;
bar.append(login, " ", logout);
(
  document.getElementById("lp-account") || document.querySelector("main")
)?.append(bar);
status.textContent = "Checking account…";
let uid = null,
  ready = false,
  busy = false,
  timer,
  auth,
  db,
  api,
  blocked = false;
const allowed = (k) =>
  typeof k === "string" &&
  (/^(design-study:|lc-star:)/.test(k) ||
    ["lc_interview_v1", "lc-activity-v1", "lc-readiness-v1"].includes(k));
const prefix = () => (uid ? "lc-interview-account:" + uid + ":" : ""),
  pendingKey = () => "lc-interview-pending:" + uid;
function pending() {
  return JSON.parse(localStorage.getItem(pendingKey()) || "{}");
}
function queue(k, v) {
  if (!uid) return;
  status.textContent = "Changes queued on this device";
  const p = pending();
  p[k] = {
    value: v,
    token: Array.from(crypto.getRandomValues(new Uint32Array(4))).join("-"),
  };
  localStorage.setItem(pendingKey(), JSON.stringify(p));
  schedule();
}
function keys() {
  const out = [];
  for (let i = 0; i < localStorage.length; i++) {
    const k = localStorage.key(i);
    if (k.startsWith(prefix()) && allowed(k.slice(prefix().length)))
      out.push(k.slice(prefix().length));
  }
  return out;
}
window.InterviewStorage = {
  get length() {
    return keys().length;
  },
  key: (i) => keys()[i] ?? null,
  getItem: (k) => (allowed(k) ? localStorage.getItem(prefix() + k) : null),
  setItem(k, v) {
    if (blocked || (uid && auth.currentUser?.uid !== uid) || !allowed(k))
      throw Error("Storage unavailable");
    v = String(v);
    if (new TextEncoder().encode(v).length > 400000)
      throw Error("Study item too large");
    queue(k, v);
    localStorage.setItem(prefix() + k, v);
  },
  removeItem(k) {
    if (blocked || (uid && auth.currentUser?.uid !== uid) || !allowed(k))
      throw Error("Storage unavailable");
    queue(k, null);
    localStorage.removeItem(prefix() + k);
  },
};
function schedule() {
  clearTimeout(timer);
  timer = setTimeout(flush, 800);
}
async function flush() {
  if (!uid || busy || blocked || auth.currentUser?.uid !== uid) return;
  busy = true;
  const owner = uid;
  try {
    const p = pending();
    const entries = Object.entries(p);
    for (let start = 0; start < entries.length; start += 12) {
      if (blocked || auth.currentUser?.uid !== owner) break;
      const group = entries.slice(start, start + 12);
      const batch = api.writeBatch(db);
      for (const [k, entry] of group) {
        batch.set(
          api.doc(db, "interviewSync", owner, "items", encodeURIComponent(k)),
          { key: k, value: entry.value, updatedAt: api.serverTimestamp() },
        );
      }
      await batch.commit();
      if (blocked || auth.currentUser?.uid !== owner) break;
      const latest = pending();
      for (const [k, entry] of group)
        if (latest[k]?.token === entry.token) delete latest[k];
      localStorage.setItem(pendingKey(), JSON.stringify(latest));
    }
    if (!blocked && Object.keys(p).length)
      status.textContent = Object.keys(pending()).length
        ? "Changes queued…"
        : "Cloud changes saved";
  } catch (e) {
    if (!blocked)
      status.textContent =
        "Cloud unavailable; changes retained locally. " + (e.code || "");
  } finally {
    busy = false;
    if (!blocked && Object.keys(pending()).length)
      timer = setTimeout(flush, 15000);
  }
}
async function start() {
  try {
    const timeout = (promise, ms) =>
      Promise.race([
        promise,
        new Promise((_, reject) =>
          setTimeout(() => reject(Error("Timeout")), ms),
        ),
      ]);
    const [appApi, a, store] = await timeout(
      Promise.all(
        ["app", "auth", "firestore"].map(
          (name) =>
            import(
              "https://www.gstatic.com/firebasejs/10.12.2/firebase-" +
                name +
                ".js"
            ),
        ),
      ),
      6000,
    );
    api = store;
    const app = appApi.getApps().length
      ? appApi.getApp()
      : appApi.initializeApp(CONFIG);
    auth = a.getAuth(app);
    db = api.getFirestore(app);
    await timeout(auth.authStateReady(), 6000);
    uid = auth.currentUser?.uid || null;
    login.hidden = login.disabled = !!uid;
    logout.hidden = logout.disabled = !uid;
    login.onclick = () =>
      a
        .signInWithPopup(auth, new a.GoogleAuthProvider())
        .catch((e) => (status.textContent = e.code));
    logout.onclick = () =>
      a.signOut(auth).catch((e) => (status.textContent = e.code));
    a.onAuthStateChanged(auth, (u) => {
      if ((u?.uid || null) !== uid) {
        blocked = true;
        document.body.style.visibility = "hidden";
        location.reload();
      }
    });
    if (uid) {
      status.textContent = "Loading account progress…";
      try {
        const cacheKey = "lc-interview-refresh:" + uid;
        const marker = JSON.parse(localStorage.getItem(cacheKey) || "{}");
        const ref = api.collection(db, "interviewSync", uid, "items");
        const source = marker.at
          ? api.query(
              ref,
              api.where("updatedAt", ">=", new api.Timestamp(...marker.at)),
            )
          : ref;
        const age = Date.now() - marker.checked;
        const skip =
          age >= 0 &&
          age < 30000 &&
          performance.getEntriesByType("navigation")[0]?.type !== "reload";
        const remote = skip
          ? { docs: [] }
          : await timeout(api.getDocsFromServer(source), 6000);
        let at = marker.at;
        if (blocked) return;
        const p = pending();
        for (const item of remote.docs) {
          const { key, value, updatedAt } = item.data();
          if (updatedAt instanceof api.Timestamp) {
            const t = [updatedAt.seconds, updatedAt.nanoseconds];
            if (!at || t[0] > at[0] || (t[0] === at[0] && t[1] > at[1])) at = t;
          }
          if (
            !allowed(key) ||
            Object.hasOwn(p, key) ||
            item.id !== encodeURIComponent(key)
          )
            continue;
          if (value === null) localStorage.removeItem(prefix() + key);
          else if (typeof value === "string")
            localStorage.setItem(prefix() + key, value);
        }
        if (!skip)
          localStorage.setItem(
            cacheKey,
            JSON.stringify({ at, checked: Date.now() }),
          );
        status.textContent = "Signed in · automatic cloud saving enabled";
      } catch (e) {
        status.textContent =
          "Offline or cloud access denied · using account-local progress";
      }
      schedule();
    } else status.textContent = "Guest mode · progress stays on this browser";
  } catch (e) {
    status.textContent = uid
      ? "Using cached account progress"
      : "Offline guest · saved on this browser. Reload to reconnect.";
    if (!uid) {
      login.disabled = logout.disabled = true;
    }
  }
  if (blocked) return;
  for (const src of scripts) {
    await new Promise((resolve, reject) => {
      const s = document.createElement("script");
      s.src = src;
      s.onload = resolve;
      s.onerror = reject;
      document.body.append(s);
    });
  }
  ready = true;
  window.studyLoaded = true;
  window.dispatchEvent(new CustomEvent("study-ready", { detail: uid }));
  window.addEventListener("online", schedule);
  window.addEventListener("pagehide", flush);
}

const CONFIG = {
  apiKey: "AIzaSyBevldwybVUP99SURrfj-Sdb2vEJy6AhVU",
  authDomain: "leetcode-pattern.firebaseapp.com",
  projectId: "leetcode-pattern",
  storageBucket: "leetcode-pattern.firebasestorage.app",
  messagingSenderId: "217202927198",
  appId: "1:217202927198:web:9525938dfbd3484b2336cf",
};
start().catch((e) => {
  status.textContent = "Interview initialization failed: " + e.message;
});
