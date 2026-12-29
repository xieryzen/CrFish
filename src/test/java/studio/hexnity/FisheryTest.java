package studio.hexnity;
import java.util.*;
import java.nio.file.*;
public class FisheryTest{
    public static void main(String[] args)throws Exception{
        List<String> f=new ArrayList<>(),b=new ArrayList<>();
        Map<String,Integer> prices=new HashMap<>(),w=new LinkedHashMap<>();
        for(String line:Files.readAllLines(Path.of("config.yml"))){
            if(!line.startsWith("- "))continue;
            (line.endsWith("/bait")?b:f).add(line.substring(2));
        }
        for(String line:Files.readAllLines(Path.of("prices.yml"))){
            if(!line.matches("  [a-zA-Z_]+: [0-9]+"))continue;
            String[] parts=line.trim().split(": ");
            (Fishery.TIERS.contains(parts[0])?w:prices).put(parts[0],Integer.parseInt(parts[1]));
        }
        var engine=new Fishery(f,b,prices,w);
        int tests=0;
        for(var list:List.of(f,b))for(String s:list)for(int n=1;n<=64;n++){
            assert engine.total(s,n)==n*prices.get(s.split("/")[0]);tests++;
        }
        System.out.println(tests+" quantity checks passed");
        Random r=new Random(45);
        for(int mode=0;mode<=5;mode++){
            int start=mode==0?0:(mode-1)*8;
            List<String> pool=mode==0?f.stream().filter(x->x.endsWith("/Bronze")).toList():f.subList(start,start+8);
            var tiers=new HashSet<String>();
            for(String s:pool)tiers.add(s.split("/")[2]);
            int total=tiers.stream().mapToInt(w::get).sum();
            Map<String,Integer> counts=new HashMap<>();
            for(int roll=0;roll<total;roll++){
                int id=engine.pick(mode,roll,r);
                assert pool.contains(f.get(id));counts.merge(f.get(id).split("/")[2],1,Integer::sum);
            }
            for(String t:tiers)assert counts.get(t).equals(w.get(t));
            var seen=new HashSet<String>();
            for(int i=0;i<120000;i++)seen.add(f.get(engine.draw(r,mode)));
            assert seen.equals(new HashSet<>(pool));
            System.out.println(mode+" / "+total+" verified "+counts);
        }
        var p=new HashMap<>(prices);p.put("koi_fish",777);
        var custom=new Fishery(f,b,p,w);
        for(String s:f)assert custom.price(s)==(s.startsWith("koi_fish/")?777:engine.price(s));
        p.remove("shark");
        try{new Fishery(f,b,p,w);throw new AssertionError();}catch(IllegalArgumentException expected){}
        System.out.println("Override and missing price checks passed");
    }
}
