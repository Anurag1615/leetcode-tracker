from pathlib import Path
from playwright.sync_api import sync_playwright
import threading,http.server
class Handler(http.server.SimpleHTTPRequestHandler):
 def log_message(self,*args):pass
server=http.server.ThreadingHTTPServer(('127.0.0.1',0),Handler)
threading.Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}/'
with sync_playwright() as pw:
 browser=pw.chromium.launch(executable_path='/usr/bin/chromium',args=['--no-sandbox'])
 page=browser.new_page()
 page.route('https://**/*',lambda r:r.abort())
 errors=[]
 page.on('pageerror',lambda e:errors.append(str(e)))
 pages=sorted(Path('system-design').glob('*/index.html'))
 assert len(pages)==25
 for width in [390,768,1280,1920]:
  page.set_viewport_size({'width':width,'height':860})
  for path in pages:
   page.goto(url+str(path.parent)+'/')
   page.wait_for_function('window.studyLoaded')
   assert page.evaluate('document.documentElement.scrollWidth<=innerWidth'),path
   assert page.locator('.sketch').count()==5
   for theme in ['light','dark']:
    bad=page.evaluate("""theme=>{document.documentElement.dataset.lpTheme=theme;return [...document.querySelectorAll('.sketch svg text')].filter(t=>{const b=t.getBBox(),v=t.ownerSVGElement.viewBox.baseVal;return b.x<0||b.y<0||b.x+b.width>v.width||b.y+b.height>v.height}).map(t=>t.textContent)}""",theme)
    assert not bad,(path,bad)
   assert not errors,errors
  print('PASS HLD 125 SVGs, text bounds and two themes',width,flush=True)
 browser.close()
