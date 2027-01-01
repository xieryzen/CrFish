package studio.hexnity;
import java.util.*;
public class ReelTest{
 public static void main(String[] args){
  Random random=new Random(1234);
  var patterns=new HashSet<String>();
  for(int k=0;k<10000;k++){
   Reel r=new Reel();r.randomize(random,64,80,5);
   patterns.add(Arrays.toString(r.targets));
   for(int i=0;i<4;i++){
    int dist=Math.floorMod(r.targets[(i+1)%4]-r.targets[i],36);
    assert dist>=7&&dist<=11;
    assert r.speeds[i]>=64&&r.speeds[i]<=80;
    if(i>0)assert r.speeds[i]!=r.speeds[i-1];
   }
   for(int i=0;i<4;i++){
    int speed=r.period;
    r.tick+=speed; // let the current green zone pass
    assert !r.done()&&r.hits==i;
    while(r.gap()!=0)r.tick++;
    assert r.frame().indexOf(0xe600+r.targets[i])>=0;
    int pos=r.position();assert r.hit();assert r.position()==pos;
    assert !r.hit();assert r.height()<=31;
   }
   r.tick+=2;assert r.done();
  }
  assert patterns.size()>1000;
  System.out.println(patterns.size()+" different patterns");
 }
}
