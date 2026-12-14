package tr.hopla.summit;
import static tr.hopla.summit.Profile.*;
import static java.lang.Math.*;
class Goals {
 static final String[] title={"İlk Adım","Yer Çekimi Düşmanı","Bunny Hop Ustası","Gökyüzünün Hâkimi","Ölümsüz","Koleksiyoncu","Dokunulmaz","Muhafız Avcısı"};
 static final String[] unit={"kat","kat","seri","kat","kat","eşya","seri","zafer"};
 static final int[] target={50,500,50,1000,5000,100,100,1};
 static final String[] tasks={"Kat tırman","15'li seri yap","Farklı karakterle yüksel","Hazine topla","Kat tırman","Muhafız geç"};
 static final int[] limit={300,5,3,120,1500,2};
 static final int DAILY=331,WEEKLY=336;
 int page;
 String notice="";
 float seconds;
 void reset(Game g){
  int day=g.route.day;
  for(int b=0;b<2;b++){
   int idx=b==0?DAILY:WEEKLY,date=b==0?day:(day+3)/7;
   if(g.save[idx]<date){
    for(int j=0;j<5;j++)g.save[idx+j]=0;
    g.save[idx]=date;g.dirty=true;
   }
  }
 }
 int collected(Game g){
  int count=0;
  for(int c=0;c<8;c++){
   for(int i=1;i<=15;i++)count+=g.save[OWN+16*c+i];
   for(int i=0;i<=3;i++)count+=i==2?(g.levelOf(g.hero)>=(c+1)*10?1:0):g.save[360+4*c+i];
  }
  return count;
 }
 int value(Game g,int i){
  if(i==2||i==6)return g.save[STREAK];
  if(i==5)return collected(g);
  if(i==7)return g.save[BOSS];
  return g.save[TOP];
 }
 int progress(Game g,int i){
  int n=g.save[(i<3?DAILY:WEEKLY)+i%3+1];return i==2?Integer.bitCount(n):n;
 }
 boolean ready(Game g,int group){
  for(int i=group*3;i<group*3+3;i++)if(progress(g,i)<limit[i])return false;
  return true;
 }
 void climbed(Game g,int delta){
  g.save[DAILY+1]+=delta;if(g.combo==15)g.save[DAILY+2]++;
  g.save[DAILY+3]|=1<<g.hero;g.save[WEEKLY+2]+=delta;
 }
 int closest(Game g){
  int pick=-1;float best=-1;
  for(int i=0;i<8;i++)if(g.save[360+4*i]==0){
   float ratio=value(g,i)/(float)target[i];
   if(ratio>=1)return i;
   if(i==7&&g.save[MODE]!=1)continue;
   if(ratio>best){best=ratio;pick=i;}
  }
  if(pick<0&&g.save[388]==0)return 7;
  return pick;
 }
 int suggestedPage(Game g){
  for(int i=0;i<2;i++)if(g.save[(i==0?DAILY:WEEKLY)+4]==0&&ready(g,i))return i;
  int pick=closest(g);return pick<0?0:2+pick/4;
 }
 String next(Game g){
  int page=suggestedPage(g);
  if(page<2&&ready(g,page)&&g.save[(page==0?DAILY:WEEKLY)+4]==0)
   return page==0?"Günlük sandığın hazır!":"Haftalık sandığın hazır!";
  int pick=closest(g);
  if(pick<0)return "Tüm başarımlar açıldı!";
  int gap=target[pick]-value(g,pick);
  if(gap<=0)return "Ödül hazır • "+title[pick];
  if(pick==7)return "Macera • İlk muhafızı geç";
  return title[pick]+" • "+gap+" "+unit[pick]+" kaldı";
 }
 void click(Game g,float a,float u){
  if(u<.18f){page=min(3,(int)(a/100));notice="";return;}
  if(page<2){
   int idx=page==0?DAILY:WEEKLY;
   if(u>.675f&&u<.84f&&ready(g,page)&&g.save[idx+4]==0){
    g.save[idx+4]=1;
    int coin=(page+1)*300+(g.route.day%5)*20,gem=(page+1)*8;
    g.profile.add(coin,gem);g.sfx=4;g.dirty=true;
    notice="Sandık  +"+coin+" altın  +"+gem+" elmas";seconds=4;
   }
  }else{
   int row=Math.round((u-.253f)/.151f);
   if(row<0||row>3||abs(u-.253f-row*.151f)>.068f)return;
   int i=(page-2)*4+row;
   if(g.save[360+4*i]==0&&value(g,i)>=target[i]){
    g.save[360+4*i]=1;g.profile.add(100,3);g.sfx=4;
    notice="Zirve "+Wardrobe.types[i]+"   +100 altın  +3 elmas";seconds=3;
   }
   if(g.save[360+4*i]!=0){g.save[TITLE]=i+1;g.dirty=true;}
  }
 }
}
