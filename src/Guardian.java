package tr.hopla.summit;
import static java.lang.Math.*;
/** Survive twelve floors. Hazards telegraph before checking the player's position. */
final class Guardian {
 static final String[] names={"Fırtına","Kor Dev","Yarasa","Kum Ruhu","Alev Kuşu","Hayalet","Ay Devi","Buz Pençe"};
 int base,kind,lives;
 float cycle,target,impact,won;
 boolean active;
 void reset(){base=0;active=false;won=impact=cycle=0;}
 void cross(Game g){
  if(g.route.mode!=1)return;
  int mark=g.high/100*100;
  if(mark>base){
   active=true;base=mark;kind=(mark/100-1+g.route.map)%8;
   lives=3;cycle=0;impact=0;target=g.x;g.sfx=4;
  }
  if(active&&g.high>=base+12){
   active=false;won=2;g.save[Profile.BOSS]++;g.save[Goals.WEEKLY+3]++;g.save[361+4*kind]=1;
   g.earn(240,8);g.sfx=4;g.burst(true);
  }
 }
 float lane(){return kind%4==2?400-target:target;}
 boolean danger(float x){
  switch(kind%4){
   case 1:return Math.abs(x-200)>132;
   case 3:return Math.abs(x-200)<69;
   default:return Math.abs(x-lane())<48;
  }
 }
 void tick(Game g){
  won=max(0,won-Game.STEP);impact=max(0,impact-Game.STEP);
  if(!active)return;
  cycle+=Game.STEP;
  if(cycle>1.28f){
   if(danger(g.x)){
    lives--;impact=.28f;g.combo=0;g.sfx=3;
    if(lives<=0){g.finish("Muhafız kazandı");active=false;}
   }
   cycle=-.94f;target=g.x;
  }
  if(cycle<0)target=g.x;
 }
 void model(Scene m,Game g){
  float center=200+74*(float)sin(g.age*1.4);
  m.space(center,g.top()+148,1.28f,.26f*(float)sin(g.age*3),0,1);
  int color=Wardrobe.color[kind+5],dark=0x24154c;
  for(int s=-1;s<=1;s+=2){
   m.box(32*s,33,0,18,37+kind,12,4,color,-s*.7f);
   m.box(45*s,12,0,24,19,21,6,dark,s*.4f);
   m.box(45*s,12,11,12,11,5,4,color);
   m.box(19*s,43,3,8,23,10,3,0xffbd33,s*.38f);
  }
  m.box(0,21,0,55,40,26,10,dark);
  m.box(0,25,12,49,30,10,7,color);
  m.box(0,22,17,41,20,5,6,0x291650);
  for(int s=-1;s<=1;s+=2)m.box(s*10,24,21,12,6,3,2,cycle>.8f?0xff3844:0xffff69,s*.38f);
  m.box(0,40,17,12,12,7,2,0xffdd51,g.age*2);
 }
 void draw(Scene m,Game g){
  if(won>0){m.panel(200,g.pos(.235f),308,52,Mesh.WHITE);m.word("Muhafız yenildi!  +240  +8",200,g.pos(.235f),18,266,Scene.GOLD);}
  if(!active)return;
  if(cycle>0){
   float a=.14f+cycle*.18f;
   if(kind%4==1){strip(m,0,68,a,g);strip(m,332,68,a,g);}
   else if(kind%4==3)strip(m,131,138,a,g);
   else strip(m,lane()-48,96,a,g);
  }
  if(impact>0)m.tex(0,0,400,g.h,Mesh.DOT_U,Mesh.DOT_V,Mesh.DOT_U,Mesh.DOT_V,0xff2244,impact);
  m.panel(200,g.top()+174,254,33,Mesh.WHITE);
  m.word(names[kind],149,g.top()+174,15,120,Scene.GOLD);
  m.digits(base+12-g.high,220,g.top()+174,15,Mesh.WHITE);
  for(int i=0;i<3;i++)m.icon(Art.HEART,251+i*21,g.top()+174,17,i<lives?0xff638a:0x69537d,1);
 }
 void strip(Scene m,float x,float width,float a,Game g){
  m.tex(x,0,width,g.h,Mesh.DOT_U,Mesh.DOT_V,Mesh.DOT_U,Mesh.DOT_V,0xff1849,a);
  m.img(Art.TRACK,x+width*.5f,g.h*.42f,width*cycle/1.28f,6,0xff3454,1);
  m.icon(Art.BOLT,x+width*.5f,g.h*.42f-30,30,0xffee81,1);
 }
}
