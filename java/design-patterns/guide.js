(() => {
  const input = document.querySelector('#java-search');
  const choices = [...document.querySelectorAll('[data-find]')];
  const library = document.querySelector('.library');
  function filter() {
    const q = input.value.toLowerCase().trim();
    library?.classList.toggle('filtering', !!q);
    let count = 0;
    for (const link of choices) {
      link.hidden = !link.dataset.find.toLowerCase().includes(q);
      if (!link.hidden) count++;
    }
    for (const group of document.querySelectorAll('.family'))
      group.hidden = !group.querySelector('[data-find]:not([hidden])');
    document.querySelector('#matches').textContent = q ? count + ' matching guides' : '';
  }
  input.addEventListener('input',filter);
  filter();
  if (!library) return;
  const select = document.querySelector('.reader select');
  select.onchange = () => { if(select.value) location.hash = select.value; };
  const links = [...document.querySelectorAll('.contents a')];
  const sections = links.map(a => document.querySelector(a.hash));
  let last;
  function sync() {
    const current = sections.findLastIndex(s => s.getBoundingClientRect().top <= 140);
    const next = links[Math.max(0,current)];
    if(next === last) return;
    last?.removeAttribute('aria-current');
    next.setAttribute('aria-current','location');
    next.parentElement.scrollTop = next.offsetTop - next.parentElement.clientHeight/2;
    last = next;
    select.value = next.hash;
  }
  library.scrollTop = library.querySelector('[aria-current]').offsetTop - library.clientHeight/2;
  addEventListener('scroll',sync,{passive:true});
  addEventListener('resize',sync);
  sync();
})();
