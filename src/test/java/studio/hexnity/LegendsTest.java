package studio.hexnity;
import java.util.*;
import static studio.hexnity.Legends.*;
public class LegendsTest {
 public static void main(String[] args){
  assert event(11999,false,false)==0&&event(12000,false,false)==6;
  assert event(13500,false,false)==1&&event(22500,false,false)==0;
  assert event(24000+14000,false,false)==4&&event(48000+14000,false,false)==5;
  assert event(14000,true,true)==2&&event(14000,true,false)==3;
  int[] count=new int[7];for(int i=0;i<100;i++)count[mutation(i)]++;
  assert Arrays.equals(count,new int[]{0,45,24,15,5,1,10});
  for(int i=0;i<7;i++)assert rate(240,i,100)==240*MULT[i];
  assert rate(99999,5,110)==99999&&rate(20,700,100)==20;
  for(int h=0;h<100;h++)assert market(h,"shark")>=90&&market(h,"shark")<=110;
  for(int i=0;i<21;i++)assert cell(slot(i))==i;
  for(int i=0;i<54;i++)if(cell(i)>=0)assert slot(cell(i))==i;
  assert score(0,500,200,5,2000)==500&&score(1,2,200,5,2000)==6;
  assert score(2,20,200,5,2000)==21&&score(3,20,200,5,2000)==2020;
  var sale=Sell.plan(Sell.Mode.ALL,0,i->i<2?new Sell.Stack("shark",2,100,rate(100,i,100)):null);
  assert sale.coins()==600&&sale.count()==4&&!sale.allowed(99999900);
 }
}
