package studio.hexnity;
public class TempoTest {
 public static void main(String[] args){
  for(int period=36;period<=180;period++){
   Reel r=new Reel();r.randomize(new java.util.Random(period),period,period,5);
   for(;r.tick<period*5;r.tick++){
    assert r.position()>=0 && r.position()<36;
    assert r.frame().charAt(28)==0xe200+36*r.hits+r.position();
    if(r.tick<period)assert !r.complete()&&r.hits==0;
    else if(!r.complete()&&r.gap()==0)assert r.accept(true)&&r.hit();
    if(r.done())break;
   }
   assert r.done();
  }
 }
}
