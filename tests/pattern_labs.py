from pathlib import Path
from bs4 import BeautifulSoup
import subprocess,os,tempfile
dirs=sorted(Path('java/design-patterns').glob('*/PatternDemo.java'))
assert len(dirs)==23
for src in dirs:
 with tempfile.TemporaryDirectory() as d:
  page=BeautifulSoup(src.with_name('index.html').read_text(),'html.parser')
  assert len(page.select('article h2'))==17 and len(page.select('article svg'))==5
  assert 5 <= len(page.select("article section:nth-of-type(15) h4")) <= 10
  cc=['java','-jar',os.environ['ECJ'],'-17'] if 'ECJ' in os.environ else ['javac','--release','17']
  subprocess.run(cc+['-proc:none','-nowarn','-d',d,*src.parent.glob('*.java')],check=True)
  for name,b,r in [('Before','before-source','before-result'),('PatternDemo','demo-source','expected'),('Practice','practice-source','practice-result')]:
   assert src.with_name(name+'.java').read_text().strip()==page.find(id=b).text.strip()
   assert subprocess.check_output(['java','-ea','-cp',d,name],text=True,timeout=12).strip()==page.find(id=r).text.strip()
  print('PASS',src.parent,flush=True)
