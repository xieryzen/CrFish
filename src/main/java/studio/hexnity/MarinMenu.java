package studio.hexnity;
import java.util.List;
final class MarinMenu {
    static final List<String> keys=List.of("buy","sell","tip","bye");
    static int slot(boolean plain,int i){return plain?1+2*i:19+9*i;}
    static int action(boolean plain,int n){
        if(plain)return n>=1&&n<=7&&n%2==1?n/2:-1;
        return n>=18&&n<54&&n%9>=1&&n%9<=7?n/9-2:-1;
    }
    static String fit(String s,int max){
        String text=s.replaceAll("[^ -~À-ÿ¿¡]","?").strip();
        return text.length()>max?text.substring(0,max-3)+"...":text;
    }
}
