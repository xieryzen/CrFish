package studio.hexnity;

import java.util.*;
import java.util.random.RandomGenerator;

/** Two-stage draw. First choose a tier among the eligible tiers, then a species. */
final class Fishery {
    static final List<String> TIERS = List.of("Bronze","Silver","Gold","Diamond","Platinum","Mythical");
    private final Map<String,Integer> prices;
    private final int[] weights = new int[6];
    private final List<List<List<Integer>>> pools = new ArrayList<>();
    private final int[] totals = new int[6];

    Fishery(List<String> fish, List<String> bait, Map<String,Integer> prices, Map<String,Integer> odds) {
        this.prices=Map.copyOf(prices);
        if(fish.size()!=40 || bait.size()!=5)throw new IllegalArgumentException("Expected 40 fish and 5 baits");
        var ids=new HashSet<String>();
        for(var list:List.of(fish,bait))for(String s:list){
            if(!ids.add(s.split("/")[0]))throw new IllegalArgumentException("Duplicate item: "+s);
            price(s);
        }
        for(int t=0;t<6;t++){
            int w=odds.getOrDefault(TIERS.get(t),0);
            if(w<1||w>1000000)throw new IllegalArgumentException("Invalid weight: "+TIERS.get(t));
            weights[t]=w;
        }
        for(int b=0;b<=5;b++){
            List<List<Integer>> pool=new ArrayList<>();
            for(int t=0;t<6;t++)pool.add(new ArrayList<>());
            int start=b==0?0:(b-1)*8, end=b==0?40:start+8;
            for(int i=start;i<end;i++){
                String[] spec=fish.get(i).split("/");
                int t=spec.length==3?TIERS.indexOf(spec[2]):-1;
                if(t<0)throw new IllegalArgumentException("Unknown rarity: "+fish.get(i));
                if(b==0 && t!=0)continue;
                if(pool.get(t).isEmpty())totals[b]+=weights[t];
                pool.get(t).add(i);
            }
            if(totals[b]==0)throw new IllegalArgumentException("At least one Bronze catch is required");
            pools.add(pool);
        }
    }
    int price(String spec){
        int n=prices.getOrDefault(spec.split("/")[0],0);
        if(n<1||n>99999)throw new IllegalArgumentException("Missing or invalid unit price: "+spec);
        return n;
    }
    int total(String spec,int amount){
        if(amount<1||amount>64)throw new IllegalArgumentException("Quantity out of range");
        return Math.multiplyExact(price(spec),amount);
    }
    int draw(RandomGenerator random,int b){
        return pick(b,random.nextInt(totals[b]),random);
    }
    int pick(int b,int roll,RandomGenerator random){
        if(roll<0||roll>=totals[b])throw new IllegalArgumentException("Invalid roll");
        for(int t=0;t<6;t++){
            var group=pools.get(b).get(t);
            if(group.isEmpty())continue;
            roll-=weights[t];
            if(roll<0)return group.get(random.nextInt(group.size()));
        }
        throw new IllegalStateException("Invalid weights");
    }
    int draw(RandomGenerator random,int b,Rod rod){
        return draw(random,b,rod,1,1,1);
    }
    int draw(RandomGenerator random,int b,Rod rod,double luck,double rare,double mythic){
        if(b==0)return draw(random,b);
        long[] adjusted=new long[6];
        for(int t=0;t<6;t++){
            double factor=Math.max(t>=2?luck:1,Math.max(t>=3?rare:1,t==5?mythic:1));
            adjusted[t]=Math.round(weights[t]*(long)(100+(t>=3&&rod!=null?rod.rare():0))*factor);
        }
        var eligible=pools.get(b);
        long sum=0;
        for(int t=0;t<6;t++)if(!eligible.get(t).isEmpty())sum+=adjusted[t];
        int best=0;
        int tries=rod!=null&&random.nextInt(100)<rod.luck()?2:1;
        for(int k=0;k<tries;k++){
            long roll=random.nextLong(sum);
            for(int t=0;t<6;t++){
                if(eligible.get(t).isEmpty())continue;
                roll-=adjusted[t];
                if(roll<0){best=Math.max(best,t);break;}
            }
        }
        var candidates=eligible.get(best);
        return candidates.get(random.nextInt(candidates.size()));
    }
}
