package studio.hexnity;
import static studio.hexnity.MarinMenu.*;
import java.util.*;
public class MarinMenuTest {
 public static void main(String[] args){
  Set<Integer> occupied=new HashSet<>();
  assert HOME_SLOTS.length==15&&DEST.length==15&&EN.length==15&&ID.length==15;
  for(int i=0;i<15;i++){
   int slot=HOME_SLOTS[i];
   assert slot==i/5*18+i%5*2;
   assert slot+9<54&&occupied.add(slot)&&occupied.add(slot+9);
   assert EN[i].length()<=5&&ID[i].length()<=5;
  }
  assert DEST[5]==2&&DEST[6]==3&&DEST[8]==17&&DEST[12]==-1;
 }
}
