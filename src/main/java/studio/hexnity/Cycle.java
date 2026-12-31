package studio.hexnity;
import java.util.*;
import java.util.function.IntUnaryOperator;

/** Per-world clock in occupied seconds. One slot covers both warning and event. */
final class Cycle {
    int id, left, duration, warning, wait, last;
    boolean wet, manual;
    final int[] cooldown=new int[13];
    final Deque<Integer> history=new ArrayDeque<>();
    int active(){return warning==0?id:0;}
    static boolean allowed(String global,String local,boolean manual){
        return (global.equals("AUTO")||manual&&global.equals("MANUAL"))
            && (local.equals("AUTO")||manual&&local.equals("MANUAL"));
    }
    static int natural(long time,boolean rain,boolean thunder,boolean wasWet){
        if(thunder)return 2;
        if(rain)return 7;
        if(wasWet)return 3;
        int t=Math.floorMod(time,24000);
        if(t>=12000&&t<13500)return 6;
        if(t>=13500&&t<22500)return Math.floorMod(time/24000,2)==0?1:4;
        return 0;
    }
    int pick(Random rng,IntUnaryOperator weight){
        int total=0,result=0;
        for(int i:new int[]{5,8,9,10,11,12}){
            int w=cooldown[i]>0?0:Math.clamp(weight.applyAsInt(i),0,10000);
            if(w>0&&rng.nextInt(total+=w)<w)result=i;
        }
        return result;
    }
    boolean start(int event,int seconds,int delay,boolean forced){
        if(id!=0||event<1||event>=13||seconds<=0||delay<0||!forced&&cooldown[event]>0)return false;
        id=event;left=duration=seconds;warning=delay;manual=forced;return true;
    }
    void stop(int delay){
        if(id!=0&&warning==0){
            history.addFirst(id);if(history.size()>5)history.removeLast();
            cooldown[id]=delay;
        }
        id=left=warning=duration=0;manual=false;
    }
    void advance(int delay){
        for(int i=1;i<13;i++)if(cooldown[i]>0)cooldown[i]--;
        if(wait>0)wait--;
        if(warning>0)warning--;
        else if(id!=0&&--left<=0)stop(delay);
    }
    String encode(){
        StringJoiner row=new StringJoiner(" ");
        for(int x:new int[]{id,left,duration,warning,wait,last,wet?1:0,manual?1:0})row.add(""+x);
        for(int n:cooldown)row.add(""+n);
        for(int n:history)row.add(""+n);
        return row.toString();
    }
    static Cycle decode(String row){
        int[] a=Arrays.stream(row.split(" ")).mapToInt(Integer::parseInt).toArray();
        if(a.length<21||a.length>26||a[0]>12||a[1]>a[2]||(a[0]>0&&a[1]==0)||Arrays.stream(a).anyMatch(x->x<0))throw new IllegalArgumentException();
        Cycle s=new Cycle();
        s.id=a[0];s.left=a[1];s.duration=a[2];s.warning=a[3];s.wait=a[4];s.last=a[5];s.wet=a[6]!=0;s.manual=a[7]!=0;
        System.arraycopy(a,8,s.cooldown,0,13);
        for(int i=21;i<a.length;i++){if(a[i]>12)throw new IllegalArgumentException();s.history.add(a[i]);}
        return s;
    }
}
