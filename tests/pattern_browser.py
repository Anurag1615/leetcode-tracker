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
  assert page.locator('.family').evaluate_all('gs=>gs.map(g=>g.querySelectorAll(".tile").length)')==[5,7,11]
  links=page.locator('a[data-find]').evaluate_all('links=>links.map(x=>x.href)')
  assert len(links)==23 and page.locator('.pair').count()==12
  page.screenshot(path=f'tests/screenshots/catalog-{width}.png')
  page.fill('#java-search','coffee')
  assert page.locator('.family .tile:visible').count()==1
  page.click('.family .tile:visible')
  assert page.url.endswith('/decorator/')
  for link in links:
   page.goto(link)
   page.wait_for_function('window.studyLoaded')
   assert page.evaluate('document.documentElement.scrollWidth<=innerWidth'),link
   assert page.locator('#expected').is_visible() and page.locator('article h2').count()==17
   assert page.locator('[data-study-id]').count()==1
   assert page.locator('article details').count()==0
   assert page.locator('svg text').evaluate_all('els=>els.filter(t=>t.closest("article")).every(t=>{const b=t.getBBox();return b.x>=0 && b.x+b.width<=t.ownerSVGElement.viewBox.baseVal.width})'),link
   if 'decorator' in link:
    page.screenshot(path=f'tests/screenshots/tutorial-{width}.png')
    if width==390:page.select_option('.reader select','#section-6')
    else:page.click('.contents a[href="#section-6"]')
    page.wait_for_selector('.contents [aria-current][href="#section-6"]',state='attached')
    page.screenshot(path=f'tests/screenshots/uml-{width}.png')
    page.locator('.snippet').filter(has=page.locator('#demo-source')).locator('button').click()
    page.wait_for_function("document.querySelector('#demo-source').parentElement.previousElementSibling.textContent==='Copied'")
    assert page.evaluate('navigator.clipboard.readText()').strip()==page.inner_text('#demo-source').strip()
    page.click('#study-current')
    page.reload()
    page.wait_for_function('window.studyLoaded')
    assert (page.get_attribute('#study-current','aria-pressed')=='true')==(width==390)
    page.fill('#java-search','singleton')
    assert page.locator('.library a:visible').count()==1
    if width==1440:
     page.evaluate("document.querySelector('#lp-theme').click();document.querySelector('#lp-theme').click()")
     assert page.evaluate('document.documentElement.dataset.lpTheme')=='dark'
     page.fill('#java-search','')
     page.click('.contents a[href="#section-8"]')
     page.screenshot(path='tests/screenshots/sequence-dark.png')
   assert not errors,errors
  print('PASS index and 23 guides',width,flush=True)
 b.close()
