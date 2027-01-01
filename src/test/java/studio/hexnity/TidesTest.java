package studio.hexnity;
import java.util.*;import java.nio.file.*;
public class TidesTest{
 public static void main(String[] args)throws Exception{
  var times=List.of(0,2999,3000,10999,11000,12999,13000,23999);
  for(int i=0;i<8;i++)for(int w=0;w<3;w++)assert Tides.theme(times.get(i),w>0,w==2,3000,11000,13000)==(i/2)*3+w;
  var f=new ArrayList<String>();var b=new ArrayList<String>();var prices=new HashMap<String,Integer>();var weights=new HashMap<String,Integer>();
  for(String l:Files.readAllLines(Path.of("config.yml")))if(l.startsWith("- ")) (l.endsWith("/bait")?b:f).add(l.substring(2));
  for(String l:Files.readAllLines(Path.of("prices.yml")))if(l.matches("  [a-zA-Z_]+: [0-9]+")){
    var parts=l.trim().split(": ");(Fishery.TIERS.contains(parts[0])?weights:prices).put(parts[0],Integer.parseInt(parts[1]));}
  var engine=new Fishery(f,b,prices,weights);
  var rows=Tides.rows(f,engine);Set<Integer> ids=new HashSet<>();
  for(int page=0;page<3;page++){
   int total=0,prev=0;
   for(int slot=-1;slot<=55;slot++){
    int id=Tides.fishAt(rows,page,slot);if(slot%9==0)prev=0;
    if(id<0)continue;
    assert slot>=9&&slot<27&&slot%9>0&&slot%9<8;
    assert ids.add(id)&&engine.price(f.get(id))>=prev;
    prev=engine.price(f.get(id));total++;
   }
   assert total==rows.get(2*page).size()+rows.get(2*page+1).size();
  }
  assert ids.size()==40;System.out.println("Tides OK");
 }
}
