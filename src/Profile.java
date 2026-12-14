package tr.hopla.summit;
import java.util.Arrays;

/** Append-only indices keep old saves readable. No network or Android dependencies. */
final class Profile {
 static final int GOLD=0,GEM=1,TOTAL=2,TOP=3,STREAK=4,LOOT=5,BOSS=6,RUNS=7,
   TITLE=8,MODE=9,TOWER=10,OWN=20,EQUIP=200,XP=220,MAP=240,RECORD=260,MISSION=350;
 final int[] v=new int[448];
 String encode(){
  StringBuilder b=new StringBuilder(920);
  for(int n:v)b.append(n).append(',');
  return b.toString();
 }
 void load(String save){
  if(save==null||save.length()>6000)return;
  String[] s=save.split(",");
  try{for(int i=0;i<Math.min(v.length,s.length);i++)v[i]=Math.max(0,Integer.parseInt(s[i]));}
  catch(NumberFormatException e){Arrays.fill(v,0);}
 }
 static int bonus(int combo){return combo==5?5:combo==10?15:combo==25?50:combo==50?150:0;}
 void add(int gold,int gems){
  v[GOLD]=(int)Math.min(999999999L,(long)v[GOLD]+gold);
  v[GEM]=(int)Math.min(999999999L,(long)v[GEM]+gems);
 }
}
