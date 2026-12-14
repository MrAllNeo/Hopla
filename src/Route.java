package tr.hopla.summit;
import static java.lang.Math.*;
import static tr.hopla.summit.Profile.*;
class Route {
 static final String[] names={"Gök Adalar","Sakura","Buzul","Siber","Cehennem","Uzay","Antik Mısır","Su Altı","Karanlık Şato","Tanrılar"};
 static final String[] hint={"16 katta bir tema değişir","Kiraz yaprakları ve bahar rüzgârı","Buz üzerinde daha uzun kayarsın","Hologramlar boyut değiştirir","Lav çizgisinden uzak dur","Zayıf yer çekimiyle süzül","Yan rüzgâra karşı yön ver","Su akıntısı düşüşü yavaşlatır","Şimşek çakınca etraf aydınlanır","Altın basamaklar güç verir"};
 static final String[] modes={"Klasik","Macera","Zamana karşı","Hardcore","Altın avı","Kaçış","Günlük parkur"};
 static final String[] rules={"Sınırsız tırmanış","Her 100 katta bir muhafız","60 saniyede en yükseğe çık","Daha yükseğe inemezsen tur biter","60 saniyede en çok hazineyi topla","Yükselen lavdan kaç","Herkes için aynı günlük rota"};
 int map,mode,view,selected;
 float lava,clock;
 int day,stage;
 int price(){return view*180+80;}
 boolean unlocked(Game g){return view==0||g.save[MAP+view]>0;}
 boolean timed(){return mode==2||mode==4;}
 boolean hot(){return map==4||mode==5;}
 int sky(int floor){return map==0?(floor/Game.ZONE)%6:map;}
 float gravity(){return map==5?1180:map==7?1330:1600;}
 int points(Game g){return mode==4?g.loot:g.high;}
 int key(){return RECORD+mode*10+map;}
 void init(Game g){
  map=g.save[TOWER];mode=g.save[MODE];lava=-83;clock=0;stage=0;
  if(mode==6){
   g.seed=day*74321+2007;
   if(g.save[330]!=day){g.save[330]=day;g.save[key()]=0;g.dirty=true;}
  }
  g.best=g.save[key()];
 }
 void choose(Game g,float x,float u){
  int d=x<200?-1:1;
  if(u<.24f){selected=(selected+d+7)%7;if(selected==6)view=0;}
  else if(u<.68f&&selected!=6)view=(view+d+10)%10;
  else if(u>.72f&&u<.86f){
   if(!unlocked(g)){
    if(g.save[GOLD]<price())return;
    g.save[GOLD]-=price();g.save[MAP+view]=1;
   }
   mode=g.save[MODE]=selected;map=g.save[TOWER]=view;
   g.best=g.save[key()];g.state=Game.HOME;g.dirty=true;g.sfx=4;
  }
 }
 void update(Game g){
  if(!g.started)return;
  clock+=Game.STEP;
  if(timed()&&clock>=60){g.finish("Süre doldu");return;}
  if(hot()){
   lava=max(lava+(mode==5?min(186,64+clock*1.8f):48)*Game.STEP,g.cam-81);
   if(g.y<lava){g.finish("Lava düştün");return;}
  }
  if(map==1||map==6)g.vx+=(float)sin(clock*2)*(map==6?280:85)*Game.STEP;
  if(map==3)for(int i=0;i<64;i++)if(i%4==1)g.pw[i]=149+30*(float)sin(g.age*2+i);
 }
 void record(Game g){
  int score=points(g);
  if(score>g.save[key()]){g.save[key()]=score;g.best=score;g.dirty=true;}
  if(g.high>=50&&g.save[250+map]==0){
   g.save[250+map]=1;g.earn(150,5);g.save[363+(map%8)*4]=1;g.sfx=4;
  }
 }
}
