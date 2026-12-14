package tr.hopla.summit;
import static java.lang.Math.*;
import static tr.hopla.summit.Game.*;
final class Scene extends Mesh {
 static final int[][] names={H0,H1,H2,H3,H4,H5,H6,H7,H8,H9},effects={E0,E1,E2,E3,E4,E5,E6,E7,E8,E9},
 zones={T0,T1,T2,T3,T4,T5},symbols={FLAME,HEART,SNOW,BOLT,LEAF,PAW,SPARK,MOON,FLOWER,BUBBLE},
 numbers={N0,N1,N2,N3,N4,N5,N6,N7,N8,N9};
 int heroStart,sky;
 static final int GOLD=0xffde45;
 void digits(int number,float x,float y,float h,int color){
  int count=1,power=1;
  while(number/power>=10&&power<1000000000){power*=10;count++;}
  for(int j=0;j<count;j++){
   label(numbers[number/power%10],x+(j-(count-1)*.5f)*h*.686f,y,h,color);power/=10;
  }
 }
 void action(float y,int[] text){
  img(ACTION,200,y,256);icon(GO,132,y-3,29,NAVY,1);label(text,217,y-4,34,NAVY);
 }
 void wallet(Game g,float y){
  img(BADGE,71,y,124,40,WHITE,1);icon(DOT,30,y,21,0xff9d16,1);icon(DOT,30,y-1,16,GOLD,1);
  icon(SPARK,30,y-1,11,WHITE,1);digits(g.save[0],82,y,17,GOLD);
  img(BADGE,181,y,86,40,WHITE,1);icon(SNOW,156,y,21,0x65ffff,1);digits(g.save[1],193,y,16,0x65ffff);
 }
 static final String[] tabs={"Ana sayfa","Stil","Kuleler","Hedefler","Rekorlar"};
 static final int[][] nav={SPARK,HEART,UP,BOLT,CUP};
 void panel(float x,float y,float w,float h,int c){img(BADGE,x,y,w,h,c,.98f);}
 void button(String s,float x,float y,float w,float h,boolean primary){
  if(primary)img(ACTION,x,y,w,h,WHITE,1);else panel(x,y,w,h,WHITE);
  word(s,x,y-(primary?2:0),min(h*.42f,20),w-22,primary?NAVY:WHITE);
 }
 void arrows(float y,float size){
  for(int s=-1;s<=1;s+=2){img(NAV,200+s*152,y,size);img(RIGHT,200+s*152,y-1,.48f*size*s,.48f*size,WHITE,1);}
 }
 void header(Game g){
  float y=g.top();wallet(g,y);
  icon(CUP,254,y-6,24,WHITE,1);digits(g.best,254,y+12,14,WHITE);
  img(NAV,309,y,45);label(g.eco?LOW:AUTO,309,y-1,14,WHITE);
  img(NAV,365,y,45);icon(g.mute?MUTE:SOUND,365,y-1,25,WHITE,1);
  for(int i=0;i<5;i++){
   float x=40+80*i,b=g.pos(.952f);boolean selected=g.state==(i==0?0:3+i);
   img(DIR,x,b,76,min(64,g.h*.095f),selected?0x88faff:WHITE,1);
   icon(nav[i],x,b-9,22,selected?GOLD:WHITE,1);word(tabs[i],x,b+12,11.8f,68,selected?GOLD:WHITE);
  }
 }
 void home(Game g){
  float h=g.h,logo=g.pos(.122f)+2*(float)sin(g.t*2.7);
  img(LOGO,197,logo,min(266,h*.315f));icon(SPARK,68,logo-19,24,GOLD,1);icon(SPARK,340,logo+18,20,GOLD,1);
  arrows(g.pos(.36f),50);
  panel(200,g.pos(.568f),232,40,WHITE);
  word(Wardrobe.heroes[g.hero]+"   •   Sv. "+g.levelOf(g.hero),200,g.pos(.568f),19,200,WHITE);
  button(Route.modes[g.save[9]]+"  •  "+Route.names[g.save[10]],200,g.pos(.655f),272,41,false);
  action(g.playY(),Art.PLAY);
  panel(200,g.pos(.852f),306,29,WHITE);
  word(g.save[2]==0?"Basılı tutarak art arda zıpla":g.goals.next(g),200,g.pos(.852f),14,282,WHITE);
  if(g.save[8]>0){panel(200,g.pos(.237f),188,27,WHITE);word(Goals.title[g.save[8]-1],200,g.pos(.237f),13,172,GOLD);}
  gauge(200,g.pos(.568f)+18,175,g.levelOf(g.hero)==100?1:(g.save[220+g.hero]%240)/240f);
 }
 void shop(Game g){
  Wardrobe w=g.shop;float h=g.h;
  button("Mağaza",116,g.pos(.085f),157,40,!w.inventory);button("Envanter",284,g.pos(.085f),157,40,w.inventory);
  button(Wardrobe.types[w.cat],200,g.pos(.172f),241,43,false);arrows(g.pos(.172f),37);
  arrows(g.pos(.38f),53);
  img(CARD,200,g.pos(.689f),344,min(245,h*.30f),WHITE,1);
  word(w.name(),200,g.pos(.592f),24,302,WHITE);
  word(Wardrobe.ranks[w.rank()]+"   •   "+w.index+" / "+(w.cat==8?5:19),200,g.pos(.65f),16,280,Wardrobe.rankColor[w.rank()]);
  word(w.owned(g)?"Koleksiyonunda":w.index>=16?"Özel eşya":w.cost()+(w.money()==0?" altın":" elmas"),200,g.pos(.702f),15,297,0xa1faff);
  button(w.price(g),200,g.pos(.788f),277,min(58,h*.082f),!w.equipped(g));
 }
 static final String[] periods={"Günlük","Haftalık","Unvan I","Unvan II"};
 void gauge(float x,float y,float w,float fraction){
  img(TRACK,x,y,w,6,0x6768ad,1);
  float f=w*clamp(fraction,0,1);if(f>0)img(TRACK,x-(w-f)*.5f,y,f,6,0x65fcd5,1);
 }
 void goals(Game g){
  Goals a=g.goals;int p=a.page;
  for(int i=0;i<4;i++)button(periods[i],50+i*100,g.pos(.103f),95,40,p==i);
  img(CARD,200,g.pos(.511f),371,g.h*.644f,WHITE,1);
  if(p<2){
   for(int j=0;j<3;j++){
    int i=3*p+j,n=a.progress(g,i),limit=Goals.limit[i];
    float y=g.pos(.25f+j*.141f);
    icon(j==0?UP:j==1?BOLT:SPARK,54,y,23,n>=limit?GOLD:0x85eaff,1);
    word(Goals.tasks[i],160,y,15,182,WHITE);
    word(min(n,limit)+" / "+limit,306,y,14,84,GOLD);
    gauge(200,y+26,293,n/(float)limit);
   }
   boolean taken=g.save[(p==0?Goals.DAILY:Goals.WEEKLY)+4]>0;
   word(a.seconds>0?a.notice:"Üç görevi bitir, sandığı aç",200,g.pos(.657f),15,307,0x93ffff);
   button(taken?"Ödül alındı":a.ready(g,p)?"Sandığı aç":"Sandık kilitli",200,g.pos(.759f),263,g.h*.08f,!taken&&a.ready(g,p));
  }else{
   for(int j=0;j<4;j++){
    int i=(p-2)*4+j,n=a.value(g,i),limit=Goals.target[i];float y=g.pos(.253f+j*.151f);
    boolean have=g.save[360+4*i]>0;
    word(Goals.title[i],144,y-11,17,204,WHITE);
    word(min(n,limit)+" / "+limit+" "+Goals.unit[i],144,y+11,13,182,0x85faff);
    button(have?(g.save[8]==i+1?"Seçili":"Tak"):n>=limit?"Ödülü al":"Kilitli",301,y,99,38,n>=limit&&!have);
    gauge(200,y+g.h*.052f,295,n/(float)limit);
   }
   word(a.seconds>0?a.notice:"Unvanı takmak için satıra dokun",200,g.pos(.825f),14,315,GOLD);
  }
 }
 void scores(Game g){
  button("Cihaz",116,g.pos(.092f),154,39,!g.web);button("Dünya",284,g.pos(.092f),154,39,g.web);
  img(CARD,200,g.pos(.508f),373,g.h*.65f,WHITE,1);
  if(g.web){
   word(g.info,200,g.pos(.225f),17,308,GOLD);
   if(g.board!=null)for(int i=0;i<g.board.length;i++)word(g.board[i],200,g.pos(.294f+.058f*i),16,312,WHITE);
   else{
    word("Klasik • Gök Adalar",200,g.pos(.365f),22,286,WHITE);
    word("Kendi skor sunucunu bağla.",200,g.pos(.453f),16,281,0x87ffff);
    word("Gönder ile rekorun ve rastgele",200,g.pos(.54f),14,292,WHITE);
    word("oyuncu kimliğin paylaşılır.",200,g.pos(.586f),14,295,WHITE);
   }
   button("Sunucu",84,g.pos(.77f),106,41,false);button("Yenile",200,g.pos(.77f),106,41,false);button("Gönder",316,g.pos(.77f),106,41,true);
   return;
  }
  word(Route.names[g.route.view],200,g.pos(.222f),24,231,GOLD);arrows(g.pos(.222f),40);
  for(int j=0;j<7;j++){
   float y=g.pos(.312f+j*.066f);
   icon(j==1?BOLT:j==4?SPARK:CUP,57,y,22,WHITE,1);
   word(Route.modes[j],165,y,16,172,WHITE);
   digits(g.save[260+10*j+(j==6?0:g.route.view)],307,y,18,GOLD);
  }
  word(g.save[2]+" kat   •   "+g.save[5]+" hazine   •   "+g.save[6]+" zafer",200,g.pos(.793f),14,314,0x76fffb);
 }
 void routePage(Game g){
  Route r=g.route;
  panel(200,g.pos(.145f),357,g.h*.143f,WHITE);
  word(Route.modes[r.selected],200,g.pos(.12f),23,224,GOLD);
  arrows(g.pos(.125f),38);
  word(Route.rules[r.selected],200,g.pos(.18f),14,315,WHITE);
  arrows(g.pos(.373f),47);
  img(CARD,200,g.pos(.69f),342,g.h*.314f,WHITE,1);
  word(Route.names[r.view]+" Kulesi",200,g.pos(.584f),23,288,GOLD);
  word(Route.hint[r.view],200,g.pos(.642f),14,305,WHITE);
  word("Rekor "+g.save[Profile.RECORD+r.selected*10+r.view]+"   •   "+(g.save[250+r.view]==0?"50. katta özel ödül":"Ödül alındı"),200,g.pos(.704f),14,302,0x81ffff);
  button(r.unlocked(g)?"Seç ve dön":r.price()>g.save[0]?(r.price()-g.save[0])+" altın eksik":r.price()+" altın • Aç ve seç",200,g.pos(.787f),281,min(57,g.h*.08f),true);
 }
 void routeFX(Game g){
  if(g.route.hot()){
   float y=g.base()+g.cam-g.route.lava;
   if(y<g.h){
    tex(0,y,400,g.h-y,Mesh.DOT_U,Mesh.DOT_V,Mesh.DOT_U,Mesh.DOT_V,0xff351b,.92f);
    for(int i=0;i<21;i++)icon(DOT,i*20,y+5*(float)sin(i+g.age*5),32,0xff9323,1);
    img(TRACK,200,y-4,400,6,GOLD,1);
   }
  }
  if(g.route.map==8&&g.age%5<.12f)tex(0,0,400,g.h,Mesh.DOT_U,Mesh.DOT_V,Mesh.DOT_U,Mesh.DOT_V,0xa3baff,.25f);
  if(g.route.timed()){
   panel(200,g.top()+49,56,30,WHITE);digits((int)ceil(60-g.route.clock),200,g.top()+49,17,GOLD);
   if(g.route.mode==4){panel(323,g.top()+84,109,29,WHITE);icon(CUP,293,g.top()+84,18,WHITE,1);digits(g.loot,340,g.top()+84,17,GOLD);}
  }
 }
 void hud(Game g){
  float y=g.top(),b=g.h-76-g.foot;
  img(BADGE,66,y,112,48,WHITE,.98f);label(FLOOR,41,y,15,0x8cffff);digits(g.high,87,y,g.high>=1000?17:23,WHITE);
  img(BADGE,223,y,177,46,WHITE,.96f);word(Route.names[sky],223,y-5,15,154,WHITE);
  img(TRACK,223,y+10,128,5,0x645b99,1);
  float progress=128*((g.high%ZONE)+1f)/ZONE;img(TRACK,159+progress/2,y+10,progress,5,TOP[sky%6],1);
  img(NAV,364,y,47);icon(STOP,364,y-1,23,WHITE,1);
  img(BADGE,306,y+46,156,31,WHITE,.91f);
  icon(DOT,248,y+46,15,GOLD,1);digits(g.gold,282,y+46,15,GOLD);
  icon(SNOW,322,y+46,19,0x71ffff,1);digits(g.gems,354,y+46,15,WHITE);
  if(g.combo>0){
   img(BADGE,65,y+48,107,32,WHITE,.94f);label(STREAK,37,y+48,15,WHITE);
   label(N10,65,y+48,14,GOLD);digits(g.combo,89,y+48,18,GOLD);
   if(g.combo>=3)icon(symbols[g.hero%10],135,y+48,26,LIGHT[g.hero],1);
  }
  if(g.banner>0&&!g.guard.active&&g.guard.won<=0){img(BADGE,200,g.h*.246f,239,54,WHITE,1);word(Route.names[sky]+" • "+(g.high/16+1),200,g.h*.246f,20,207,GOLD);}
  for(int i=0;i<3;i++){
   boolean press=i==0?g.dir<0:i==1?g.dir>0:g.held;
   float x=i==2?331:60+104*i,size=(i==2?111:94)*(press?.91f:1),yy=b+(press?4:0);
   img(i==2?JUMP:DIR,x,yy,size,size*.93f,WHITE,press?1:.9f);
   img(i==2?UP:RIGHT,x,yy-2,i==0?-40:40,40,i==2?NAVY:WHITE,1);
  }
  if(!g.started){float yy=g.base()-121;img(BADGE,200,yy,200,35,WHITE,.93f);label(HINT,200,yy,20,WHITE);}
 }
 void dialog(Game g){
  boolean pause=g.state==Game.PAUSE;float mid=g.h*.5f;
  tex(0,0,400,g.h,Mesh.DOT_U,Mesh.DOT_V,Mesh.DOT_U,Mesh.DOT_V,0x090731,.58f);
  img(CARD,200,mid,348,414,WHITE,1);
  word(pause?"MOLA":g.route.points(g)>g.previous?"YENİ REKOR!":g.reason,200,mid-126,29,300,GOLD);
  if(g.route.mode==4)word("HAZİNE",131,mid-65,15,100,WHITE);else label(FLOOR,131,mid-65,19,0x8bfafa);label(MAX,269,mid-65,19,0x8bfafa);
  digits(g.route.points(g),131,mid-26,38,WHITE);digits(g.longest,269,mid-26,38,WHITE);
  word("+"+g.gold+" altın   +"+g.gems+" elmas   +"+g.runXP+" XP",200,mid+7,15,287,GOLD);
  action(mid+59,pause?RESUME:RETRY);label(MENU,200,mid+131,23,WHITE);word(g.goals.next(g),200,mid+172,14,302,0x9effff);
 }
 void build(Game g){
  n=0;boolean menu=g.state==Game.HOME||g.state>=Game.SHOP;
  float h=g.h,base=g.base(),ph=base+g.cam-g.y;sky=menu?(g.state==Game.TRAVEL?g.route.view:g.save[10]):g.zone();
  float height=max(853.34f,h),off=(height-h)*(.5f+.44f*(float)sin(g.cam*.0009f));
  tex(0,-off,400,height,0,0,1,1,WHITE,1);solid=n;
  finish=g.gear(6);float deckY=g.pos(.466f)+3*(float)sin(g.t*2.2f);
  if(menu)deck(200,deckY,211,sky%6,false,true,0,0);
  else{
   int first=max(0,(int)((g.cam+base-h-30)/GAP));
   for(int k=first;k<g.next;k++){
    float yy=base+(g.cam-k*GAP);if(yy< -48)break;
    float delta=g.y-k*GAP;
    if(g.pickup[k&63]!=0)treasure(g.px[k&63],yy-23+2*(float)sin(k+g.t*4),g.pickup[k&63]==2,.92f*(float)sin(k+g.t*3));
    deck(g.px[k&63],yy,g.pw[k&63],g.route.sky(k)%6,k!=0&&k%ZONE==0,false,delta>=0&&delta<220?g.x-g.px[k&63]:999,delta);
   }
  }
  if(!menu&&g.guard.active)g.guard.model(this,g);heroStart=n;
  if(menu)hero(g,200,deckY-4-g.bob*35,min(2.95f,h*.00328f),true);
  else hero(g,g.x,ph-1,1,false);
  overlay=n;int id=g.showHero();
  for(int j=0;j<((g.eco||g.light)?9:21);j++){
   float x=(j*163+22)%400,y=(j*127+g.cam*.29f+g.t*13)%h;
   if(!menu||abs(x-200)>83)icon(sky==1?FLOWER:sky==7?BUBBLE:sky==2?SNOW:SPARK,x,y,6+j%7,sky==1?0xffbadc:WHITE,.44f+.34f*(float)sin(g.t*3+j));
  }
  trick.draw(this,g);
  if(menu){
   for(int j=0;j<(trick.preview&&trick.item>0?0:8);j++){
    float a=g.t*1.35f+j*.7854f,x=200+100*(float)cos(a),y=deckY-67+85*(float)sin(a);
    if(abs(x-200)<72&&y<deckY-10)continue;
    int choice=g.state==Game.SHOP&&(g.shop.cat>=3&&g.shop.cat<=5)?g.shop.index:g.gear(4);
    int tint=choice>0?Wardrobe.color[choice]:LIGHT[id];
    icon(GLOW,x,y,53,tint,.73f);icon(symbols[(choice==0?id:choice)%10],x,y,13+j%3*4,tint,1);
   }
   header(g);if(g.state==Game.HOME)home(g);else if(g.state==Game.SHOP)shop(g);else if(g.state==Game.TRAVEL)routePage(g);else if(g.state==Game.TASKS)goals(g);else scores(g);
  }else{
   for(int i=0;i<POOL;i++)if(g.life[i]>0){
    float x=g.ex[i],y=base+(g.cam-g.ey[i]),a=min(1,g.life[i]*4);
    if(g.type[i]==0)icon(DOT,x,y,7*a,WHITE,a);
    else{
     int pick=g.gear(g.type[i]==3?3:g.type[i]==2?4:5);
     int tint=pick==13?Wardrobe.color[1+i%15]:pick==0?LIGHT[id]:Wardrobe.color[pick];
     int shape=pick==0?id:pick;float z=(g.type[i]==2?22:16)*a;
     if(!g.eco&&!g.light)icon(GLOW,x,y,z*2.7f,tint,a*.75f);
     icon(symbols[shape%10],x,y,z+2,NAVY,a*.4f);icon(symbols[shape%10],x,y,z,(i%3==1)?WHITE:tint,a);
    }
   }
   if(g.state==Game.PLAY){
    if(g.combo>=20||g.form()){
     icon(GLOW,g.x,ph-24,105,LIGHT[id],.36f);
     for(int j=0;j<8;j++){
      float a=g.t*4+j*.785f;
      icon(symbols[id%10],g.x+33*(float)cos(a),ph-24+36*(float)sin(a),9,LIGHT[id],.85f);
     }
    }
    if(g.combo>=30&&!g.grounded){
     for(int j=0;j<6;j++)img(TRACK,g.x+(j%2==0?-1:1)*(26+j*4),ph-52+j*11,2,34,WHITE,.62f);
    }
    routeFX(g);g.guard.draw(this,g);hud(g);
    if(g.flash>0){
     img(BADGE,200,h*.34f,295,58,WHITE,1);
     word("100 SERİ  •  EFSANE",200,h*.34f,24,260,GOLD);
     img(TRACK,200,0,401,g.flash*22,NAVY,1);img(TRACK,200,h,401,g.flash*22,NAVY,1);
    }
   }else dialog(g);
  }
 }
}
