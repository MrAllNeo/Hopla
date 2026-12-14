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
 void home(Game g){
  float h=g.h,y=g.top();
  wallet(g,y);
  icon(CUP,254,y-6,24,WHITE,1);digits(g.best,254,y+12,14,WHITE);
  img(NAV,309,y,45);label(g.eco?LOW:AUTO,309,y-1,14,WHITE);
  img(NAV,365,y,45);icon(g.mute?MUTE:SOUND,365,y-1,25,WHITE,1);
  float logo=.194f*h+g.cut*.5f+2*(float)sin(g.t*2.7);
  img(LOGO,197,logo,min(310,h*.425f));
  icon(SPARK,48,logo-39,28,GOLD,1);icon(SPARK,360,logo+20,21,GOLD,1);icon(SPARK,64,logo-60,12,WHITE,1);
  for(int s=-1;s<=1;s+=2){img(NAV,200+s*149,h*.438f,54);img(RIGHT,200+s*150,h*.438f-1,28*s,28,WHITE,1);}
  label(names[g.hero],200,h*.647f,46,WHITE);
  int[] e=effects[g.hero];float wid=e[2]*16f/e[3];
  img(BADGE,200,h*.704f,max(161,wid+58),31,WHITE,.96f);
  icon(symbols[g.hero],187-wid/2,h*.704f,19,LIGHT[g.hero],1);label(e,213,h*.704f,16,WHITE);
  for(int i=0;i<10;i++){
   float a=200+(i-4.5f)*16;icon(DOT,a,h*.754f,11,NAVY,.72f);icon(DOT,a,h*.754f,i==g.hero?10:6,i==g.hero?GOLD:WHITE,1);
  }
  action(g.playY(),Art.PLAY);img(BADGE,200,g.playY()+62,238,29,WHITE,.8f);label(RUN,200,g.playY()+62,16,WHITE);
 }
 void hud(Game g){
  float y=g.top(),b=g.h-76-g.foot;
  img(BADGE,66,y,112,48,WHITE,.98f);label(FLOOR,41,y,15,0x8cffff);digits(g.high,87,y,g.high>=1000?17:23,WHITE);
  img(BADGE,223,y,177,46,WHITE,.96f);label(zones[sky],223,y-5,17,WHITE);
  img(TRACK,223,y+10,128,5,0x645b99,1);
  float progress=128*((g.high%ZONE)+1f)/ZONE;img(TRACK,159+progress/2,y+10,progress,5,TOP[sky],1);
  img(NAV,364,y,47);icon(STOP,364,y-1,23,WHITE,1);
  img(BADGE,306,y+46,156,31,WHITE,.91f);
  icon(DOT,248,y+46,15,GOLD,1);digits(g.gold,282,y+46,15,GOLD);
  icon(SNOW,322,y+46,19,0x71ffff,1);digits(g.gems,354,y+46,15,WHITE);
  if(g.combo>0){
   img(BADGE,65,y+48,107,32,WHITE,.94f);label(STREAK,37,y+48,15,WHITE);
   label(N10,65,y+48,14,GOLD);digits(g.combo,89,y+48,18,GOLD);
   if(g.combo>=3)icon(symbols[g.hero],135,y+48,26,LIGHT[g.hero],1);
  }
  if(g.banner>0){img(BADGE,200,g.h*.246f,239,54,WHITE,1);label(zones[sky],200,g.h*.246f,26,TOP[sky]);}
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
  tex(0,0,400,g.h,.5f,.5f,.5f,.5f,0x090731,.58f);
  img(CARD,200,mid,333,368,WHITE,1);
  label(pause?Art.PAUSE:g.high>g.previous?NEWBEST:OVER,200,mid-124,41,GOLD);
  label(FLOOR,131,mid-65,19,0x8bfafa);label(MAX,269,mid-65,19,0x8bfafa);
  digits(g.high,131,mid-26,38,WHITE);digits(g.longest,269,mid-26,38,WHITE);
  word("+"+g.gold+" altın    +"+g.gems+" elmas",200,mid+7,15,287,GOLD);
  action(mid+59,pause?RESUME:RETRY);label(MENU,200,mid+131,23,WHITE);
 }
 void build(Game g){
  n=0;boolean menu=g.state==Game.HOME;
  float h=g.h,base=g.base(),ph=base+g.cam-g.y;sky=menu?0:g.zone();
  float height=max(853.34f,h),off=(height-h)*(.5f+.44f*(float)sin(g.cam*.0009f));
  tex(0,-off,400,height,0,0,1,1,WHITE,1);solid=n;
  float deckY=h*.537f+3*(float)sin(g.t*2.2f);
  if(menu)deck(200,deckY,211,0,false,true,0,0);
  else{
   int first=max(0,(int)((g.cam+base-h-30)/GAP));
   for(int k=first;k<g.next;k++){
    float yy=base+(g.cam-k*GAP);if(yy< -48)break;
    float delta=g.y-k*GAP;
    if(g.pickup[k&63]!=0)treasure(g.px[k&63],yy-23+2*(float)sin(k+g.t*4),g.pickup[k&63]==2,.92f*(float)sin(k+g.t*3));
    deck(g.px[k&63],yy,g.pw[k&63],k/ZONE%6,k!=0&&k%ZONE==0,false,delta>=0&&delta<220?g.x-g.px[k&63]:999,delta);
   }
  }
  heroStart=n;
  if(menu)hero(g,200,deckY-4-g.bob*35,min(3.12f,h*.00385f),true);
  else hero(g,g.x,ph-1,1,false);
  overlay=n;int id=g.hero;
  for(int j=0;j<((g.eco||g.light)?9:21);j++){
   float x=(j*163+22)%400,y=(j*127+g.cam*.29f+g.t*13)%h;
   if(!menu||abs(x-200)>83)icon(SPARK,x,y,6+j%7,WHITE,.44f+.34f*(float)sin(g.t*3+j));
  }
  if(menu){
   for(int j=0;j<8;j++){
    float a=g.t*1.35f+j*.7854f,x=200+100*(float)cos(a),y=deckY-67+85*(float)sin(a);
    if(abs(x-200)<72&&y<deckY-10)continue;
    icon(GLOW,x,y,53,LIGHT[id],.73f);icon(symbols[id],x,y,13+j%3*4,LIGHT[id],1);
   }
   home(g);
  }else{
   for(int i=0;i<POOL;i++)if(g.life[i]>0){
    float x=g.ex[i],y=base+(g.cam-g.ey[i]),a=min(1,g.life[i]*4);
    if(g.type[i]==0)icon(DOT,x,y,7*a,WHITE,a);
    else{
     float z=(g.type[i]==2?22:16)*a;
     if(!g.eco&&!g.light)icon(GLOW,x,y,z*2.7f,LIGHT[id],a*.75f);
     icon(symbols[id],x,y,z+2,NAVY,a*.4f);icon(symbols[id],x,y,z,(i%3==1)?WHITE:LIGHT[id],a);
    }
   }
   if(g.state==Game.PLAY)hud(g);else dialog(g);
  }
 }
}
