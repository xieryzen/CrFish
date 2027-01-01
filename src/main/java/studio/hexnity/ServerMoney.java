package studio.hexnity;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import java.nio.file.*;

/** Direct server currency. Never redirect a failed Vault operation to local coins. */
final class ServerMoney {
    private final Class<?> api;
    private final Object service;
    private ServerMoney() throws Exception {
        var vault=Bukkit.getPluginManager().getPlugin("Vault");
        if(vault==null||!vault.isEnabled())throw new IllegalStateException("Vault offline");
        api=Class.forName("net.milkbowl.vault.economy.Economy",false,vault.getClass().getClassLoader());
        service=Bukkit.getServicesManager().load(api);
        if(service==null||!Boolean.TRUE.equals(api.getMethod("isEnabled").invoke(service)))
            throw new IllegalStateException("Economy offline");
    }
    private double funds(Player p)throws Exception{
        double n=(double)api.getMethod("getBalance",OfflinePlayer.class).invoke(service,p);
        if(!Double.isFinite(n))throw new IllegalStateException("Invalid balance");
        return n;
    }
    static long whole(Player p){
        try{return (long)Math.floor(new ServerMoney().funds(p));}
        catch(Exception|LinkageError err){return -1;}
    }
    static boolean transfer(CrFish c,Player p,long amount){
        if(amount==0)return true;
        Path file=c.layout.root.resolve("data/vault/"+p.getUniqueId()+".pending");
        boolean id=c.code.equals("id");
        if(Files.exists(file)){p.sendMessage(id?"Vault • Tunggu pemeriksaan admin.":"Vault • Pending review.");return false;}
        boolean submitted=false;
        try{
            ServerMoney vault=new ServerMoney();
            double before=vault.funds(p);
            if(amount<0&&before < -(double)amount){p.sendMessage(c.tr("funds"));return false;}
            var method=vault.api.getMethod(amount>0?"depositPlayer":"withdrawPlayer",OfflinePlayer.class,double.class);
            var success=method.getReturnType().getMethod("transactionSuccess");
            Files.createDirectories(file.getParent());
            Files.writeString(file,System.currentTimeMillis()+" "+p.getName()+" before="+before+" delta="+amount,StandardOpenOption.CREATE_NEW);
            submitted=true;
            Object r=method.invoke(vault.service,p,Math.abs((double)amount));
            if(r==null)throw new IllegalStateException("No receipt");
            boolean accepted=Boolean.TRUE.equals(success.invoke(r));
            try{Files.delete(file);}catch(Exception e){c.getLogger().warning("Vault receipt "+file+" accepted="+accepted);}
            if(!accepted)p.sendMessage(id?"Vault • Transaksi ditolak.":"Vault • Transaction rejected.");
            return accepted;
        }catch(Exception|LinkageError err){
            c.getLogger().warning("Vault "+p.getUniqueId()+" delta="+amount+" submitted="+submitted+" "+err);
            p.sendMessage(submitted?"Vault • Check with admin before retrying.":"Vault • Economy offline");
            return false;
        }
    }
}
