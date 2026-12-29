package studio.hexnity;
import java.util.*;
import java.util.regex.*;

final class Weighing {
    private static final Pattern LEGACY=Pattern.compile(" - ([1-9][0-9]{1,2})CM - ([0-9]{1,2})[.]([0-9]{2})KG$");
    // Store hundredths of a kg so prices always reflect the displayed precision.
    static int units(int cm){
        if(cm<15||cm>100)throw new IllegalArgumentException("Length outside CrFish range");
        return (22*cm*cm*cm+5000)/10000;
    }
    static String kg(int units){return String.format(Locale.ROOT,"%d.%02d",units/100,units%100);}
    static int legacy(String label){
        Matcher m=LEGACY.matcher(label);
        if(!m.find())return 0;
        int cm=Integer.parseInt(m.group(1));
        int weight=Integer.parseInt(m.group(2))*100+Integer.parseInt(m.group(3));
        return cm>=15&&cm<=100&&weight==units(cm)?weight:0;
    }
    static long value(int rate,int weight){
        if(rate<1||rate>99999||weight<units(15)||weight>units(100))throw new IllegalArgumentException("Invalid fish rate or weight");
        return Math.max(1L,(rate*(long)weight+50)/100);
    }
    record Lot(int slot,int count,int weight){}
    record Sale(List<Lot> lots,int weight,long coins){}
    static Sale quote(List<Lot> stock,int requested,int rate){
        if(requested<1||requested>64)throw new IllegalArgumentException("Invalid quantity");
        var chosen=new ArrayList<Lot>();
        long coins=0;int units=0;
        for(Lot lot:stock){
            int n=Math.min(requested,lot.count());
            if(n<=0)continue;
            chosen.add(new Lot(lot.slot(),n,lot.weight()));
            coins+=n*value(rate,lot.weight());units+=n*lot.weight();
            requested-=n;
            if(requested==0)return new Sale(List.copyOf(chosen),units,coins);
        }
        return null;
    }
}
