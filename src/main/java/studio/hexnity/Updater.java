package studio.hexnity;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.zip.*;
import javax.net.ssl.HttpsURLConnection;
import static java.nio.charset.StandardCharsets.UTF_8;

final class Updater {
    static final String BASE="https://github.com/xieryzen/CrFish/releases/";
    static final String PACK="CrFish-Pack.zip";
    static final int LIMIT=32*1024*1024;

    static String version() throws IOException {
        try(var in=Updater.class.getResourceAsStream("/plugin.yml")){
            return new String(in.readAllBytes(),UTF_8).lines().filter(l->l.startsWith("version: "))
                .findFirst().orElseThrow().substring(9).trim();
        }
    }
    static boolean newer(String current,String next){
        if(!next.matches("[0-9]{1,6}(\\.[0-9]{1,6}){2}"))return false;
        return Arrays.compare(Arrays.stream(next.split("\\.")).mapToInt(Integer::parseInt).toArray(),
            Arrays.stream(current.split("\\.")).mapToInt(Integer::parseInt).toArray())>0;
    }
    static String hash(byte[] bytes)throws Exception{
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    // Only manage the pack if its bytes still match our previous installation.
    static void pack(Path root)throws Exception{
        Path config=root.resolve("updates.yml"),file=root.resolve("pack/"+PACK);
        if(Files.exists(config)&&!Layout.load(config).getBoolean("manage-pack",true))return;
        if(!Files.exists(file)&&Files.exists(root.resolve(PACK)))return;
        Path marker=root.resolve("data/bundled.sha256");
        try(var in=Updater.class.getResourceAsStream("/"+PACK)){
            if(in==null)return;
            syncPack(file,marker,in.readAllBytes(),root.resolve("backups"));
        }
    }
    static void syncPack(Path file,Path marker,byte[] data,Path backups)throws Exception{
        String digest=hash(data);
        if(Files.exists(file)){
            if(Files.isSymbolicLink(file)||Files.size(file)>LIMIT)return;
            String old=hash(Files.readAllBytes(file));
            if(!old.equals(digest)){
                if(!Files.exists(marker)||!old.equals(Files.readString(marker)))return;
                Files.createDirectories(backups);
                Files.copy(file,backups.resolve("pack-"+System.currentTimeMillis()+".zip"));
            }else{Layout.write(marker,digest);return;}
        }
        Files.createDirectories(file.getParent());
        Path tmp=Files.createTempFile(file.getParent(),"pack-",".tmp");
        try{
            Files.write(tmp,data);
            Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            Layout.write(marker,digest);
        }finally{Files.deleteIfExists(tmp);}
    }
    static HttpsURLConnection connect(URI uri)throws IOException{
        String host=uri.getHost();
        if(!"https".equals(uri.getScheme())||host==null||!(host.equals("github.com")||host.endsWith(".githubusercontent.com")))
            throw new IOException("Unexpected redirect");
        var c=(HttpsURLConnection)uri.toURL().openConnection();
        c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(20000);
        c.setRequestProperty("User-Agent","CrFish-updater");
        return c;
    }
    static byte[] fetch(String url,int limit)throws Exception{
        URI uri=URI.create(url);
        for(int i=0;i<4;i++){
            var c=connect(uri);
            try{
                int status=c.getResponseCode();
                if(status>=301&&status<=308){uri=uri.resolve(c.getHeaderField("Location"));continue;}
                if(status!=200)throw new IOException("GitHub HTTP "+status);
                try(var stream=c.getInputStream()){
                    byte[] data=stream.readNBytes(limit+1);
                    if(data.length>limit)throw new IOException("Oversized download");
                    return data;
                }
            }finally{c.disconnect();}
        }
        throw new IOException("Redirect limit");
    }
    static boolean matches(Path path,String version)throws IOException{
        try(var jar=new ZipFile(path.toFile())){
            var entry=jar.getEntry("plugin.yml");
            if(entry==null||jar.getEntry("studio/hexnity/CrFish.class")==null)return false;
            var lines=new String(jar.getInputStream(entry).readNBytes(65536),UTF_8).lines().toList();
            return lines.contains("name: CrFish")&&lines.contains("main: studio.hexnity.CrFish")
                &&(version==null||lines.contains("version: "+version));
        }
    }
    static List<Path> jars(Path folder)throws IOException{
        try(var paths=Files.list(folder)){
            var result=new ArrayList<Path>();
            for(Path p:paths.filter(f->f.toString().endsWith(".jar")).toList())
                if(matches(p,null))result.add(p);
            return result;
        }
    }
    static void check(Path root,Path dir,Logger log)throws Exception{
        String current=version(),tag;
        var c=connect(URI.create(BASE+"latest"));
        try{
            c.setRequestMethod("HEAD");
            if(c.getResponseCode()!=302)throw new IOException("No stable redirect");
            tag=Objects.requireNonNull(c.getHeaderField("Location"));
        }finally{c.disconnect();}
        String prefix=BASE+"tag/v";
        if(!tag.startsWith(prefix)||!newer(current,tag.substring(prefix.length())))return;
        String next=tag.substring(prefix.length()),base=BASE+"download/v"+next+"/",name="CrFish-"+next+".jar";
        if(dir.equals(root)||!root.getParent().equals(dir.getParent())||Files.isSymbolicLink(dir))
            throw new IOException("Check update-folder");
        Files.createDirectories(dir);
        if(!jars(dir).isEmpty())return;
        String sums=new String(fetch(base+"SHA256SUMS.txt",65536),UTF_8);
        stage(root,dir,current,next,sums,fetch(base+name,LIMIT));
        log.info("CrFish "+next+" verified. Restart Paper to install.");
    }
    static void stage(Path root,Path dir,String current,String next,String sums,byte[] bytes)throws Exception{
        String line=hash(bytes)+"  CrFish-"+next+".jar";
        if(!newer(current,next)||sums.lines().noneMatch(line::equals))throw new IOException("Version or SHA-256 mismatch");
        var found=jars(root.getParent());
        if(found.size()!=1||Files.isSymbolicLink(found.getFirst())||!matches(found.getFirst(),current))
            throw new IOException("Expected one original CrFish JAR");
        Path original=found.getFirst(),target=dir.resolve(original.getFileName());
        Path temp=Files.createTempFile(dir,"crfish-",".tmp");
        try{
            Files.write(temp,bytes);
            if(!matches(temp,next)||!hash(Files.readAllBytes(temp)).equals(hash(bytes)))throw new IOException("Invalid JAR");
            Path backups=Files.createDirectories(root.resolve("backups"));
            Files.copy(original,backups.resolve("CrFish-"+current+"-"+System.currentTimeMillis()+".jar.bak"));
            if(Thread.currentThread().isInterrupted()||!jars(dir).isEmpty())throw new IOException("Update cancelled");
            Files.move(temp,target);
        }finally{Files.deleteIfExists(temp);}
    }
}
