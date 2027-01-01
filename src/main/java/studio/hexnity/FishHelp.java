package studio.hexnity;

import java.util.*;
import java.util.function.Predicate;
import org.bukkit.command.CommandSender;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import static net.kyori.adventure.text.format.NamedTextColor.*;

/** One permission-filtered catalogue for help pages and Tab suggestions. */
final class FishHelp {
    record Entry(int section,String permission,String syntax,String en,String id) {
        String root(){return syntax.split(" ",2)[0];}
        String suggestion(){
            String fixed=syntax.split("[<\\[]",2)[0];
            return "/fish"+(fixed.isEmpty()?"":" "+fixed);
        }
    }
    static final List<Entry> ALL=List.of(
        new Entry(0,"","help [page]","Command guide","Panduan perintah"),
        new Entry(0,"","help perms","My access","Izin aktif"),
        new Entry(0,"use","","Fishing menu","Menu utama"),
        new Entry(0,"use","balance","My balance","Saldo saya"),
        new Entry(0,"use","events","Forecast","Prakiraan"),
        new Entry(0,"use","menu","Open menu","Buka menu"),
        new Entry(0,"use","shop","Buy bait","Toko umpan"),
        new Entry(0,"use","rods","Browse rods","Katalog joran"),
        new Entry(1,"use","bait","Auto bait info","Info umpan"),
        new Entry(1,"use","buy <id> [1-64]","Buy bait","Beli umpan"),
        new Entry(1,"use","codex [tier]","Fish catalog","Katalog ikan"),
        new Entry(1,"use","cast","Spectator only","Mode penonton"),
        new Entry(1,"use","hud [size]","HUD scale","Skala HUD"),
        new Entry(1,"use","pack","Resend pack","Kirim pack"),
        new Entry(2,"convert","convert <amount> [confirm]","Vault exchange","Tukar via Vault"),
        new Entry(2,"sell","sell hand","Held stack","Stack di tangan"),
        new Entry(2,"sell","sell inv","Select catches","Pilih ikan"),
        new Entry(2,"sell","sell all","Sell all fish","Jual semua ikan"),
        new Entry(2,"sell","shop sell","Open sales","Buka penjualan"),
        new Entry(3,"use","talk buy","Marin: bait","Marin: umpan"),
        new Entry(3,"sell","talk sell","Marin: sell","Marin: jual"),
        new Entry(3,"use","talk tip","Marin: tips","Marin: tips"),
        new Entry(3,"use","talk bye","Say goodbye","Pamit"),
        new Entry(4,"npc","npc","NPC status","Status NPC"),
        new Entry(4,"npc","npc spawn","Place Marin","Buat Marin"),
        new Entry(4,"npc","npc move","Move Marin","Pindah Marin"),
        new Entry(4,"npc","npc remove","Remove Marin","Hapus Marin"),
        new Entry(4,"npc","npc tp","Visit Marin","Ke Marin"),
        new Entry(4,"npc","npc status","NPC status","Status NPC"),
        new Entry(4,"npc","npc here","Place Marin","Letakkan Marin"),
        new Entry(4,"give","give <player> <id> [n]","Grant","Beri item"),
        new Entry(4,"reload","reload","Reload config","Muat ulang"),
        new Entry(5,"admin","admin","Admin panel","Panel admin"),
        new Entry(5,"admin","fx legendary","Gold","Emas"),
        new Entry(5,"admin","fx mythic","Crimson","Merah"),
        new Entry(5,"admin","fx divine","Starlight","Bintang"),
        new Entry(6,"coin.admin","coin check <player>","Balance","Cek"),
        new Entry(6,"coin.admin","coin give <player> <amount>","Credit","Tambah"),
        new Entry(6,"coin.admin","coin take <player> <amount>","Debit","Kurangi"),
        new Entry(6,"coin.admin","coin set <player> <amount>","Set","Atur")
    );
    static boolean allowed(Predicate<String> has,String node){
        if(node.isEmpty()||has.test("crfish.admin"))return true;
        if(!has.test("crfish."+node))return false;
        return !node.equals("sell")&&!node.equals("convert")||has.test("crfish.use");
    }
    static List<Entry> entries(boolean op,Predicate<String> has){
        return ALL.stream().filter(e->op||allowed(has,e.permission())).toList();
    }
    static List<Integer> sections(List<Entry> rows){
        return rows.stream().map(Entry::section).distinct().toList();
    }
    static List<String> suggest(List<Entry> entries,String[] args){
        if(args.length==0)return List.of();
        String sub=args[0].toLowerCase(Locale.ROOT);
        var out=new LinkedHashSet<String>();
        for(Entry e:entries){
            if(args.length==1&&!e.root().isEmpty())out.add(e.root());
            if(args.length!=2||!sub.equals(e.root()))continue;
            String[] parts=e.syntax().split(" ");
            if(parts.length>1&&Character.isLetter(parts[1].charAt(0)))out.add(parts[1]);
            if(sub.equals("help"))for(int n=1;n<=sections(entries).size();n++)out.add(""+n);
            if(sub.equals("hud"))out.addAll(List.of("normal","large","xl","reset"));
            if(sub.equals("codex"))out.addAll(Fishery.TIERS);
        }
        return List.copyOf(out);
    }
    static Component link(String label,String arg){
        return Component.text(label,AQUA).clickEvent(ClickEvent.runCommand("/fish help "+arg));
    }
    static List<Entry> active(boolean op,Predicate<String> has,boolean vault){
        return entries(op,has).stream().filter(e->!vault||!Set.of("coin","convert").contains(e.root())).toList();
    }
    static void show(CommandSender s,String arg,boolean id,boolean vault){
        boolean op=s.isOp();
        List<Entry> rows=active(op,s::hasPermission,vault);
        List<Integer> pages=sections(rows);
        boolean perms=arg.equalsIgnoreCase("perms");
        int page=1;
        try{page=Math.clamp(Integer.parseInt(arg),1,pages.size());}catch(NumberFormatException ignored){}
        int k=pages.get(page-1);
        String[] names=id?new String[]{"Utama","Memancing","Penjualan","Dialog Marin","Pengelola","Admin & efek","Koin"}:
                              new String[]{"Main","Fishing","Sales","Marin dialogue","Staff","Admin & FX","Coins"};
        String section=perms?(id?"Izin aktif":"My access"):names[k]+"  "+page+"/"+pages.size();
        s.sendMessage(Component.text("✦ CrFish  ",GOLD).append(Component.text(section,WHITE)).append(Component.text(op?"  OP":"",GOLD)));
        if(perms){
            var nodes=new LinkedHashSet<String>();
            for(Entry e:rows)if(!e.permission().isEmpty())nodes.add("crfish."+e.permission());
            for(String n:List.of("crfish.auto.1","crfish.auto.2"))if(op||s.hasPermission(n))nodes.add(n);
            if(nodes.isEmpty())s.sendMessage(Component.text(id?"Hanya bantuan":"Help only",GRAY));
            for(String node:nodes)s.sendMessage(Component.text("  ✓ "+node,GREEN));
            s.sendMessage(link(id?"‹ Kembali":"‹ Back","1"));
            return;
        }
        String hint=switch(k){
            case 0->rows.stream().anyMatch(e->e.permission().equals("use"))?"crfish.use  •  help "+(id?"untuk semua":"for all"):(id?"Bantuan umum":"Public help");
            case 2->"crfish.use";
            case 3->"crfish.use • "+(id?"Saat dialog aktif":"During dialogue");
            case 4->id?"Izin tertera di setiap baris":"Permission shown per row";
            case 5->"crfish.admin";
            case 6->"crfish.coin.admin";
            default->"crfish.use";
        };
        s.sendMessage(Component.text("  "+hint,GRAY));
        for(Entry e:rows)if(e.section()==k){
            String info=id?e.id():e.en();
            if(k==4)info="crfish."+e.permission();
            if(k==2)info="crfish."+e.permission();
            if(k==3&&e.permission().equals("sell"))info="+ crfish.sell";
            s.sendMessage(Component.text("  /fish"+(e.syntax().isEmpty()?"":" "+e.syntax()),AQUA)
                .clickEvent(ClickEvent.suggestCommand(e.suggestion()))
                .append(Component.text("  ·  "+info,GRAY)));
        }
        Component foot=Component.text("  ");
        if(page>1)foot=foot.append(link("‹ "+(page-1)+"   ",""+(page-1)));
        foot=foot.append(link(id?"[Izin]":"[Perms]","perms"));
        if(page<pages.size())foot=foot.append(link("   "+(page+1)+" ›",""+(page+1)));
        s.sendMessage(foot);
    }
}
