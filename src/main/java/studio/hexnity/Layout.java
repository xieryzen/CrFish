package studio.hexnity;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import org.bukkit.configuration.file.YamlConfiguration;
final class Layout{
 static final String[] codes={"en","id","ms","es","pt"};
 final Path root;
 final Map<String,YamlConfiguration> files=new LinkedHashMap<>();
 static YamlConfiguration load(Path p)throws Exception{var y=new YamlConfiguration();y.load(p.toFile());return y;}
 static void write(Path p,String s)throws Exception{
  Files.createDirectories(p.getParent());var tmp=Files.createTempFile(p.getParent(),".stage",".tmp");
  try{Files.writeString(tmp,s);Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(tmp);}
 }
 Layout(File folder)throws Exception{
  root=folder.toPath();Files.createDirectories(root.resolve("data"));
  Path main=root.resolve("config.yml");
  boolean old=Files.exists(main)&&load(main).getInt("schema",0)!=1;
  var names=new ArrayList<>(List.of("events/settings","events/weather","events/special","events/multipliers","events/announcements","events/scheduler","journey/modules","journey/effects","journey/gameplay","fishing/settings","fishing/rods","fishing/fish","fishing/bait","fishing/rarity","shop/buy","shop/sell","shop/display","shop/exchange","shop/currency","fishing/reel","npc/marin","pack/delivery"));
  for(String code:codes){names.add("lang/"+code);names.add("npc/dialogue/"+code);}
  names.add("updates");names.add("config");
  var legacy=new LinkedHashMap<String,String>();
  if(old)legacy.put("config.yml","config");
  legacy.put("prices.yml","prices");legacy.put("merchant.yml","npc/marin");legacy.put("delivery.yml","pack/delivery");
  legacy.put("merchant-state.yml","data/merchant-state.yml");legacy.put("CrFish-Pack.zip","pack/CrFish-Pack.zip");
  legacy.put("Chances.txt","");legacy.put("INSTALL.txt","");
  var oldFiles=new HashMap<String,YamlConfiguration>();
  Path backup=root.resolve("backups/pre-1.0-"+System.currentTimeMillis());
  for(var e:legacy.entrySet()){
   Path p=root.resolve(e.getKey());if(!Files.isRegularFile(p))continue;
   if(e.getKey().endsWith(".yml"))oldFiles.put(e.getValue(),load(p));
   Files.createDirectories(backup);Files.copy(p,backup.resolve(e.getKey()));
  }
  for(String name:names){
   Path p=root.resolve(name+".yml");boolean existing=Files.exists(p)&&!(name.equals("config")&&old);
   if(existing){
    var active=load(p);
    var defaults=new YamlConfiguration();
    try(var in=Layout.class.getResourceAsStream("/"+name+".yml")){
     defaults.loadFromString(new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8));
    }
    boolean changed=false;
    for(String key:defaults.getKeys(true)){
     if(defaults.isConfigurationSection(key)||active.contains(key))continue;
     for(int i=key.indexOf('.');i>=0;i=key.indexOf('.',i+1)){
      String parent=key.substring(0,i);
      if(active.contains(parent)&&!active.isConfigurationSection(parent))
       throw new IOException("Conflicting setting "+name+"."+parent);
     }
     active.set(key,defaults.get(key));changed=true;
    }
    if(changed){
     Path copy=root.resolve("backups/config-"+System.currentTimeMillis()).resolve(name+".yml");
     Files.createDirectories(copy.getParent());Files.copy(p,copy);
     write(p,active.saveToString());
    }
    files.put(name,active);continue;
   }
   var y=new YamlConfiguration();
   try(var in=Layout.class.getResourceAsStream("/"+name+".yml")){y.loadFromString(new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8));}
   for(var source:List.of("config","prices","npc/marin","pack/delivery")){
    var src=oldFiles.get(source);if(src==null)continue;
    for(var k:src.getKeys(true))if(!src.isConfigurationSection(k)&&y.contains(k)&&!k.equals("schema"))y.set(k,src.get(k));
    if(name.startsWith("npc/dialogue/")&&source.equals("npc/marin")){
     String key="greeting."+name.substring(name.lastIndexOf('/')+1);
     if(src.contains(key)&&!src.getString(key).startsWith("Welcome to the pier!")&&!src.getString(key).startsWith("Selamat datang di dermaga!"))y.set("ask",src.getString(key));
    }
   }
   
   write(p,y.saveToString());files.put(name,y);
  }
  for(String key:List.of("merchant-state.yml")){
   Path src=root.resolve(key),dst=root.resolve(legacy.get(key));if(!Files.exists(src))continue;
   if(!Files.exists(dst))Files.copy(src,dst);
   else if(Files.mismatch(src,dst)!=-1)throw new IOException("Conflict: "+src+" and "+dst+"; check "+backup);
  }
  if(!Files.isRegularFile(root.resolve("pack/CrFish-Pack.zip")))throw new IOException("Missing pack/CrFish-Pack.zip, extract the full update");
  for(String f:legacy.keySet())if(!f.equals("config.yml")&&Files.exists(backup.resolve(f)))Files.deleteIfExists(root.resolve(f));
 }
 YamlConfiguration get(String key){return files.get(key);}
}
