package studio.hexnity;
import static studio.hexnity.MarinMenu.*;
import java.util.*;
public class MarinMenuTest {
 public static void main(String[] args){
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
