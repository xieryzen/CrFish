package studio.hexnity;
class Reel {
    static final int PERIOD=36;
    static final int[] TARGET={3,6,16,32};
    final int[] sparks={0,-99,-99,-99,-99};
    int hits,tick,lastInput=-10;
    enum Control {BOTH,SPACE,RIGHT_CLICK}
    Control control=Control.BOTH;
    boolean accept(boolean click){
        if(tick==0||complete()||tick-lastInput<2||
           (click?control==Control.SPACE:control==Control.RIGHT_CLICK))return false;
        lastInput=tick;
        return true;
    }
    boolean complete(){return hits==TARGET.length;}
    int gap(){return complete()?0:Math.floorMod(TARGET[hits]-tick+18,36)-18;}
    boolean hit(){
        if(complete()||tick==0||Math.abs(Math.floorMod(tick-2-TARGET[hits]+18,36)-18)>4)return false;
        sparks[++hits]=tick;
        return true;
    }
    boolean done(){return complete() && tick-sparks[4]>=2;}
    int height(){
        int[] stop={0,9,17,26,31};
        int step=hits;
        if(step==0)return Math.min(4,tick*2);
        int age=tick-sparks[step];
        return Math.min(stop[step]+(step==4?0:3),stop[step-1]+(step==4?5:4)+age*(step<=2?3:1));
    }
    String frame(){
        StringBuilder out=new StringBuilder(48);
        // Balance each row's advances so the hub stays at the title origin.
        out.append("\ue801".repeat(3)).append("\ue804\ue800".repeat(8)).append("\ue801".repeat(5));
        out.append('\ue000').append('\ue802').append((char)(0xe100+height())).append('\ue802');
        out.append((char)(0xe200+36*hits+tick%36));
        for(int i=0;i<=hits;i++){
            int age=tick-sparks[i];
            if(age>=0&&age<12)out.append('\ue802').append((char)(0xe300+i*12+age));
        }
        return out.append('\ue802').append((char)(0xe400+control.ordinal())).append('\ue803').toString();
    }
}
