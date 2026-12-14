package tr.hopla.summit;
import static tr.hopla.summit.Sim.check;
class Features {
 public static void main(String[] args){
  Game g=new Game();g.start();g.combo=5;g.advance(1,1);check(g.gold==106);
  g.high=1;g.combo=6;g.advance(2,1);check(g.gold==107);
  g.pickup[1]=2;g.x=g.px[1];g.y=88;g.collect(1);g.collect(1);check(g.gems==1);
  Profile p=new Profile();p.load(g.profile.encode());check(p.v[0]==107&&p.v[1]==1);
  g.shop.index=1;g.shop.buy(g);check(g.save[0]==47&&g.gear(0)==1);g.shop.buy(g);check(g.save[0]==47);g.shop.index=12;g.shop.buy(g);check(g.gear(0)==1);g.state=4;Scene scene=new Scene();for(int i=0;i<9;i++){g.shop.cat=i;g.shop.index=1;for(int j=0;j<16;j++){scene.build(g);g.shop.step(g,1);}}
  g=new Game();g.start();for(int i=1;i<=1200;i++){g.combo=i;g.advance(i,1);g.high=i;if(i==100)check(g.flash>0);if(i==75)check(g.form());}check(g.levelOf(0)==100&&g.levelOf(1)==1);g.combo=0;check(g.form());g.hero=1;check(!g.form());g.shop.index=18;g.save[0]=50000;g.shop.buy(g);check(g.gear(0)==0);
  for(int m=0;m<7;m++)for(int t=0;t<10;t++){g=new Game();g.save[9]=m;g.save[10]=t;g.start();g.held=true;for(int k=0;k<600;k++){if(k%4==0)g.dir=Sim.controller(g);g.tick();}scene.build(g);if(g.state==1&&g.route.timed()){g.route.clock=61;g.tick();check(g.state==2);}}
  g=new Game();g.save[9]=6;g.route.day=132;g.start();float target=g.px[7];g.start();check(target==g.px[7]);g.state=5;g.route.view=3;g.route.choose(g,200,.78f);check(g.state==5);g.save[0]=1000;g.route.choose(g,200,.78f);check(g.save[10]==3&&g.save[243]==1);
  g=new Game();g.save[9]=1;g.start();g.high=100;g.guard.cross(g);check(g.guard.active);g.guard.cycle=1.28f;g.guard.tick(g);check(g.guard.lives==2);scene.build(g);g.high=112;g.guard.cross(g);g.guard.cross(g);check(g.save[6]==1&&g.save[361]==1&&g.gems==8);
  g=new Game();g.route.day=20613;g.goals.reset(g);g.save[332]=300;g.save[333]=5;g.save[334]=7;g.goals.click(g,200,.75f);int bonus=g.save[0];g.goals.click(g,200,.75f);check(g.save[0]==bonus&&bonus>=300);g.route.day++;g.goals.reset(g);check(g.save[332]==0);g.save[3]=50;g.goals.page=2;g.goals.click(g,300,.253f);g.goals.click(g,300,.253f);check(g.save[360]==1&&g.save[0]==bonus+100);
  System.out.println("Ekonomi ve kayıt tamam");
 }
}
