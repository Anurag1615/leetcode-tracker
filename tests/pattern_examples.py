from pathlib import Path
import tempfile,os,subprocess
from bs4 import BeautifulSoup
files=sorted(Path('java/design-patterns').glob('*/PatternDemo.java'))
assert len(files)==23
for src in files:
 with tempfile.TemporaryDirectory() as tmp:
  page=BeautifulSoup(src.with_name('index.html').read_text(),'html.parser')
  assert page.select_one('#demo-source').text.strip()==src.read_text().strip()
  compiler=['java','-jar',os.environ['ECJ'],'-17'] if 'ECJ' in os.environ else ['javac','--release','17']
  subprocess.run(compiler+['-proc:none','-nowarn','-d',tmp,str(src)],check=True)
  actual=subprocess.check_output(['java','-ea','-cp',tmp,'PatternDemo'],text=True,timeout=10).strip()
  assert actual==page.select_one('#expected').text.strip(),(src,actual)
  print(src.parent.name,actual,flush=True)
