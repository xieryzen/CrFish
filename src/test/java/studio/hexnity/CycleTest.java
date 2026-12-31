package studio.hexnity;
import java.util.*;
public final class CycleTest {
 public static void main(String[] args){
  for(String global:List.of("AUTO","MANUAL","DISABLED"))
   for(String local:List.of("AUTO","MANUAL","DISABLED")){
    assert Cycle.allowed(global,local,false)==(global.equals("AUTO")&&local.equals("AUTO"));
    assert Cycle.allowed(global,local,true)==(!global.equals("DISABLED")&&!local.equals("DISABLED"));
   }
  assert Cycle.natural(100,true,true,false)==2;
  assert Cycle.natural(100,true,false,false)==7;
  assert Cycle.natural(100,false,false,true)==3;
  assert Cycle.natural(12000,false,false,false)==6;
  assert Cycle.natural(15000,false,false,false)==1;
  assert Cycle.natural(39000,false,false,false)==4;
  Cycle a=new Cycle(),b=new Cycle();
  assert a.start(9,5,2,false);
  assert !a.start(8,5,0,true)&&a.active()==0&&b.id==0;
  a.advance(20);a=Cycle.decode(a.encode());assert a.warning==1;
  a.advance(20);assert a.active()==9;
  for(int i=0;i<5;i++)a.advance(20);
  assert a.id==0&&a.history.getFirst()==9;
  assert !a.start(9,5,0,false);
  Random r=new Random(42);
  assert a.pick(r,i->i==9?1:0)==0;
  for(int i=0;i<20;i++)a.advance(20);
  assert a.pick(r,i->i==9?1:0)==9;
  for(int n=1;n<=12;n++){
    assert a.start(n,3,0,true);
    assert Cycle.decode(a.encode()).encode().equals(a.encode());
    a.stop(20);
  }
  assert a.history.size()==5;
  var fish=new ArrayList<String>();var bait=new ArrayList<String>();
  Map<String,Integer> prices=new HashMap<>(),odds=new HashMap<>();
  for(String t:Fishery.TIERS)odds.put(t,1);
  for(int i=0;i<40;i++){fish.add("f"+i+"/x/"+(i%2==0?"Bronze":"Mythical"));prices.put("f"+i,10);}
  for(int i=0;i<5;i++){bait.add("b"+i+"/x");prices.put("b"+i,1);}
  Fishery f=new Fishery(fish,bait,prices,odds);
  int count=0;
  for(int n=0;n<12000;n++){
   count+=f.draw(r,1,null,2,2,2)%2;
   assert f.draw(r,0,null,2,2,2)%2==0;
  }
  assert count>7700&&count<8300;
 }
}
