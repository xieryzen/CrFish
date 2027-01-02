package studio.hexnity;

import java.util.*;
import java.time.*;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.boss.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.NamedTextColor;
import static studio.hexnity.Legends.*;
import static studio.hexnity.MarinMenu.*;
import studio.hexnity.CrFish.Round;

final class Journey implements Listener {
 final CrFish c;
 final Ocean ocean;
 final NamespacedKey mutation;
 final Random rng;
 final Set<UUID> viewing=new HashSet<>();
 final Map<UUID,Long> standings=new LinkedHashMap<>();
 final Map<UUID,String> names=new HashMap<>();
 final Map<UUID,Integer> events=new HashMap<>();
 final Map<UUID,Integer> clocks=new HashMap<>();
 final String[] zones={"Coral Reef","Frozen Lake","Deep Ocean","Volcanic Depths","Abyssal Sea","Celestial Waters"};
 final String[] upgrades={"Auto-Fish","Nether Fisher","Tempest Lure","Line Weaver"};
 final String[] contests={"Weight","Rarity","Count","Value"};
 final String[] titles={"","Deckhand","Reef Scout","Deep Hunter","Leviathan"};
 final java.nio.file.Path journal;
 final Set<String> discovered=new HashSet<>();
 long interval; boolean dirty;
 final java.nio.file.Path scoreboard;
 void saveBoard(){
  if(!dirty)return;
  StringBuilder text=new StringBuilder().append(interval).append("\n");
  standings.forEach((id,score)->text.append(id).append(" ").append(score).append(" ").append(names.get(id)).append("\n"));
  try{Layout.write(scoreboard,text.toString());dirty=false;}
  catch(Exception e){c.getLogger().warning("Tournament: "+e);}
 }
 void loadBoard(){
  try{
   if(!java.nio.file.Files.exists(scoreboard))return;
   List<String> lines=java.nio.file.Files.readAllLines(scoreboard);
   if(lines.isEmpty()||!lines.get(0).equals(""+interval))return;
   for(int i=1;i<lines.size();i++){
    String[] row=lines.get(i).split(" ",3);UUID id=UUID.fromString(row[0]);
    long n=Long.parseLong(row[1]);if(n<1||type()==1&&n>7)continue;
    names.put(id,row[2]);standings.put(id,n);
   }
  }catch(Exception e){c.getLogger().warning("Tournament: "+e);}
 }
 Journey(CrFish plugin){
  c=plugin;rng=c.random;ocean=new Ocean(this);mutation=key("mutation");interval=period();
  scoreboard=c.layout.root.resolve("data/tournament.txt");loadBoard();
  journal=c.layout.root.resolve("data/discoveries.txt");
  try{if(java.nio.file.Files.exists(journal))discovered.addAll(java.nio.file.Files.readAllLines(journal));}
  catch(Exception ex){c.getLogger().warning(ex.toString());}
  Bukkit.getPluginManager().registerEvents(this,c);
  Bukkit.getScheduler().runTaskTimer(c,this::second,20,20);
  Bukkit.getScheduler().runTaskTimer(c,this::saveBoard,600,600);
 }
 NamespacedKey key(String id){return new NamespacedKey(c,id);}
 boolean on(String m){return c.layout.get("journey/modules").getBoolean(m,true);}
 int cfg(String m,int def,int max){return Math.clamp(c.layout.get("journey/gameplay").getInt(m,def),0,max);}
 int fx(String m,int def,int max){return Math.clamp(c.layout.get("journey/effects").getInt(m,def),1,max);}
 boolean fx(String m){return c.layout.get("journey/effects").getBoolean(m,true);}
 String en(String a,String b){return c.code.equals("id")?b:a;}
 int get(Player p,String k){return c.stat(p,"j_"+k);}
 void set(Player p,String k,int v){p.getPersistentDataContainer().set(key("j_"+k),PersistentDataType.INTEGER,v);}
 int inc(Player p,String k,int v){int n=Math.clamp((long)get(p,k)+v,0,Integer.MAX_VALUE);set(p,k,n);return n;}
 String read(Player p,String k){return p.getPersistentDataContainer().getOrDefault(key("j_"+k),PersistentDataType.STRING,"");}
 void write(Player p,String k,String s){p.getPersistentDataContainer().set(key("j_"+k),PersistentDataType.STRING,s);}
 boolean pay(Player p,long n){
  return c.change(p,n);
 }
 void all(String s){for(Player a:Bukkit.getOnlinePlayers())a.sendMessage(Component.text(s,NamedTextColor.GOLD));}
 int tide(World w){return ocean.id(w);}
 int price(Player p,String spec,int m){
  int base=price(spec,m);
  return p==null?base:(int)Math.min(99999,Math.round(base*ocean.factor(tide(p.getWorld()),"sell")));
 }
 int price(String spec,int m){
  int pct=on("market")?market(System.currentTimeMillis()/3600000,spec.split("/")[0]):100;
  return rate(c.fishery.price(spec),m,pct);
 }
 int zone(Location l){
  if(!on("zones"))return -1;
  var w=l.getWorld();String s=w.getBiome(l.getBlockX(),l.getBlockY(),l.getBlockZ()).getKey().getKey();
  if(s.contains("frozen")||s.contains("snow")||s.contains("ice"))return 1;
  if(s.contains("nether")||s.contains("basalt")||s.contains("warped")||s.contains("crimson")||s.contains("soul_sand"))return 3;
  if(l.getBlockY()<30)return 4;
  if(s.contains("deep"))return 2;
  if(s.contains("warm"))return 0;
  return 5;
 }
 boolean has(Player p,int i){return on("upgrades")&&get(p,"perk"+i)>0;}
 String rod(Rod r){return r==null?"classic":r.id();}
 int level(Player p,String id){return on("progression")?Math.min(100,get(p,"xp_"+id)/Math.max(1,cfg("xp-level",100,100000))):0;}
 int tier(int i){return Fishery.TIERS.indexOf(c.fish.get(i).split("/")[2]);}
 int roll(int b,Rod r,int ev){
  return c.fishery.draw(rng,b,r,ocean.factor(ev,"luck"),ocean.factor(ev,"rare"),ocean.factor(ev,"mythic"));
 }
 int select(Player p,Location l,int b,Rod r){
  int ev=tide(l.getWorld());
  int best=roll(b,r,ev);if(b==0)return best;
  int z=zone(l);
  int bonus=level(p,rod(r))/2+(ocean.setting("pity")?Math.min(60,get(p,"dry")/5*10):0)+(on("streak")?Math.min(12,get(p,"streak")):0);
  if(on("progression")&&get(p,"rune_"+rod(r))==1)bonus+=15;
  if(rng.nextInt(100)<bonus){int alt=roll(b,r,ev);if(tier(alt)>tier(best))best=alt;}
  if(z>=0&&rng.nextInt(4)==0){
   int alt=roll(b,r,ev);if(alt%6==z&&tier(alt)>=tier(best))best=alt;
  }
  return best;
 }
 boolean odds(String k,int def,double factor){return rng.nextInt(10000)<cfg(k,def,10000)*factor;}
 void start(Player p,Round r,int b){
  tempo(r);r.baited=b>0;
  if(has(p,0)&&ocean.setting("anti-afk")&&get(p,"total")%5==4)p.sendMessage(en("Reel manually this round","Tarik manual kali ini"));
  r.rodId=rod(r.bonus);r.zone=zone(r.hook);r.event=tide(p.getWorld());r.tier=tier(r.index);
  r.boss=b>0&&on("boss")&&odds("boss",150,ocean.factor(r.event,"boss"));
  if(r.boss)r.tier=Math.max(4,r.tier);
  r.divine=r.tier==5&&odds("divine",250,ocean.factor(r.event,"divine"));
  if(r.divine)r.tier=6;
  if(r.boss){
   r.bar=Bukkit.createBossBar("Abyss • I",BarColor.PURPLE,BarStyle.SEGMENTED_12);r.bar.addPlayer(p);
   for(Player a:Bukkit.getOnlinePlayers())if(near(a,r.hook,16)){r.bar.addPlayer(a);if(a!=p)a.sendActionBar(Component.text(en("Sneak + use a rod to help","Jongkok dan gunakan joran untuk membantu")));}
  }
  if(epic(r)&&fx("warning")){
   p.sendActionBar(Component.text(en("Something powerful is approaching...","Ada sesuatu yang kuat mendekat..."),NamedTextColor.GOLD));
   sound(p,"warning-sound","block.amethyst_block.chime");
  }
 }
 void tempo(Round r){
  var settings=c.layout.get("fishing/reel");
  int min=Math.clamp(settings.getInt("min-period-ticks",64),36,180);
  int max=Math.clamp(settings.getInt("max-period-ticks",80),min,180);
  r.randomize(rng,min,max,Math.clamp(settings.getInt("rotations",5),3,10));
 }
 int limit(Player p,Round r){return r.deadline+20*r.helpers.size()+(has(p,3)?36:0)+level(p,r.rodId)/3;}
 int length(Player p,Round r,int cm){return Math.min(100,cm+level(p,r.rodId)/10+(on("progression")&&get(p,"rune_"+r.rodId)==2?8:0));}
 boolean next(Player p,Round r){
  if(!r.boss||r.phase==2)return false;
  tempo(r);r.phase++;r.tick=r.hits=0;r.lastInput=-10;Arrays.fill(r.sparks,-99);r.sparks[0]=0;
  r.bar.setTitle("Abyss • "+(r.phase+1)+"/3");p.playSound(p.getLocation(),"entity.elder_guardian.curse",.4f,1);return true;
 }
 void end(Round r){if(r==null)return;if(r.bar!=null)r.bar.removeAll();if(r.tether!=null&&r.tether.isValid())r.tether.remove();}
 void lost(Player p,Round r){end(r);set(p,"streak",0);}
 boolean epic(Round r){return on("effects")&&r.tier>=4;}
 boolean near(Player p,Location l,int radius){return p.getWorld()==l.getWorld()&&p.getLocation().distanceSquared(l)<=radius*radius;}
 void sound(Player p,String k,String def){if(fx("sounds"))p.playSound(p.getLocation(),c.layout.get("journey/effects").getString(k,def),.7f,1);}
 void dust(Location at,int color,float size){
  if(at.isChunkLoaded())at.getWorld().spawnParticle(Particle.DUST,at,1,0,0,0,0,new Particle.DustOptions(Color.fromRGB(color),size));
 }
 void ring(Location l,int color,int n,double radius,double phase){
  if(ocean.light())n=Math.min(n,6);
  for(int i=0;i<n;i++){double a=phase+2*Math.PI*i/n;dust(l.clone().add(Math.cos(a)*radius,.14,Math.sin(a)*radius),color,.86f);}
 }
 void cast(Player p,FishHook hook){
  ripple(hook);
  int pct=100-level(p,rod(c.equipped(p)))/4-(has(p,2)&&p.getWorld().hasStorm()?35:0);
  hook.setWaitTime(Math.max(1,hook.getMinWaitTime()*pct/100),Math.max(1,hook.getMaxWaitTime()*pct/100));
 }
 void ripple(FishHook h){
  if(!on("effects"))return;
  new BukkitRunnable(){int tick;
   public void run(){
    if(++tick>25||!h.isValid()){cancel();return;}
    if(h.isInWater()){ring(h.getLocation(),0x96eaff,14,.58,0);cancel();}
   }
  }.runTaskTimer(c,4,2);
 }
 void pulse(Player p,Round r){
  if(r.tether!=null&&r.tether.isValid()&&r.tether.getWorld()==r.hook.getWorld())r.hook=r.tether.getLocation();
  if(r.boss&&on("effects")&&r.tick==1&&r.hook.isChunkLoaded()){
   ItemDisplay leap=model(r.hook,c.item(c.fish.get(r.index),false));
   new BukkitRunnable(){int frame;
    public void run(){
     if(!leap.isValid()||frame>=20||c.rounds.get(p.getUniqueId())!=r){remove(leap);cancel();return;}
     Location pos=r.hook.clone().add(0,2*Math.sin(Math.PI*frame/20),0);pos.setYaw(18*frame);
     if(!pos.isChunkLoaded()||!leap.teleport(pos)){remove(leap);cancel();return;}frame+=2;
    }
   }.runTaskTimer(c,1,2);
  }
  if(r.bar!=null)r.bar.setProgress(1-(4*r.phase+r.hits)/12.0);
  if(has(p,0)&&(!ocean.setting("anti-afk")||get(p,"total")%5!=4)&&!r.boss&&r.tick>0&&!r.complete()&&r.gap()==0)r.hit();
  if(!on("effects")||r.tick%4!=0||!r.hook.isChunkLoaded())return;
  int color=r.tier>=4?0xffc539:COLORS[r.tier];
  double a=r.tick*.19;
  if(r.tier>0)ring(r.hook,color,Math.min(fx("points",10,24),3+r.hits*2),.45+.1*r.hits,a);
  for(int i=0;i<4;i++)dust(r.hook.clone().add(Math.cos(a)*(.55+i*.08),-.23,Math.sin(a)*(.55+i*.08)),0x153548,1.15f);
  if(epic(r)){
   for(int j=0;j<=r.hits;j++)dust(r.hook.clone().add(Math.cos(a+j)*.45,.22+j*.26,Math.sin(a+j)*.45),color,1.2f);
  }
 }
 void celebrate(Player p,Round r,ItemStack it,int w){
  if(!on("effects"))return;
  Location at=r.hook.clone();String name=c.tr("items."+c.fish.get(r.index).split("/")[0]);
  int color=COLORS[r.tier],mut=it.getItemMeta().getPersistentDataContainer().getOrDefault(mutation,PersistentDataType.INTEGER,0);
  if(mut>0)ring(at,TINT[mut],14,1.45,.2);
  if(!epic(r)){if(r.event==2||r.event==4)ring(at,r.event==2?0x77bcff:0x44ffd9,12,.74,.6);if(r.tier>0)ring(at,color,12,1,0);if(fx("sounds"))p.playSound(p.getLocation(),"block.note_block.chime",.6f,.7f+r.tier*.25f);return;}
  String rank=RANK[r.tier]+(r.boss?" • BOSS":"");
  if(!r.demo&&fx("broadcast"))all("✦ "+rank+" • "+(on("titles")?titles[get(p,"title")]+" ":"")+p.getName()+" • "+MUT[mut]+" "+name+" • "+Weighing.kg(w)+" kg");
  p.showTitle(net.kyori.adventure.title.Title.title(Component.text("✦ "+rank+" ✦",NamedTextColor.GOLD),Component.text(name+" • "+Weighing.kg(w)+" kg")));
  int radius=fx("radius",32,64);
  for(Player a:Bukkit.getOnlinePlayers())if((!r.demo||p==a)&&near(a,at,radius))sound(a,"victory-sound","ui.toast.challenge_complete");
  if(!at.isChunkLoaded())return;
  int duration=fx("duration-ticks",60,120),points=fx("points",10,24),height=fx("height",16,40);
  ItemDisplay d=model(at,it);d.setViewRange(radius/64f);
  new BukkitRunnable(){int tick;
   public void run(){
    if(!d.isValid()||!at.isChunkLoaded()||tick>=duration||!p.isOnline()||p.getWorld()!=at.getWorld()){remove(d);cancel();return;}
    double u=(double)tick/duration,a=tick*.23;
    Location pos=at.clone().add(0,.3+1.6*Math.sin(Math.PI*u),0);
    if(u>.72){double f=(u-.72)/.28;pos.multiply(1-f).add(p.getEyeLocation().multiply(f));}
    pos.setYaw(tick*12f);if(!pos.isChunkLoaded()||!d.teleport(pos)){remove(d);cancel();return;}
    if(tick%4==0)ring(at,color,points, .5+(tick%20)*.1,a);
    int pattern=r.index%6;
    if(tick%4==0)for(int j=0;j<=pattern;j++){
     double spin=a+Math.PI*2*j/(1+pattern);
     dust(pos.clone().add(Math.sin(spin),Math.sin(spin*2)*.5,Math.cos(spin)),0xfff5cc,1.3f);
    }
    if(r.tier>=5&&tick%12==0){
     for(int j=0;j<height;j++)dust(at.clone().add(Math.sin(j*8+a)*.46,j,Math.cos(j*4+a)*.46),r.divine?0xffe472:0xff2040,1.9f);
    }
    for(int i=0;i<points;i++){
     double f=(i+(tick%8)/8.)/points;
     double x=Math.cos(a+f*9)*.32,z=Math.sin(a+f*9)*.32;
     var l=at.clone().add(x,height*f*Math.min(1,u*5),z);
     if(l.getBlockY()>=at.getWorld().getMaxHeight())continue;
     dust(l,i%3==0?0xfff9dc:color,1.65f);
     if(i%4==0)dust(pos.clone().add(x,.3,z),mut>0?TINT[mut]:color,1);
    }
    if(tick%6==0)at.getWorld().spawnParticle(Particle.END_ROD,pos,5,.35,.4,.35,.055);
    tick+=2;
   }
  }.runTaskTimer(c,1,2);
 }
 ItemDisplay model(Location at,ItemStack it){var d=at.getWorld().spawn(at,ItemDisplay.class);d.setPersistent(false);d.setTeleportDuration(2);d.setItemStack(it);c.displays.add(d);return d;}
 void remove(ItemDisplay d){c.displays.remove(d);d.remove();}
 int day(){return (int)LocalDate.now(ZoneId.of("Asia/Jakarta")).toEpochDay();}
 void toast(Player p,String name){
  p.sendActionBar(Component.text("✦ "+name+" ✦",NamedTextColor.GOLD));
  if(fx("sounds"))p.playSound(p.getLocation(),"entity.player.levelup",.5f,1.5f);
 }
 void calendar(Player p){
  int day=day();if(day!=get(p,"day")){set(p,"day",day);set(p,"daily",0);set(p,"paid",0);}
  if(get(p,"season")!=day/30){set(p,"season",day/30);set(p,"progress",0);set(p,"claimed",0);}
 }
 long period(){return System.currentTimeMillis()/(60000L*Math.max(1,cfg("tournament-minutes",30,1440)));}
 int type(){return Math.floorMod(interval,4);}
 List<UUID> board(){return standings.keySet().stream().sorted(Comparator.comparingLong((UUID id)->standings.get(id)).reversed()).limit(5).toList();}
 void settle(){
  if(period()==interval)return;
  if(on("tournament")&&period()==interval+1)for(UUID id:standings.keySet().stream().sorted(Comparator.comparingLong((UUID id)->standings.get(id)).reversed()).toList()){
   Player a=Bukkit.getPlayer(id);if(a==null)continue;
   int prize=cfg("tournament-prize",750,999999);
   if(pay(a,prize)){all("⚓ "+contests[type()]+" • "+a.getName()+" +"+prize);break;}
  }
  standings.clear();names.clear();interval=period();dirty=true;saveBoard();
 }
 void second(){
  ocean.second();
  settle();
  for(Player p:Bukkit.getOnlinePlayers()){
   UUID id=p.getUniqueId();
   if(!p.hasPermission("crfish.use")&&!p.hasPermission("crfish.admin"))continue;
   int ev=tide(p.getWorld());Integer old=events.put(id,ev);
   if(ev!=0&&!Objects.equals(ev,old))p.sendActionBar(Component.text("✦ "+EVENTS[ev],NamedTextColor.GOLD));
   int n=get(p,"auto");
   if(on("autosell")&&n>0&&p.hasPermission("crfish.sell")&&canAuto(p,n)&&clocks.merge(id,1,Integer::sum)>=60*n){
    clocks.remove(id);meat(p);
   }
   if(p.getOpenInventory().getTopInventory().getHolder() instanceof Page v&&!v.lock&&(v.theme!=c.theme(p)||v.simple!=c.basic(p)))open(p,v.mode,v.leaf);
  }
 }
 boolean canAuto(Player p,int n){return n==5||((n==1||n==2)&&p.hasPermission("crfish.auto."+n));}
 void meat(Player p){
  int n=get(p,"meat"),value=Math.max(1,cfg("meat-price",3,1000));
  if(n>0&&c.allowed(p,"sell")&&pay(p,(long)n*value)){set(p,"meat",0);p.sendActionBar(Component.text("Fish Meat • +"+((long)n*value)));}
 }
 void caught(Player p,Round r,ItemStack it,String id,int weight){
  calendar(p);int m=on("mutations")&&odds("mutation",500,ocean.factor(r.event,"mutation"))?mutation(rng.nextInt(100)):0;
  var meta=it.getItemMeta();var lore=new ArrayList<Component>(meta.lore());
  if(m>0){meta.getPersistentDataContainer().set(mutation,PersistentDataType.INTEGER,m);lore.add(Component.text("✧ "+MUT[m]+" ×"+MULT[m],NamedTextColor.AQUA));inc(p,"mutants",1);}
  if(r.boss||r.divine)meta.getPersistentDataContainer().set(key("special"),PersistentDataType.STRING,r.divine?"Divine":"Abyss");
  if(r.boss||r.divine)lore.add(Component.text("✦ "+RANK[r.tier]+(r.boss?" • Abyss":" "),NamedTextColor.GOLD));
  if(r.event==2||r.event==4){
   String variant=r.event==2?"Stormborn":"Aurora";
   meta.displayName(Component.text(variant+" "+c.tr("items."+id),NamedTextColor.AQUA));
   lore.add(Component.text(EVENTS[r.event],NamedTextColor.AQUA));
   meta.getPersistentDataContainer().set(key("variant"),PersistentDataType.STRING,variant);
  }
  meta.lore(lore);it.setItemMeta(meta);
  if(get(p,"fish_"+id)==0)inc(p,"dex",1);
  if(r.baited)set(p,"dry",r.tier>=3?0:Math.min(30,get(p,"dry")+1));
  if(get(p,"best_"+id)>0&&weight>get(p,"best_"+id))toast(p,en("Personal best","Rekor pribadi")+" • "+Weighing.kg(weight)+" kg");
  inc(p,"fish_"+id,1);set(p,"best_"+id,Math.max(weight,get(p,"best_"+id)));
  int count=inc(p,"total",1);
  if(on("autosell"))inc(p,"meat",1);
  if(on("pass"))inc(p,"progress",1);
  if(on("quest"))inc(p,"daily",1);
  int streak=on("streak")?inc(p,"streak",1):0;
  boolean perfect=r.misses==0&&on("perfect")&&(!has(p,0)||r.boss);
  if(perfect)inc(p,"perfect",1);
  int xp=10+3*r.tier+Math.min(10,streak)+(perfect?10:0);
  xp=(int)Math.round(xp*ocean.factor(r.event,"xp"));
  int level=level(p,r.rodId);
  if(on("progression"))inc(p,"xp_"+r.rodId,xp);
  if(level(p,r.rodId)>level)toast(p,r.rodId+" Lv."+level(p,r.rodId));
  if(on("journal"))write(p,"log"+count%9,MUT[m]+" "+id+" • "+Weighing.kg(weight)+" kg");
  if(r.boss){
   inc(p,"boss",1);
   for(UUID helper:r.helpers){Player a=Bukkit.getPlayer(helper);if(a!=null&&near(a,r.hook,16)&&pay(a,50))a.sendMessage("Abyss • +50");}
  }
  if(r.tier>=4)inc(p,"rare",1);
  if(on("discovery")&&discovered.add(id)){
   try{Layout.write(journal,String.join("\n",discovered));all("✧ "+p.getName()+" • "+en("First discovery","Penemu pertama")+" • "+c.tr("items."+id));}
   catch(Exception ex){c.getLogger().warning(ex.toString());}
  }
  long value=Weighing.value(price(c.fish.get(r.index),m),weight);
  boolean treasure=on("treasure")&&odds("treasure",200,ocean.factor(r.event,"treasure"));
  long bonus=(r.boss?250:0)+(treasure?100:0)+(perfect?5:0);
  if(bonus>0&&pay(p,bonus))p.sendMessage(Component.text((treasure?"✦ Treasure ":"")+(perfect?"Perfect! ":"")+"+"+bonus+" "+c.tr("coins"),NamedTextColor.GOLD));
  if(on("tournament")&&p.getGameMode()==GameMode.SURVIVAL){
   settle();dirty=true;UUID uuid=p.getUniqueId();names.put(uuid,p.getName());
   standings.put(uuid,score(type(),standings.getOrDefault(uuid,0L),weight,r.tier,value));
  }
 }
 void close(){for(Player p:Bukkit.getOnlinePlayers())if(p.getOpenInventory().getTopInventory().getHolder() instanceof Page)p.closeInventory();}
 void stop(){ocean.shutdown();saveBoard();close();for(var r:c.rounds.values())end(r);}
 @EventHandler public void quit(org.bukkit.event.player.PlayerQuitEvent e){
  UUID id=e.getPlayer().getUniqueId();ocean.clear(id);events.remove(id);clocks.remove(id);cooldown.remove(id);
 }
 void display(Player p,int i,boolean swim){
  UUID id=p.getUniqueId();if(!on("gallery")||!viewing.add(id))return;
  Location at=p.getEyeLocation();at.add(at.getDirection().multiply(2.6));if(!at.isChunkLoaded()){viewing.remove(id);return;}
  ItemDisplay d=model(at,c.item(c.fish.get(i),false));
  new BukkitRunnable(){int age;
   public void run(){
    if(!p.isOnline()||!near(p,at,20)||!d.isValid()||age>600){viewing.remove(id);remove(d);cancel();return;}
    double a=age*.045;Location pos=at.clone();
    if(swim){pos.add(Math.cos(a),.26*Math.sin(a*2),Math.sin(a));pos.setYaw((float)Math.toDegrees(-a));}
    else pos.setYaw(age*1.5f);
    if(!pos.isChunkLoaded()||!d.teleport(pos)){viewing.remove(id);remove(d);cancel();return;}
    if(age%10==0&&on("effects"))ring(at.clone().add(0,-.55,0),COLORS[tier(i)],10,swim?1.4:.55,a);
    age+=2;
   }
  }.runTaskTimer(c,1,2);
 }
 final class Page implements InventoryHolder {
  Inventory inv;int theme,mode,leaf;boolean lock,simple;
  final Map<Integer,Runnable> actions=new HashMap<>();
  public Inventory getInventory(){return inv;}
  void place(int n,ItemStack it,Runnable action){inv.setItem(n,it);actions.put(n,action);}
  void add(int n,Material mat,String name,Runnable action,String... lines){
   var it=c.button(mat,name);var meta=it.getItemMeta();List<Component> list=new ArrayList<>();
   for(String s:lines)list.add(Component.text(s,NamedTextColor.AQUA));meta.lore(list);it.setItemMeta(meta);place(n,it,action);
  }
 }
 @EventHandler public void drag(InventoryDragEvent e){if(e.getView().getTopInventory().getHolder() instanceof Page)e.setCancelled(true);}
 @EventHandler public void click(InventoryClickEvent e){
  if(!(e.getView().getTopInventory().getHolder() instanceof Page v))return;
  e.setCancelled(true);Runnable action=v.actions.get(MarinMenu.pageSlot(v.mode,v.simple,e.getRawSlot()));
  if(action==null||v.lock||(e.getClick()!=ClickType.LEFT&&e.getClick()!=ClickType.RIGHT)||!(e.getWhoClicked() instanceof Player p))return;
  v.lock=true;
  Bukkit.getScheduler().runTask(c,()->{
   if(!p.isOnline()||p.getOpenInventory().getTopInventory().getHolder()!=v)return;
   v.lock=false;if(!c.allowed(p,v.mode>=31?"admin":"use")){p.closeInventory();return;}
   action.run();
   if(p.getOpenInventory().getTopInventory().getHolder()==v)open(p,v.mode,v.leaf);
  });
 }
 void stash(Player p,int pos){
  String k="bag"+pos;var bag=p.getInventory();String val=read(p,k);
  if(val.isEmpty()){
   var it=bag.getItemInMainHand();if(c.catchStack(it)==null){p.sendMessage(en("Hold a CrFish catch","Pegang ikan CrFish"));return;}
   String encoded=Base64.getEncoder().encodeToString(it.serializeAsBytes());
   if(encoded.length()>32000)return;
   write(p,k,encoded);bag.setItem(bag.getHeldItemSlot(),null);
  }else{
   int free=bag.firstEmpty();if(free<0){p.sendMessage(c.tr("full"));return;}
   ItemStack it=ItemStack.deserializeBytes(Base64.getDecoder().decode(val));
   bag.setItem(free,it);write(p,k,"");
  }
 }
 boolean exchange(Player p,int i){
  int n=(i+1)*3;var bag=p.getInventory();int total=0;
  for(int j=0;j<36;j++){var st=c.catchStack(bag.getItem(j));if(st!=null)total+=st.count();}
  if(total<n){p.sendMessage(c.tr("missing"));return false;}
  for(int j=0;j<36&&n>0;j++){
   var it=bag.getItem(j);if(c.catchStack(it)==null)continue;
   int take=Math.min(it.getAmount(),n);n-=take;
   if(take==it.getAmount())bag.setItem(j,null);else{it.setAmount(it.getAmount()-take);bag.setItem(j,it);}
  }
  return true;
 }
 // Bitmap advances are 255 px. Each layer starts 43 px left of the chest.
 Component stall(int theme,int panel,String text){
  Component out=Component.empty();
  for(int glyph:new int[]{theme,16+panel,15})
   out=out.append(c.shift(-51)).append(Component.text(String.valueOf((char)(0xed00+glyph)),NamedTextColor.WHITE)
    .font(Key.key("crfish:stall")).shadowColor(net.kyori.adventure.text.format.ShadowColor.none())).append(c.shift(-204));
  return out.append(c.shift(-8)).append(c.line(88,4,text.substring(0,Math.min(text.length(),24))).color(NamedTextColor.WHITE));
 }
 void skin(Page v,int slot,int j){
  var icon=v.inv.getItem(slot);if(icon==null)return;
  var m=icon.getItemMeta();m.setItemModel(new NamespacedKey("crfish","nav_"+j));icon.setItemMeta(m);v.inv.setItem(slot,icon);
 }
 Component heading(Player p,int n,String name){
  if(c.basic(p))return Component.text(name);
  int panel=n>=41?41:n>=20&&n<24?20:n;
  Component header=stall(c.theme(p),panel,name);
  if(n!=0)header=header.append(c.line(88,112,"MENU").color(NamedTextColor.BLACK));
  if(n==0){
   String[] shortNames=c.code.equals("id")?ID:EN;
   for(int i=0;i<HOME_SLOTS.length;i++)
    header=header.append(c.line(43+18*(HOME_SLOTS[i]%9),22+18*(HOME_SLOTS[i]/9),shortNames[i]).color(i==12?NamedTextColor.GOLD:NamedTextColor.WHITE));
  }else if(n==5||n==6){
   String[] names=n==5?new String[]{"Auto","Lava","Rain","Line"}:new String[]{"Off","5 min","2 min","1 min"};
   for(int i=0;i<4;i++)header=header.append(c.line(34+i*36,73,names[i]).color(NamedTextColor.WHITE));
  }
  return header;
 }
 void home(Player p,Page v,String[] labels,String wallet,String xp,int dex){
  c.finish(p.getUniqueId());
  Material[] icons={Material.NAME_TAG,Material.COD,Material.BOOK,Material.COMPASS,Material.CLOCK,
   Material.BOOK,Material.EMERALD,Material.FISHING_ROD,Material.GOLD_INGOT,Material.CHEST,
   Material.IRON_INGOT,Material.CLOCK,Material.BARRIER,Material.NETHER_STAR,Material.BOOK};
  int[] skinIds={12,13,8,14,15,1,2,3,16,5,4,6,11,7,9};
  for(int i=0;i<HOME_SLOTS.length;i++){
   int slot=HOME_SLOTS[i],target=DEST[i];
   String name=switch(target){
    case -1->en("Close","Tutup");
    case 3->c.say("buy");case 17->c.say("sell");
    case 16->"Marin • "+c.say("tip");case 30->"Living Oceans";
    case 9->en("Daily quest","Misi harian");default->labels[target];};
   String info=switch(target){
    case 1,3,17->wallet;case 2->dex+"/40";case 4->xp;case 6->"Fish Meat ×"+get(p,"meat");
    case 9->get(p,"daily")+"/"+cfg("daily-target",10,10000);
    case 16->c.say("how");case 30->ocean.summary(tide(p.getWorld()));default->name;};
   v.add(slot,icons[i],name,()->{
    if(target==-1)p.closeInventory();
    else if(target==17){if(c.allowed(p,"sell"))c.new Shop().show(p,1);}
    else open(p,target);
   },info);
   if(!c.basic(p)){
    if(skinIds[i]>=0)skin(v,slot,skinIds[i]);
    for(int k=1;k<3;k++)v.actions.put(slot+k,v.actions.get(slot));
   }
  }
 }
 void open(Player p,int n){open(p,n,n==12?1:0);}
 void open(Player p,int n,int leaf){
  if(n>=31&&!c.allowed(p,"admin"))return;
  if(!c.allowed(p,"use"))return;
  if(n==3||n==4){c.new Shop().show(p,n==3?0:6);return;}
  calendar(p);Page v=new Page();v.mode=n;v.leaf=leaf;v.theme=c.theme(p);v.simple=c.basic(p);
  String[] labels={"Fishing Menu","Profile","Fishing Dex","Fish Shop","Rods","Upgrades","Autosell","Backpack","Achievements","Marin","Tournament","Journal","Fishing Dex","Trophy","Aquarium","Rod Mastery"};
  if(c.code.equals("id"))labels=new String[]{"Menu Pancing","Profil","Koleksi Ikan","Fish Shop","Joran","Peningkatan","Jual Otomatis","Tas","Pencapaian","Marin","Turnamen","Jurnal","Koleksi Ikan","Trofi","Akuarium","Level Joran"};
  String title=n==16?"Marin":n>=30?(n==30?"Living Oceans":n>=41?EVENTS[n-40]:switch(n){case 32->"Events";case 33->"Marin";case 34->"Gameplay";case 35->en("Remove Marin?","Hapus Marin?");default->"CrFish Admin";}):n>=20?en("Confirm","Konfirmasi"):labels[n];
  if(n==2||n==12||n==13||n==14)title+="  "+(leaf+1)+"/3";
  Component screen=heading(p,n,title);
  if(!v.simple&&(n==2||n==12||n==13||n==14))
   screen=screen.append(c.line(88,76,Fishery.TIERS.get(leaf*2)+" / "+Fishery.TIERS.get(leaf*2+1)).color(NamedTextColor.WHITE));
  v.inv=Bukkit.createInventory(v,54,screen);
  int dex=get(p,"dex");String id=rod(c.equipped(p));int lv=level(p,id);
  String wallet=c.tr("balance")+" "+c.displayBalance(p),xp=id+" • Lv."+lv+" • "+get(p,"xp_"+id)+" XP";
  if(n!=0){
   if(c.basic(p))v.add(49,Material.COMPASS,"Menu",()->open(p,0),wallet);
   else for(int back=48;back<=50;back++)v.actions.put(back,()->open(p,0));
  }
  if(n>=30){ocean.panel(p,v,n);p.openInventory(v.inv);return;}
  if(n==0){
   home(p,v,labels,wallet,xp,dex);
  }else if(n==16){
   v.add(13,Material.FISHING_ROD,c.say("tip"),()->{},c.say("how"));
   v.add(20,Material.EMERALD,c.say("buy"),()->open(p,3));
   v.add(22,Material.BOOK,labels[2],()->open(p,2));
   v.add(24,Material.GOLD_INGOT,c.say("sell"),()->{if(c.allowed(p,"sell"))c.new Shop().show(p,1);},wallet);
   v.add(31,Material.COD,en("Daily quest","Misi harian"),()->open(p,9));
  }else if(n==1){
   int z=zone(p.getLocation());
   v.add(13,Material.NAME_TAG,p.getName(),()->{},wallet,"Dex "+dex+"/40","Record "+Weighing.kg(c.stat(p,"record"))+" kg","Streak "+get(p,"streak"),(z<0?"":zones[z])+" • "+EVENTS[tide(p.getWorld())]);
   v.add(20,Material.FISHING_ROD,labels[15],()->open(p,15),xp);
   if(on("journal"))v.add(22,Material.BOOK,labels[11],()->open(p,11));
   if(on("titles"))v.add(24,Material.NAME_TAG,"Title • "+titles[get(p,"title")],()->set(p,"title",(get(p,"title")+1)%(1+Math.min(4,dex/10))),en("Cycle every 10 discoveries","Gelar baru tiap 10 penemuan"));
   if(!c.vaultMode&&FishHelp.allowed(p::hasPermission,"convert")&&c.layout.get("shop/exchange").getBoolean("enabled",false))
    v.add(30,Material.GOLD_INGOT,"Vault • "+wallet,()->{p.closeInventory();p.sendMessage("/fish convert "+c.layout.get("shop/exchange").getInt("coins-per-lot",100));},en("Exchange coins","Tukar koin"));
   v.add(32,Material.COMPASS,"Living Oceans",()->open(p,30),ocean.summary(tide(p.getWorld())));
   v.add(31,Material.CLOCK,labels[10],()->open(p,10));
  }else if(n==2||n==12||n==13||n==14){
   boolean gallery=n>=13;
   for(int j=0;j<14;j++){
    int slot=slot(j),i=Tides.fishAt(c.rows,leaf,slot);
    if(i<0)continue;
    String spec=c.fish.get(i),key=spec.split("/")[0];
    boolean known=get(p,"fish_"+key)>0;

    if(!known){v.add(slot,Material.PAPER,"???",()->{},c.tr("items."+c.baits.get(i/8).split("/")[0]),zones[i%6]+" +");if(!c.basic(p))skin(v,slot,10);continue;}
    var it=c.item(spec,false);var meta=it.getItemMeta();
    meta.lore(List.of(Component.text(RANK[tier(i)]+" • ×"+get(p,"fish_"+key)),Component.text("Best "+Weighing.kg(get(p,"best_"+key))+" kg"),Component.text(price(p,spec,0)+" / kg")));
    it.setItemMeta(meta);v.place(slot,it,()->{if(gallery){p.closeInventory();display(p,i,n==14);}else open(p,1);});
   }
   v.add(45,Material.ARROW,"<",()->open(p,n,(leaf+2)%3));
   v.add(53,Material.ARROW,">",()->open(p,n,(leaf+1)%3));
   if(!gallery){
    if(on("gallery")){v.add(47,Material.GOLD_INGOT,"Trophy • 30s",()->open(p,13));v.add(51,Material.COD,"Aquarium • 30s",()->open(p,14));}
    v.add(4,Material.BOOK,"Dex "+dex+"/40",()->open(p,8));
   }
  }else if(n==5&&on("upgrades")){
   for(int i=0;i<4;i++){
    int j=i;v.add(19+i*2,has(p,i)?Material.EMERALD:Material.IRON_INGOT,upgrades[i],()->{if(!has(p,j))open(p,20+j);},
    has(p,i)?"✓":en("Exchange ","Tukar ")+(3*i+3)+en(" fish"," ikan"),
    new String[]{en("Automatic hits outside boss rounds","Tarik otomatis kecuali boss"),en("Use rod on lava in the Nether","Gunakan joran pada lava di Nether"),en("Faster bites in rain","Lebih cepat saat hujan"),"+36 ticks"}[i]);
   }
   v.add(31,Material.FISHING_ROD,labels[15],()->open(p,15),xp);
  }else if(n>=20&&n<24&&on("upgrades")){
   int i=n-20;
   v.add(22,Material.EMERALD,upgrades[i],()->{if(!has(p,i)&&exchange(p,i))set(p,"perk"+i,1);open(p,5);},
    en("Consumes the first ","Menghabiskan ")+(3*i+3)+en(" fish, including rare ones!"," ikan pertama, termasuk ikan langka!"),en("Click to confirm","Klik untuk konfirmasi"));
  }else if(n==6&&on("autosell")){
   int i=0;for(int t:new int[]{0,5,2,1}){
    boolean ok=t==0||canAuto(p,t);
    v.add(19+2*i++,ok?Material.CLOCK:Material.BARRIER,(get(p,"auto")==t?"✓ ":"")+(t==0?"Off":t+" min"),()->{if(ok&&(t==0||c.allowed(p,"sell"))){set(p,"auto",t);clocks.remove(p.getUniqueId());}},ok?"Fish Meat":"crfish.auto."+t);
   }
   v.add(31,Material.COD,"Fish Meat ×"+get(p,"meat"),()->meat(p),en("Sell meat now","Jual daging sekarang"));
  }else if(n==7&&on("backpack")){
   for(int i=0;i<21;i++){
    int j=i;String val=read(p,"bag"+i);
    if(val.isEmpty())v.add(slot(i),Material.PAPER,en("Store held fish","Simpan ikan di tangan"),()->stash(p,j));
    else try{v.place(slot(i),ItemStack.deserializeBytes(Base64.getDecoder().decode(val)),()->stash(p,j));}
    catch(Exception ex){v.add(slot(i),Material.BARRIER,"Unreadable",()->{});}
   }
  }else if(n==8||n==9){
   if(on("quest")){
    int goal=Math.max(1,cfg("daily-target",10,10000));
    v.add(13,Material.COD,"Marin • "+get(p,"daily")+"/"+goal,()->{
     if(get(p,"daily")>=goal&&get(p,"paid")==0&&pay(p,cfg("daily-reward",125,999999)))set(p,"paid",1);
    },get(p,"paid")==1?"✓":en("Claim daily reward","Klaim hadiah harian"));
   }
   if(n==9){
    v.add(20,Material.FISHING_ROD,c.tr("buy"),()->open(p,3));
    v.add(22,Material.EMERALD,c.tr("sell"),()->c.new Shop().show(p,1));
    v.add(24,Material.BOOK,en("Reel on green","Tarik saat hijau"),()->open(p,16),en("Four hits per phase","Empat kali per fase"));
   }else{
    if(on("achievements"))for(int j=0;j<4;j++){
     int i=j,need=new int[]{1,12,1,40}[i],have=get(p,new String[]{"total","dex","boss","dex"}[i]);
     v.add(19+2*i,Material.NETHER_STAR,new String[]{"First Catch","Reef Scout","Boss Hunter","Master Angler"}[i],()->{
      if(get(p,"goal"+i)==0&&have>=need&&pay(p,100*(i+1))){set(p,"goal"+i,1);toast(p,en("Achievement","Pencapaian")+" +"+100*(i+1));}
     },get(p,"goal"+i)>0?"✓":have+"/"+need+"  +"+100*(i+1));
    }
    if(on("pass")){
     int step=Math.max(1,cfg("pass-step",25,10000)),next=get(p,"claimed")+1;
     v.add(31,Material.DIAMOND,"Fishing Pass • "+next,()->{
      if(get(p,"progress")>=next*step&&pay(p,80))inc(p,"claimed",1);
     },get(p,"progress")+"/"+(next*step)+" • +80",en("Days left ","Sisa hari ")+(30-day()%30));
    }
   }
  }else if(n==10&&on("tournament")){
   v.add(4,Material.CLOCK,contests[type()],()->{},((interval+1)*Math.max(1,cfg("tournament-minutes",30,1440))-System.currentTimeMillis()/60000)+" min",en("Survival • online at finish","Survival • online saat selesai"));
   int i=0;for(UUID uuid:board())v.add(20+i++,Material.GOLD_INGOT,names.get(uuid),()->{},switch(type()){case 0->Weighing.kg(standings.get(uuid).intValue())+" kg";case 1->RANK[standings.get(uuid).intValue()-1];default->""+standings.get(uuid);});
  }else if(n==11&&on("journal")){
   for(int j=0;j<9&&j<get(p,"total");j++){String log=read(p,"log"+(get(p,"total")-j)%9);if(!log.isEmpty())v.add(18+j,Material.BOOK,log,()->{});}
  }else if(n==15&&on("progression")){
   v.add(13,Material.FISHING_ROD,xp,()->{},"Evolution "+lv/25,"Luck +"+lv/2+"% • Control +"+lv/3,"Strength +"+lv/10+" cm • Speed +"+lv/4+"%");
   for(int i=1;i<=2;i++){
    int j=i;v.add(18+3*i,Material.AMETHYST_SHARD,(get(p,"rune_"+id)==i?"✓ ":"")+(i==1?"Lucky +15%":"Giant +8 cm"),()->{if(lv>=5)set(p,"rune_"+id,j);},"Lv.5");
   }
  }else v.add(22,Material.BARRIER,en("Disabled","Nonaktif"),()->{});
  p.openInventory(v.inv);
  if(n==0&&fx("sounds"))p.playSound(p.getLocation(),"item.book.page_turn",.5f,1);
 }
 final Map<UUID,Long> cooldown=new HashMap<>();
 boolean assist(Player p,org.bukkit.event.player.PlayerInteractEvent e){
  if(!p.isSneaking()||e.useItemInHand()==Event.Result.DENY||p.getGameMode()!=GameMode.SURVIVAL||!p.hasPermission("crfish.use"))return false;
  for(Round r:c.rounds.values())if(r.boss&&near(p,r.hook,12)&&!r.complete()){
   e.setCancelled(true);
   if(r.helpers.size()<3&&r.helpers.add(p.getUniqueId())){
    r.bar.addPlayer(p);p.sendActionBar(Component.text("Abyss • +20 ticks"));
   }
   return true;
  }
  return false;
 }
 void demo(Player p,String[] args){
  int t=args.length==2?switch(args[1].toLowerCase(Locale.ROOT)){case "legendary"->4;case "mythic"->5;case "divine"->6;default->0;}:0;
  if(t==0){p.sendMessage("/fish fx legendary | mythic | divine");return;}
  if(!on("effects")){p.sendMessage("journey/modules.yml • effects");return;}
  long now=System.currentTimeMillis();if(now<cooldown.getOrDefault(p.getUniqueId(),0L)||c.rounds.containsKey(p.getUniqueId()))return;
  cooldown.put(p.getUniqueId(),now+6000);
  int i=0;for(int j=0;j<c.fish.size();j++)if(c.fish.get(j).startsWith("shark/"))i=j;
  Round r=new Round(p,i);r.tier=t;r.divine=t==6;r.demo=true;
  r.hook=p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(5)).subtract(0,1,0);
  celebrate(p,r,c.item(c.fish.get(i),false),Weighing.units(100));
 }
 void lava(Player p,org.bukkit.event.player.PlayerInteractEvent e){
  if(!has(p,1)||p.getWorld().getEnvironment()!=World.Environment.NETHER||!c.allowed(p,"use")||e.useItemInHand()==Event.Result.DENY)return;
  var target=p.getTargetBlockExact(12,FluidCollisionMode.ALWAYS);
  if(target==null||target.getType()!=Material.LAVA)return;
  e.setCancelled(true);
  long now=System.currentTimeMillis();if(now<cooldown.getOrDefault(p.getUniqueId(),0L))return;
  cooldown.put(p.getUniqueId(),now+6000);
  c.begin(p,target.getLocation().add(.5,1,.5),c.consumeBait(p));
 }
}
