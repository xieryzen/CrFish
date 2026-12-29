package studio.hexnity;
public class ReelTest{
 public static void main(String[] args){
  Reel r=new Reel();
  int prev=0;
  for(;r.tick<120;r.tick++){
   if(r.tick==3||r.tick==6||r.tick==16||r.tick==32){assert r.hit();assert !r.hit();}
   if(r.done())break;
   assert r.height()>=prev && r.height()<=31;
   prev=r.height();
   System.out.println(r.frame());
  }
  assert r.tick==34 && r.complete();
  for(int k=0;k<4;k++){
   r=new Reel();r.hits=k;r.tick=Reel.TARGET[k]+1+36;assert r.hit();
   r=new Reel();r.hits=k;r.tick=Reel.TARGET[k]+7;assert !r.hit();
  }
  r=new Reel();for(;r.tick<120;r.tick++)assert !r.done()&&r.height()<=4;
 }
}
