package tr.hopla.summit;
import static tr.hopla.summit.Sim.check;
import java.util.HashSet;

final class TrickTest {
 public static void main(String[] args){
  Scene s=new Scene();
  int jumps=0,max=0;
  for(int light=0;light<2;light++)for(int hero=0;hero<15;hero++){
   HashSet<Integer> variants=new HashSet<>();
   for(int item=1;item<=19;item++){
    Game g=new Game();g.hero=hero;g.eco=light==1;g.state=Game.SHOP;
    Wardrobe w=g.shop;w.cat=7;w.index=item;
    g.t=.61f;g.h=hero%2==0?605:1020;
    s.build(g);check(s.trick.alpha>0&&s.trick.item==item&&s.trick.lift>0);
    if(item<16)g.save[w.money()]=w.cost();
    else if(item==18)g.save[Profile.XP+hero]=80*240;
    else g.save[w.key()]=1;
    w.buy(g);check(w.owned(g)&&w.equipped(g)&&g.save[w.money()]==0);
    String saved=g.profile.encode();g=new Game();g.hero=hero;g.eco=light==1;g.profile.load(saved);
    g.start();check(g.gear(7)==item);
    g.held=true;g.tick();g.held=false;check(g.flip);
    int samples=0;
    for(int i=0;i<105&&!g.grounded;i++){
     if(i==9)g.face=-1;
     if(i%4==0){
      s.build(g);check(s.trick.direction==1&&s.trick.item==item&&s.n<s.data.length);
      max=Math.max(max,s.n/6);
      if(g.airPhase<1.3f){
       check(s.trick.alpha>.5f);s.n=0;s.trick.draw(s,g);check(s.n>=100);
       int hash=1;
       for(int j=0;j<s.n;j++){
        if(j%6!=3)check(Float.isFinite(s.data[j]));
        hash=31*hash+Float.floatToRawIntBits(s.data[j]);
       }
       if(i==12)check(variants.add(hash));
       samples++;
      }
     }
     g.tick();
    }
    check(g.grounded&&g.high==1&&g.combo==1&&samples>=10);
    s.build(g);check(s.trick.alpha==0);jumps++;
   }
   check(variants.size()==19);
  }
  System.out.println(jumps+" jumps: 15 heroes x 19 distinct trick effects x 2 quality settings, preview, equip, reload, turn and landing OK, peak "+max);
 }
}
