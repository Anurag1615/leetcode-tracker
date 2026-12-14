from pathlib import Path
from bs4 import BeautifulSoup
import tempfile,subprocess,os
for section in ['low-level-design','java/design-patterns']:
 for page in sorted(Path(section).glob('*/index.html')):
  with tempfile.TemporaryDirectory() as tmp:
   src=BeautifulSoup(page.read_text(),'html.parser').article.code.text
   f=page.with_name('Main.java')
   if f.exists():assert f.read_text().strip()==src.strip(),page
   else:
    f=Path(tmp)/'Example.java'
    f.write_text(src)
   cc=['java','-jar',os.environ['ECJ']] if 'ECJ' in os.environ else ['javac']
   subprocess.run(cc+(['-17'] if 'ECJ' in os.environ else ['--release','17'])+['-proc:none','-nowarn','-d',tmp,str(f)],check=True)
   if f.name=='Main.java':subprocess.run(['java','-ea','-cp',tmp,'Main'],check=True)
   print(page.parent.name,flush=True)

with tempfile.TemporaryDirectory() as tmp:
 subprocess.run(cc+(['-17'] if 'ECJ' in os.environ else ['--release','17'])+['-proc:none','-d',tmp,'BoundedQueue.java'],check=True)
 subprocess.run(['java','-ea','-cp',tmp,'BoundedQueue'],check=True,timeout=10)
 print('BoundedQueue')
