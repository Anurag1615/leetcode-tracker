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
 import os
 sdk=Path(os.getenv('SDK_DIR','/tmp/sdk'))
 cdn='https://www.gstatic.com/firebasejs/10.12.2/'
 def connect(uid):
  p=b.new_page()
  p.set_default_timeout(10000)
  p.on('pageerror',lambda e:print('error',e,flush=True))
  p.on('console',lambda m:print(m.text[:250],flush=True) if m.type=='error' and 'Failed to load' not in m.text else None)
  p.add_init_script('window.owner=sessionStorage.getItem("test-user")??'+json.dumps(uid))
  def route(r):
   path=r.request.url
   if not path.startswith(cdn):return r.abort()
   file=path.split('/')[-1]
   if file=='firebase-auth.js':
    js="""export class GoogleAuthProvider{setCustomParameters(){}}
    const auth={currentUser:window.owner?{uid:owner}:null,authStateReady:async()=>{}};
    const observers=[];
    export const getAuth=()=>auth,onAuthStateChanged=(a,f)=>{observers.push(f);f(a.currentUser)};
    const change=async uid=>{sessionStorage.setItem("test-user",uid);auth.currentUser=uid?{uid}:null;for(const f of observers)f(auth.currentUser)};
    export const signInWithPopup=()=>change("alice"),signOut=()=>change("");"""
   elif file=='firebase-firestore.js':
    js="""import * as sdk from './actual.js';
    export * from './actual.js';
    export function getFirestore(app){
      if(!window.db){
        window.db=sdk.getFirestore(app);
        sdk.connectFirestoreEmulator(db,'127.0.0.1',8799,owner?{mockUserToken:{sub:owner}}:{});
        window.fs=sdk;
      }
      return db;
    }"""
   else:js=(sdk/('firebase-firestore.js' if file=='actual.js' else file)).read_text()
   r.fulfill(status=200,body=js,content_type='text/javascript',headers={'Access-Control-Allow-Origin':'*'})
  p.route('https://**/*',route)
  p.goto(url+'/java/')
  p.wait_for_function('window.studyLoaded')
  print(uid,p.locator('#lp-account [role=status]').text_content(),flush=True)
  assert p.evaluate('!!window.db')
  return p
 a=connect('alice')
 a.click('#study-current')
 a.wait_for_function("document.querySelector('#lp-account [role=status]').textContent.includes('Cloud changes saved')")
 c=connect('alice')
 assert c.locator('[data-study-id]').first.get_attribute('data-studied')=='true'
 print('PASS second device',flush=True)
 a.evaluate('fs.disableNetwork(db)')
 a.fill('#book-search','overloading versus overriding');a.click('#study-current')
 a.wait_for_timeout(950)
 assert a.evaluate("Object.keys(JSON.parse(localStorage['lc-interview-pending:alice'])).length>0")
 a.evaluate('fs.enableNetwork(db)')
 a.wait_for_function("Object.keys(JSON.parse(localStorage['lc-interview-pending:alice'])).length===0")
 c.reload()
 c.wait_for_function("window.studyLoaded")
 assert c.locator('[data-study-id]').nth(1).get_attribute('data-studied')=='true'
 print('PASS offline interview queue replay',flush=True)
 z=connect('bob')
 assert not z.locator('[data-study-id]').first.get_attribute('data-studied')=='true'
 for p in [z,connect(None)]:
  assert p.evaluate("""async()=>{for(const path of ['users/alice','interviewSync/alice/items/x']){
   const ref=fs.doc(db,path);
   for(const op of [()=>fs.getDocFromServer(ref),()=>fs.setDoc(ref,path.startsWith('users')?{state:{}}:{key:'lc-star:1',value:'1',updatedAt:fs.serverTimestamp()})]){
    try{await op();return false}catch(e){if(e.code!=='permission-denied')throw e}
   }
  }return true}""")
 print('PASS cross-user and anonymous denies',flush=True)
 guest=connect(None)
 guest.fill('#book-search','overloading versus overriding')
 guest.click('#study-current')
 guest.click('.lp-profile summary')
 with guest.expect_navigation():guest.get_by_text('Sign in with Google',exact=True).click()
 guest.wait_for_function("window.studyLoaded&&owner==='alice'")
 assert guest.locator('[data-study-id]').first.get_attribute('data-studied')=='true'
 guest.click('.lp-profile summary')
 with guest.expect_navigation():guest.get_by_text('Sign out',exact=True).click()
 guest.wait_for_function("window.studyLoaded&&!owner")
 assert guest.locator('[data-study-id]').first.get_attribute('data-studied')=='false'
 assert guest.locator('[data-study-id]').nth(1).get_attribute('data-studied')=='true'
 print('PASS simulated account transitions and guest separation',flush=True)
 a.goto(url+'/')
 a.wait_for_function("window.db && document.querySelector('#sync-badge').textContent.includes('Synced')")
 a.evaluate("toggleSolve(0,0,0)")
 a.wait_for_function("""async()=> (await fs.getDocFromServer(fs.doc(db,'users','alice'))).data()?.state?.['0-0-0']?.solved""")
 c.goto(url+'/profile.html')
 c.wait_for_function("document.getElementById('total').textContent==='1'")
 assert c.inner_text('#study-summary').startswith('2 of'),c.inner_text('#study-summary')
 print('PASS DSA write and profile read',flush=True)
 c.goto(url+'/')
 c.wait_for_function("window.state?.['0-0-0']?.solved")
 a.evaluate("fs.disableNetwork(db)")
 a.evaluate("toggleSolve(0,0,1)")
 c.evaluate("toggleSolve(0,0,2)")
 c.wait_for_function("""async()=> (await fs.getDocFromServer(fs.doc(db,'users','alice'))).data().state['0-0-2']?.solved""")
 a.evaluate("fs.enableNetwork(db)")
 c.wait_for_function("['0-0-0','0-0-1','0-0-2'].every(k=>window.state[k]?.solved)")
 print('PASS concurrent independent DSA edits',flush=True)
 b.close()
