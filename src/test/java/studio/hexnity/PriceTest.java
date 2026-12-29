package studio.hexnity;
import java.util.*;
import java.nio.file.*;
public class PriceTest{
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

        var original=List.copyOf(b);
        var order=PriceOrder.display(b,new Fishery(f,b,prices,w));
        System.out.println(order);assert order.equals(List.of(0,1,4,2,3));
        Random r=new Random(100);
        for(int t=0;t<500;t++){
          if(t>0)for(String id:b)prices.put(id.split("/")[0],1+r.nextInt(9));
          var e=new Fishery(f,b,prices,w);
          var view=PriceOrder.display(b,e);
          assert b.equals(original)&&new HashSet<>(view).size()==5;
          int prev=0;
          for(int j=0;j<5;j++){
            int id=PriceOrder.clicked(j,b,e);
            int price=e.price(b.get(id));
            assert id==view.get(j)&&price>=prev;
            if(price==prev)assert view.get(j-1)<id;
            for(int q=1;q<=64;q++)assert e.total(b.get(id),q)==price*q;
            prev=price;
          }
        }
        System.out.println("500 display/click/price scenarios OK");
    }
}
