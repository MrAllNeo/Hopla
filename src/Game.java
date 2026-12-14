package tr.hopla.summit;
import static java.lang.Math.*;
class Game {
 static final int SHOP=4,TRAVEL=5,TASKS=6,SCORES=7;
 int levelOf(int id){return Math.min(100,1+save[Profile.XP+id]/240);}
 int runXP;
 float flash;
 boolean form(){return (state==PLAY&&combo>=75)||levelOf(showHero())>=100;}
 int effect(){return state==PLAY?combo:0;}
 final Guardian guard=new Guardian();
 boolean web,busy;
 int net;
 String[] board;
 String info="Sunucu seçilmedi";
 final Goals goals=new Goals();
 final Route route=new Route();
 String reason="";
 void finish(String message){
  if(state!=PLAY)return;
  save[Profile.RUNS]++;reason=message;state=END;clear();sfx=3;dirty=true;
 }
 final Wardrobe shop=new Wardrobe();
 int showHero(){return state==SHOP&&shop.cat==8?shop.index+9:hero;}
 int gear(int cat){return shop.preview(this,cat);}
 float pos(float u){return top()+(h-foot-top()-16)*u;}
 void navigate(int tab){if(tab==2||tab==4){route.view=save[Profile.TOWER];route.selected=save[Profile.MODE];}state=tab==0?HOME:tab+3;clear();sfx=5;}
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
  pickup[i]=0;loot++;save[Profile.LOOT]++;save[Goals.WEEKLY+1]++;earn(jewel?0:4,jewel?1:0);sfx=5;route.record(this);
  for(int j=0;j<4;j++)puff(x,y+15,0,60*j-90,115,.28f);
 }
 void advance(int k,int delta){
  int amount=delta+Profile.bonus(combo)+(k/100-high/100)*200;
  if(k>save[Profile.TOP]&&!recordPaid){amount+=100;recordPaid=true;}
  save[Profile.TOP]=max(save[Profile.TOP],k);save[Profile.TOTAL]+=delta;
  save[Profile.STREAK]=max(save[Profile.STREAK],combo);
  goals.climbed(this,delta);
  int xp=delta*10+Math.min(10,combo);
  runXP+=xp;
  int oldLevel=levelOf(hero);
  save[Profile.XP+hero]=min(23760,save[Profile.XP+hero]+xp);
  if(oldLevel<90&&levelOf(hero)>=90)earn(0,30);
  if(combo==100)flash=1.2f;
  earn(amount,0);
 }

 static final int HOME=0,PLAY=1,END=2,PAUSE=3,GAP=88,ZONE=16,POOL=48;
 static final float STEP=1f/120;
 static final int[] MAIN={0xff791e,0xff83b2,0x6ddcff,0xffcd18,0xf4f2fb,0xb878ff,0x4682ff,0x444889,0x7ae157,0xff5644,0xc82e34,0x473977,0xf1f2ff,0x932b61,0x5572a8};
 static final int[] LIGHT={0xffd328,0xffa1da,0x83ffff,0xfff946,0x62ffac,0xf88dff,0xffde60,0xafa2ff,0xffaedf,0x58edff,0xffb432,0xab83ff,0x44ffff,0xf54c81,0xffda38};
 static final int[] TRIM={0x12ebdc,0xff4e93,0x4587fe,0x2e2b54,0x192139,0x7336dc,0xff633f,0x9873fb,0x098f78,0x44c8ff,0xffba32,0xf33677,0x3756cc,0x231931,0xcddfff};
 final float[] px=new float[64],pw=new float[64],ex=new float[POOL],ey=new float[POOL],evx=new float[POOL],evy=new float[POOL],life=new float[POOL];
 final int[] type=new int[POOL];
 float h=800,x,y,vx,vy,cam,age,t,bob,wait,boost,trail,coyote,buffer,pose,banner,tilt,cut,foot;
 int state,hero,best,previous,high,level,next,combo,longest,face=1,dir,seed=623872,particle,sfx=-1,attempt;
 boolean grounded,held,started,eco,light,mute,dirty,flip;
 float top(){return 36+cut;}
 float base(){return h-174-foot;}
 int zone(){return route.sky(high);}
 int launchFace=1;
 float launchSpeed,airPhase;
 int layout;
 int tile(int n){layout=layout*1664525+1013904223;return (layout>>>1)%n;}
 int rnd(int n){seed=seed*1664525+1013904223;return (seed>>>1)%n;}
 static float clamp(float a,float lo,float hi){return min(hi,max(lo,a));}
 void platforms(){
  int need=(int)((cam+h)/GAP)+6;
  while(next<=need){
   int i=next++&63,k=next-1;
   float w=k==0?398:k%ZONE==0?261:max(103,167-k*.58f)+tile(27);
   float c=k==1?152:k==2?252:k==3?313:200;
   if(k>3){
    float prev=px[(i+63)&63];int d=prev<143?1:prev>257?-1:tile(2)*2-1;
    c=clamp(prev+d*(74+tile(83)),6+w/2,394-w/2);
   }
   px[i]=c;pw[i]=w;
   int hash=((k*1103515245+mapSeed)>>>9)%101;
   pickup[i]=k==0?0:hash<4?2:(hash<48||route.mode==4)?1:0;
  }
 }
 void clear(){dir=0;held=false;buffer=0;}
 void start(){
  clear();attempt++;seed=628417+7919*attempt;
  reason="";goals.reset(this);guard.reset();route.init(this);runXP=0;flash=0;layout=mapSeed=seed;gold=gems=loot=0;recordPaid=false;
  for(int i=0;i<POOL;i++)life[i]=0;
  high=level=combo=longest=next=0;x=200;face=1;
  age=y=vx=vy=cam=wait=boost=trail=pose=banner=coyote=tilt=0;
  airPhase=launchSpeed=0;launchFace=1;
  previous=best;grounded=true;started=flip=false;state=PLAY;platforms();sfx=5;
 }
 void pause(){if(state==PLAY){state=PAUSE;clear();}}
 void back(){if(state==PLAY)pause();else if(state==PAUSE)state=PLAY;else state=HOME;}
 float playY(){return pos(.766f);}
 void click(float a,float b){
  float u=(b-top())/(h-foot-top()-16);
  if(state==HOME||state>=SHOP){
   if(abs(b-top())<26&&a>276){if(a>340)mute=!mute;else eco=!eco;dirty=true;sfx=5;return;}
   if(u>.897f){navigate(min(4,(int)(a/80)));return;}
   if(state==SHOP){shop.click(this,a,u);return;}
   if(state==TASKS)goals.click(this,a,u);
   if(state==SCORES){
    if(u<.155f)web=a>200;
    else if(web&&u>.707f&&u<.851f&&!busy)net=a<133?3:a<267?1:2;
    else if(!web&&u<.3f)route.view=(route.view+(a<200?9:1))%10;
   }
   if(state==TRAVEL){route.choose(this,a,u);return;}
   if(state>=TRAVEL)return;
  }
  if(state==HOME){
   if(abs(b-top())<31&&a>276){if(a>340)mute=!mute;else eco=!eco;dirty=true;sfx=5;}
   else if(abs(b-pos(.36f))<h*.13f&&(a<105||a>295)){do{hero=(hero+(a<105?14:1))%15;}while(hero>=10&&save[Profile.OWN+128+hero-9]==0);sfx=5;dirty=true;bob=.3f;}
   else if(abs(u-.655f)<.048f)navigate(2);
   else if(u>.825f&&u<.886f&&save[2]>0){goals.page=goals.suggestedPage(this);navigate(3);}
   else if(abs(b-playY())<min(44,h*.058f)&&abs(a-200)<140)start();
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
  final float d=STEP;t+=d;goals.seconds=max(0,goals.seconds-d);bob=max(0,bob-d);
  if(state!=PLAY)return;
  route.update(this);guard.tick(this);if(state!=PLAY)return;
  flash=max(0,flash-d);age+=d;pose=max(0,pose-d);banner=max(0,banner-d);
  if(dir!=0){vx=clamp(vx+dir*(grounded?1760:1290)*d,-352,352);face=dir;}
  else vx*=grounded?(route.map==2?.991f:.853f):.971f;
  if(grounded){wait+=d;coyote=.095f;if(wait>.64f)combo=0;}else coyote-=d;
  if((held||buffer>0)&&coyote>0){
   float k=min(1,abs(vx)/305);boost=120+143*k*k+min(48,combo*8);
   if(route.map==9&&level%ZONE==0)boost+=70;
   vy=(float)sqrt(2*route.gravity()*boost);launchSpeed=vy;launchFace=face;airPhase=0;flip=boost>=186||combo>=30||gear(7)>0;coyote=buffer=0;grounded=false;started=true;wait=0;sfx=0;burst(false);if(gear(3)>0)for(int j=0;j<6;j++)puff(x,y,3,j*48-120,150,.35f);
  }
  buffer-=d;x+=vx*d;
  if(x<17||x>383){x=clamp(x,17,383);vx=-vx*.90f;face=vx>0?1:-1;}
  if(grounded&&abs(x-px[level&63])>pw[level&63]*.5f+8){grounded=false;vy=0;}
  if(!grounded){
   float old=y;vy-=route.gravity()*d;y+=vy*d;
   if(flip){
    airPhase=1-vy/launchSpeed;
    tilt=clamp(airPhase,0,1)*Trick.TAU*launchFace;
   }
   if(vy<=0){
    int k=(int)floor(old/GAP);
    if(k>=0&&y<=k*GAP&&k<next&&abs(x-px[k&63])<=pw[k&63]*.5f+8){
     grounded=true;tilt=0;flip=false;pose=.14f;y=k*GAP;vy=0;wait=0;
     int delta=k-high;if(route.mode==3&&delta<=0){finish("Seri bozuldu");return;}combo=delta>0?combo+1:0;longest=max(longest,combo);level=k;sfx=1;
     if(delta>0){
      if(k/ZONE!=high/ZONE){banner=1.45f;sfx=4;}else if(combo>=3)sfx=2;
      advance(k,delta);high=k;route.record(this);guard.cross(this);
     }
     burst(combo>=3);if(gear(5)>0)for(int j=0;j<8;j++)puff(x,y,4,j*45-157,110,.34f);
    }
   }
  }
  collect(Math.round(y/GAP));
  if(combo>=5&&grounded&&((int)(age*120)%10==0))puff(x,y,1,55*face,120,.24f);
  if((combo>=3||gear(4)>0)&&!grounded){
   trail-=d;if(trail<=0){puff(x-face*9,y+20,2,rnd(50)-25,rnd(45)-20,.36f);trail=(eco||light)?.055f:combo>=10?.018f:.035f;}
  }
  for(int i=0;i<POOL;i++)if(life[i]>0){life[i]-=d;ex[i]+=evx[i]*d;ey[i]+=evy[i]*d;evy[i]-=d*(type[i]==2?30:460);}
  float goal=max(high*GAP-62,y-h*.20f);
  if(high>=3)cam+=min(128,26+high*.59f)*d;
  cam+=max(0,goal-cam)*.082f;platforms();
  if(y<cam-108)finish("Düştün");
 }
}
