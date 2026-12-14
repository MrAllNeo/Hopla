# Hand-built, layered environments. Reuses vector primitives in art.py.
import art
from art import *
import subprocess
for idx,p in enumerate([['462576','ff9b55','ffe89f','be5728'],['0c2b64','048aaf','21d3bd','101e63'],['0f1149','693494','d980d8','170e47'],['297ffc','99e8ff','fff4b4','f89946']],6):
 random.seed(idx)
 art.im=grad(960,2048,p);art.draw=ImageDraw.Draw(art.im)
 if idx==6:
  glow(320,312,410,'ffffff',160);oval(320,312,80,80,'fff9c9')
  for x,y,w in [(133,555,195),(362,645,180),(20,689,162)]:
   poly([(x-w,y+241),(x,y),(x+w,y+241)],'db7d3d')
   poly([(x+66,y+241),(x,y),(x+w,y+241)],'fff1aa')
   for j in range(10):box(x-16*j,y+20*j,21*j,2,'f4b453')
  for j in range(5):
   for x in range(0,490,2):box(x,760+60*j+46*sin(x/88+j),3,370,mix('ffd388','ac3523',j/5))
 elif idx==7:
  for x in range(-120,500,92):poly([(x,0),(x+27,0),(x+181,490),(x+95,460)],'156ea0')
  for j in range(54):
   x,y=R(0,480),R(25,948);w=R(3,16)
   art.draw.ellipse(((x-w)*2,(y-w)*2,(x+w)*2,(y+w)*2),outline='#6fe8ff',width=2);oval(x-2,y-2,2,2,'a7ffff')
  for j in range(60):
   x,y=R(0,480),R(760,1050)
   for i in range(7):oval(x+13*cos(j+i/7),y-i*13,9,18,mix('4624ab','d377bf',j/65))
 elif idx==8:
  glow(128,262,270,'fbb7ff',184);oval(128,262,78,78,'ffffd3')
  for i in range(125):star(R(0,480),R(0,562),R(1,4),'ffeebb')
  for i in range(17):
   x=i*32;y=R(302,590)+130*sin(x/149);w=R(25,49)
   box(x-w,y,w*2,800,'342166');box(x,y,w,800,'251652')
   poly([(x-w-8,y),(x,y-130),(x+w+8,y)],'231548')
   for j in range(8):box(x-14,y+22+48*j,7,21,'ffca71')
 else:
  glow(240,371,341,'fffcd2',230);oval(240,371,96,96,'fffcd1')
  for i in range(28):cloud(R(0,480),R(440,976),R(160,307),'fffbe4')
  for x,y in [(41,321),(438,421),(110,594),(370,740)]:
   box(x-29,y,58,650,'d99759')
   for j in range(4):box(x-26+j*14,y,9,620,'fff4c8')
   for j in range(3):box(x-42+j*5,y+j*13,84-10*j,13,['ffbf32','fff8ce','f29523'][j])
  for i in range(8):cloud(R(0,480),R(850,1024),R(199,399),'fff2c7')
 art.im.resize((480,1024),Image.Resampling.LANCZOS).save('assets/sky%d.jpg'%idx,quality=91)
# Eleven original looped arrangements with a bass line, mallets and percussion.
for j in range(11):
 rate=22050;beat=int(rate*60/[107,94,104,126,137,86,112,89,98,116,160][j]);track=np.zeros(32*beat)
 rng=np.random.default_rng(876+j)
 def add(pos,span,note,volume,kind=0):
  t=np.arange(int(span*beat))/rate
  a=2*pi*440*2**((note-69)/12)*t
  sig=np.sin(a)+.28*np.sin(2*a)+.09*np.sin(3*a)
  if kind==1:sig=np.sin(340*t+12*(1-np.exp(-50*t)))
  if kind==2:sig=rng.normal(0,.45,len(t))
  wave=sig*volume*np.minimum(1,t*180)*np.exp(-t*4/(span*beat/rate))
  np.add.at(track,(int(pos*beat)+np.arange(len(t)))%len(track),wave)
 for i in range(32):
  base=44+j%6+[0,-5,-3,-7][(i//4+j)%4]
  add(i,1,base,.25);add(i,.6,45,.3,1);add(i+.5,.19,0,.12,2)
  if i%2: add(i,.34,0,.18,2)
  if i%4==0:
   for d in [12,15 if j%2 else 16,19,26]:add(i,5,base+d,.08)
  for t in [0,.5]:
   if rng.random()<.68:
    note=base+24+int(rng.choice([0,3 if j%2 else 4,7,12,14]));add(i+t,1.25,note,.12);add(i+t+.75,1,note,.035)
 subprocess.run(['ffmpeg','-loglevel','error','-y','-f','s16le','-ar',str(rate),'-ac','1','-i','-','-c:a','libvorbis','-q:a','0','res/raw/music%d.ogg'%j],input=(np.tanh(track)*29000).astype('<i2').tobytes(),check=True)
