from pathlib import Path as P
from bs4 import BeautifulSoup as B
from urllib.parse import urlsplit,unquote
import xml.etree.ElementTree as ET
from collections import Counter
import json,subprocess
root=P.cwd()
pages={p.resolve():B(p.read_text(),'html.parser') for p in P('.').rglob('*.html')}
urls=set()
dynamic=json.loads(subprocess.check_output(['node','-e',"global.window=global;require('./data.js');console.log(JSON.stringify({'index.html':LC_DATA.getIndexData().map((_,i)=>'cat-'+i),'two-pointers.html':TP_PROBLEMS.map(x=>'practice-'+x.id),'sliding-window.html':SW_PROBLEMS.map(x=>'practice-'+x.id)}))"]))

errors=[]
keys=set()
books={}
for p,s in pages.items():
 path=p.relative_to(root)
 if p.name=='footer.html':continue
 if not s.select_one('[name=robots][content*=noindex]'):
  url='https://leetcodepattern.com/'+(str(path.parent)+'/' if path.name=='index.html' and path.parent!=P('.') else '' if path.name=='index.html' else str(path))
  assert s.select_one('[rel=canonical]')['href']==url,path
  assert s.title and s.select_one('[name=description]'),path
  urls.add(url)
 keys.update(x['data-study'] for x in s.select('[data-study]'))
 if s.select_one('.book-grid'):
  cards=s.select('article[data-question]')
  levels=['Experienced' in a.select_one('.muted').text for a in cards]
  assert sorted(levels)==levels and any(levels) and not all(levels),path
  assert all(a.select_one('pre,.worked,.trace') and a.select_one('[data-study]:not([hidden])') for a in cards),path
  books[str(path)]=len(cards)
 for a in s.select('a[href],script[src],img[src],link[href]'):
  href=a.get('href') or a.get('src')
  if not href:continue
  u=urlsplit(href)
  if u.scheme or u.netloc:continue
  f=(root/u.path.lstrip('/') if u.path.startswith('/') else p.parent/u.path).resolve() if u.path else p
  if f.is_dir():f=f/'index.html'
  if not f.exists():errors.append((str(path),href))
  elif u.fragment and u.fragment not in dynamic.get(f.name,[]) and f in pages and not pages[f].find(id=unquote(u.fragment)):errors.append((str(path),href))
assert keys==set(json.loads(P('dashboard-data.js').read_text().split('=',1)[1].strip().rstrip(';')))
locs=[x.text for x in ET.parse('sitemap.xml').iter() if x.tag.endswith('}loc')]
assert set(locs)==urls and len(locs)==len(urls),(urls-set(locs),set(locs)-urls)
for js in P('.').rglob('*.js'):subprocess.run(['node','--check',str(js)],check=True)
print('Pages',len(pages),'keys',len(keys),'sitemap',len(urls),'scripts',len(list(P('.').rglob('*.js'))),'book questions',sum(books.values()))
print('Links',len(errors),Counter(x[1] for x in errors).most_common(20))
assert not errors,errors[:8]
