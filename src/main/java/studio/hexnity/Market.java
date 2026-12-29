package studio.hexnity;
import java.util.*;
import java.io.*;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.citizensnpcs.api.event.NPCSpawnEvent;

final class Market implements Listener {
    private final CrFish plugin;
    private final File state;
    private final YamlConfiguration data,settings;
    Market(CrFish plugin){
        this.plugin=plugin;
        state=new File(plugin.getDataFolder(),"data/merchant-state.yml");
        data=YamlConfiguration.loadConfiguration(state);
        File f=new File(plugin.getDataFolder(),"npc/marin.yml");
        if(!f.exists())plugin.saveResource("npc/marin.yml",false);
        settings=YamlConfiguration.loadConfiguration(f);
        Bukkit.getPluginManager().registerEvents(this,plugin);
        Bukkit.getScheduler().runTaskLater(plugin,this::start,80);
        Bukkit.getScheduler().runTaskTimer(plugin,this::ambient,100,8);
    }
    boolean ours(NPC npc){return npc.getUniqueId().toString().equals(data.getString("uuid"));}
    void dress(NPC npc){
        // Clean up only a legacy trait left on this CrFish merchant.
        var legacy = net.citizensnpcs.trait.versioned.MannequinTrait.class;
        if(npc.hasTrait(legacy)) npc.removeTrait(legacy);
        if(npc.getOrAddTrait(net.citizensnpcs.api.trait.trait.MobType.class).getType()!=EntityType.MANNEQUIN)npc.setBukkitEntityType(EntityType.MANNEQUIN);
        if(!npc.isSpawned())return;
        var skin=npc.getOrAddTrait(net.citizensnpcs.trait.SkinTrait.class);
        skin.setFetchDefaultSkin(false);skin.setShouldUpdateSkins(false);
        skin.setSkinPatch(net.citizensnpcs.npc.skin.SkinnableEntity.PlayerSkinModelType.WIDE,new NamespacedKey("crfish","entity/marin"),null,null);
        var gear=npc.getOrAddTrait(net.citizensnpcs.api.trait.trait.Equipment.class);
        gear.set(net.citizensnpcs.api.trait.trait.Equipment.EquipmentSlot.HAND,new org.bukkit.inventory.ItemStack(Material.FISHING_ROD));
        var look=npc.getOrAddTrait(net.citizensnpcs.trait.LookClose.class);
        look.setRange(Math.clamp(settings.getInt("range",6),2,16));look.setRealisticLooking(true);look.lookClose(true);
        applyBody(npc.getEntity());
    }
    static void applyBody(Entity entity){
        // Paper 1.21.11 supports nullable descriptions directly. Avoid Citizens b4221 MannequinTrait.run().
        if(entity instanceof Mannequin body){
            body.setDescription(null);
            body.setImmovable(true);
        }
    }
    int beat;
    void ambient(){
        NPC npc=find();if(npc==null||!npc.isSpawned()||npc.getEntity()==null)return;
        Location pos=npc.getEntity().getLocation();
        boolean near=false;for(Player p:Bukkit.getOnlinePlayers())if(p.getWorld()==pos.getWorld()&&p.getLocation().distanceSquared(pos)<256){near=true;break;}
        if(!near)return;
        beat++;
        if(plugin.layout.get("npc/marin").getBoolean("aura",true))for(int i=0;i<2;i++){
          double a=beat*.52+i*Math.PI;
          pos.getWorld().spawnParticle(i==0?Particle.END_ROD:Particle.WAX_OFF,pos.clone().add(.62*Math.sin(a),.14+(beat%8)*.13,.62*Math.cos(a)),1,0,0,0,.008);
        }
        if(beat%3==0&&settings.getString("bubble","").equals("[ • • • ]")){
         var bubble=npc.getOrAddTrait(net.citizensnpcs.trait.HologramTrait.class);
         if(!bubble.getLines().isEmpty())bubble.setLine(0,List.of("[ • · · ]","[ · • · ]","[ · · • ]").get(beat/3%3));
        }
    }
    @EventHandler public void spawned(NPCSpawnEvent e){
        if(ours(e.getNPC()))Bukkit.getScheduler().runTask(plugin,()->dress(e.getNPC()));
    }
    NPC find(){
        if(!data.contains("uuid"))return null;
        return CitizensAPI.getNPCRegistry().getByUniqueId(UUID.fromString(data.getString("uuid")));
    }
    void start(){
        if(!Bukkit.getPluginManager().isPluginEnabled("Citizens"))return;
        NPC npc=find();
        if(npc!=null){dress(npc);return;}
        if(data.contains("uuid")||!settings.getBoolean("auto-place",true))return;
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
    String place(Location l){
        NPC npc=find();boolean fresh=npc==null;
        if(fresh){
            npc=CitizensAPI.getNPCRegistry().createNPC(EntityType.MANNEQUIN,settings.getString("name","Marin"));
            npc.setProtected(true);
            npc.getOrAddTrait(net.citizensnpcs.trait.HologramTrait.class).addLine(settings.getString("bubble","[ • • • ]"));
        }
        if(npc.isSpawned())npc.teleport(l,PlayerTeleportEvent.TeleportCause.PLUGIN);
        else if(!npc.spawn(l)){
            if(fresh)npc.destroy(); return "Spawn failed";
        }
        data.set("uuid",npc.getUniqueId().toString());
        try{data.save(state);}catch(IOException ex){
            if(fresh){npc.destroy();data.set("uuid",null);}return "Cannot save data/merchant-state.yml";
        }
        dress(npc);
        return "CrFish #"+npc.getId()+" • "+l.getWorld().getName()+" "+l.getBlockX()+" "+l.getBlockY()+" "+l.getBlockZ();
    }
    void admin(Player p,String[] args){
        if(!p.hasPermission("crfish.npc")&&!p.hasPermission("crfish.admin")){p.sendMessage("Missing crfish.npc");return;}
        if(args.length==2&&args[1].equalsIgnoreCase("here")){p.sendMessage(place(p.getLocation().clone()));return;}
        NPC npc=find();
        p.sendMessage(npc==null?"/fish npc here":"CrFish #"+npc.getId()+" • "+npc.getStoredLocation()+" • /fish npc here");
    }
    @EventHandler public void interact(NPCRightClickEvent e){
        if(!ours(e.getNPC()))return;
        e.setCancelled(true);
        if(e.getNPC().getEntity() instanceof LivingEntity actor)actor.swingMainHand();
        plugin.greet(e.getClicker(),e.getNPC().getName(),settings);
    }
}
