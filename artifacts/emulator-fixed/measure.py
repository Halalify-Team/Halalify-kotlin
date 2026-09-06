import subprocess,time,ctypes,re,statistics,json,sys
from pathlib import Path
from PIL import ImageGrab,Image
from ctypes import wintypes
adb=r'C:/Users/awad/AppData/Local/Android/Sdk/platform-tools/adb.exe'
def run(*a):return subprocess.check_output([adb,'-s','emulator-5554',*a]).decode('utf-8',errors='replace')
p=Path(__file__).parent/(sys.argv[1] if len(sys.argv)>1 else 'video');p.mkdir(exist_ok=True)
pid=run('shell','pidof','com.halalify.kotlin').strip();start=run('shell',"date '+%m-%d %H:%M:%S.000'").strip()
frames=[]
for i in range(12):
 shotdir=p/f'frame-{i:02}';shotdir.mkdir(exist_ok=True)
 run('emu','screenrecord','screenshot',str(shotdir.resolve()))
 files=sorted(shotdir.glob('*.png'),key=lambda x:x.stat().st_mtime)
 im=Image.open(files[-1]);im.thumbnail((216,468));frames.append(im.copy());time.sleep(.5)
sheet=Image.new('RGB',(864,1404))
for i,im in enumerate(frames):sheet.paste(im,((i%4)*216,(i//4)*468))
sheet.save(p/'contact-sheet.png')
log=run('logcat','-d','--pid='+pid,'-T',start,'-s','HalalifyVision:D','HalalifyOverlay:D','AndroidRuntime:E');(p/'video-log.txt').write_text(log,encoding='utf-8')
v=[int(x) for x in re.findall(r'inference_ms=(\d+)',log)];c=[int(x) for x in re.findall(r'window_capture_ms=(\d+)',log)]
stats={'count':len(v),'min_ms':min(v) if v else None,'median_ms':statistics.median(v) if v else None,'max_ms':max(v) if v else None,'capture_median_ms':statistics.median(c) if c else None,'capture_errors':log.count('Window screenshot error=')}
(p/'timing.json').write_text(json.dumps(stats,indent=2));print(stats);print(log[-1600:])
