from pathlib import Path as P
from bs4 import BeautifulSoup
import json,re,statistics
def page(p):return BeautifulSoup(p.read_text(),'html.parser')
books={'java':200,'backend':100,'behavioral':50,**{'fundamentals/'+s:30 if s in ['redis','kafka'] else 50 for s in ['dbms','sql','os','networking','redis','kafka']}}
for name,n in books.items():
 s=page(P(name)/'index.html')
 a=s.select('.book-content article')
 assert len(a)==n and len(set(t.h2.text.split('. ',1)[-1] for t in a))==n,name
 assert all(not x.select_one('details') and not x.has_attr('hidden') for x in a)
 if name=='fundamentals/sql':assert [t.pre.text for t in a]==json.loads(P('tests/queries.json').read_text())
 print(name,n,'beginner',sum('Beginner' in x.select_one('.muted').text for x in a),'diagrams',len(s.select('.sketch')))
for section in ['system-design','low-level-design','java/design-patterns']:
 words=[];figures=[]
 for f in sorted(P(section).glob('*/index.html')):
  s=page(f)
  figures.append(len(s.select('main .sketch')))
  for el in s.select('pre,svg,button'):el.decompose()
  words.append(len(s.main.get_text(' ',strip=True).split()))
 print(section,len(words),'diagrams',sum(figures),'mean words excluding listings and SVG',round(statistics.mean(words)))
print('All question headings distinct within subject, SQL sources match, answers expanded.')
