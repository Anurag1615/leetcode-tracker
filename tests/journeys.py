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
 def go(path):
  page.goto(url+path)
  assert not errors,errors
  if page.locator('[src="/interview-sync.js"]').count():page.wait_for_function('window.studyLoaded')
 def case(name,fn):
  errors.clear()
  try:
   fn()
   assert not errors,errors
   print('PASS',name,flush=True)
  except Exception as e:
   import traceback
   traceback.print_exc()
   failures.append(name)
 failures=[]
 def roadmap():
  go('/interview.html')
  page.click('#plan button')
  assert page.evaluate("problems.length===444 && problems.every(q=> !/undefined|null/.test(link(q).href)) && legacy.length===422")
  assert page.evaluate('''()=>[30,60,90,168,180].every(days=>[1,2,3,4].every(hours=>{
    const saved=state.plan;state.plan={...saved,days,hours};
    const lists=Array.from({length:days},(_,i)=>daily(i+1));
    state.plan=saved;return lists.every(l=>l.length>0)&&lists.flat().length===new Set(lists.flat().map(q=>q.num)).size
  }))''')
  page.locator('#tasks input').first.check()
  page.locator('#tasks button').first.click()
  page.click('[data-jump="23"]')
  go('/interview.html')
  assert page.input_value('#day')=='162'
  page.fill('#day','1');page.press('#day','Tab')
  assert page.locator('#tasks input').first.is_checked()
  page.click('#mock');page.click('#stop')
  assert page.inner_text('#clock')=='Practice stopped.'
 def books():
  go('/java/')
  assert page.locator('article:visible').count()==200
  page.fill('#book-search','is java pass by reference')
  assert page.locator('article:visible').count()==1
  page.click('#study-current')
  go('/java/language/');page.click('#q-language-1 a')
  page.wait_for_function('window.studyLoaded')
  assert page.locator('[data-study-id="java/language/1"]').get_attribute('data-studied')=='true'
  go('/system-design/maps-routing/')
  page.click('#study-current')
  go('/system-design/')
  assert page.locator('[data-study-id="system-design/maps-routing"]').get_attribute('data-studied')=='true'
 def notes():
  go('/behavioral/')
  page.fill('[data-story="0"]','A real test')
  go('/behavioral/')
  assert page.input_value('[data-story="0"]')=='A real test'
  go('/dashboard.html')
  page.fill('[name=score]','82');page.fill('[name=minutes]','45');page.click('#mock-log button')
  assert page.inner_text('#mock-status')=='Mock recorded.'
  assert page.evaluate("""()=>{const b=InterviewBackup.snapshot();InterviewStorage.removeItem('lc-star:0');InterviewBackup.restore(b);return InterviewStorage.getItem('lc-star:0')==='A real test'}""")
  assert page.evaluate("""()=>{const b=InterviewBackup.snapshot();try{InterviewBackup.restore({version:1,data:{'lc-readiness-v1':'{}'}});return false}catch{return InterviewStorage.getItem('lc-star:0')==='A real test'}}""")
 def tracker():
  go('/')
  page.evaluate("""()=>{localStorage.setItem('lc_tracker_v2',JSON.stringify({'0-0-0':{note:'preserve'}}));localStorage.setItem('bt_v2_done',JSON.stringify({'p-pep1':true}))}""")
  go('/')
  page.evaluate('toggleSolve(0,0,0)')
  go('/')
  assert page.evaluate("window.state['0-0-0'].solved && window.state['0-0-0'].note==='preserve'")
  go('/profile.html')
  assert page.inner_text('#total')=='2',page.inner_text('#total')
  assert page.locator('.heat-cell').count()==365
 def dp():
  go('/dp-tracker.html')
  page.locator('[data-prob-key]').first.click()
  go('/dp-tracker.html')
  assert page.locator('[data-prob-key]').first.get_attribute('aria-pressed')=='true'
  assert page.inner_text('#tr-label').startswith('1 /'),page.inner_text('#tr-label')
 def patterns():
  for path in ['/two-pointers.html','/sliding-window.html']:
   go(path)
   page.locator('.track-check').first.evaluate('x=>x.click()')
   go(path)
   assert page.locator('.track-check').first.get_attribute('aria-checked')=='true',path
  go('/backtracking.html')
  page.locator('#ck-p-pep2').evaluate('x=>x.click()')
  go('/backtracking.html')
  assert 'done' in page.locator('#ck-p-pep2').get_attribute('class')
 def mobile():
  page.set_viewport_size({'width':320,'height':740})
  go('/interview.html')
  page.click('.lp-toggle')
  assert page.get_attribute('.lp-toggle','aria-expanded')=='true'
  page.keyboard.press('Escape')
  assert page.get_attribute('.lp-toggle','aria-expanded')=='false'
  for path in ['/dp-state-design.html','/profile.html','/java/','/backend/','/interview.html','/low-level-design/atm/']:
   go(path)
   assert page.evaluate('document.documentElement.scrollWidth===innerWidth'),(path,page.evaluate('''[...document.querySelectorAll("body *")].filter(e=>e.getBoundingClientRect().right>innerWidth).slice(0,5).map(e=>e.outerHTML.slice(0,90))'''))
 for fn in [roadmap,books,notes,tracker,dp,patterns,mobile]:case(fn.__name__,fn)
 b.close()
 assert not failures,failures
