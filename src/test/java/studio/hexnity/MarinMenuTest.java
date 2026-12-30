package studio.hexnity;
public class MarinMenuTest {
 public static void main(String[] args){
  for(boolean plain:new boolean[]{true,false}){
   int[] hits=new int[4];
   for(int n=-999;n<100;n++){
    int action=MarinMenu.action(plain,n);
    if(action>=0){assert n>=0&&n<(plain?9:54);hits[action]++;}
   }
   for(int i=0;i<4;i++){
    assert MarinMenu.action(plain,MarinMenu.slot(plain,i))==i;
    assert hits[i]==(plain?1:7);
   }
  }
  assert MarinMenu.fit("Mau cari ikan apa hari ini?",27).length()==27;
  assert MarinMenu.fit("a".repeat(100),14).length()==14;
 }
}
