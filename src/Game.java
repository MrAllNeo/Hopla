package tr.hopla.summit;
import static java.lang.Math.*;
class Game {
 final Profile profile=new Profile();
 final int[] save=profile.v;
 final int[] pickup=new int[64];
 int gold,gems,loot,mapSeed;
 boolean recordPaid;
 void earn(int amount,int jewels){
  profile.add(amount,jewels);gold+=amount;gems+=jewels;dirty=true;
 }
 void collect(int floor){
  int i=floor&63;
  if(floor<1||floor>=next||pickup[i]==0||abs(px[i]-x)>22||abs(y-floor*GAP)>29)return;
  boolean jewel=pickup[i]==2;
  pickup[i]=0;loot++;save[Profile.LOOT]++;earn(jewel?0:4,jewel?1:0);sfx=5;
  for(int j=0;j<4;j++)puff(x,y+15,0,60*j-90,115,.28f);
 }
 void advance(int k,int delta){
  int amount=delta+Profile.bonus(combo)+(k/100-high/100)*200;
  if(k>save[Profile.TOP]&&!recordPaid){amount+=100;recordPaid=true;}
  save[Profile.TOP]=max(save[Profile.TOP],k);save[Profile.TOTAL]+=delta;
  save[Profile.STREAK]=max(save[Profile.STREAK],combo);
  earn(amount,0);
 }

 static final int HOME=0,PLAY=1,END=2,PAUSE=3,GAP=88,ZONE=16,POOL=48;
 static final float STEP=1f/120;
 static final int[] MAIN={0xff791e,0xff83b2,0x6ddcff,0xffcd18,0xf4f2fb,0xb878ff,0x4682ff,0x444889,0x7ae157,0xff5644};
 static final int[] LIGHT={0xffd328,0xffa1da,0x83ffff,0xfff946,0x62ffac,0xf88dff,0xffde60,0xafa2ff,0xffaedf,0x58edff};
 static final int[] TRIM={0x12ebdc,0xff4e93,0x4587fe,0x2e2b54,0x192139,0x7336dc,0xff633f,0x9873fb,0x098f78,0x44c8ff};
 final float[] px=new float[64],pw=new float[64],ex=new float[POOL],ey=new float[POOL],evx=new float[POOL],evy=new float[POOL],life=new float[POOL];
 final int[] type=new int[POOL];
 float h=800,x,y,vx,vy,cam,age,t,bob,wait,boost,trail,coyote,buffer,pose,banner,tilt,cut,foot;
 int state,hero,best,previous,high,level,next,combo,longest,face=1,dir,seed=623872,particle,sfx=-1,attempt;
 boolean grounded,held,started,eco,light,mute,dirty,flip;
 float top(){return 36+cut;}
 float base(){return h-174-foot;}
 int zone(){return high/ZONE%6;}
 int rnd(int n){seed=seed*1664525+1013904223;return (seed>>>1)%n;}
 static float clamp(float a,float lo,float hi){return min(hi,max(lo,a));}
 void platforms(){
  int need=(int)((cam+h)/GAP)+6;
  while(next<=need){
   int i=next++&63,k=next-1;
   float w=k==0?398:k%ZONE==0?261:max(103,167-k*.58f)+rnd(27);
   float c=k==1?152:k==2?252:k==3?313:200;
   if(k>3){
    float prev=px[(i+63)&63];int d=prev<143?1:prev>257?-1:rnd(2)*2-1;
    c=clamp(prev+d*(74+rnd(83)),6+w/2,394-w/2);
   }
   px[i]=c;pw[i]=w;
   int hash=((k*1103515245+mapSeed)>>>9)%101;
   pickup[i]=k==0?0:hash<4?2:hash<48?1:0;
  }
 }
 void clear(){dir=0;held=false;buffer=0;}
 void start(){
  clear();attempt++;seed=628417+7919*attempt;
  mapSeed=seed;gold=gems=loot=0;recordPaid=false;
  for(int i=0;i<POOL;i++)life[i]=0;
  high=level=combo=longest=next=0;x=200;face=1;
  age=y=vx=vy=cam=wait=boost=trail=pose=banner=coyote=tilt=0;
  previous=best;grounded=true;started=flip=false;state=PLAY;platforms();sfx=5;
 }
 void pause(){if(state==PLAY){state=PAUSE;clear();}}
 void back(){if(state==PLAY)pause();else if(state==PAUSE)state=PLAY;else state=HOME;}
 float playY(){return .845f*h-foot*.48f;}
 void click(float a,float b){
  if(state==HOME){
   if(abs(b-top())<31&&a>276){if(a>340)mute=!mute;else eco=!eco;dirty=true;sfx=5;}
   else if(abs(b-h*.438f)<58&&(a<105||a>295)){hero=(hero+(a<105?9:1))%10;sfx=5;dirty=true;bob=.3f;}
   else if(abs(b-playY())<44&&abs(a-200)<140)start();
  }else if(state==PLAY){if(a>335&&abs(b-top())<34)pause();}
  else if(abs(a-200)<140){
   if(abs(b-h*.5f-59)<40){if(state==PAUSE){clear();state=PLAY;sfx=5;}else start();}
   else if(abs(b-h*.5f-131)<32){state=HOME;clear();sfx=5;}
  }
 }
 void puff(float a,float b,int k,float speed,float up,float duration){
  int i=particle++%POOL;ex[i]=a;ey[i]=b;evx[i]=speed;evy[i]=up;life[i]=duration;type[i]=k;
 }
 void burst(boolean hot){
  int n=hot?18:6;if(eco||light)n/=2;
  for(int j=0;j<n;j++)puff(x,y+7,hot?1:0,rnd(310)-155,rnd(186)+20,hot?.52f:.24f);
 }
 void tick(){
  final float d=STEP;t+=d;bob=max(0,bob-d);
  if(state!=PLAY)return;
  age+=d;pose=max(0,pose-d);banner=max(0,banner-d);
  if(dir!=0){vx=clamp(vx+dir*(grounded?1760:1290)*d,-352,352);face=dir;}
  else vx*=grounded?.853f:.971f;
  if(grounded){wait+=d;coyote=.095f;if(wait>.64f)combo=0;}else coyote-=d;
  if((held||buffer>0)&&coyote>0){
   float k=min(1,abs(vx)/305);boost=120+143*k*k+min(48,combo*8);
   vy=(float)sqrt(3200*boost);flip=boost>=186;coyote=buffer=0;grounded=false;started=true;wait=0;sfx=0;burst(false);
  }
  buffer-=d;x+=vx*d;
  if(x<17||x>383){x=clamp(x,17,383);vx=-vx*.90f;face=vx>0?1:-1;}
  if(grounded&&abs(x-px[level&63])>pw[level&63]*.5f+8){grounded=false;vy=0;}
  if(!grounded){
   float old=y;vy-=1600*d;y+=vy*d;
   if(flip)tilt=clamp(1-vy/(float)sqrt(3200*boost),0,1)*6.2831853f*face;
   if(vy<=0){
    int k=(int)floor(old/GAP);
    if(k>=0&&y<=k*GAP&&k<next&&abs(x-px[k&63])<=pw[k&63]*.5f+8){
     grounded=true;tilt=0;pose=.14f;y=k*GAP;vy=0;wait=0;
     int delta=k-high;combo=delta>0?combo+1:0;longest=max(longest,combo);level=k;sfx=1;
     if(delta>0){
      if(k/ZONE!=high/ZONE){banner=1.45f;sfx=4;}else if(combo>=3)sfx=2;
      advance(k,delta);high=k;if(high>best){best=high;dirty=true;}
     }
     burst(combo>=3);
    }
   }
  }
  collect(Math.round(y/GAP));
  if(combo>=3&&!grounded){
   trail-=d;if(trail<=0){puff(x-face*9,y+20,2,rnd(50)-25,rnd(45)-20,.36f);trail=(eco||light)?.055f:.026f;}
  }
  for(int i=0;i<POOL;i++)if(life[i]>0){life[i]-=d;ex[i]+=evx[i]*d;ey[i]+=evy[i]*d;evy[i]-=d*(type[i]==2?30:460);}
  float goal=max(high*GAP-62,y-h*.20f);
  if(high>=3)cam+=min(128,26+high*.59f)*d;
  cam+=max(0,goal-cam)*.082f;platforms();
  if(y<cam-108){state=END;clear();sfx=3;dirty=true;}
 }
}
