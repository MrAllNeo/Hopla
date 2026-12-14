package tr.hopla.summit;
import java.util.Arrays;
import static java.lang.Math.*;
public final class Sim {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static int controller(Game g){
  float dx=g.px[(g.level+1)&63]-g.x;
  float v=min(302,abs(dx)*6)*(dx>0?1:-1);
  return abs(v-g.vx)<12?0:v>g.vx?1:-1;
 }
 public static void main(String[] args){
  Scene sc=new Scene();int peak=0,high=0,total=0,passes=0,screens=0;
  for(int i=0;i<100;i++){
   Game g=new Game();g.hero=i%10;g.attempt=i;g.h=new float[]{605,711,800,888,1020}[i%5];
   g.eco=i%2==0;g.click(200,g.playY());check(g.state==1);g.held=true;
   for(int j=0;j<28000;j++){
    if(j%4==0)g.dir=controller(g);g.tick();
    if(g.state==2)break;
    if(j%159==0){sc.build(g);peak=max(peak,sc.n/6);}
    if(g.high>=180)break;
   }
   total+=g.high;high=max(high,g.high);
  }
  System.out.println("100 climbs | floors="+total+" peak="+high+" maxVertices="+peak);
  Game g=new Game();
  for(int j=0;j<10;j++){g.click(350,350);check(g.hero==(j+1)%10);sc.build(g);}
  g.start();g.pause();g.tick();check(g.state==3&&g.age==0);
  g.click(200,459);check(g.state==1);
  g.held=true;for(int i=0;i<83;i++)g.tick();check(g.high==1);
  g.held=false;for(int i=0;i<200;i++)g.tick();check(g.combo==0);
  g.start();g.vx=325;g.dir=1;g.held=true;g.tick();check(g.boost>260);
  g.held=false;g.dir=0;g.high=4;g.y=352;g.level=4;g.grounded=true;g.x=g.px[4];g.vx=g.vy=0;
  for(int i=0;i<3000;i++)g.tick();check(g.state==2);
  g.click(200,g.h*.5f+59);check(g.state==1&&g.high==0);
  for(int i=0;i<100000;i++){
   g.cam=i*88;g.platforms();check(abs(g.px[i&63]-g.px[(i+1)&63])<158);check(g.pw[i&63]>=103);
  }
  System.out.println("menu, pause, jump, timeout, fall, retry, 100000 platform pairs OK");
  for(int hero=0;hero<10;hero++)for(int height:new int[]{605,667,711,800,866,888,912,1020}){
   g=new Game();g.hero=hero;g.h=height;g.click(200,g.playY());g.held=true;
   boolean active=false;
   for(int k=0;k<18000&&g.high<96;k++){
    if(k%4==0)g.dir=controller(g);g.tick();
    if(g.combo>=3&&g.life[0]>0)active=true;
   }
   check(active);
   if(g.high>=96)passes++;
   for(int t=0;t<6;t++)for(int phase=0;phase<8;phase++){
    g.cam=t*Game.ZONE*Game.GAP+phase*11;g.high=t*Game.ZONE;g.y=g.cam+95;g.combo=70;g.tilt=phase*.785f;
    for(int i=0;i<Game.POOL;i++)g.puff(g.x,g.y,1,40,120,.5f);
    for(int state=0;state<4;state++){
     g.state=state;sc.build(g);peak=max(peak,sc.n/6);screens++;check(sc.n%18==0&&sc.n<sc.data.length);
     for(int j=0;j<sc.n;j+=6)check(Float.isFinite(sc.data[j])&&Float.isFinite(sc.data[j+1])&&abs(sc.data[j+2])<500);
    }
   }
  }
  System.out.printf("96 floors cleared on %d/80 runs | %d stress frames | peak %d/%d vertices%n",passes,screens,peak,sc.data.length/6);check(passes==80);
  int frames=6000;long[] times=new long[frames];g=new Game();
  for(int pass=0;pass<2;pass++){
   g.start();g.h=888;g.eco=pass==1;int maxTri=0;long sum=0;
   for(int j=-2000;j<frames;j++){
    if(g.state==2)g.start();g.held=true;long start=System.nanoTime();
    g.dir=controller(g);g.tick();g.tick();sc.build(g);
    if(j>=0){times[j]=System.nanoTime()-start;sum+=sc.n/18;maxTri=max(maxTri,sc.n/18);}
   }
   Arrays.sort(times);
   System.out.printf("eco=%s logic+mesh us p50=%.2f p95=%.2f p99=%.2f triangles avg=%d peak=%d%n",g.eco,times[3000]*.001,times[5700]*.001,times[5940]*.001,sum/frames,maxTri);
  }
 }
}
