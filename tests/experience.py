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
 out=Path('tests/screenshots');out.mkdir(exist_ok=True)
 def go(path):
  page.goto(url+path)
  if page.locator('script[data-scripts]').count():page.wait_for_function('window.studyLoaded')
  assert not errors,errors
 def shot(name):
  page.wait_for_timeout(800)
  page.screenshot(path=out/(name+'.jpg'),type='jpeg',quality=81)
 page.set_viewport_size({'width':1280,'height':870})
 go('/');shot('home')
 assert page.locator('.prob-row').count()==447
 page.select_option('#difficulty','Easy')
 assert page.locator('.prob-row:not([hidden]):not([data-diff=Easy])').count()==0
 page.select_option('#pattern-filter','0-0')
 page.fill('#search','two sum')
 assert page.is_visible('#row-0-0-0')
 assert page.locator('.prob-row:visible:not([data-pattern="0-0"])').count()==0
 assert page.locator('#row-0-0-0 a[href$="/solutions/"]').count()==1
 print('PASS DSA filters, search and solution URL',flush=True)
 go('/java/');page.select_option('#book-topic','collections')
 assert page.locator('article:visible').count()==35
 page.click('[data-index="99"]')
 page.wait_for_timeout(650)
 assert page.url.endswith('q-collections-19') or page.locator('article').nth(98).evaluate('e=>e.id===location.hash.slice(1)')
 shot('collections')
 go('/backend/');page.evaluate("scrollTo({top:2150,behavior:'instant'})")
 go('/profile.html');shot('profile')
 go('/backend/');page.wait_for_timeout(650)
 assert abs(page.evaluate('scrollY')-2150)<12,page.evaluate('scrollY')
 print('PASS index navigation, topic filter and reading position',flush=True)
 go('/interview.html');page.click('#plan button')
 for i in range(1,169):
  info=page.evaluate('''d=>{document.querySelector("#day").value=d;render();const t=document.querySelector("#tasks");return [t.innerText,[...t.querySelectorAll("a")].map(a=>a.pathname)]}''',i)
  assert 'Week '+str((i-1)//7+1) in info[0] and 'undefined' not in info[0]
  if not i%28:assert 'Monthly assessment' in info[0]
  for path in info[1]:
   if path.startswith('/problems/'):continue
   assert Path(path.lstrip('/')).exists(),path
 print('PASS all 168 days and six monthly checkpoints',flush=True)
 go('/system-design/url-shortener/');page.locator('.sketch').first.evaluate("e=>e.scrollIntoView({block:'center',behavior:'instant'})")
 shot('architecture')
 page.click('.lp-profile summary');page.click('#lp-theme');page.click('#lp-theme')
 assert page.get_attribute('html','data-lp-theme')=='dark'
 page.keyboard.press('Escape');page.locator('.sketch').first.evaluate("e=>window.scrollTo({top:e.getBoundingClientRect().top+scrollY-155,behavior:'instant'})");shot('architecture-dark')
 go('/low-level-design/atm/');page.locator('.sketch').first.evaluate("e=>e.scrollIntoView({block:'center',behavior:'instant'})");shot('atm-dark')
 go('/dp-index.html');assert page.get_attribute('html','data-lp-theme')=='dark'
 page.click('.lp-profile summary');page.click('#lp-theme')
 assert page.get_attribute('html','data-lp-theme')==None
 print('PASS dark and system themes across sections',flush=True)
 page.set_viewport_size({'width':390,'height':844})
 for path,name in [('/','home-mobile'),('/java/','java-mobile'),('/interview.html','roadmap-mobile'),('/system-design/url-shortener/','design-mobile')]:
  go(path);shot(name)
  assert page.evaluate('document.documentElement.scrollWidth===innerWidth')
 assert page.locator('.sketch>div').first.evaluate('e=>e.scrollWidth>e.clientWidth && getComputedStyle(e).overflowX==="auto"')
 assert not errors,errors
 print('PASS responsive diagram scroll and screenshots',flush=True)
 b.close()
