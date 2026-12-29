package studio.hexnity;
public class WindowTest{
 public static void main(String[] args){
  for(int i=0;i<4;i++)for(int offset=-17;offset<=17;offset++){
   Reel r=new Reel();r.hits=i;r.tick=36+Reel.TARGET[i]+1+offset;
   assert r.hit()==(offset>=-3&&offset<=5);
  }
  Reel r=new Reel();r.tick=4;assert r.accept(true)&&r.hit();
  assert !r.accept(true)&&!r.accept(false);r.tick++;assert !r.accept(false);
  r.tick=7;assert r.accept(false)&&r.hit();
 }
}
