package studio.hexnity;
public class WindowTest{
 public static void main(String[] args){
  for(int i=0;i<4;i++)for(int offset=-17;offset<=17;offset++){
   Reel r=new Reel();r.randomize(new java.util.Random(i),36,36,5);r.hits=i;r.tick=36;
   while(r.gap()!=0)r.tick++;
   r.tick+=offset;
   assert r.hit()==(offset>=-3&&offset<=4);
  }
  Reel r=new Reel();while(r.gap()!=0)r.tick++;
  assert r.accept(true)&&r.hit();
  assert !r.accept(true)&&!r.accept(false);r.tick++;assert !r.accept(false);
  while(r.gap()!=0)r.tick++;assert r.accept(false)&&r.hit();
 }
}
