package studio.hexnity;
import java.util.*;
final class Legends {
 static final String[] MUT={"","Golden","Crystal","Frozen","Shadow","Celestial","Shiny"};
 static final int[] MULT={1,2,3,4,5,10,1},TINT={0,0xffbe32,0x7bfff6,0x8fcaff,0x8764ff,0xff91ef,0xfaffcc};
 static final String[] RANK={"Bronze","Silver","Gold","Epic","Legendary","Mythic","Divine"};
 static final int[] COLORS={0x76ccee,0x78ffab,0x3690ff,0xb475ff,0xffc539,0xff3157,0xfff6bc};
 static final String[] EVENTS={"Calm","Blood Moon","Thunder Hunt","Rainbow Tide","Aurora Night","Abyss Awakening","Golden Hour","Rain Blessing","Lucky Tide","Market Rush","Fishing Frenzy","Treasure Surge","Celestial Blessing"};
 static int event(long ticks,boolean storm,boolean thunder){
  int hour=Math.floorMod(ticks,24000);
  if(thunder)return 2;
  if(storm)return 3;
  if(hour>=12000&&hour<13500)return 6;
  if(hour>=13500&&hour<22500)return switch(Math.floorMod(Math.floorDiv(ticks,24000),3)){case 0->1;case 1->4;default->5;};
  return 0;
 }
 static int mutation(int roll){return roll<1?5:roll<6?4:roll<21?3:roll<45?2:roll<55?6:1;}
 static int rate(int base,int mut,int pct){
  if(mut<0||mut>=MULT.length)mut=0;
  return (int)Math.clamp(((long)base*MULT[mut]*pct+50)/100,1,99999);
 }
 static int market(long hour,String id){return 90+Math.floorMod(hour*7+id.hashCode(),21);}
 static long score(int type,long prev,int kg,int tier,long value){
  return switch(type){case 0->Math.max(prev,kg);case 1->Math.max(prev,tier+1);case 2->prev+1;default->prev+value;};
 }
 static int cell(int n){if(n<10||n>34||n%9==0||n%9==8)return -1;return (n/9-1)*7+n%9-1;}
 static int slot(int i){return 10+i/7*9+i%7;}
}
