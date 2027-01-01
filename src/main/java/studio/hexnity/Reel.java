package studio.hexnity;
class Reel {
    static final int PERIOD=36;
    final int[] targets=new int[4], speeds=new int[4];
    private int origin,anchor;
    int deadline;
    Reel(){randomize(java.util.concurrent.ThreadLocalRandom.current(),64,80,5);}
    // Four arcs in clockwise order, including the wrap from the last point to the first.
    void randomize(java.util.random.RandomGenerator random,int min,int max,int turns){
        origin=random.nextInt(36);anchor=0;
        rotations=turns;deadline=turns*max;
        int a,b,c;
        do{
            a=random.nextInt(7,12);b=random.nextInt(7,12);c=random.nextInt(7,12);
        }while(a+b+c<25||a+b+c>29);
        targets[0]=(origin+random.nextInt(7,18))%36;
        targets[1]=(targets[0]+a)%36;
        targets[2]=(targets[1]+b)%36;
        targets[3]=(targets[2]+c)%36;
        for(int i=0;i<4;i++){
            int v=random.nextInt(min,max+1);
            if(i>0&&min<max&&v==speeds[i-1])v=v==max?min:v+1;
            speeds[i]=v;
        }
        period=speeds[0];
    }
    final int[] sparks={0,-99,-99,-99,-99};
    int hits,tick,lastInput=-10,period=PERIOD,rotations=5;
    int position(){return (origin+(tick-anchor)%period*PERIOD/period)%PERIOD;}
    enum Control {BOTH,SPACE,RIGHT_CLICK}
    Control control=Control.BOTH;
    boolean accept(boolean click){
        if(tick==0||complete()||tick-lastInput<2||
           (click?control==Control.SPACE:control==Control.RIGHT_CLICK))return false;
        lastInput=tick;
        return true;
    }
    boolean complete(){return hits==targets.length;}
    int gap(){return complete()?0:Math.floorMod(targets[hits]-position()+18,36)-18;}
    boolean hit(){
        if(complete()||tick==0||(hits>0&&tick-sparks[hits]<4)||gap()>3||gap() < -4)return false;
        origin=position();anchor=tick;
        sparks[++hits]=tick;
        if(!complete())period=speeds[hits];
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
        out.append((char)(0xe200+36*hits+position()));
        if(!complete())out.append('\ue802').append((char)(0xe600+targets[hits]));
        if(hits>0&&tick-sparks[hits]<6)out.append('\ue802').append((char)(0xe640+targets[hits-1]));
        return out.append('\ue802').append((char)(0xe400+control.ordinal())).append('\ue803').toString();
    }
}
