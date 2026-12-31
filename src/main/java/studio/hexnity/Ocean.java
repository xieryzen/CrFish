package studio.hexnity;
import java.util.*;
import java.nio.file.*;
import org.bukkit.*;
import org.bukkit.boss.*;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.YamlConfiguration;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import static studio.hexnity.Legends.EVENTS;

final class Ocean {
    final Journey j;
    final CrFish c;
    final Map<String,Cycle> worlds=new HashMap<>();
    final Map<UUID,BossBar> bars=new HashMap<>();
    final Map<UUID,Integer> shown=new HashMap<>();
    final String[] effects={"","mythic","rare","mutation","divine","boss","sell","luck","luck","sell","xp","treasure","all"};
    final Path file;
    int seconds;
    Ocean(Journey journey){
        j=journey;c=j.c;file=c.layout.root.resolve("data/oceans.yml");
        if(Files.exists(file))try{
            var y=Layout.load(file);
            for(String k:y.getKeys(false))worlds.put(k,Cycle.decode(y.getString(k)));
        }catch(Exception e){c.getLogger().warning("Ocean state: "+e);}
    }
    void save(){
        var y=new YamlConfiguration();
        worlds.forEach((k,v)->y.set(k,v.encode()));
        try{Layout.write(file,y.saveToString());}catch(Exception e){c.getLogger().warning("Ocean save: "+e);}
    }
    YamlConfiguration cfg(String f){return c.layout.get("events/"+f);}
    boolean setting(String k){return cfg("settings").getBoolean(k,true);}
    boolean announce(String k){return cfg("announcements").getBoolean(k,true);}
    int opt(String k,int d){return Math.clamp(cfg("scheduler").getInt(k,d),0,10080);}
    int minutes(String a,String b,int x,int y){
        int lo=Math.max(1,opt(a,x)),hi=Math.max(lo,opt(b,y));return 60*(lo+j.rng.nextInt(hi-lo+1));
    }
    int interval(){return minutes("min-minutes","max-minutes",30,90);}
    String group(int i){return i==0?"settings":i==5||i>=8?"special":"weather";}
    String key(int i){return i==0?"":EVENTS[i].toLowerCase(Locale.ROOT).replace(' ','-')+".";}
    String mode(int i){return cfg(group(i)).getString(key(i)+"mode","AUTO");}
    boolean allowed(int i,boolean manual){return j.on("events")&&Cycle.allowed(mode(0),mode(i),manual);}
    double number(String f,String k,double d){
        try{double n=Double.parseDouble(cfg(f).getString(k,""+d));if(Double.isFinite(n))return n;}catch(Exception ignored){}
        return d;
    }
    double factor(int i,String stat){
        if(i==0)return 1;
        String field=i==12?"all":stat;
        double cap=stat.equals("boss")?number("multipliers","boss-maximum",5):number("multipliers","maximum",3);
        return Math.max(1,Math.min(Math.min(100,cap),number(group(i),key(i)+field,1)));
    }
    String summary(int i){return i==0?"Calm":EVENTS[i]+" • "+effects[i]+" ×"+factor(i,effects[i])+(i==4?" • mutation ×"+factor(i,"mutation"):"");}
    Cycle state(World w){return worlds.computeIfAbsent(String.valueOf(w.getUID()),k->{var s=new Cycle();s.wait=interval();return s;});}
    int id(World w){var s=state(w);return allowed(s.id,s.manual)?s.active():0;}
    void begin(Cycle s,int i,boolean manual){
        if(i>0&&allowed(i,manual)&&s.start(i,minutes("duration-min","duration-max",5,15),
            manual||!announce("countdown")?0:opt("countdown-seconds",60),manual))save();
    }
    void tick(World w,int players){
        Cycle s=state(w);
        int cooldown=opt("cooldown-minutes",60)*60;
        if(s.id!=0&&!allowed(s.id,s.manual))s.stop(cooldown);
        if(players<opt("minimum-players",1)&&!s.manual)return;
        s.advance(cooldown);
        int weather=Cycle.natural(w.getFullTime(),w.hasStorm(),w.isThundering(),s.wet);
        s.wet=w.hasStorm()||w.isThundering();
        if(s.id==0&&allowed(0,false)){
            if(s.wait==0){
                int i=s.pick(j.rng,n->allowed(n,false)?optWeight(n):0);
                s.wait=i==0?60:interval();begin(s,i,false);
            }
            if(weather!=s.last&&s.id==0)begin(s,weather,false);
        }
        s.last=weather;
    }
    int optWeight(int i){return cfg(group(i)).getInt(key(i)+"weight",0);}
    boolean light(){return switch(cfg("settings").getString("performance","AUTO")){
        case "LOW"->true;case "AUTO"->Bukkit.getTPS()[0]<cfg("settings").getInt("low-tps",18);default->false;};}
    void second(){
        Map<World,Integer> counts=new HashMap<>();
        for(Player p:Bukkit.getOnlinePlayers())counts.merge(p.getWorld(),1,Integer::sum);
        counts.forEach(this::tick);
        if(++seconds%30==0)save();
        for(Player p:Bukkit.getOnlinePlayers()){
            UUID u=p.getUniqueId();Cycle s=state(p.getWorld());
            if(s.id==0||!allowed(s.id,s.manual)||!FishHelp.allowed(p::hasPermission,"use")){clear(u);continue;}
            boolean pending=s.warning>0;
            String line=summary(s.id)+" • "+(pending?j.en("Starts in ","Mulai dalam ")+s.warning:s.left)+"s";
            if(!Objects.equals(shown.put(u,pending?-s.id:s.id),pending?-s.id:s.id)){
                if(announce("title"))p.showTitle(Title.title(Component.text("✦ "+EVENTS[s.id]),Component.text(line)));
                if(announce("sound"))j.sound(p,"event","block.note_block.chime");
                if(!pending&&announce("particles")&&j.on("effects")&&!light())j.ring(p.getLocation(),0x52ffe0,16,1,0);
            }
            if(announce("bossbar")){
                BossBar bar=bars.computeIfAbsent(u,k->{var b=Bukkit.createBossBar(line,BarColor.PURPLE,BarStyle.SEGMENTED_12);b.addPlayer(p);return b;});
                bar.setTitle(line);bar.setProgress(pending?1:(double)s.left/s.duration);
            }else removeBar(u);
        }
    }
    void removeBar(UUID u){BossBar b=bars.remove(u);if(b!=null)b.removeAll();}
    void clear(UUID u){removeBar(u);shown.remove(u);}
    void shutdown(){save();bars.values().forEach(BossBar::removeAll);bars.clear();shown.clear();}
    void edit(Player p,String f,String k,Object value){
        var y=c.layout.get(f);Object old=y.get(k);
        try{y.set(k,value);Layout.write(c.layout.root.resolve(f+".yml"),y.saveToString());}
        catch(Exception e){y.set(k,old);p.sendMessage("Save failed • "+e.getMessage());}
    }
    void option(Player p,Journey.Page v,int slot,String f,String k,Object... choices){
        String now=c.layout.get(f).getString(k,"");
        int idx=0;for(int i=0;i<choices.length;i++)if(Objects.equals(now,""+choices[i])){idx=(i+1)%choices.length;break;}
        Object next=choices[idx];
        v.add(slot,Material.BOOK,k+" • "+now,()->{
            edit(p,f,k,next);
            if(f.equals("config")||f.startsWith("fishing/"))c.reload(p);
        },f,"→ "+next);
    }
    void panel(Player p,Journey.Page v,int n){
        var s=state(p.getWorld());
        String forecast=!allowed(0,false)?"—":s.warning>0?s.warning+"s":"~"+(s.wait+59)/60+" min";
        v.add(4,Material.CLOCK,summary(s.id),()->{},p.getWorld().getName()+" • "+mode(0),
            (s.warning>0?"Countdown "+s.warning:"Active "+s.left)+"s","Next roll • "+forecast,
            "History • "+s.history.stream().map(x->EVENTS[x]).toList());
        if(n==30||n==32){
            for(int x=1;x<=12;x++){
                int i=x;
                v.add(10+(i-1)%6+(i-1)/6*9,i==s.id?Material.NETHER_STAR:Material.COD,summary(i),
                    ()->{if(n==32)j.open(p,40+i);},mode(i),"Cooldown • "+s.cooldown[i]+"s");
            }
        }else if(n==31){
            v.add(11,Material.CLOCK,"Events",()->j.open(p,32));
            v.add(13,Material.NAME_TAG,"Marin",()->j.open(p,33));
            v.add(15,Material.FISHING_ROD,"Gameplay",()->j.open(p,34));
            option(p,v,21,"events/settings","mode","AUTO","MANUAL","DISABLED");
            option(p,v,23,"config","language",(Object[])Layout.codes);
            option(p,v,30,"journey/modules","events",true,false);
            v.add(32,Material.BOOK,"Reload",()->c.reload(p));
        }else if(n==33){
            int pos=10;
            for(String a:List.of("status","spawn","move","tp","remove"))
                v.add(pos++,Material.COMPASS,"Marin • "+a,()->{if(a.equals("remove"))j.open(p,35);else c.market.admin(p,new String[]{"npc",a});});
        }else if(n==35){
            v.add(22,Material.BARRIER,"Confirm • Remove Marin",()->{c.market.admin(p,new String[]{"npc","remove"});j.open(p,33);});
        }else if(n==34){
            option(p,v,10,"events/settings","performance","AUTO","LOW","FULL");
            option(p,v,11,"events/settings","anti-afk",true,false);
            option(p,v,12,"events/settings","pity",true,false);
            option(p,v,13,"events/announcements","particles",true,false);
            option(p,v,14,"fishing/settings","controls","BOTH","SPACE","RIGHT_CLICK");
            option(p,v,15,"journey/modules","market",true,false);
            option(p,v,16,"journey/modules","tournament",true,false);
            option(p,v,22,"journey/gameplay","meat-price",3,4,5,1,2);
            for(int i=0;i<6;i++){
                String k="weights."+Fishery.TIERS.get(i);
                int base=new int[]{550,270,120,45,14,1}[i];
                option(p,v,28+i,"fishing/rarity",k,base,base*2,base*3);
            }
        }else if(n>=41&&n<=52){
            int i=n-40;
            option(p,v,11,"events/"+group(i),key(i)+"mode","AUTO","MANUAL","DISABLED");
            option(p,v,15,"events/"+group(i),key(i)+effects[i],1.0,1.5,2.0,2.5,3.0,i==5?5.0:1.0);
            v.add(21,Material.EMERALD,"Start • "+EVENTS[i],()->{
                if(!allowed(i,true)||s.id!=0)p.sendMessage("Disabled / busy");else begin(s,i,true);
            });
            v.add(23,Material.BARRIER,"Stop • "+EVENTS[i],()->{if(s.id==i){s.stop(opt("cooldown-minutes",60)*60);save();}});
        }
        if(n>=32)v.add(45,Material.ARROW,"Admin",()->j.open(p,31));
    }
}
