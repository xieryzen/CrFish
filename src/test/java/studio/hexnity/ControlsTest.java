package studio.hexnity;
public class ControlsTest{
 public static void main(String[] args){
  for(var c:Reel.Control.values()){
   for(int mode=0;mode<3;mode++){
    Reel r=new Reel();r.control=c;
    for(int i=0;i<4;i++){
     while(r.gap()!=0)r.tick++;
     boolean click=c==Reel.Control.RIGHT_CLICK || (c==Reel.Control.BOTH&&(mode==1||mode==2&&i%2==1));
     if(c!=Reel.Control.BOTH)assert !r.accept(!click);
     assert r.accept(click)&&r.hit();
     assert !r.accept(!click);
     r.tick++;assert !r.accept(click);
     assert r.frame().indexOf(0xe400+c.ordinal())>=0;
    }
    assert r.complete();
   }
  }
 }
}
