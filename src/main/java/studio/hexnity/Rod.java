package studio.hexnity;

import java.util.*;
import java.util.random.RandomGenerator;
import org.bukkit.configuration.file.YamlConfiguration;

record Rod(String id,String model,String tier,int price,int speed,int luck,int rare,int size,String aura,int color,int pattern) {
    Rod {
        if(!id.matches("[a-z0-9_]+")||!Set.of("soundings","hexnity_rods").contains(model)
            ||!Set.of("Normal","Legendary").contains(tier)||price<1||price>99999999
            ||speed<0||speed>75||luck<0||luck>100||rare<0||rare>200||size<0||size>100
            ||aura.isBlank()||color<0||color>0xffffff||pattern<0||pattern>=30)
            throw new IllegalArgumentException("Invalid fishing/rods.yml entry "+id);
    }
    static List<Rod> read(YamlConfiguration cfg){
        List<Rod> result=new ArrayList<>();
        for(String key:cfg.getKeys(true)){
            if(!key.startsWith("rods.")||key.indexOf('.',5)>=0)continue;
            String k=key+".";
            result.add(new Rod(key.substring(5),cfg.getString(k+"model",""),cfg.getString(k+"tier",""),
                cfg.getInt(k+"price"),cfg.getInt(k+"speed"),cfg.getInt(k+"luck"),cfg.getInt(k+"rare"),
                cfg.getInt(k+"size"),cfg.getString(k+"aura",""),Integer.parseInt(cfg.getString(k+"color",""),16),cfg.getInt(k+"pattern",-1)));
        }
        if(result.size()!=30)throw new IllegalArgumentException("Expected 30 rods");
        result.sort(Comparator.comparingInt(Rod::price));
        return List.copyOf(result);
    }
    String title(){
        StringJoiner s=new StringJoiner(" ");
        for(String w:id.replace("_soundings","").split("_"))s.add(Character.toUpperCase(w.charAt(0))+w.substring(1));
        return s+(model.equals("soundings")?" • S":"");
    }
    int waitTicks(int ticks){return Math.max(1,Math.round(ticks*(100-speed)/100f));}
    int length(RandomGenerator rng){
        int cm=15+rng.nextInt(86);
        return rng.nextInt(100)<size?Math.max(cm,15+rng.nextInt(86)):cm;
    }
    double[] point(double time){
        double a=(pattern%2==0?1:-1)*time*(.68+.055*pattern);
        int arms=2+pattern/6;
        double r=.33+.04*(pattern%4),y=.15;
        switch(pattern%6){
            case 0 -> y+=.14*Math.sin(arms*a);
            case 1 -> r*=.7+.3*Math.cos(arms*a);
            case 2 -> {r*=.55+.45*Math.sin(arms*a);y+=.08*Math.cos(arms*a);}
            case 3 -> {y+=.16*Math.cos(a);r*=.8+.2*Math.sin(arms*a);}
            case 4 -> {r*=Math.cos(arms*a);y+=.12*Math.sin(a);}
            case 5 -> {y+=.12*Math.cos(arms*a);r*=.75+.25*Math.sin(a);}
        }
        return new double[]{r*Math.cos(a),y,r*Math.sin(a)};
    }
}
