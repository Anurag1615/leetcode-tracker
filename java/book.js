(() => {
  const search = document.querySelector("#book-search"),
    topic = document.querySelector("#book-topic");
  const links = new Map(
    [...document.querySelectorAll("[data-index]")].map((a) => [
      a.dataset.index,
      a,
    ]),
  );
  const entries = [...document.querySelectorAll(".book-content article")].map(
    (card) => ({
      card,
      link: links.get(card.dataset.number),
      text: card.textContent.toLowerCase(),
    }),
  );
  function filter() {
    const q = search.value.trim().toLowerCase();
    let n = 0;
    for (const { card, link, text } of entries) {
      link.hidden = card.hidden = !!(
        (topic.value && card.dataset.topic !== topic.value) ||
        !text.includes(q)
      );
      if (!card.hidden) n++;
    }
    document.querySelector("#book-count").textContent = n + " questions";
    document.dispatchEvent(new Event("book-filter"));
  }
  search.oninput = topic.onchange = filter;
  filter();
  const storageKey = "reading:" + location.pathname;
  window.addEventListener("pagehide", () => {
    if (!search.value && !topic.value)
      try {
        sessionStorage.setItem(storageKey, String(scrollY));
      } catch {}
  });
  if (!location.hash)
    try {
      const y = Number(sessionStorage.getItem(storageKey));
      if (y > 0) {
        const restore = () => {
          if (scrollY < 10) scrollTo({ top: y, behavior: "instant" });
        };
        if (window.studyLoaded) restore();
        else window.addEventListener("study-ready", restore, { once: true });
      }
    } catch {}
  window.addEventListener("hashchange", () => {
    const article = document
      .getElementById(location.hash.slice(1))
      ?.closest("article");
    if (article?.hidden) {
      search.value = topic.value = "";
      filter();
      article.scrollIntoView();
    }
  });
})();
