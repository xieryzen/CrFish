package studio.hexnity;
public class CoinsTest {
 public static void main(String[] args){
  assert Coins.apply("give",100,"25")==125;
  assert Coins.apply("take",100,"100")==0;
  assert Coins.apply("take",100,"101")==-1;
  assert Coins.apply("give",Coins.LIMIT,"1")==-1;
  assert Coins.apply("set",100,"0")==0;
  assert Coins.apply("set",0,"99999999")==Coins.LIMIT;
  assert Exchange.price(300,100,1,1000)==3;
  assert Exchange.price(301,100,1,1000)==-1;
  assert Exchange.price(0,0,1,1000)==-1;
  assert Exchange.price(300,100,1,200)==-1;
  assert Exchange.price(99999999,1,Integer.MAX_VALUE,99999999)==-1;
  assert !Exchange.valid(500,500,100)&&Exchange.valid(600,500,100);
  assert Coins.apply("unknown",100,"1")==-1;
  for(String s:new String[]{"","-1","+1","1.5","100000000","9223372036854775808","1e4"," 1"})
   for(String op:new String[]{"give","take","set"})assert Coins.apply(op,100,s)==-1;
  assert Coins.apply("take",100,"0")==-1&&Coins.apply("give",100,"0")==-1;
 }
}
