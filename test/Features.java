package tr.hopla.summit;
import static tr.hopla.summit.Sim.check;
class Features {
 public static void main(String[] args){
  Game g=new Game();g.start();g.combo=5;g.advance(1,1);check(g.gold==106);
  g.high=1;g.combo=6;g.advance(2,1);check(g.gold==107);
  g.pickup[1]=2;g.x=g.px[1];g.y=88;g.collect(1);g.collect(1);check(g.gems==1);
  Profile p=new Profile();p.load(g.profile.encode());check(p.v[0]==107&&p.v[1]==1);
  System.out.println("Ekonomi ve kayıt tamam");
 }
}
