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
 ids=[a['id'] for a in s.select('[id]')]
 if len(set(ids))!=len(ids):errors.append((str(path),str([x for x,n in Counter(ids).items() if n>1][:5])))
 for ld in s.select('script[type="application/ld+json"]'):json.loads(ld.string)
 assert not s.select('input[data-study],#export,#import'),path
 if s.select_one('.book-grid'):
  ids=[x['data-study-id'] for x in s.select('article[data-question]')]
  assert len(set(ids))==len(ids)
  assert len(s.select('#book-index a'))==len(ids)
  if str(path)=='java/index.html':assert len(s.select('article[data-question]'))==200 and sum('Beginner' in x.text for x in s.select('article .muted'))==80
 if path.parent.parent==P('system-design'):assert len(s.select('article .sketch'))>=5
 if path.parent.parent==P('low-level-design'):assert len(s.select('article .sketch'))>=3 and s.select_one('#scenario-source')
 keys.update(x['data-study-id'] for x in s.select('[data-study-id]'))
 if s.select_one('.book-grid'):
  cards=s.select('article[data-question]')
  levels=['Experienced' in a.select_one('.muted').text for a in cards]
  assert sorted(levels)==levels and any(levels) and not all(levels),path
  assert all(a.select_one('pre,.worked,.trace') and a.has_attr('data-study-id') and not a.select_one('input[type=checkbox]') for a in cards),path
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
assert len(list(P('system-design').glob('*/index.html')))==25
assert len(list(P('low-level-design').glob('*/index.html')))==20
assert len(list(P('java/design-patterns').glob('*/index.html')))==23
assert sorted(books.values())==[30,30,50,50,50,50,50,100,200],books
assert len({s.head.title.text for s in pages.values() if s.head})==len(pages)-1
assert keys==set(json.loads(P('dashboard-data.js').read_text().split('=',1)[1].strip().rstrip(';')))
locs=[x.text for x in ET.parse('sitemap.xml').iter() if x.tag.endswith('}loc')]
assert set(locs)==urls and len(locs)==len(urls),(urls-set(locs),set(locs)-urls)
for js in P('.').rglob('*.js'):subprocess.run(['node','--check',str(js)],check=True)
print('Pages',len(pages),'keys',len(keys),'sitemap',len(urls),'scripts',len(list(P('.').rglob('*.js'))),'book questions',sum(books.values()))
print('Links',len(errors),Counter(x[1] for x in errors).most_common(20))
assert not errors,errors[:8]
