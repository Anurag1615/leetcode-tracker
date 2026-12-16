from pathlib import Path
from bs4 import BeautifulSoup
import subprocess
scripts=0
for page in Path('.').rglob('*.html'):
 s=BeautifulSoup(page.read_text(),'html.parser')
 for tag in s.select('script:not([src])'):
  if tag.get('type','') not in ['','text/javascript','module']:continue
  js=tag.string or ''
  if not js.strip():continue
  check=subprocess.run(['node','--check','--input-type='+('module' if tag.get('type')=='module' else 'commonjs')],input=js,text=True,capture_output=True)
  assert not check.returncode,(page,check.stderr[:300])
  scripts+=1
print('PASS inline JS',scripts)
