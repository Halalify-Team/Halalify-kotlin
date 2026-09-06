import subprocess,time,re,xml.etree.ElementTree as E
adb=r'C:/Users/awad/AppData/Local/Android/Sdk/platform-tools/adb.exe'
def run(*args):return subprocess.check_output([adb,'-s','emulator-5554',*args]).decode('utf-8',errors='replace')
def ui():
 out=run('shell','uiautomator','dump','/sdcard/halalify-start.xml')
 if 'dumped' not in out: raise RuntimeError(out)
 return list(E.fromstring(run('shell','cat','/sdcard/halalify-start.xml')).iter('node'))
def tap(n):
 b=list(map(int,re.findall(r'\d+',n.get('bounds'))));run('shell','input','tap',str((b[0]+b[2])//2),str((b[1]+b[3])//2))
run('shell','am','start','-n','com.halalify.kotlin/.MainActivity');time.sleep(2)
for step in range(6):
 nodes=ui();texts=[n.get('text','') for n in nodes]
 if 'ON' in texts: print('Protection ON');break
 if 'OFF' in texts: tap(next(n for n in nodes if n.get('text')=='OFF'));time.sleep(1);continue
 if 'Next' in texts and 'Share one app' in texts:tap(next(n for n in nodes if n.get('text')=='Next'));time.sleep(1);continue
 if 'Choose app to share' in texts:
  chrome=next((n for n in nodes if n.get('text')=='Chrome'),None)
  if chrome is None:raise RuntimeError('Chrome absent from app selector')
  tap(chrome);time.sleep(2);break
 raise RuntimeError('Unexpected permission screen: '+str(texts))
print(run('shell','dumpsys','media_projection'))
run('shell','am','start','-n','com.android.chrome/com.google.android.apps.chrome.Main')
