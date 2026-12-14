package tr.hopla.summit;
import static tr.hopla.summit.Sim.check;
class QA {
 public static void main(String[] args){
  Scene scene=new Scene();
  Game g=new Game();g.navigate(2);g.route.selected=1;g.save[270]=82;
  g.click(200,g.pos(.788f));check(g.state==Game.HOME&&g.best==82);
  g.save[2]=g.save[3]=11;check(g.goals.closest(g)==0);
  g.click(200,g.pos(.85f));check(g.state==Game.TASKS&&g.goals.page==2);
  g.start();g.save[220]=89*240-1;g.advance(2,2);g.advance(3,1);check(g.gems==30);
  int max=0,frames=0;
  for(int hero=0;hero<15;hero++)for(int map=0;map<10;map++){
   g=new Game();g.h=1020;g.hero=hero;g.save[9]=1;g.save[10]=map;
   g.start();g.high=100;g.cam=8750;g.y=8800;g.platforms();g.guard.cross(g);g.guard.cycle=1;
   g.route.lava=g.cam-30;g.combo=100;g.flash=1;g.banner=1;g.flip=true;g.grounded=false;g.airPhase=.42f;
   java.util.Arrays.fill(g.pickup,1);
   for(int i=0;i<Game.POOL;i++)g.puff(g.x,g.y,1,40,120,.5f);
   for(int item=0;item<20;item++){
    for(int slot=0;slot<8;slot++)g.save[Profile.EQUIP+slot]=item;
    g.tilt=item*.3f;
    for(int state:new int[]{Game.PLAY,Game.PAUSE}){
     g.state=state;scene.build(g);frames++;max=Math.max(max,scene.n/6);check(scene.n<scene.data.length);
    }
   }
  }
  System.out.println("15 heroes, 10 towers, 20 styles, guardian + full effects | "+frames+" scenes | peak "+max+"/"+scene.data.length/6+" vertices");
 }
}
