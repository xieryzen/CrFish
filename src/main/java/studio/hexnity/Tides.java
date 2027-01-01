package studio.hexnity;
import java.util.*;
final class Tides{
 static int theme(long time,boolean rain,boolean thunder,int day,int sunset,int night){
  int t=Math.floorMod(time,24000);return (t<day?0:t<sunset?1:t<night?2:3)*3+(thunder?2:rain?1:0);
 }
 static List<List<Integer>> rows(List<String> fish,Fishery engine){
  List<List<Integer>> out=new ArrayList<>();
  for(String tier:Fishery.TIERS){
   List<Integer> ids=new ArrayList<>();
   for(int i=0;i<fish.size();i++)if(fish.get(i).endsWith("/"+tier))ids.add(i);
   ids.sort(Comparator.comparingInt(i->engine.price(fish.get(i))));
   if(ids.size()>7)throw new IllegalArgumentException(tier+" exceeds 7 entries per row");out.add(List.copyOf(ids));
  }return List.copyOf(out);
 }
 static int fishAt(List<List<Integer>> rows,int page,int slot){
  if(page<0||page>=3||slot<9||slot>=27||slot%9==0||slot%9==8)return -1;
  var list=rows.get(2*page+slot/9-1);int j=slot%9-1;return j<list.size()?list.get(j):-1;
 }
}
