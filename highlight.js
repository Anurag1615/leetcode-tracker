(() => {
  const token =
    /(\/\/[^\n]*|-- [^\n]*|"(?:\\.|[^"\\])*"|'(?:''|[^'])*'|\b(?:class|String|void|int|double|private|record|public|implements|static|boolean|try|new|finally|throw|throws|interface|return|if|for|else|var|long|enum|extends|true|false|null|while|switch|case|catch|final|import|SELECT|FROM|WHERE|UPDATE|OVER|ORDER|BY|GROUP|AND|OR|AS|JOIN|WITH|ON|INTO|INSERT|NULL|WHEN|THEN|END|HAVING|PARTITION|LIMIT|DESC|ASC|\d+)\b)/g;
  function color(code) {
    const result = document.createDocumentFragment();
    code.textContent.split(token).forEach((v, i) => {
      if (!(i % 2)) return result.append(v);
      const span = document.createElement("span");
      span.className = /^(\/\/|--)/.test(v)
        ? "comment"
        : /^["'0-9]/.test(v)
          ? "literal"
          : "keyword";
      span.textContent = v;
      result.append(span);
    });
    code.replaceChildren(result);
  }
  const observer = new IntersectionObserver(
    (entries) => {
      for (const item of entries)
        if (item.isIntersecting) {
          observer.unobserve(item.target);
          color(item.target);
        }
    },
    { rootMargin: "600px" },
  );
  document
    .querySelectorAll('pre code:not([data-lang="text"])')
    .forEach((e) => observer.observe(e));
})();
