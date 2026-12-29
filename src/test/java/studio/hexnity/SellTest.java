package studio.hexnity;
public class SellTest{
 public static void main(String[] args){
  assert Sell.mode(new String[]{"sell","koi_fish","2"})==Sell.Mode.HELP;
  assert Sell.mode(new String[]{"sell","hand","2"})==Sell.Mode.HELP;
  assert Sell.mode(new String[]{"sell","koi_fish"})==Sell.Mode.HELP;
  assert Sell.mode(new String[]{"sell","inv"})==Sell.Mode.INV;
  assert Sell.mode(new String[]{"sell","HAND"})==Sell.Mode.HAND;
  assert Sell.mode(new String[]{"sell","all"})==Sell.Mode.ALL;
  var bag=new Sell.Stack[41];bag[0]=new Sell.Stack("koi",64,228,250);
  bag[5]=new Sell.Stack("koi",3,100,250);bag[35]=new Sell.Stack("shark",1,300,10000);
  bag[38]=bag[0];bag[40]=new Sell.Stack("carp",2,111,100);
  var hand=Sell.plan(Sell.Mode.HAND,5,i->bag[i]);
  assert hand.count()==3&&hand.coins()==750&&hand.slots().equals(java.util.List.of(5));
  assert !Sell.plan(Sell.Mode.HAND,1,i->bag[i]).allowed(500);
  var all=Sell.plan(Sell.Mode.ALL,5,i->bag[i]);
  assert all.count()==70&&all.coins()==64*570+750+30000+222;
  assert all.slots().equals(java.util.List.of(0,5,35,40));
  assert all.allowed(99999999-all.coins())&&!all.allowed(100000000-all.coins());
  all.slots().forEach(i->bag[i]=null);
  assert !Sell.plan(Sell.Mode.ALL,5,i->bag[i]).allowed(500);
 }
}
