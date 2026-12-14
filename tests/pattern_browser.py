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
 page.context.grant_permissions(['clipboard-read','clipboard-write'])
 root='/java/design-patterns/'
 for width in [390,1440]:
  page.set_viewport_size({'width':width,'height':950})
  page.goto(url+root)
  assert page.evaluate('document.documentElement.scrollWidth<=innerWidth')
  links=page.locator('a[href$="/#case"]').evaluate_all('links=>links.map(x=>x.href)')
  assert len(links)==12
  page.fill('#java-search','coffee')
  assert page.locator('article:visible').count()==1
  page.click('article:visible .worked a')
  assert page.url.endswith('/decorator/#case')
  for link in links:
   page.goto(link)
   page.wait_for_function('window.studyLoaded')
   assert page.evaluate('document.documentElement.scrollWidth<=innerWidth'),link
   assert page.locator('#expected').is_visible() and page.locator('#reason').is_visible()
   assert page.locator('[data-study]').count()==1
   if 'decorator' in link:
    page.locator('#case').evaluate("e=>window.scrollTo(0,e.getBoundingClientRect().top+scrollY-125)")
    page.wait_for_timeout(380)
    page.screenshot(path=f'../pattern-{width}.png')
    page.get_by_text('Copy Java',exact=True).click()
    page.wait_for_function("document.querySelector('#demo-source').parentElement.previousElementSibling.textContent==='Copied'")
    assert page.evaluate('navigator.clipboard.readText()').strip()==page.inner_text('#demo-source').strip()
    page.set_checked('[data-study]',width==390)
    page.reload()
    page.wait_for_function('window.studyLoaded')
    assert page.is_checked('[data-study]')==(width==390)
   assert not errors,errors
  print('PASS index and 12 guides',width)
 b.close()
