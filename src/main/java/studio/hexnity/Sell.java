package studio.hexnity;
import java.util.*;
import java.util.function.IntFunction;
final class Sell {
    enum Mode { HAND, ALL, INV, HELP }
    static Mode mode(String[] args){
        if(args.length!=2)return Mode.HELP;
        return switch(args[1].toLowerCase(Locale.ROOT)){
            case "hand"->Mode.HAND; case "all"->Mode.ALL; case "inv"->Mode.INV; default->Mode.HELP;
        };
    }
    record Stack(String id,int count,int weight,int rate){}
    record Batch(List<Integer> slots,int count,int weight,long coins){
        boolean allowed(long balance){return count>0&&balance>=0&&coins<=99999999L-balance;}
    }
    static Batch plan(Mode mode,int hand,IntFunction<Stack> read){
        if(mode!=Mode.HAND&&mode!=Mode.ALL)throw new IllegalArgumentException();
        var slots=new ArrayList<Integer>();int count=0,weight=0;long coins=0;
        for(int i=0;i<=40;i++){
            if(i>=36&&i<40||mode==Mode.HAND&&i!=hand)continue;
            Stack s=read.apply(i);if(s==null)continue;
            slots.add(i);count+=s.count;weight+=s.count*s.weight;
            coins+=s.count*Weighing.value(s.rate,s.weight);
        }
        return new Batch(List.copyOf(slots),count,weight,coins);
    }
}
