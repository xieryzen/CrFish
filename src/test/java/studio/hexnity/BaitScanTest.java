package studio.hexnity;
import java.util.*;
public class BaitScanTest {
 public static void main(String[] args){
    int[] inv=new int[41];
    assert BaitScan.first(true,i->inv[i]).id()==0;
    assert BaitScan.first(false,i->{throw new AssertionError();}).id()==0;
    for(int n=0;n<=40;n++){
        for(int k=1;k<=5;k++){
            inv[n]=k;
            var result=BaitScan.first(true,i->inv[i]);
            if(n<36||n==40){assert result.slot()==n && result.id()==k;}
            else assert result.id()==0;
            inv[n]=0;
        }
    }
    inv[0]=6;inv[1]=-1;inv[40]=4;inv[35]=3;inv[2]=2;inv[9]=5;
    for(int n:new int[]{40,2,9,35}){
        assert BaitScan.first(true,i->inv[i]).slot()==n;
        inv[n]=0;
    }
    assert BaitScan.first(true,i->inv[i]).id()==0;
    System.out.println("Passed: 36 storage slots, offhand, 5 types, armor excluded, invalid/absent, priority, opt-out");
 }
}
