from pathlib import Path
from playwright.sync_api import sync_playwright
import json,threading,http.server
class Handler(http.server.SimpleHTTPRequestHandler):
 def log_message(self,*args): pass
server=http.server.ThreadingHTTPServer(('127.0.0.1',0),Handler)
threading.Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}'
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path='/usr/bin/chromium',args=['--no-sandbox'])
 page=b.new_page()
 page.route('https://**/*',lambda r:r.abort())
 errors=[]
 page.on('pageerror',lambda e:errors.append(str(e)))
 page.set_default_timeout(4000)
 failures=[]
 for width in (390,768,1280,1920):
  page.set_viewport_size({'width':width,'height':850})
  for f in sorted(Path('.').rglob('*.html')):
   if f.name=='footer.html':continue
   path='/'+str(f).replace('/index.html','/')
   errors.clear()
   page.goto(url+path,wait_until='load')
   if 'interview-sync.js' in f.read_text():
    try:page.wait_for_function('window.studyLoaded',timeout=2000)
    except Exception:errors.append('study not ready')
   if f.name in ('index.html','sliding-window.html','two-pointers.html') and f.parent==Path('.'):
    bad=page.evaluate("""()=>[...document.querySelectorAll('a[href^="#"]')].map(a=>a.hash.slice(1)).filter(id=>id&&!document.getElementById(id))""")
    if bad:errors.append(bad)
   result=page.evaluate("""()=>[document.documentElement.scrollWidth-innerWidth,document.querySelectorAll("details:not(.lp-menu):not([open]) summary").length,document.querySelectorAll("[data-study-id]:disabled").length]""")
   if any(result) or errors:failures.append((width,path,result,errors.copy()));print(width,path,result,errors,flush=True)
  print('scanned',width,flush=True)
 b.close()
 assert not failures, failures
