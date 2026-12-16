from pathlib import Path
import subprocess,os,tempfile
from bs4 import BeautifulSoup
paths=sorted(Path('low-level-design').glob('*/Scenario.java'))
assert len(paths)==20
for p in paths:
 with tempfile.TemporaryDirectory() as d:
  s=BeautifulSoup(p.with_name('index.html').read_text(),'html.parser')
  assert s.select_one('#scenario-source').text.strip()==p.read_text().strip()
  compiler=['java','-jar',os.environ['ECJ'],'-17'] if 'ECJ' in os.environ else ['javac','--release','17']
  subprocess.run(compiler+['-proc:none','-nowarn','-d',d,str(p),str(p.with_name('Main.java'))],check=True)
  out=subprocess.check_output(['java','-ea','-cp',d,'Scenario'],timeout=15,text=True).strip()
  assert out==s.select_one('#scenario-output').text.strip()
  print(out,flush=True)
