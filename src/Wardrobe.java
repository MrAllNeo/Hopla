package tr.hopla.summit;
import static tr.hopla.summit.Profile.*;
final class Wardrobe {
 static final String[] heroes={"Kıvıl","Pof","Kutup","Volt","Bambu","Misket","Atlas","Luna","Filiz","Mercan","Ronin","Gölge","Vega","Drako","Şövalye"};
 static final String[] types={"Kostüm","Şapka","Kanat","Sıçrama","Hareket izi","İniş","Platform","Akrobasi","Karakter"};
 static final String[] names={"Orijinal","Günbatımı","Buz","Kiraz","Limon","Okyanus","Siber","Orman","Yakut","Gece","Altın","Galaksi","Alev","Gökkuşağı","Şafak","Kozmos","Zirve","Muhafız","Usta","Kule"};
 static final int[] color={0xffffff,0xff844c,0x93f5ff,0xff8bbe,0xe1ff4e,0x368dff,0x2affcc,0x4ce878,0xff306a,0x7148db,0xffcd29,0xdb7aff,0xff481a,0x59efff,0xffe597,0xff73db,0xffde51,0xd740ff,0x70faff,0xff8234};
 static final String[] ranks={"Sıradan","Sıradışı","Nadir","Destansı","Efsanevi","Mitolojik"};
 static final int[] rankColor={0xffffff,0x69ff95,0x75cfff,0xe6a5ff,0xffcf3f,0xff949c};
 static final String[] hats={"Taç","Kovboy","Miğfer","Kulaklık"},wings={"Melek","İblis","Ejder","Mekanik"},moves={"Takla","Vida","Çift takla","Salto"};
 int cat,index=1;boolean inventory;
 int key(){return index>=16?360+cat*4+index-16:OWN+cat*16+index;}
 int rank(){return cat==8?index:index>=13?5:(index-1)/3;}
 int cost(){return cat==8?index*240:index==0?0:index>=13?10+(index-13)*8:index*index*15+45;}
 int money(){return cat!=8&&index>=13?GEM:GOLD;}
 String name(){
  if(cat==8)return heroes[index+9];
  if(index==0)return names[0];
  int style=(index-1)%4;
  return names[index]+" "+(cat==1?hats[style]:cat==2?wings[style]:cat==7?moves[style]:types[cat]);
 }
 boolean owned(Game g){
  if(index==18)return g.levelOf(g.hero)>=(cat+1)*10;
  return index==0||g.save[key()]==1;
 }
 String unlock(){
  return index==16?"Başarım ödülü":index==17?"Muhafız ödülü":index==18?"Uzmanlık "+((cat+1)*10):"Kule ödülü";
 }
 int preview(Game g,int slot){if(g.state==Game.SHOP&&cat==slot)return index;
  int n=g.save[EQUIP+slot];
  return n==18&&g.levelOf(g.showHero())<(slot+1)*10?0:n;}
 boolean equipped(Game g){return cat==8?g.hero==9+index:g.save[EQUIP+cat]==index;}
 void step(Game g,int d){
  for(int j=0;j<20;j++){
   index=cat==8?(index-1+d+5)%5+1:(index+d+20)%20;
   if(!inventory||owned(g))break;
  }
 }
 String price(Game g){
  if(owned(g))return equipped(g)?"Seçili":"Kullan";
  if(index>=16)return unlock();
  if(inventory)return "Henüz alınmadı";
  int shortfall=cost()-g.save[money()];String unit=money()==GOLD?" altın":" elmas";
  return shortfall>0?shortfall+unit+" eksik":cost()+unit+" • Al ve kullan";
 }
 void buy(Game g){
  if(!owned(g)){
   if(index>=16||inventory||g.save[money()]<cost())return;
   g.save[money()]-=cost();g.save[key()]=1;
  }
  if(cat==8)g.hero=9+index;else g.save[EQUIP+cat]=index;
  g.dirty=true;g.sfx=4;
 }
 void click(Game g,float a,float u){
  int d=a<200?-1:1;
  if(u<.13f){inventory=a>200;if(inventory&&!owned(g)){index=cat==8?1:0;}}
  else if(u<.23f){cat=(cat+d+9)%9;index=cat==8?1:inventory?g.save[EQUIP+cat]:1;}
  else if(u<.69f)step(g,d);
  else if(u>.73f&&u<.87f)buy(g);
  if(inventory&&!owned(g))step(g,1);
 }
}
