package studio.hexnity;
import java.util.*;
public class FishHelpTest {
    public static void main(String[] args){
        List<String> nodes=List.of("use","sell","npc","reload","give","admin");
        for(int mask=0;mask<64;mask++){
            Set<String> grants=new HashSet<>();
            for(int i=0;i<6;i++)if((mask&(1<<i))!=0)grants.add("crfish."+nodes.get(i));
            var list=FishHelp.entries(false,grants::contains);
            boolean admin=(mask&32)!=0,use=admin||(mask&1)!=0,sell=admin||((mask&3)==3);
            var roots=FishHelp.suggest(list,new String[]{""});
            assert roots.contains("help");
            assert roots.contains("menu")==use;
            assert roots.contains("fx")==admin;
            assert roots.contains("give")== (admin||(mask&16)!=0);
            assert roots.contains("npc")== (admin||(mask&4)!=0);
            assert roots.contains("reload")== (admin||(mask&8)!=0);
            assert roots.contains("sell")==sell;
            for(String k:List.of("talk","shop"))assert FishHelp.suggest(list,new String[]{k,""}).contains("sell")==sell;
            assert FishHelp.suggest(list,new String[]{"sell",""}).size()==(sell?3:0);
            assert FishHelp.suggest(list,new String[]{"fx",""}).size()==(admin?3:0);
            if(mask==0)assert roots.equals(List.of("help"));
            assert FishHelp.entries(true,grants::contains).equals(FishHelp.ALL);
            for(var e:list){assert e.suggestion().startsWith("/fish");assert !e.suggestion().contains("<");}
        }
        assert FishHelp.sections(FishHelp.ALL).size()==6;
        System.out.println("64 permission sets x player/OP passed");
    }
}
