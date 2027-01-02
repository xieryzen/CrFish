package studio.hexnity;
import static studio.hexnity.MarinMenu.*;
import java.util.*;
public class MarinMenuTest {
 public static void main(String[] args){
  for(int slot=-1;slot<=90;slot++){
   int x=slot%9,y=slot/9;
   assert rodAction(false,slot)==(y==4&&x>=2&&x<=7?(x<=4?30:32):-1);
   assert rodAction(true,slot)==(slot==30||slot==32?slot:-1);
   for(int mode=0;mode<=52;mode++){
    assert pageSlot(mode,true,slot)==slot;
    boolean label=(mode==5||mode==6)&&y==3&&(x==1||x==3||x==5||x==7);
    assert pageSlot(mode,false,slot)==(label?slot-9:slot);
   }
  }
  Set<Integer> occupied=new HashSet<>();
  assert HOME_SLOTS.length==15&&DEST.length==15&&EN.length==15&&ID.length==15;
  for(int i=0;i<15;i++){
   int slot=HOME_SLOTS[i];
   assert slot%3==0 && slot+2<45;
   for(int k=0;k<3;k++)assert occupied.add(slot+k);
   assert EN[i].length()<=5&&ID[i].length()<=5;
  }
  assert DEST[5]==2&&DEST[6]==3&&DEST[8]==17&&DEST[12]==-1;
 }
}
