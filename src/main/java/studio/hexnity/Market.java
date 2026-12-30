package studio.hexnity;

import java.io.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

final class Market implements Listener {
    private final CrFish plugin;
    private final File file;
    private final YamlConfiguration settings;
    private Location anchor;
    private Mannequin actor;
    private int beat, retry;
    private boolean skinWarning;
    private long lastWave;

    Market(CrFish plugin) {
        this.plugin=plugin;
        settings=plugin.layout.get("npc/marin");
        file=new File(plugin.getDataFolder(),"data/marin-paper.yml");
        Bukkit.getPluginManager().registerEvents(this,plugin);
        Bukkit.getScheduler().runTaskLater(plugin,this::start,60);
        Bukkit.getScheduler().runTaskTimer(plugin,this::tick,65,8);
    }
    private String name(){return settings.getString("name","Marin");}
    void start(){
        if(anchor!=null)return;
        if(file.isFile()){
            YamlConfiguration saved=YamlConfiguration.loadConfiguration(file);
            try {anchor=saved.getLocation("anchor");}
            catch(IllegalArgumentException ex){plugin.getLogger().warning(ex.getMessage());}
            if(anchor==null||anchor.getWorld()==null){
                anchor=null;
                plugin.getLogger().warning("Marin location unavailable. Use /fish npc here");
            }
            return;
        }
        if(!settings.getBoolean("auto-place",true))return;
        if(new File(file.getParentFile(),"merchant-state.yml").isFile()
                && Bukkit.getPluginManager().isPluginEnabled("Citizens")){
            plugin.getLogger().warning("Legacy Marin detected. Retire only the old Marin NPC, then use /fish npc here.");
            return;
        }
        World w=Bukkit.getWorlds().getFirst(); Location s=w.getSpawnLocation();
        for(int r=3;r<=8;r++)for(int[] offset:new int[][]{{0,r},{r,0},{0,-r},{-r,0}}){
            int x=s.getBlockX()+offset[0],z=s.getBlockZ()+offset[1];
            int y=w.getHighestBlockYAt(x,z,HeightMap.MOTION_BLOCKING_NO_LEAVES)+1;
            if(y<=w.getMinHeight()||y+1>=w.getMaxHeight()||Math.abs(y-s.getBlockY())>8)continue;
            var floor=w.getBlockAt(x,y-1,z).getType();
            if(!floor.isSolid()||floor==Material.MAGMA_BLOCK||floor==Material.CACTUS||!w.getBlockAt(x,y,z).isEmpty()||!w.getBlockAt(x,y+1,z).isEmpty())continue;
            Location loc=new Location(w,x+.5,y,z+.5);loc.setDirection(s.toVector().subtract(loc.toVector()).setY(0));
            plugin.getLogger().info(place(loc));return;
        }
        plugin.getLogger().warning("No safe market spot. Run /fish npc here");
    }
    String place(Location at){
        YamlConfiguration saved=new YamlConfiguration();
        saved.set("anchor",at);
        try {saved.save(file);}
        catch(IOException e){plugin.getLogger().warning(e.toString());return "Cannot save Marin location";}
        stop();
        anchor=at.clone();
        retry=0;
        tick();
        return status();
    }
    Location position(){return actor!=null&&actor.isValid()?actor.getLocation():null;}
    void stop(){
        plugin.clearSpeech();
        if(actor!=null)actor.remove();
        actor=null;
    }
    static void applyBody(Entity entity){
        if(entity instanceof Mannequin m){
            m.setDescription(null);
            m.setImmovable(true);
        }
    }
    private void spawn(){
        Mannequin m=anchor.getWorld().spawn(anchor,Mannequin.class);
        try {
            m.setPersistent(false);
            m.setInvulnerable(true);
            m.setGravity(false);
            m.setSilent(true);
            applyBody(m);
            m.customName(Component.text(name(),NamedTextColor.GOLD));
            m.setCustomNameVisible(true);
            var gear=m.getEquipment();
            if(gear!=null)gear.setItemInMainHand(new ItemStack(Material.FISHING_ROD));
            try {
                m.setProfile(ResolvableProfile.resolvableProfile()
                    .uuid(UUID.nameUUIDFromBytes("CrFish-Marin".getBytes(java.nio.charset.StandardCharsets.UTF_8)))
                    .skinPatch(p->p.body(Key.key("crfish:entity/marin"))).build());
            } catch(RuntimeException|LinkageError ex){
                if(!skinWarning)plugin.getLogger().warning("Marin using default skin: "+ex);
                skinWarning=true;
            }
            actor=m;
        } catch(RuntimeException|LinkageError ex){m.remove();throw ex;}
    }
    void tick(){
        if(anchor==null||!anchor.isChunkLoaded())return;
        if(actor==null||!actor.isValid()){
            if(retry>0){retry--;return;}
            try {spawn();}
            catch(RuntimeException|LinkageError ex){
                retry=75;
                plugin.getLogger().warning("Marin could not spawn. Retrying in 30 seconds. "+ex);
                return;
            }
        }
        double limit=Math.pow(Math.clamp(settings.getInt("range",6),2,16),2);
        Player closest=null;
        for(Player p:Bukkit.getOnlinePlayers()){
            if(p.getWorld()!=anchor.getWorld()||p.isDead()||p.getGameMode()==GameMode.SPECTATOR)continue;
            double d=p.getLocation().distanceSquared(anchor);
            if(d<limit){closest=p;limit=d;}
        }
        if(closest==null)return;
        Location target=closest.getLocation();
        double dx=target.getX()-anchor.getX(),dz=target.getZ()-anchor.getZ();
        if(dx*dx+dz*dz>.01)actor.setRotation((float)Math.toDegrees(Math.atan2(-dx,dz)),0);
        beat++;
        String bubble=settings.getString("bubble","[ • • • ]");
        if(beat%3==1&&!bubble.isBlank()){
            if(bubble.equals("[ • • • ]"))bubble=List.of("[ • · · ]","[ · • · ]","[ · · • ]").get(beat/3%3);
            actor.customName(Component.text(name(),NamedTextColor.GOLD).append(Component.text(" "+bubble,NamedTextColor.AQUA)));
        }
        if(plugin.layout.get("npc/marin").getBoolean("aura",true)){
            double a=beat*.52;
            anchor.getWorld().spawnParticle(Particle.END_ROD,anchor.clone().add(.62*Math.sin(a),.14+(beat%8)*.13,.62*Math.cos(a)),1,0,0,0,.008);
        }
    }
    private String status(){
        if(anchor==null)return "/fish npc here";
        return name()+" • "+anchor.getWorld().getName()+" "+anchor.getBlockX()+" "+anchor.getBlockY()+" "+anchor.getBlockZ()
            +(actor!=null&&actor.isValid()?" • active":" • pending");
    }
    void admin(Player p,String[] args){
        if(!p.hasPermission("crfish.npc")&&!p.hasPermission("crfish.admin")){p.sendMessage("Missing crfish.npc");return;}
        p.sendMessage(args.length==2&&args[1].equalsIgnoreCase("here")?place(p.getLocation()):status());
    }
    @EventHandler public void click(PlayerInteractEntityEvent e){interact(e);}
    @EventHandler public void clickAt(PlayerInteractAtEntityEvent e){interact(e);}
    private void interact(PlayerInteractEntityEvent e){
        if(actor==null||!actor.getUniqueId().equals(e.getRightClicked().getUniqueId()))return;
        e.setCancelled(true);
        if(e.getHand()!=EquipmentSlot.HAND)return;
        long now=System.currentTimeMillis();
        if(now-lastWave>600){actor.swingMainHand();lastWave=now;}
        plugin.greet(e.getPlayer(),name(),settings);
    }
}
