package studio.hexnity;
import java.util.function.IntUnaryOperator;

final class BaitScan {
    static final int OFFHAND=40;
    record Choice(int slot,int id){}
    static Choice first(boolean auto,IntUnaryOperator idAt){
        if(auto){
            for(int i=-1;i<36;i++){
                int slot=i<0?OFFHAND:i;
                int id=idAt.applyAsInt(slot);
                if(id>=1&&id<=5)return new Choice(slot,id);
            }
        }
        return new Choice(-1,0);
    }
}
