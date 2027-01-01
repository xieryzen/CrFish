package studio.hexnity;

import java.nio.file.*;
import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

/** Player-initiated one-way cash out. Vault is optional, resolved only on demand. */
final class Exchange {
    private record Quote(long cost,long payout, Object provider,long expires){}
    private final Map<UUID,Quote> pending=new HashMap<>();
    private final Map<UUID,Long> delays=new HashMap<>();
    void clear(UUID player){pending.remove(player);delays.remove(player);}
    void invalidate(){pending.clear();}
    static long price(long cost,int unit,int money,int maximum){
        if(unit<1||money<1||maximum<1||cost<unit||cost>maximum||cost>Coins.LIMIT||cost%unit!=0)return -1;
        long amount=cost/unit*money;
        return amount<=Coins.LIMIT?amount:-1;
    }
    static boolean valid(long old,long reserve,long cost){return old<=Coins.LIMIT&&cost>0&&old-cost>=Math.max(0,reserve);}
    private static void wallet(CrFish c,Player p,long value){
        p.getPersistentDataContainer().set(c.wallet,PersistentDataType.LONG,value);
        p.saveData();
    }
    void run(CrFish c,Player p,String[] args){
        if(!c.allowed(p,"convert"))return;
        if(c.vaultMode){p.sendMessage("CrFish • Vault • /fish balance");return;}
        UUID id=p.getUniqueId();
        var cfg=c.layout.get("shop/exchange");
        var j=c.journey;
        if(!cfg.getBoolean("enabled",false)){
            pending.remove(id);
            p.sendMessage(j.en("Exchange disabled.","Penukaran belum aktif."));return;
        }
        int unit=cfg.getInt("coins-per-lot",100),money=cfg.getInt("money-per-lot",1);
        int max=cfg.getInt("max-coins",100000);
        boolean confirm=args.length==3&&args[2].equalsIgnoreCase("confirm");
        long cost=args.length>=2&&args[1].matches("[0-9]{1,8}")?Long.parseLong(args[1]):0;
        long payout=price(cost,unit,money,max);
        if(payout<1||args.length>2&&!confirm){
            p.sendMessage("/fish convert <"+unit+" × n> • "+unit+" "+c.tr("coins")+" → "+money+" money • max "+max);return;
        }
        long now=System.currentTimeMillis();
        if(now<delays.getOrDefault(id,0L)){p.sendMessage(j.en("Please wait.","Tunggu sebentar."));return;}
        long old=c.balance(p),reserve=cfg.getBoolean("keep-starting-balance",true)?c.startingCoins():0;
        if(!valid(old,reserve,cost)){
            p.sendMessage(c.tr("funds")+" • "+j.en("Available","Bisa ditukar")+" "+Math.max(0,old-reserve));return;
        }
        Path marker=c.layout.root.resolve("data/exchange/"+id+".pending");
        if(Files.exists(marker)){p.sendMessage(j.en("Pending review. Contact staff.","Menunggu pemeriksaan admin."));return;}
        Class<?> api;Object provider;java.lang.reflect.Method deposit,success;
        try{
            var vault=Bukkit.getPluginManager().getPlugin("Vault");
            if(vault==null||!vault.isEnabled())throw new IllegalStateException("Missing Vault");
            api=Class.forName("net.milkbowl.vault.economy.Economy",false,vault.getClass().getClassLoader());
            provider=Bukkit.getServicesManager().load(api);
            if(provider==null||!Boolean.TRUE.equals(api.getMethod("isEnabled").invoke(provider)))throw new IllegalStateException("Missing economy provider");
            deposit=api.getMethod("depositPlayer",OfflinePlayer.class,double.class);
            success=deposit.getReturnType().getMethod("transactionSuccess");
        }catch(Exception|LinkageError ex){
            pending.remove(id);p.sendMessage(j.en("Vault economy unavailable.","Ekonomi Vault belum tersedia."));return;
        }
        if(!confirm){
            pending.put(id,new Quote(cost,payout,provider,now+30000));
            String cmd="/fish convert "+cost+" confirm";
            p.sendMessage(net.kyori.adventure.text.Component.text(cost+" "+c.tr("coins")+" → "+payout+" money • "+cmd+" (30s)")
                .clickEvent(net.kyori.adventure.text.event.ClickEvent.suggestCommand(cmd)));return;
        }
        Quote q=pending.remove(id);
        if(q==null||q.cost!=cost||q.payout!=payout||q.provider!=provider||q.expires<=now){
            p.sendMessage(j.en("Request a new quote","Minta kurs lagi")+" • /fish convert "+cost);return;
        }
        delays.put(id,now+1000L*Math.clamp(cfg.getInt("cooldown-seconds",5),1,3600));
        String audit=UUID.randomUUID()+" "+id+" "+p.getName()+" "+now+" before="+old+" cost="+cost+" payout="+payout+" "+provider.getClass().getName();
        try{
            Files.createDirectories(marker.getParent());
            Files.writeString(marker,audit,StandardOpenOption.CREATE_NEW);
            wallet(c,p,old-cost);
            Object result=deposit.invoke(provider,p,(double)payout);
            boolean ok=Boolean.TRUE.equals(success.invoke(result));
            if(!ok)wallet(c,p,old);
            c.getLogger().info("Exchange "+(ok?"paid ":"refunded ")+audit);
            Files.delete(marker);
            p.sendMessage(ok?"CrFish • -"+cost+" "+c.tr("coins")+" → +"+payout+" money":j.en("Rejected. Coins returned.","Ditolak. Koin dikembalikan."));
        }catch(Exception|LinkageError ex){
            c.getLogger().severe("Check exchange before retrying "+audit+" "+ex);
            p.sendMessage(j.en("Check transaction with staff. Do not retry.","Hubungi admin untuk cek transaksi. Jangan ulangi."));
        }
    }
}
