package studio.hexnity;
import java.util.*;
final class PriceOrder {
 static List<Integer> display(List<String> baits,Fishery prices){
   List<Integer> ids=new ArrayList<>();
   for(int i=0;i<baits.size();i++)ids.add(i);
   ids.sort(Comparator.comparingInt(i->prices.price(baits.get(i))));
   return List.copyOf(ids);
 }
 static int clicked(int slot,List<String> baits,Fishery prices){return display(baits,prices).get(slot);}
}
