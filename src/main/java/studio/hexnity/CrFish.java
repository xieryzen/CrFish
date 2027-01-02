package studio.hexnity;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.key.Key;
import java.util.*;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import java.time.Duration;

public final class CrFish extends JavaPlugin implements Listener {
    final Set<ItemDisplay> displays = new HashSet<>();
    final Map<UUID,Round> rounds = new HashMap<>();
    private NamespacedKey baitKey,castBait;
    private final NamespacedKey rodKey=new NamespacedKey(this,"rod_id");
    List<Rod> rods=List.of();
    private boolean auraEnabled;
    private Rod rodNamed(String id){
        if(id!=null)for(Rod r:rods)if(r.id().equals(id))return r;
        return null;
    }
    Rod equipped(Player p){
        ItemStack it=p.getInventory().getItemInMainHand();
        if(it.getType()!=Material.FISHING_ROD||!it.hasItemMeta())return null;
        return rodNamed(it.getItemMeta().getPersistentDataContainer().get(rodKey,PersistentDataType.STRING));
    }
    private String rodLabel(int n){
        return switch(code){
            case "id"->List.of("Joran","Waktu tunggu","Keberuntungan","Ikan langka","Ukuran","Konfirmasi","Kembali").get(n);
            case "ms"->List.of("Joran","Masa menunggu","Tuah","Ikan nadir","Saiz","Sahkan","Kembali").get(n);
            case "es"->List.of("Cañas","Espera","Suerte","Rareza","Tamaño","Confirmar","Volver").get(n);
            case "pt"->List.of("Varas","Espera","Sorte","Raridade","Tamanho","Confirmar","Voltar").get(n);
            default->List.of("Rods","Wait time","Luck","Rare fish","Size","Confirm","Back").get(n);
        };
    }
    ItemStack rodItem(Rod r,boolean preview,boolean plain){
        var it=new ItemStack(Material.FISHING_ROD);
        var meta=it.getItemMeta();
        if(!plain)meta.setItemModel(new NamespacedKey(r.model(),r.id()));
        if(!preview)meta.getPersistentDataContainer().set(rodKey,PersistentDataType.STRING,r.id());
        meta.displayName(Component.text(r.title(),r.tier().equals("Legendary")?NamedTextColor.GOLD:NamedTextColor.AQUA));
        List<Component> lore=new ArrayList<>();
        lore.add(Component.text(r.tier()+"  •  "+(r.model().equals("soundings")?"Soundings":"Hexnity"),NamedTextColor.GRAY));
        lore.add(Component.text(rodLabel(1)+" −"+r.speed()+"%    "+rodLabel(2)+" +"+r.luck()+"%",NamedTextColor.GREEN));
        lore.add(Component.text(rodLabel(3)+" +"+r.rare()+"%    "+rodLabel(4)+" +"+r.size()+"%",NamedTextColor.AQUA));
        lore.add(Component.text("✦ "+r.aura(),net.kyori.adventure.text.format.TextColor.color(r.color())));
        if(preview)lore.add(Component.text(r.price()+" "+tr("coins"),NamedTextColor.GOLD));
        meta.lore(lore);it.setItemMeta(meta);return it;
    }
    private void orbit(Location at,Rod rod,double phase,int points){
        if(!auraEnabled||rod==null||!at.isChunkLoaded())return;
        var dust=new Particle.DustOptions(Color.fromRGB(rod.color()),.75f);
        for(int n=0;n<points;n++){
            double[] xyz=rod.point(phase+n*.47);
            at.getWorld().spawnParticle(Particle.DUST,at.clone().add(xyz[0],xyz[1],xyz[2]),1,0,0,0,0,dust);
        }
    }
    private int auraBeat;
    private void animateRods(){
        if(!auraEnabled)return;
        auraBeat++;
        for(Player p:Bukkit.getOnlinePlayers()){
            if(p.isDead()||p.getGameMode()==GameMode.SPECTATOR||p.isInvisible())continue;
            Rod r=equipped(p);
            if(r!=null)orbit(p.getLocation().add(0,.2,0),r,auraBeat*.32,2+journey.level(p,r.id())/25);
        }
    }
    private int minWait,maxWait;
    final Random random = new Random();
    List<String> fish, baits;
    static final class Round extends Reel {
        boolean demo; FishHook tether; final Set<UUID> helpers=new HashSet<>();
        int misses,tier,phase,event,zone; boolean baited,boss,divine; String rodId;
        org.bukkit.boss.BossBar bar;
        int index; Location hook; Rod bonus;
        boolean held;
        Location start;
        ItemStack rod; final GameMode mode;
        Round(Player p, int n){
            mode=p.getGameMode(); index=n; start=p.getLocation(); rod=p.getInventory().getItemInMainHand().clone();
            held=p.getCurrentInput().isJump();
        }
    }
    private Reel.Control control=Reel.Control.BOTH;
    private final NamespacedKey hudKey=new NamespacedKey(this,"hud_size");
    private static final List<String> sizes=List.of("normal","large","xl");
    private String defaultSize="large";
    private String size(Player p){
        String v=p.getPersistentDataContainer().get(hudKey,PersistentDataType.STRING);
        return v!=null&&sizes.contains(v)?v:defaultSize;
    }
    private String cue(Reel.Control c){return tr("pull");}
    Layout layout;
    String code="en";
    List<List<Integer>> rows;
    private int day,sunset,night;
    private boolean weather;
    int theme(Player p){World w=p.getWorld();return Tides.theme(w.getTime(),weather&&w.hasStorm(),weather&&w.isThundering(),day,sunset,night);}
    String say(String key){return layout.get("npc/dialogue/"+code).getString(key,key);}
    private String frame(Round r){String s=r.frame();int n=List.of(Layout.codes).indexOf(code);return s.substring(0,s.length()-2)+(char)(0xe400+Math.max(0,n))+s.charAt(s.length()-1);}

    private PackHost host;
    private String hostname,external;
    private int port;
    private boolean required;
    private final Map<UUID,Long> requests=new HashMap<>();
    private final Set<UUID> loaded=new HashSet<>(),mobile=new HashSet<>();
    private void delivery(){
        var d=layout.get("pack/delivery");
        if(!d.getBoolean("enabled",true))return;
        int local=d.getInt("port",8127);
        port=d.getInt("public-port",0);if(port==0)port=local;
        hostname=d.getString("public-host","auto").trim();
        external=d.getString("external-url","").trim();
        required=d.getBoolean("required",false);
        try{
            if(external.isEmpty()){
                if(local<1||local>65535||port<1||port>65535)throw new IllegalArgumentException("Invalid TCP port");
            }else{
                var u=java.net.URI.create(external);
                if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null)throw new IllegalArgumentException("Expected HTTPS URL");
            }
            var file=getDataFolder().toPath().resolve("pack/CrFish-Pack.zip");
            if(java.nio.file.Files.size(file)>32*1024*1024)throw new IllegalArgumentException("CrFish pack too large");
            try(var z=new java.util.zip.ZipFile(file.toFile())){
                if(z.getEntry("pack.mcmeta")==null)throw new IllegalArgumentException("Missing pack.mcmeta");
            }
            host=new PackHost(java.nio.file.Files.readAllBytes(file),external.isEmpty()?local:-1);
            getLogger().info(external.isEmpty()?"CrFish pack HTTP listening on TCP "+local+" "+host.path:"CrFish HTTPS pack enabled");
        }catch(Exception ex){getLogger().warning("Java pack disabled (basic UI): "+ex.getMessage());}
    }
    private boolean bedrock(UUID id){
        for(String[] api:new String[][]{
            {"floodgate","org.geysermc.floodgate.api.FloodgateApi","getInstance","isFloodgatePlayer"},
            {"Geyser-Spigot","org.geysermc.geyser.api.GeyserApi","api","isBedrockPlayer"}}){
            var plugin=Bukkit.getPluginManager().getPlugin(api[0]);
            if(plugin==null||!plugin.isEnabled())continue;
            try{
                Class<?> cl=Class.forName(api[1],true,plugin.getClass().getClassLoader());
                Object obj=cl.getMethod(api[2]).invoke(null);
                if(Boolean.TRUE.equals(cl.getMethod(api[3],UUID.class).invoke(obj,id)))return true;
            }catch(ReflectiveOperationException|LinkageError ex){getLogger().warning("Cannot query "+api[0]+" API: "+ex.getClass().getSimpleName());}
        }
        return false;
    }
    @EventHandler public void join(PlayerJoinEvent e){
        e.getPlayer().getPersistentDataContainer().remove(new NamespacedKey(this,"bait_off"));
        Player p=e.getPlayer();
        if(bedrock(p.getUniqueId())){mobile.add(p.getUniqueId());return;}
        Bukkit.getScheduler().runTaskLater(this,()->{if(p.isOnline())offer(p);},20L);
    }
    private void offer(Player p){
        UUID id=p.getUniqueId();
        if(mobile.contains(id)||bedrock(id)){mobile.add(id);return;}
        if(host==null)return;
        long now=System.currentTimeMillis();
        if(now-requests.getOrDefault(id,0L)<10000)return;
        requests.put(id,now);
        try{
            String url=external;
            if(url.isEmpty()){
                var v=p.getVirtualHost();
                String name=hostname.equalsIgnoreCase("auto")?(v==null?null:v.getHostString()):hostname;
                url=host.url(name,port);
            }
            p.addResourcePack(PackHost.ID,url,host.hash,"CrFish • "+tr("pack"),required);
        }catch(RuntimeException ex){getLogger().warning("Could not send pack. Check pack/delivery.yml public-host and port. "+ex.getClass().getSimpleName());}
    }
    @EventHandler public void status(PlayerResourcePackStatusEvent e){
        if(!PackHost.ID.equals(e.getID()))return;
        UUID id=e.getPlayer().getUniqueId();
        switch(e.getStatus().name()){
            case "SUCCESSFULLY_LOADED" -> loaded.add(id);
            case "ACCEPTED","DOWNLOADED" -> {}
            default -> {loaded.remove(id);getLogger().info("Pack status "+e.getStatus()+" for "+id);}
        }
    }
    boolean basic(Player p){return mobile.contains(p.getUniqueId())||!loaded.contains(p.getUniqueId());}
    ItemStack button(Material icon,String text){
        var stack=new ItemStack(icon);var m=stack.getItemMeta();m.displayName(Component.text(text));stack.setItemMeta(m);return stack;
    }
    Journey journey; Market market;
    private final Map<UUID,Long> greetings=new HashMap<>();
    private void shop(Player p,boolean sell){new Shop().show(p,sell?1:0);}
    private final Map<UUID,Location> talks=new HashMap<>();
    private final Map<UUID,Speech> speech=new HashMap<>();
    private record Speech(TextDisplay card,TextDisplay tail,boolean answers){
        void remove(){card.remove();tail.remove();}
    }
    void clearSpeech(){
        speech.values().forEach(Speech::remove);
        speech.clear();talks.clear();greetings.clear();
    }
    private void hide(UUID id){
        Speech s=speech.remove(id);
        if(s!=null)s.remove();
    }
    void finish(UUID id){
        hide(id);talks.remove(id);greetings.remove(id);
    }
    private boolean nearby(Player p,Location pos){
        return pos!=null&&p.isOnline()&&!p.isDead()&&p.getWorld()==pos.getWorld()
            &&p.getLocation().distanceSquared(pos)<=36&&!rounds.containsKey(p.getUniqueId());
    }
    void greet(Player p,String name,org.bukkit.configuration.file.YamlConfiguration cfg){
        UUID id=p.getUniqueId();Location origin=market.position();
        if(!allowed(p,"use")||!nearby(p,origin))return;
        long now=System.currentTimeMillis();
        if(now-greetings.getOrDefault(id,0L)<350)return;
        Speech active=speech.get(id);
        if(active!=null&&active.answers()&&nearby(p,talks.get(id))){
            hide(id);greetings.put(id,now);
            journey.open(p,0);return;
        }
        finish(id);greetings.put(id,now);talks.put(id,origin);
        int t=theme(p);String phase=t%3==2?"storm":t%3==1?"rain":List.of("morning","day","sunset","night").get(t/3);
        speak(p,name,say(phase)+"\n"+say("ask"),true);
    }
    private TextDisplay panel(Location at,boolean tail){
        return at.getWorld().spawn(at,TextDisplay.class,d->{
            d.setVisibleByDefault(false);d.setPersistent(false);d.setGravity(false);
            d.setBillboard(Display.Billboard.CENTER);
            d.setDefaultBackground(false);
            d.setBackgroundColor(tail?Color.fromARGB(0,0,0,0):Color.fromARGB(231,7,27,45));
            d.setShadowed(false);d.setLineWidth(186);
        });
    }
    private void speak(Player p,String name,String words,boolean choices){
        UUID id=p.getUniqueId();hide(id);
        Location pos=talks.get(id);
        if(!nearby(p,pos)){finish(id);return;}
        p.playSound(p.getLocation(),"block.note_block.chime",.45f,1.25f);
        TextDisplay card=panel(pos.clone().add(0,2.61,0),false);
        TextDisplay tail;
        try {tail=panel(pos.clone().add(0,2.40,0),true);}
        catch(RuntimeException|LinkageError ex){card.remove();throw ex;}
        Speech current=new Speech(card,tail,choices);speech.put(id,current);
        Component portrait=basic(p)?Component.text("◆",NamedTextColor.AQUA)
            :Component.text("\ue790").font(Key.key("crfish:portrait"));
        Component title=Component.text("\n  ──  ",NamedTextColor.AQUA)
            .append(portrait).append(Component.text(" "))
            .append(Component.text(name,NamedTextColor.GOLD))
            .append(Component.text("  ──  \n\n",NamedTextColor.AQUA));
        Component hint=choices?Component.text("\n  › "+(code.equals("id")?"Klik untuk buka sekarang":"Click to open now")+"  ",NamedTextColor.AQUA):Component.empty();
        tail.text(Component.text("▼",NamedTextColor.AQUA));
        card.text(title.append(Component.text("•••",NamedTextColor.WHITE)));
        p.showEntity(this,card);p.showEntity(this,tail);
        new org.bukkit.scheduler.BukkitRunnable(){
            int elapsed,shown;
            public void run(){
                if(speech.get(id)!=current){cancel();return;}
                elapsed+=2;
                if(!nearby(p,pos)||!card.isValid()||!tail.isValid()||elapsed>(choices?240:64)){
                    finish(id);cancel();return;
                }
                if(shown<words.length()){
                    shown=nextLetter(words,shown);
                    card.text(title.append(Component.text(words.substring(0,shown),NamedTextColor.WHITE))
                        .append(shown==words.length()?hint:Component.text("▏",NamedTextColor.AQUA)));
                }
                if(choices&&elapsed>=44&&shown==words.length()){
                    if(p.getOpenInventory().getType()==org.bukkit.event.inventory.InventoryType.CRAFTING||p.getOpenInventory().getType().name().equals("CREATIVE")){
                        hide(id);cancel();journey.open(p,0);
                    }else{finish(id);cancel();
                    }
                }
            }
        }.runTaskTimer(this,1,2);
    }
    static int nextLetter(String words,int start){
        return words.offsetByCodePoints(start,Math.min(4,words.codePointCount(start,words.length())));
    }
    void respond(Player p,String reply){
        UUID id=p.getUniqueId();
        if(!nearby(p,talks.get(id))||System.currentTimeMillis()-greetings.getOrDefault(id,0L)>60000
           ||!List.of("tip","buy","sell","bye").contains(reply)||!allowed(p,"use")){finish(id);return;}
        String name=layout.get("npc/marin").getString("name","Marin");
        greetings.put(id,System.currentTimeMillis());
        speak(p,name,say(switch(reply){case "tip"->"how";case "buy"->"buying";case "sell"->"selling";default->"later";}),reply.equals("tip"));
        if(reply.equals("sell")||reply.equals("buy")){
            var expected=speech.get(id);
            Bukkit.getScheduler().runTaskLater(this,()->{
                if(expected==null||speech.get(id)!=expected||!nearby(p,talks.get(id)))return;
                var type=p.getOpenInventory().getType();
                if(type==org.bukkit.event.inventory.InventoryType.CRAFTING||type.name().equals("CREATIVE"))shop(p,reply.equals("sell"));
            },30);
        }
    }
    private java.util.concurrent.ScheduledExecutorService updater;
    public void onEnable(){
        var root=getDataFolder().toPath().toAbsolutePath().normalize();
        try{Updater.pack(root);}catch(Exception e){getLogger().warning("Pack update skipped: "+e);}

        configure();delivery();journey=new Journey(this);

        castBait=new NamespacedKey(this,"cast_bait");

        baitKey=new NamespacedKey(this,"bait");
        getServer().getPluginManager().registerEvents(this,this);
        getServer().getScheduler().runTaskTimer(this,this::update,1,1);
        Bukkit.getScheduler().runTaskTimer(this,this::refresh,20,20);
        market=new Market(this);
        var options=layout.get("updates");
        if(options.getBoolean("enabled",true)){
            var dir=getServer().getUpdateFolderFile().toPath().toAbsolutePath().normalize();
            var log=getLogger();
            updater=java.util.concurrent.Executors.newSingleThreadScheduledExecutor(
                Thread.ofPlatform().daemon().name("CrFish-updater").factory());
            updater.scheduleWithFixedDelay(()->{
                try{Updater.check(root,dir,log);}
                catch(Exception e){log.warning("Update skipped: "+e);}
            },60,3600L*Math.clamp(options.getInt("interval-hours",6),1,168),java.util.concurrent.TimeUnit.SECONDS);
        }
        Bukkit.getScheduler().runTaskTimer(this,this::animateRods,10,5);
    }
    public void onDisable(){
        if(updater!=null)updater.shutdownNow();
        if(journey!=null)journey.stop();if(market!=null)market.stop();
        for(Player p:Bukkit.getOnlinePlayers())if(p.getOpenInventory().getTopInventory().getHolder() instanceof Shop)p.closeInventory();
        if(host!=null)host.close();loaded.clear();mobile.clear();
        for(UUID id:rounds.keySet()){Player p=Bukkit.getPlayer(id);if(p!=null)p.clearTitle();}
        rounds.clear(); displays.forEach(ItemDisplay::remove); displays.clear();
    }
    @EventHandler public void quit(PlayerQuitEvent e){UUID id=e.getPlayer().getUniqueId();exchange.clear(id);finish(id);journey.end(rounds.remove(id));mobile.remove(id);loaded.remove(id);requests.remove(id);}
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void fishing(PlayerFishEvent e){
        Player p=e.getPlayer();
        if(rounds.containsKey(p.getUniqueId())){
            e.setCancelled(true);
            if(e.getState()==PlayerFishEvent.State.FISHING && e.getHand()==EquipmentSlot.HAND)hit(p,rounds.get(p.getUniqueId()),true);
            return;
        }
        if(!p.hasPermission("crfish.use")&&!p.hasPermission("crfish.admin"))return; if(e.getState()!=PlayerFishEvent.State.BITE || p.getInventory().getItemInMainHand().getType()!=Material.FISHING_ROD)return;
        Location water=e.getHook().getLocation().clone();
        e.setCancelled(true);
        int id=e.getHook().getPersistentDataContainer().getOrDefault(castBait,PersistentDataType.INTEGER,0);
        Rod castRod=rodNamed(e.getHook().getPersistentDataContainer().get(rodKey,PersistentDataType.STRING));
        if(castRod!=null&&castRod!=equipped(p)){e.getHook().remove();return;}
        begin(p,water,id,castRod);
        rounds.get(p.getUniqueId()).tether=e.getHook();
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void onCast(PlayerFishEvent e){
        if(e.getState()!=PlayerFishEvent.State.FISHING || e.getHand()!=EquipmentSlot.HAND)return;
        Player p=e.getPlayer();
        if(rounds.containsKey(p.getUniqueId())||(!p.hasPermission("crfish.use")&&!p.hasPermission("crfish.admin")))return;
        var hook=e.getHook();
        var data=hook.getPersistentDataContainer();
        if(data.has(castBait,PersistentDataType.INTEGER))return;
        int id=consumeBait(p);
        data.set(castBait,PersistentDataType.INTEGER,id);
        Rod active=equipped(p);
        if(active!=null){
            data.set(rodKey,PersistentDataType.STRING,active.id());
            orbit(hook.getLocation(),active,0,7);
        }
        if(id==0){
            journey.ripple(hook);if(active!=null)hook.setWaitTime(active.waitTicks(hook.getMinWaitTime()),active.waitTicks(hook.getMaxWaitTime()));
            return;
        }
        hook.setApplyLure(false);
        hook.setWaitTime(active==null?minWait:active.waitTicks(minWait),active==null?maxWait:active.waitTicks(maxWait));
        journey.cast(p,hook);hook.setLureTime(10,20);
        hook.setSkyInfluenced(false);
        hook.setRainInfluenced(false);
    }
    int consumeBait(Player p){
        var bag=p.getInventory();
        var choice=BaitScan.first(true,slot->{
            var stack=slot==BaitScan.OFFHAND?bag.getItemInOffHand():bag.getItem(slot);
            if(stack==null||stack.getType()!=Material.FLINT||!stack.hasItemMeta())return 0;
            var data=stack.getItemMeta().getPersistentDataContainer();
            return data.has(baitKey,PersistentDataType.INTEGER)?data.get(baitKey,PersistentDataType.INTEGER):0;
        });
        if(choice.id()!=0){
            boolean off=choice.slot()==BaitScan.OFFHAND;
            ItemStack stack=off?bag.getItemInOffHand():bag.getItem(choice.slot());
            ItemStack rest=null;
            if(stack.getAmount()>1){rest=stack.clone();rest.setAmount(stack.getAmount()-1);}
            if(off)bag.setItemInOffHand(rest);else bag.setItem(choice.slot(),rest);
            String name=tr("items."+baits.get(choice.id()-1).split("/")[0]);
            p.sendActionBar(Component.text("−1 "+name+"  •  ⚡"));
        }
        return choice.id();
    }
    void begin(Player p,Location water,int baitId){begin(p,water,baitId,equipped(p));}
    private void begin(Player p,Location water,int baitId,Rod bonus){
        int i=journey.select(p,water,baitId,bonus);
        Round round=new Round(p,i);
        round.control=round.mode==GameMode.SPECTATOR?Reel.Control.SPACE:control;
        round.hook=water;round.bonus=bonus;journey.start(p,round,baitId);
        finish(p.getUniqueId());rounds.put(p.getUniqueId(),round);
        p.playSound(p.getLocation(),"entity.fishing_bobber.splash",0.7f,1);
    }
    @EventHandler(priority=EventPriority.HIGH)
    public void useRod(PlayerInteractEvent e){
        if(e.getHand()!=EquipmentSlot.HAND || e.getMaterial()!=Material.FISHING_ROD)return;
        var a=e.getAction();
        if(a!=org.bukkit.event.block.Action.RIGHT_CLICK_AIR && a!=org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK)return;
        Player p=e.getPlayer();
        Round r=rounds.get(p.getUniqueId());
        if(r==null){if(!journey.assist(p,e))journey.lava(p,e);return;} if(r.mode==GameMode.SPECTATOR)return;
        if(e.useItemInHand()==Event.Result.DENY)return;
        e.setCancelled(true);
        hit(p,r,true);
    }
    @EventHandler public void key(PlayerInputEvent e){
        Player p=e.getPlayer(); Round r=rounds.get(p.getUniqueId());
        if(r==null)return;
        boolean jump=e.getInput().isJump();
        if(jump && !r.held)hit(p,r,false);
        r.held=jump;
    }
    private void hit(Player p,Round r,boolean click){
        if(!r.accept(click))return;
        if(r.hit()){
            p.playSound(p.getLocation(),"block.note_block.pling",0.7f,1+r.hits*.23f);
        }else {r.misses++;p.playSound(p.getLocation(),"block.note_block.bass",.5f,.7f);}
    }
    private void update(){
        for(UUID id:new ArrayList<>(rounds.keySet())){
            Player p=Bukkit.getPlayer(id);Round r=rounds.get(id);
            if(p==null || r==null){journey.end(r);rounds.remove(id);continue;}
            if(p.isDead() || p.getWorld()!=r.start.getWorld() || p.getLocation().distanceSquared(r.start)>36 ||
                p.getGameMode()!=r.mode || (r.mode!=GameMode.SPECTATOR&&!r.rod.isSimilar(p.getInventory().getItemInMainHand())) || r.tick>=journey.limit(p,r) && !r.complete()){
                journey.lost(p,r);rounds.remove(id);p.clearTitle();p.sendActionBar(Component.text(tr("lost")));continue;
            }
            if(r.tick%5==0&&r.bonus!=null)orbit(r.hook,r.bonus,r.tick*.13,3);
            journey.pulse(p,r);if(r.done()){if(journey.next(p,r))continue;journey.end(r);rounds.remove(id);reward(p,r);continue;}
            if(journey.epic(r)&&journey.fx("warning")&&r.tick<20&&!basic(p))p.sendActionBar(Component.text(journey.en("Something powerful is approaching...","Ada sesuatu yang kuat mendekat..."),NamedTextColor.GOLD));
            if(basic(p)){
                int gap=r.gap();
                boolean hit=gap>=-3&&gap<=3;
                String bar="|".repeat(Math.clamp(10-Math.abs(gap)/2,0,10));
                String msg=r.hits+" / 4   "+(r.complete()?tr("done"):hit?"> "+cue(r.control)+" <":bar+"   "+tr("wait"));
                p.sendActionBar(Component.text(msg,hit?net.kyori.adventure.text.format.NamedTextColor.GREEN:net.kyori.adventure.text.format.NamedTextColor.YELLOW));
            }else{
            Component hud=Component.text(frame(r)).font(Key.key("crfish:reel_"+size(p)))
                .shadowColor(net.kyori.adventure.text.format.ShadowColor.none());
            p.showTitle(Title.title(hud,Component.empty(),Title.Times.times(Duration.ZERO,Duration.ofMillis(250),Duration.ZERO)));
            }
            r.tick++;
        }
    }
    ItemStack item(String spec, boolean bait){
        String[] s=spec.split("/");
        ItemStack item=new ItemStack(bait?Material.FLINT:Material.SALMON);
        var m=item.getItemMeta();m.setItemModel(new NamespacedKey("crfish",s[0]));
        m.displayName(Component.text(tr("items."+s[0])));item.setItemMeta(m);return item;
    }
    private void reward(Player p,Round r){
        p.clearTitle();String spec=fish.get(r.index);String[] s=spec.split("/");
        int cm=r.bonus==null?15+random.nextInt(86):r.bonus.length(random);
        if(r.bonus!=null)orbit(r.hook,r.bonus,0,14);
        cm=journey.length(p,r,cm);int weight=Weighing.units(cm);
        var stats=p.getPersistentDataContainer();
        stats.set(new NamespacedKey(this,"count"),PersistentDataType.INTEGER,stat(p,"count")+1);
        stats.set(new NamespacedKey(this,"record"),PersistentDataType.INTEGER,Math.max(weight,stat(p,"record")));
        String label=String.format(Locale.ROOT,"%s - %dCM - %sKG",tr("items."+s[0]).toUpperCase(Locale.ROOT),cm,Weighing.kg(weight));
        ItemStack catchItem=item(spec,false);var meta=catchItem.getItemMeta();
        meta.getPersistentDataContainer().set(catchId,PersistentDataType.STRING,s[0]);
        meta.getPersistentDataContainer().set(weightKey,PersistentDataType.INTEGER,weight);
        meta.lore(List.of(Component.text(tr("tier."+s[2])),Component.text(label)));catchItem.setItemMeta(meta);
        try{journey.caught(p,r,catchItem,s[0],weight);}
        catch(RuntimeException ex){getLogger().log(java.util.logging.Level.SEVERE,"Catch progression failed",ex);}
        for(ItemStack left:p.getInventory().addItem(catchItem).values())p.getWorld().dropItemNaturally(p.getLocation(),left);
        journey.celebrate(p,r,catchItem,weight);
        Location from=r.hook.clone().add(0,.18,0);
        Location end=p.getEyeLocation().subtract(0,.55,0);
        double distance=from.distance(end);
        double arc=Math.clamp(1.5+distance*.37,2.5,7.5);
        p.sendActionBar(Component.text(label));
        if(r.mode!=GameMode.SPECTATOR)p.swingMainHand();
        p.playSound(p.getLocation(),"entity.fishing_bobber.retrieve",1,1);
        if(!journey.epic(r)&&distance<=48&&from.isChunkLoaded()){
            from.getWorld().spawnParticle(Particle.SPLASH,from,15,.2,.08,.2,.1);
            ItemDisplay d=p.getWorld().spawn(from,ItemDisplay.class);
            displays.add(d);d.setPersistent(false);d.setItemStack(catchItem);
            d.setBillboard(Display.Billboard.CENTER);d.setTeleportDuration(1);
            new org.bukkit.scheduler.BukkitRunnable(){
                int step=0;
                void finish(){if(d.isValid())d.remove();displays.remove(d);cancel();}
                @Override public void run(){
                    if(!p.isOnline()||p.getWorld()!=from.getWorld()||!d.isValid()||step>=30){finish();return;}
                    double u=++step/30.0;
                    Location loc=from.clone().multiply(1-u).add(end.clone().multiply(u)).add(0,4.0*arc*u*(1-u),0);
                    if(!loc.isChunkLoaded()||!d.teleport(loc)){finish();return;}
                    if(step==28)p.playSound(p.getLocation(),"entity.item.pickup",.55f,1.15f);
                }
            }.runTaskTimer(this,3L,1L);
        }
    }
    private org.bukkit.configuration.file.YamlConfiguration english, lang, bundled;
    NamespacedKey wallet, catchId, weightKey;
    Fishery fishery;
    private int initial;
    private final Exchange exchange=new Exchange();
    int startingCoins(){return initial;}
    int stat(Player p,String id){return p.getPersistentDataContainer().getOrDefault(new NamespacedKey(this,id),PersistentDataType.INTEGER,0);}
    private void configure(){
     try{
        var l=new Layout(getDataFolder());
        String langCode=l.get("config").getString("language","en");
        if(!List.of(Layout.codes).contains(langCode))throw new IllegalArgumentException("language: en/id/ms/es/pt");
        String mode=l.get("shop/currency").getString("mode","COINS").trim().toUpperCase(Locale.ROOT);
        if(!Set.of("COINS","VAULT").contains(mode))throw new IllegalArgumentException("shop/currency.yml mode: COINS or VAULT");
        var settings=l.get("fishing/settings");var ctl=Reel.Control.valueOf(settings.getString("controls","BOTH").trim().toUpperCase(Locale.ROOT));
        var f=l.get("fishing/fish").getStringList("fish");var b=l.get("fishing/bait").getStringList("bait");
        Map<String,Integer> prices=new HashMap<>(),weights=new HashMap<>();
        for(var list:List.of(f,b))for(String spec:list){
            String id=spec.split("/")[0],type=list==b?"buy":"sell";
            prices.put(id,l.get("shop/"+type).getInt(type+"."+id));
        }
        for(String tier:Fishery.TIERS)weights.put(tier,l.get("fishing/rarity").getInt("weights."+tier));
        var economy=new Fishery(f,b,prices,weights);var grouped=Tides.rows(f,economy);
        var screen=l.get("shop/display");int d=screen.getInt("day"),s=screen.getInt("sunset"),n=screen.getInt("night");
        if(!(0<d&&d<s&&s<n&&n<24000))throw new IllegalArgumentException("Check shop/display.yml");
        if(layout!=null&&(!f.equals(fish)||!b.equals(baits)))throw new IllegalArgumentException("Restart after editing catalogs");
        rods=Rod.read(l.get("fishing/rods"));auraEnabled=l.get("fishing/rods").getBoolean("aura-enabled",true);
        exchange.invalidate();vaultMode=mode.equals("VAULT");layout=l;code=langCode;control=ctl;fish=f;baits=b;fishery=economy;rows=grouped;day=d;sunset=s;night=n;weather=screen.getBoolean("weather",true);
        minWait=Math.clamp(settings.getInt("bait-speed.min-wait-ticks",30),1,1200);
        maxWait=Math.clamp(settings.getInt("bait-speed.max-wait-ticks",60),minWait,1200);
        defaultSize=settings.getString("hud-size","large");if(!sizes.contains(defaultSize))defaultSize="large";
        initial=Math.clamp(l.get("shop/buy").getInt("shop.start",500),0,99999999);
        weightKey=new NamespacedKey(this,"weight_10g");wallet=new NamespacedKey(this,"coins");catchId=new NamespacedKey(this,"catch");
        catchSpecs.clear();for(String spec:fish)catchSpecs.put(spec.split("/")[0],spec);
        lang=l.get("lang/"+code);english=l.get("lang/en");
        try(var rd=new java.io.InputStreamReader(getResource("lang/"+code+".yml"),java.nio.charset.StandardCharsets.UTF_8)){bundled=org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(rd);}
     }catch(Exception err){throw new IllegalStateException("CrFish configuration: "+err.getMessage(),err);}
    }
    String tr(String k){if(vaultMode&&k.equals("coins"))return code.equals("id")?"uang":"money";return lang.getString(k,bundled.getString(k,english.getString(k,k)));}

    Component shift(int n){return Component.text(String.valueOf((char)(0xe500+n))).font(Key.key("crfish:shop"));}
    Component line(int x,int y,String s){
        int w=6*s.length(),left=x-w/2;
        return shift(left).append(Component.text(s).font(Key.key("crfish:y"+y))).append(shift(-left-w));
    }
    boolean vaultMode;
    String displayBalance(Player p){
        long b=balance(p);return b<0?"--":(vaultMode?"$":"")+b;
    }
    boolean change(Player p,long delta){
        if(vaultMode)return ServerMoney.transfer(this,p,delta);
        long old=balance(p);
        if(delta < -old || delta>Coins.LIMIT-old){p.sendMessage(tr("funds"));return false;}
        p.getPersistentDataContainer().set(wallet,PersistentDataType.LONG,old+delta);return true;
    }
    long balance(Player p){if(vaultMode)return ServerMoney.whole(p);return p.getPersistentDataContainer().getOrDefault(wallet,PersistentDataType.LONG,(long)initial);}

    private final Map<String,String> catchSpecs=new HashMap<>();
    Sell.Stack catchStack(ItemStack it){return catchStack(null,it);}
    Sell.Stack catchStack(Player p,ItemStack it){
        if(it==null||it.getType()!=Material.SALMON||!it.hasItemMeta()||it.getAmount()<1)return null;
        var meta=it.getItemMeta();
        var data=meta.getPersistentDataContainer();
        String id=data.get(catchId,PersistentDataType.STRING);
        String spec=catchSpecs.get(id);
        if(spec==null)return null;
        Integer weight=data.get(weightKey,PersistentDataType.INTEGER);
        if(weight==null){
            var lore=meta.lore();
            if(lore==null||lore.size()<2||!(lore.get(1) instanceof net.kyori.adventure.text.TextComponent label))return null;
            weight=Weighing.legacy(label.content());
        }
        if(weight<Weighing.units(15)||weight>Weighing.units(100))return null;
        return new Sell.Stack(id,it.getAmount(),weight,journey.price(p,spec,data.getOrDefault(journey.mutation,PersistentDataType.INTEGER,0)));
    }
    private void sell(Player p,String[] args){
        Sell.Mode mode=Sell.mode(args);
        if(mode==Sell.Mode.HELP){p.sendMessage(Component.text("/fish sell hand | all | inv"));return;}
        if(mode==Sell.Mode.INV){shop(p,true);return;}
        var bag=p.getInventory();
        var batch=Sell.plan(mode,bag.getHeldItemSlot(),slot->catchStack(p,bag.getItem(slot)));
        if(batch.count()==0){p.sendMessage(Component.text(tr("missing")));return;}
        long bal=balance(p);
        if(!vaultMode&&!batch.allowed(bal)){p.sendMessage(Component.text(tr("balance")+" > 99999999"));return;}
        if(!change(p,batch.coins()))return;
        for(int slot:batch.slots())bag.setItem(slot,null);
        bal+=batch.coins();

        p.sendMessage(Component.text(tr("done")+" | "+tr("sell")+" × "+batch.count()+" | "+Weighing.kg(batch.weight())+" kg | +"+batch.coins()+" "+tr("coins")+" | "+tr("balance")+" "+displayBalance(p)));
    }
    final class Shop implements InventoryHolder {
        Inventory inv;boolean selling,locked;int index,amount=1;
        public Inventory getInventory(){return inv;}
        String spec(){return (tab==0?baits:fish).get(index);}
        Player viewer;
        int price(){return tab==0?fishery.price(spec()):journey.price(viewer,spec(),0);}
        Weighing.Sale shown;
        Weighing.Sale quote(Player player){
            String key=spec().split("/")[0];
            List<Weighing.Lot> stock=new ArrayList<>();
            for(int n=0;n<36;n++){
                var stack=catchStack(player,player.getInventory().getItem(n));
                if(stack!=null&&key.equals(stack.id()))stock.add(new Weighing.Lot(n,stack.count(),stack.weight()));
            }
            var deal=Weighing.quote(stock,amount,price());
            if(deal==null)return null;
            long sum=0;
            for(var lot:deal.lots())sum+=lot.count()*Weighing.value(catchStack(player,player.getInventory().getItem(lot.slot())).rate(),lot.weight());
            return new Weighing.Sale(deal.lots(),deal.weight(),sum);
        }
        int tab,page,theme; boolean detail,plain;
        void show(Player p,int mode){tab=mode;selling=mode==1;detail=false;amount=1;open(p);}
        String name(String row){return tr("items."+row.split("/")[0]);}
        void open(Player p){
            viewer=p;
            if(!allowed(p,"use")||tab==1&&!allowed(p,"sell")){p.closeInventory();return;}
            finish(p.getUniqueId());
            theme=theme(p);plain=basic(p);
            String caption=switch(tab){case 6->"FISH SHOP • "+rodLabel(0)+" • "+(rodPage+1)+"/2";case 3->"CrFish • Admin";case 4->say("settings");default->"FISH SHOP | "+displayBalance(p);};
            Component title=Component.text(caption);
            shown=detail&&tab!=0?quote(p):null;
            String total=!detail?"":tab!=0?shown==null?"--":""+shown.coins():""+fishery.total(spec(),amount);
            if(!plain){
             boolean id=code.equals("id");
             String buy=id?"BELI":"BUY",sell=id?"JUAL":"SELL";
             if(tab>=3){
              int panel=tab==6?(selected==null?66:67):tab==3?63:64;
              String head=tab==6?(selected==null?rodLabel(0)+"  "+(rodPage+1)+"/2":buy+"  "+selected.price()):tab==3?"CrFish Admin":say("settings");
              title=journey.stall(theme,panel,head);
              if(panel==66)title=title.append(line(88,112,"MENU").color(NamedTextColor.BLACK));
              if(panel==67)title=title.append(label(70,92,id?"Batal":"Back")).append(line(124,92,buy).color(NamedTextColor.BLACK));
              if(panel==64)title=title.append(line(88,94,"SHOP").color(NamedTextColor.BLACK));
             }else{
              title=journey.stall(theme,detail?68+tab:60+tab,"FISH SHOP  "+displayBalance(p));
              for(int k=0;k<3;k++)title=title.append(line(34+k*54,21,List.of(buy,sell,"CODEX").get(k)).color(tab==k?NamedTextColor.BLACK:NamedTextColor.WHITE));
              if(!detail){
               title=title.append(line(88,94,"MENU").color(NamedTextColor.BLACK));
               if(tab==0){
                title=title.append(label(34,56,id?"Jrn":"Rod")).append(label(142,56,"Dex")).append(label(88,76,id?"Pilih umpan":"Choose bait")).append(label(88,112,id?"Pengaturan":"Settings"));
                var sorted=PriceOrder.display(baits,fishery);
                for(int k=0;k<5;k++){
                 int cost=fishery.price(baits.get(sorted.get(k)));
                 title=title.append(label(52+k*18,56,cost>999999?(cost/1000000)+"m":cost>999?(cost/1000)+"k":""+cost));
                }
               }else{
                for(int j=0;j<2;j++)title=title.append(label(160,39+18*j,""+rows.get(2*page+j).size()));
                title=title.append(label(88,76,Fishery.TIERS.get(2*page)+" / "+Fishery.TIERS.get(2*page+1)))
                 .append(label(16,112,"<")).append(label(160,112,">")).append(label(88,112,(page+1)+" / 3"));
               }
              }else{
               String itemName=name(spec()),unit=price()+(tab==0?" / item":" / kg");
               title=title.append(label(104,36,itemName.substring(0,Math.min(itemName.length(),19)))).append(label(104,48,unit))
                .append(label(104,60,tab!=0&&shown!=null?Weighing.kg(shown.weight())+" kg":"x"+amount))
                .append(label(88,76,"TOTAL  "+total)).append(label(16,112,"<")).append(label(52,112,"-")).append(label(88,112,""+amount))
                .append(label(124,112,"+")).append(line(88,94,tab==0?buy:tab==1?sell:sell+" >").color(NamedTextColor.BLACK));
              }
             }
            }
            inv=Bukkit.createInventory(this,54,title);locked=false;
            if(tab>=3){extras(p);p.openInventory(inv);return;}
            if(plain){
             inv.setItem(1,button(Material.FISHING_ROD,tr("buy")));inv.setItem(4,button(Material.COD,tr("sell")));inv.setItem(7,button(Material.BOOK,"Codex"));
             if(!detail)inv.setItem(40,button(Material.COMPASS,"Menu"));
            }
            if(detail){
              inv.setItem(10,icon(index,tab==0));
              if(plain){inv.setItem(45,button(Material.ARROW,"<"));inv.setItem(47,button(Material.RED_DYE,"-"));inv.setItem(49,button(Material.PAPER,"x"+amount));inv.setItem(51,button(Material.LIME_DYE,"+"));inv.setItem(40,button(Material.EMERALD,tr(tab==0?"buy":"sell")+" • "+total));}
            }else if(tab==0){
             inv.setItem(10,button(Material.FISHING_ROD,rodLabel(0)+" • 30"));
             inv.setItem(16,button(Material.BOOK,"Fishing Dex"));
             if(!plain)for(int slot:new int[]{10,16}){
              var it=inv.getItem(slot);var meta=it.getItemMeta();meta.setItemModel(new NamespacedKey("crfish",slot==10?"nav_3":"nav_1"));it.setItemMeta(meta);inv.setItem(slot,it);
             }
             if(plain)inv.setItem(49,button(Material.COMPASS,say("settings")));
             var ids=PriceOrder.display(baits,fishery);
             for(int k=0;k<5;k++)inv.setItem(11+k,icon(ids.get(k),true));
            }else{
             var materials=List.of(Material.COPPER_INGOT,Material.IRON_INGOT,Material.GOLD_INGOT,Material.DIAMOND,Material.AMETHYST_SHARD,Material.NETHER_STAR);
             for(int i=0;i<2;i++){
              int tier=page*2+i;int start=9+i*9;
              ItemStack gem=button(materials.get(tier),tr("tier."+Fishery.TIERS.get(tier)));
              if(!plain){var meta=gem.getItemMeta();meta.setItemModel(new NamespacedKey("crfish","ui/tier"+(18+tier)));gem.setItemMeta(meta);}
              inv.setItem(start,gem);
              var group=rows.get(tier);for(int j=0;j<group.size();j++)inv.setItem(start+1+j,icon(group.get(j),false));
             }
             if(plain){inv.setItem(49,button(Material.PAPER,(page+1)+" / 3"));inv.setItem(45,button(Material.ARROW,"<"));inv.setItem(53,button(Material.ARROW,">"));}
            }
            p.openInventory(inv);
        }
        Component label(int x,int y,String text){return line(x,y,text).color(NamedTextColor.WHITE);}
        ItemStack icon(int id,boolean bait){
            String row=(bait?baits:fish).get(id);var icon=item(row,bait);var m=icon.getItemMeta();
            List<Component> info=new ArrayList<>();if(!bait){
             info.add(Component.text(tr("tier."+row.split("/")[2]),NamedTextColor.AQUA));
             info.add(Component.text(tr("codex.bait")+" • "+name(baits.get(id/8))+(row.endsWith("/Bronze")?" / "+tr("codex.none"):"")));
             info.add(Component.text(tr("codex.size")+" • 15-100 cm"));
            }
            info.add(Component.text((bait?fishery.price(row):journey.price(viewer,row,0))+" "+tr("coins")+(bait?"":"/kg"),NamedTextColor.GOLD));m.lore(info);icon.setItemMeta(m);return icon;
        }
        Rod selected;
        int rodPage;
        void rack(Player p){
            if(selected!=null){
                inv.setItem(22,rodItem(selected,true,basic(p)));
                if(!plain)return;
                inv.setItem(30,button(Material.ARROW,rodLabel(6)));
                inv.setItem(32,button(Material.EMERALD,rodLabel(5)+" • "+selected.price()+" "+tr("coins")));
                return;
            }
            for(int j=0;j<15;j++)inv.setItem(11+j%5+9*(j/5),rodItem(rods.get(15*rodPage+j),true,basic(p)));
            if(rodPage>0)inv.setItem(45,button(Material.ARROW,"◀ 1/2"));
            if(rodPage==0)inv.setItem(53,button(Material.ARROW,"2/2 ▶"));
            if(plain)inv.setItem(49,button(Material.COMPASS,"Menu"));
            inv.setItem(4,button(Material.GOLD_INGOT,displayBalance(p)+" "+tr("coins")));
        }
        void rackClick(Player p,int n){
            if(selected!=null){
                n=MarinMenu.rodAction(plain,n);
                if(n==30){selected=null;open(p);return;}
                if(n!=32)return;
                Rod r=selected;
                if(rodNamed(r.id())!=r){selected=null;open(p);return;}
                var bag=p.getInventory();int slot=bag.firstEmpty();long bal=balance(p);
                if(!vaultMode&&bal<r.price())p.sendMessage(tr("funds"));
                else if(slot<0)p.sendMessage(tr("full"));
                else{
                    ItemStack purchase=rodItem(r,false,false);
                    if(!change(p,-r.price()))return;
                    bag.setItem(slot,purchase);selected=null;
                    p.sendMessage(tr("done")+" • "+r.title()+" • -"+r.price()+" "+tr("coins"));
                    p.playSound(p.getLocation(),"entity.experience_orb.pickup",.6f,1.3f);
                }
                open(p);return;
            }
            if(n==49||(!plain&&n>=48&&n<=50)){journey.open(p,0);return;}
            if(n==45&&rodPage>0||n==53&&rodPage==0)rodPage=n==45?0:1;
            else{
                int x=n%9-2,y=n/9-1;
                if(x<0||x>=5||y<0||y>=3)return;
                selected=rods.get(15*rodPage+5*y+x);
            }
            open(p);
        }
        void extras(Player p){
          if(tab==6){rack(p);return;}
          if(tab==3){inv.setItem(20,button(Material.COMPASS,"Marin • /fish npc here"));inv.setItem(22,button(Material.BOOK,"/fish reload"));inv.setItem(24,button(Material.CHEST,"FISH SHOP"));return;}
          inv.setItem(31,button(Material.FISHING_ROD,rodLabel(0)));inv.setItem(20,button(Material.BOOK,say("guide")));inv.setItem(22,button(Material.COD,say("stats")+" • "+stat(p,"count")+" / "+Weighing.kg(stat(p,"record"))+" kg"));
          inv.setItem(24,button(Material.SPYGLASS,"HUD • "+size(p)));if(plain)inv.setItem(40,button(Material.ARROW,"FISH SHOP"));
        }

        void trade(Player p){
            if(tab!=0&&tab!=1)return;
            long bal=balance(p),cost;
            var bag=p.getInventory();
            if(!selling){
                cost=fishery.total(spec(),amount);
                if(!vaultMode&&bal<cost){p.sendMessage(Component.text(tr("funds")));return;}
                if(bag.firstEmpty()<0){p.sendMessage(Component.text(tr("full")));return;}
                ItemStack it=bait(index,amount);int free=bag.firstEmpty();if(!change(p,-cost))return;bag.setItem(free,it);
                bal-=cost;
            }else{
                var current=quote(p);
                if(current==null){p.sendMessage(Component.text(tr("missing")));return;}
                if(!current.equals(shown)){p.sendMessage(Component.text(tr("sell")+" • "+Weighing.kg(current.weight())+" kg = "+current.coins()+" "+tr("coins")+" ?"));return;}
                cost=current.coins();
                if(!vaultMode&&bal+cost>99999999L){p.sendMessage(Component.text(tr("balance")+" > 99999999"));return;}
                if(!change(p,cost))return;
                for(var lot:current.lots()){
                    ItemStack item=bag.getItem(lot.slot()).clone();
                    int left=item.getAmount()-lot.count();
                    if(left==0)bag.setItem(lot.slot(),null);
                    else{item.setAmount(left);bag.setItem(lot.slot(),item);}
                }
                bal+=cost;
            }
    
            p.sendMessage(Component.text(tr("done")+" | "+tr(selling?"sell":"buy")+" "+amount+" x "+tr("items."+spec().split("/")[0])+(selling?" | "+Weighing.kg(shown.weight())+" kg | +":" | -")+cost+" "+tr("coins")+" | "+tr("balance")+" "+displayBalance(p)));
        }
    }
    void refresh(){
     for(Player p:Bukkit.getOnlinePlayers())if(p.getOpenInventory().getTopInventory().getHolder() instanceof Shop s&&!s.locked&&(s.theme!=theme(p)||s.plain!=basic(p)))s.open(p);
    }
    @EventHandler public void drag(org.bukkit.event.inventory.InventoryDragEvent e){if(e.getView().getTopInventory().getHolder() instanceof Shop)e.setCancelled(true);}
    @EventHandler public void click(org.bukkit.event.inventory.InventoryClickEvent e){
        var top=e.getView().getTopInventory();if(!(top.getHolder() instanceof Shop s))return;e.setCancelled(true);
        if(s.locked||!(e.getWhoClicked() instanceof Player p)||s.viewer!=p)return;
        if(e.getClick()!=org.bukkit.event.inventory.ClickType.LEFT&&e.getClick()!=org.bukkit.event.inventory.ClickType.RIGHT)return;
        var opened=s.inv;
        int n=e.getRawSlot();if(n<0||n>=54)return;s.locked=true;
        Bukkit.getScheduler().runTask(this,()->{
          if(s.inv!=opened)return;
          s.locked=false;
          if(!p.isOnline()||p.getOpenInventory().getTopInventory().getHolder()!=s)return;
          if(!allowed(p,"use"))return;
          if(s.tab==6){s.rackClick(p,n);return;}
          if(s.tab==0&&!s.detail&&(n==16||n==25)){journey.open(p,2);return;}
          if((s.tab==0&&!s.detail&&(n==10||n==19))||(s.tab==4&&n==31)){s.show(p,6);return;}
          if(s.tab==3){if(!p.hasPermission("crfish.admin")||(n!=20&&n!=22&&n!=24))return;p.closeInventory();if(n==20&&market!=null)market.admin(p,new String[]{"npc","here"});if(n==22)reload(p);if(n==24)shop(p,false);return;}
          if(s.tab==4){if(n==20){p.closeInventory();help(p);}if(n==22)journey.open(p,1);if(n==24){p.getPersistentDataContainer().set(hudKey,PersistentDataType.STRING,sizes.get((sizes.indexOf(size(p))+1)%3));s.open(p);}if(n==40||(!s.plain&&n>=39&&n<=41))s.show(p,0);return;}
          if(s.plain&&top.getItem(n)==null)return;
          if(n<9){s.show(p,n/3);return;}
          if(!s.detail&&n>=39&&n<=41){journey.open(p,0);return;}
          if(s.tab==0&&!s.detail&&n>=46&&n<=52){s.show(p,4);return;}
          if(s.detail){
            if(n==45){s.show(p,s.tab);return;}
            if(n==47||n==51)s.amount=Math.clamp(s.amount+(n==47?-1:1),1,64);
            else if(n>=39&&n<=41){
              if(s.tab==2){if(!allowed(p,"sell"))return;s.selling=true;s.tab=1;}
              else if(!s.selling||allowed(p,"sell"))s.trade(p);
            }else return;
          }else if(s.tab==0){
            int col=n%9-2;if((n/9!=1&&n/9!=2)||col<0||col>=5)return;
            s.index=PriceOrder.clicked(col,baits,fishery);s.detail=true;
          }else if(n==45||n==53){s.page=Math.floorMod(s.page+(n==45?-1:1),3);}
          else{int id=Tides.fishAt(rows,s.page,n);if(id<0)return;s.index=id;s.detail=true;}
          s.open(p);
        });
    }

    private ItemStack bait(int i,int count){
        ItemStack it=item(baits.get(i),true);it.setAmount(count);var m=it.getItemMeta();
        m.getPersistentDataContainer().set(baitKey,PersistentDataType.INTEGER,i+1);it.setItemMeta(m);return it;
    }
    private void cast(Player p){
        if(p.getGameMode()!=GameMode.SPECTATOR||p.getSpectatorTarget()!=null){
            p.sendMessage(Component.text(tr("spectate")));return;
        }
        if(rounds.containsKey(p.getUniqueId())||(!p.hasPermission("crfish.use")&&!p.hasPermission("crfish.admin")))return;
        var target=p.getTargetBlockExact(12,FluidCollisionMode.ALWAYS);
        if(target==null||target.getType()!=Material.WATER){
            p.sendMessage(Component.text(tr("water")));return;
        }
        if(p.getInventory().firstEmpty()<0){p.sendMessage(Component.text(tr("full")));return;}
        p.closeInventory();
        begin(p,target.getLocation().add(.5,1,.5),consumeBait(p));
    }
    private void buy(Player p,String[] args){
        if(args.length>=2&&args.length<=3){
            int count=1;
            if(args.length==3)try{count=Integer.parseInt(args[2]);}catch(NumberFormatException ex){count=0;}
            if(count>=1&&count<=64)for(int i=0;i<baits.size();i++){
                if(!baits.get(i).split("/")[0].equalsIgnoreCase(args[1]))continue;
                Shop s=new Shop();s.index=i;s.amount=count;s.trade(p);return;
            }
        }
        p.sendMessage(Component.text("/fish buy worm_bait 1"));
    }
    boolean allowed(CommandSender s,String key){
     if(FishHelp.allowed(s::hasPermission,key))return true;
     s.sendMessage("CrFish • crfish."+key);return false;
    }
    private void help(CommandSender s){FishHelp.show(s,"1",code.equals("id"),vaultMode);}
    void reload(CommandSender s){
      if(!allowed(s,"reload"))return;
      try{configure();journey.close();for(Player p:Bukkit.getOnlinePlayers())if(p.getOpenInventory().getTopInventory().getHolder() instanceof Shop)p.closeInventory();s.sendMessage("CrFish • OK");}
      catch(Exception ex){s.sendMessage(ex.getMessage());getLogger().warning(ex.toString());}
    }
    private void give(CommandSender s,String[] args){
      if(!allowed(s,"give"))return;
      if(args.length>=3&&args.length<=4){
        Player p=Bukkit.getPlayerExact(args[1]);int qty=1;
        if(args.length==4)try{qty=Integer.parseInt(args[3]);}catch(Exception e){qty=0;}
        if(p!=null&&qty>=1&&qty<=64){
          ItemStack stack=null;
          Rod rod=rodNamed(args[2]);if(rod!=null&&qty==1)stack=rodItem(rod,false,false);
          for(int i=0;i<baits.size();i++)if(baits.get(i).startsWith(args[2]+"/"))stack=bait(i,qty);
          if(catchSpecs.containsKey(args[2])){
            String spec=catchSpecs.get(args[2]);stack=item(spec,false);var m=stack.getItemMeta();int w=Weighing.units(50);
            m.getPersistentDataContainer().set(catchId,PersistentDataType.STRING,args[2]);
            m.getPersistentDataContainer().set(weightKey,PersistentDataType.INTEGER,w);m.lore(List.of(Component.text(tr("tier."+spec.split("/")[2])),Component.text("50CM • "+Weighing.kg(w)+"KG")));stack.setItemMeta(m);stack.setAmount(qty);
          }
          if(stack!=null){int slot=p.getInventory().firstEmpty();if(slot<0){s.sendMessage(tr("full"));return;}p.getInventory().setItem(slot,stack);s.sendMessage(tr("done"));return;}
        }
      }
      s.sendMessage("/fish give <player> <id> [1-64]");
    }
    public boolean onCommand(CommandSender sender,Command cmd,String label,String[] args){
        String sub=args.length==0?"menu":args[0].toLowerCase(Locale.ROOT);
        if(sub.equals("help")){FishHelp.show(sender,args.length>1?args[1]:"1",code.equals("id"),vaultMode);return true;}
        if(sub.equals("reload")){reload(sender);return true;}
        if(sub.equals("coin")){Coins.command(this,sender,args);return true;}
        if(sub.equals("give")){give(sender,args);return true;}
        if(!(sender instanceof Player p)){help(sender);return true;}
        if(sub.equals("npc")){if(allowed(p,"npc")&&market!=null)market.admin(p,args);return true;}
        if(!allowed(p,"use"))return true;
        switch(sub){
          case "fx" -> {if(allowed(p,"admin"))journey.demo(p,args);}
          case "menu" -> journey.open(p,0);
          case "rods" -> new Shop().show(p,6);
          case "convert" -> exchange.run(this,p,args);
          case "balance" -> p.sendMessage("CrFish • "+tr("balance")+" "+displayBalance(p));
          case "events" -> journey.open(p,30);
          case "admin" -> {if(allowed(p,"admin"))journey.open(p,31);}
          case "talk" -> {if(args.length==2&&(!args[1].equals("sell")||allowed(p,"sell")))respond(p,args[1]);}
          case "sell" -> {if(allowed(p,"sell"))sell(p,args);}
          case "shop" -> shop(p,args.length==2&&args[1].equalsIgnoreCase("sell"));
          case "codex" -> {Shop menu=new Shop();if(args.length>1)for(int i=0;i<6;i++)if(Fishery.TIERS.get(i).equalsIgnoreCase(args[1]))menu.page=i/2;menu.show(p,2);}
          case "cast" -> cast(p);
          case "bait" -> p.sendMessage(tr("autobait")+" • "+tr("alwaysOn"));
          case "buy" -> buy(p,args);
          case "pack" -> {offer(p);p.sendMessage(basic(p)?"CrFish • Basic":"CrFish • Java OK");}
          case "hud" -> {if(args.length==2){if(sizes.contains(args[1]))p.getPersistentDataContainer().set(hudKey,PersistentDataType.STRING,args[1]);else if(args[1].equals("reset"))p.getPersistentDataContainer().remove(hudKey);}p.sendMessage("HUD • "+size(p));}
          default -> help(p);
        }
        return true;
    }

    @Override public List<String> onTabComplete(CommandSender s,Command cmd,String label,String[] args){
        if(args.length==0)return List.of();
        var entries=FishHelp.active(s.isOp(),s::hasPermission,vaultMode);
        var options=new LinkedHashSet<>(FishHelp.suggest(entries,args));
        String sub=args[0].toLowerCase(Locale.ROOT);
        if(entries.stream().anyMatch(e->e.root().equals(sub))){
            if(sub.equals("convert")&&args.length==3)options.add("confirm");
            if(sub.equals("coin")&&args.length==3)for(Player p:Bukkit.getOnlinePlayers())options.add(p.getName());
            if(sub.equals("give")){
                if(args.length==2)for(Player p:Bukkit.getOnlinePlayers())options.add(p.getName());
                if(args.length==3){
                    for(Rod r:rods)options.add(r.id());
                    for(var group:List.of(fish,baits))for(String v:group)options.add(v.split("/")[0]);
                }
            }
            if(sub.equals("buy")&&args.length==2)for(String v:baits)options.add(v.split("/")[0]);
        }
        String prefix=args[args.length-1].toLowerCase(Locale.ROOT);
        return options.stream().filter(x->x.toLowerCase(Locale.ROOT).startsWith(prefix)).toList();
    }
}
