package studio.hexnity;
import java.util.*;
import java.io.*;
public class RodTest {
 public static void main(String[] args)throws Exception{
  var rng=new Random(722);
  var fish=new ArrayList<String>();var bait=new ArrayList<String>();
  var prices=new HashMap<String,Integer>();var odds=new HashMap<String,Integer>();
  for(int i=0;i<40;i++){fish.add("f"+i+"/Fish/"+Fishery.TIERS.get(i%8%6));prices.put("f"+i,1);}
  for(int i=0;i<5;i++){bait.add("b"+i);prices.put("b"+i,1);}
  int[] weights={550,270,120,45,14,1};
  for(int i=0;i<6;i++)odds.put(Fishery.TIERS.get(i),weights[i]);
  Fishery f=new Fishery(fish,bait,prices,odds);
  var points=new HashSet<String>();
  for(int i=0;i<30;i++){
   Rod rod=new Rod("test","soundings","Normal",350,18,20,35,18,"Glow",1,i);
   assert points.add(Arrays.toString(rod.point(.7)));
   assert rod.waitTicks(100)==82;
   for(int j=0;j<1000;j++){
    assert f.draw(rng,0,rod)%8%6==0;
    int b=j%5+1;assert f.draw(rng,b,rod)/8==b-1;
   }
  }
  int rare=0,base=0,sum=0;
  Rod jade=new Rod("jade_sovereign","hexnity_rods","Legendary",108000,18,20,35,18,"Crown",1,29);
  for(int j=0;j<100000;j++){
   if(f.draw(rng,1,jade)%6>=3)rare++;
   if(f.draw(rng,1)%6>=3)base++;
   int length=jade.length(rng);assert length>=15&&length<=100;sum+=length;
  }
  assert rare>base&&sum>5800000;
  System.out.println("30 paths, bait gates, simulated six-tier rare count "+base+" -> "+rare+" per 100000, mean cm "+sum/100000.);
 }
}
