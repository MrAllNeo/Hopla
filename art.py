from PIL import Image,ImageDraw,ImageFont,ImageColor
import math,random,numpy as np,wave,os
from math import sin,cos,pi
R=random.randint
def rgb(c):return ImageColor.getrgb('#'+c) if isinstance(c,str) else c
def mix(a,b,r):return tuple(round(u+(v-u)*r) for u,v in zip(rgb(a),rgb(b)))
def grad(w,h,colors):
 im=Image.new('RGB',(w,h));d=ImageDraw.Draw(im)
 for y in range(h):
  v=y/h*(len(colors)-1);i=int(v);d.line((0,y,w,y),mix(colors[i],colors[i+1],v-i))
 return im
def poly(points,col):draw.polygon([(round(x*2),round(y*2)) for x,y in points],rgb(col))
def box(x,y,w,h,c):poly([(x,y),(x+w,y),(x+w,y+h),(x,y+h)],c)
def oval(x,y,w,h,c):draw.ellipse(((x-w)*2,(y-h)*2,(x+w)*2,(y+h)*2),rgb(c))
def star(x,y,w,c,n=4):poly([(x+w*cos(pi*i/n-pi/2)*(1 if i%2==0 else .33),y+w*sin(pi*i/n-pi/2)*(1 if i%2==0 else .33)) for i in range(2*n)],c)
def glow(x,y,w,c,a):
 global im,draw
 u,v=np.ogrid[:im.height,:im.width];k=np.clip(1-((u/2-y)**2+(v/2-x)**2)**.5/w,0,1)
 im=Image.composite(Image.new('RGB',im.size,rgb(c)),im,Image.fromarray((k*k*a).astype('uint8')));draw=ImageDraw.Draw(im)
def cloud(x,y,w,c):
 for i in range(7):
  h=sin(i*pi/6)*w*.085+w*R(2,6)*.01;oval(x+w*(i-3)/8,y-h*.4,w*.13,h,c)
 oval(x,y+w*.02,w*.56,.05*w,c)
def island(x,y,w,t):
 base=['3478ac','7356ae','26629b'][t];top=['82f2ad','ffadc8','81f8fa'][t]
 for i in range(5):
  a=x+w*(i-2)/5;h=w*R(27,55)*.01
  poly([(a-w*.12,y),(a+w*.12,y),(a+w*.1,y+h*.7),(a-w*.03,y+h),(a-w*.09,y+h*.93)],mix(base,top,R(0,3)/12))
  poly([(a-w*.12,y),(a-w*.03,y+h),(a-w*.09,y+h*.93)],mix(base,'ffffff',.2))
 if t==0:
  for i in range(3):box(x+w*.18+i*w*.047,y,w*.045,w*(.8+i*.23),['7befff','b1ffff','71dfff'][i])
 oval(x,y,w*.55,w*.087,top)
 for i in range(9):oval(x+(i-4)*w*.12,y+w*.03,w*.08,w*R(4,9)*.01,mix(base,top,.68))
 for i in range(5):
  xx=x+w*R(-40,40)*.01;h=w*R(12,36)*.01
  if t==1:
   box(xx-2,y-h,4,h,base)
   for j in range(8):oval(xx+R(-12,12),y-h+R(-8,8),w*.086,w*.07,mix(top,'fff6c8',j/11))
  else:
   for j in range(3):
    b=y-h*j*.21;poly([(xx-h*.3,b),(xx+h*.3,b),(xx,b-h*.6)],mix(base,top,.24+j*.16))
skies=[['1764db','1ebbf1','83edff','fff8bc','489ed3'],['7544ca','f186bc','ffb69b','ffdc9e','ad65ab'],['071458','056bb3','36e5d8','acfff4','4581d4'],['160e54','4c279e','c943a5','ffa48d','471074'],['481051','d63667','ff714f','ffbe60','8a3066'],['0c0b3d','302399','814dcd','ff95bc','3a2280']]
for t,p in enumerate(skies):
 random.seed(229+t);im=grad(960,2048,p);draw=ImageDraw.Draw(im)
 x,y=[(368,313),(113,398),(340,210),(240,508),(158,390),(318,301)][t];glow(x,y,300,'fffcae',155)
 if t==2:
  for i in range(480):
   h=180+sin(i/61)*55+sin(i/34)*22;box(i,0,1,h,mix(p[0],'38ffe1',.17+.15*sin(i/22)))
 if t==5:
  oval(x,y,90,90,'ffb89b')
  for i in range(-86,88):
   w=(90**2-i*i)**.5;box(x-w,y+i,2*w,1,mix('ffd394','b247cb',(i+90)/190+.03*sin(i/4)))
  for k in range(3):
   for a in range(190):
    u=a*pi/190;r=158+k*14;oval(x+r*cos(u),y+sin(u)*34-r*cos(u)*.31,5-k,4-k,'ffd3e0')
 elif t==3:
  for i in range(-95,96):
   w=(96**2-i*i)**.5
   if i<0 or i%13<8:box(x-w,y+i,w*2,1,mix('ffeb84','ff498e',(i+95)/191))
 else:oval(x,y,52,52,'fffcd7')
 for i in range(120 if t in (2,3,5) else 23):star(R(0,480),R(10,575),R(2,5) if i%8==0 else 1,'c7ffff')
 if t in (0,1,4):
  for i in range(25):
   u,v=R(-90,120) if i%2 else R(360,560),R(210,723)
   c=im.getpixel((max(0,min(950,u*2)),v*2));cloud(u,v,R(47,229),mix(c,'fffcd5',.25 if t==4 else .56))
 for layer in range(3):
  col=mix(p[4],p[2],.61-.23*layer)
  if t==3:
   col=mix('140e4d','923caa',.7-layer*.26)
   for a in range(-25,490,29):
    b=R(474,630)+layer*117+int(125*sin(a/151));w=R(28,58)
    box(a,b,w,600,col);box(a+10,b-8,w/2,8,col);box(a+16,b-51,2,62,col)
    for k in range(28):box(a+R(1,4)*5,b+R(1,33)*6,3,4,random.choice(['ff87aa','53d7ff','ffcd8e']))
  else:
   for a in range(-100,570,68):
    b=R(480,760)+layer*111+120*sin(a/153);w=R(80,192)
    poly([(a-w,b+363),(a,b),(a+w,b+365),(a+w,1050),(a-w,1050)],col)
    poly([(a,b),(a+w,b+365),(a+w*.29,b+223)],mix(col,p[1],.38))
    if t==2:poly([(a,b),(a+w*.21,b+78),(a,b+54),(a-w*.28,b+98)],'afffff')
 if t in (0,1,2):
  island(12,452,138,t);island(450,637,177,t);island(390,403,59,t);island(62,764,95,t)
 if t==4:
  for a,b,w in [(60,505,122),(438,610,154),(174,763,112)]:
   poly([(a-w,1024),(a-26,b),(a+23,b),(a+w,1024)],'802853')
   for i in range(4):
    u=a+R(-25,16);poly([(u,b),(u+8,b),(u+R(-52,51),b+R(70,237))],'ff9260')
   glow(a,b,130,'ffb22f',187)
 if t in (0,1,2):
  for i in range(12):cloud(R(0,480),R(840,1024),R(100,310),mix(p[3],p[2],R(1,9)*.1))
 im.resize((480,1024),Image.Resampling.LANCZOS).save('assets/sky%d.jpg'%t,quality=92,subsampling=0)
root=os.getenv("HOPLA_FONTS","/usr/share/fonts/truetype/artifacts")
def font(size,ital=False):return ImageFont.truetype(root+'/poppins/Poppins_700Bold'+('_Italic' if ital else '')+'.ttf',size)
atlas=Image.new('RGBA',(1024,2048));items={}
def put(name,img):items[name]=img
def label(name,txt,h=42,c='ffffff',edge=0,ital=False):
 f=font(h,ital);l,t,r,b=f.getbbox(txt);m=edge+4
 dest=Image.new('RGBA',(r-l+2*m,b-t+2*m+edge));d=ImageDraw.Draw(dest)
 if edge:d.text((m-l,m-t+edge),txt,font=f,fill='#161450',stroke_width=edge,stroke_fill='#161450')
 d.text((m-l,m-t),txt,font=f,fill='#'+c,stroke_width=edge,stroke_fill='#161450');put(name,dest)
for i,a in enumerate('0123456789x'):label('N'+str(i),a,64,'ffffff',0,True)
for i,a in enumerate(['Kıvıl','Pof','Kutup','Volt','Bambu','Misket','Atlas','Luna','Filiz','Mercan']):label('H'+str(i),a,66,'ffffff',6,True)
for i,a in enumerate(['Alev izi','Pembe kalpler','Buz kristali','Yıldırım','Bambu yaprakları','Mor patiler','Yıldız tozu','Hilal','Bahar çiçekleri','Su kabarcıkları']):label('E'+str(i),a,34)
for i,a in enumerate(['Gök Adalar','Sakura Vadisi','Kutup Işıkları','Neon Şehir','Lav Denizi','Satürn']):label('T'+str(i),a,34)
for k,v in dict(play="OYNA",over="DÜŞTÜN!",retry="TEKRAR",menu="Ana menü",pause="MOLA",resume="DEVAM",best="REKOR",newbest="YENİ REKOR!",floor="KAT",streak="SERİ",max="EN İYİ SERİ",hint="Hızlan ve zıpla!",low="EKO",auto="OTO",run="Basılı tutarak art arda zıpla").items():
 big=k in ['play','retry','resume','over','pause','newbest']
 label(k.upper(),v,56 if big else 32,'161450' if k in ['play','retry','resume'] else 'ffffff',4 if k in ['over','pause'] else 0,big)
f=font(187,True);mark=Image.new('RGBA',(840,290));d=ImageDraw.Draw(mark)
for i,s in enumerate('HOPLA!'):
 pos=[57,193,336,455,542,697][i]
 for j,col,w in [(24,'#101046',22),(11,'#353793',15),(2,'#12205b',12),(0,'#ffffff',3)]:d.text((pos,123+j+abs(i-2)*3),s,anchor='lm',font=f,fill=col,stroke_width=w,stroke_fill=col)
 mask=Image.new('L',mark.size);ImageDraw.Draw(mask).text((pos,123+abs(i-2)*3),s,anchor='lm',font=f,fill=255)
 mark.paste(grad(*mark.size,['fffbd2','ffeb45','ff8818'] if i==5 else ['ffffff','ffffff','51ddff']),(0,0),mask)
mark=mark.rotate(5,resample=Image.Resampling.BICUBIC,expand=1);mark=mark.crop(mark.getbbox())
put('LOGO',mark.resize((715,int(mark.height/mark.width*715)),Image.Resampling.LANCZOS))
def pill(name,w,h,r,c0,c1,c2,border,wd=5,amt=10):
 im=Image.new('RGBA',(w,h));d=ImageDraw.Draw(im)
 d.rounded_rectangle((0,0,w-1,h-1),r,fill='#'+border)
 d.rounded_rectangle((wd,wd,w-wd-1,h-wd-1),r-wd,fill='#'+c2)
 m=Image.new('L',im.size);ImageDraw.Draw(m).rounded_rectangle((wd,wd,w-wd-1,h-wd-amt-1),r-wd,255)
 im.paste(grad(w,h,[c0,c1]),(0,0),m)
 if amt>4:d.rounded_rectangle((r*.63,wd+3,w-r*.63,wd+9),4,fill=(255,255,255,148))
 put(name,im)
pill('ACTION',508,154,65,'fff980','ffb215','e3691d','1c1951',8,16)
pill('NAV',134,134,67,'50469a','272668','191149','ffffff',5,9)
pill('BADGE',300,78,39,'302966','1a174b','15113f','756bd0',3,3)
pill('DIR',186,174,62,'45458e','1b1853','090939','98bbff',5,10)
pill('JUMP',218,200,73,'fff68c','ffb220','e46726','fff9d3',5,12)
pill('CARD',430,470,47,'42398b','181647','110d39','968ae4',6,9)
pill('TRACK',300,18,9,'ffffff','ffffff','ffffff','ffffff',1,0)
pill('DOT',64,64,32,'ffffff','ffffff','ffffff','ffffff',1,0)
for name in 'RIGHT UP CUP SOUND MUTE STOP GO SPARK HEART BOLT LEAF PAW MOON FLOWER BUBBLE FLAME SNOW GLOW'.split():
 im=Image.new('RGBA',(128,128));draw=ImageDraw.Draw(im);w='ffffff'
 if name in ['RIGHT','UP']:
  poly([(14,13),(24,4),(51,31),(51,34),(24,60),(14,50),(33,32)],w)
  if name=='UP':im=im.rotate(90)
 if name=='STOP':
  for i in [15,37]:box(i,11,12,42,w)
 if name=='GO':poly([(14,6),(56,32),(14,58)],w)
 if name=='CUP':
  for x in [7,42]:draw.rounded_rectangle((x*2,21,(x+15)*2,66),12,outline='#ffb029',width=7)
  box(29,28,6,20,'ffa729');box(18,47,28,7,'ffdd31');box(14,53,36,6,'ff9422')
  oval(32,23,17,17,'ffbe14');box(14,6,36,17,'ffcf22');box(11,4,42,5,'fff48b');star(32,21,11,'fffac4',5)
 if name in ['SOUND','MUTE']:
  poly([(6,23),(16,23),(31,11),(31,53),(16,41),(6,41)],w)
  if name=='SOUND':
   for a in [33,53]:draw.arc((65-a,64-a,65+a,64+a),-51,51,'white',8)
  else:
   for v in [1,-1]:draw.line((77,64-17*v,114,64+17*v),'white',9)
 if name=='SPARK':star(32,32,31,w,5)
 if name=='HEART':
  oval(20,22,15,15,w);oval(44,22,15,15,w);poly([(6,28),(58,28),(32,58)],w)
 if name=='BOLT':poly([(34,2),(56,2),(38,25),(52,25),(13,62),(24,35),(10,35)],w)
 if name=='LEAF':poly([(7,55),(12,21),(57,4),(49,41)],w);poly([(2,62),(44,19),(12,62)],(0,0,0,0))
 if name=='PAW':
  oval(32,42,19,15,w)
  for i in range(4):oval(10+15*i,15 if i in (1,2) else 24,6,8,w)
 if name=='MOON':oval(31,32,29,29,w);oval(43,23,25,25,(0,0,0,0))
 if name=='FLOWER':
  for i in range(5):oval(32+18*sin(i*2*pi/5),32+18*cos(i*2*pi/5),11,11,w)
  oval(32,32,7,7,(0,0,0,0))
 if name=='BUBBLE':draw.ellipse((5,5,123,123),outline='white',width=9);oval(20,19,5,5,w)
 if name=='FLAME':
  poly([(5,39),(16,15),(22,25),(31,1),(54,30),(58,45),(42,59),(23,59)],w)
  poly([(24,61),(20,47),(32,32),(43,51),(36,61)],(0,0,0,0))
 if name=='SNOW':
  for i in range(6):
   a=i*pi/3;draw.line((64,64,64+58*sin(a),64+58*cos(a)),'white',9)
   for da in [-.4,.4]:draw.line((64+32*sin(a),64+32*cos(a),64+46*sin(a+da),64+46*cos(a+da)),'white',7)
 if name=='GLOW':
  for i in range(63,0,-1):draw.ellipse((64-i,64-i,64+i,64+i),fill=(255,255,255,int(255*(1-i/63)**2)))
 put(name,im.resize((96,96),Image.Resampling.LANCZOS))
letters="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789ğĞöÖüÜıİşŞçÇ.,!?%+-:()/•'×"
fnt=font(32)
adv=[]
for i,j in enumerate(letters):
 glyph=Image.new('RGBA',(42,47));ImageDraw.Draw(glyph).text((2,34),j,font=fnt,fill='white',anchor='ls')
 adv.append(round(fnt.getlength(j)));put("GL"+str(i),glyph)
f=open('src/Art.java' ,'w');print('package tr.hopla.summit;\nclass Art {',file=f)
spaces=[(0,0,atlas.width,atlas.height)]
for name,im in sorted(items.items(),key=lambda e:-e[1].width*e[1].height):
 w,h=im.width+4,im.height+4
 x,y,a,b=min((s for s in spaces if s[2]>=w and s[3]>=h),key=lambda s:min(s[2]-w,s[3]-h))
 spaces.remove((x,y,a,b))
 if a-w>b-h:spaces.extend([(x+w,y,a-w,b),(x,y+h,w,b-h)])
 else:spaces.extend([(x+w,y,a-w,h),(x,y+h,a,b-h)])
 atlas.paste(im,(x+2,y+2));print('static final int[] '+name+'={%d,%d,%d,%d};'%(x+2,y+2,w-4,h-4),file=f)
print('static final String alphabet="'+letters+'";',file=f)
print('static final int[] advances={'+','.join(map(str,adv))+'};',file=f)
print('static final int[][] glyphs={'+','.join('GL'+str(i) for i in range(len(letters)))+'};',file=f)
print('}',file=f);f.close();atlas.save('assets/ui.png')
for i,(notes,duration) in enumerate([([330,660],.12),([220,160],.08),([550,830,1100],.25),([590,440,295,148],.48),([784,988,1175,1568],.46),([620,860],.1)]):
 rate=22050;t=np.arange(int(rate*duration))/rate;f=np.interp(t,np.linspace(0,duration,len(notes)),notes) if i in (0,1,3) else np.array(notes)[np.floor(t*len(notes)/duration).astype(int)]
 a=np.cumsum(f)*2*pi/rate;signal=(np.sin(a)+.22*np.sin(a*2))*np.minimum(1,t*220)*(1-t/duration)**1.2
 with wave.open('res/raw/s%d.wav'%i,'wb') as audio:
  audio.setparams((1,2,rate,0,'NONE','NONE'));audio.writeframes((signal*17500).astype('<i2').tobytes())
im=grad(384,384,['20227e','1cbcff']);draw=ImageDraw.Draw(im)
def rounded(x,y,X,Y,r,col):draw.rounded_rectangle((x*2,y*2,X*2,Y*2),radius=r*2,fill='#'+col)
for i in [1,-1]:
 x=96+i*47;poly([(x-34,74),(x+i*11,13),(x+34,74)],'ff8b19');poly([(x-20,70),(x+i*8,33),(x+20,70)],'ffde77')
rounded(23,48,169,161,26,'cf4913');rounded(23,43,169,148,26,'ff891a')
rounded(30,63,162,144,24,'ffb730');rounded(35,68,157,139,21,'171638')
for x in [69,123]:
 rounded(x-10,88,x+10,119,10,'4efafa');oval(x-3,95,5,5,'ffffff')
star(166,42,21,'fff979');star(21,153,14,'fff792')
im.resize((192,192),Image.Resampling.LANCZOS).save('res/drawable-nodpi/icon.png')
