package studio.hexnity;

import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

final class Coins {
    static final long LIMIT=99_999_999L;
    static long apply(String op,long balance,String raw) {
        if(balance<0||balance>LIMIT||raw==null||!raw.matches("[0-9]{1,8}"))return -1;
        long n=Long.parseLong(raw);
        return switch(op){
            case "give" -> n>0&&n<=LIMIT-balance?balance+n:-1;
            case "take" -> n>0&&n<=balance?balance-n:-1;
            case "set" -> n;
            default -> -1;
        };
    }
    static void command(CrFish c,CommandSender sender,String[] args) {
        if(!c.allowed(sender,"coin.admin"))return;
        if(c.vaultMode){sender.sendMessage("CrFish • Vault /eco give <player> <amount> (EssentialsX)");return;}
        String op=args.length>1?args[1].toLowerCase(Locale.ROOT):"";
        boolean id=c.code.equals("id");
        if(!(op.equals("check")&&args.length==3||args.length==4&&java.util.Set.of("set","give","take").contains(op))){
            sender.sendMessage("/fish coin check <player>\n/fish coin <give|take|set> <player> <amount>");
            return;
        }
        Player p=Bukkit.getPlayerExact(args[2]);
        if(p==null||!p.isOnline()){sender.sendMessage(id?"Pemain harus online.":"Player must be online.");return;}
        long old=c.balance(p);
        String prefix="CrFish • "+p.getName()+" • "+c.tr("balance")+" ";
        if(op.equals("check")){sender.sendMessage(prefix+old);return;}
        long next=apply(op,old,args[3]);
        if(next<0){
            sender.sendMessage(id?"Transaksi ditolak. Cek jumlah dan saldo (0–99.999.999).":"Transaction rejected. Check amount and balance (0–99,999,999).");
            return;
        }
        p.getPersistentDataContainer().set(c.wallet,PersistentDataType.LONG,next);
        c.getLogger().info("Coins • "+sender.getName()+" • "+op+" • "+p.getName()+" • "+old+" -> "+next);
        sender.sendMessage(prefix+old+" → "+next);
        if(!sender.equals(p))p.sendMessage(prefix+old+" → "+next);
    }
}
