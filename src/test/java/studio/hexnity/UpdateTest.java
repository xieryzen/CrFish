package studio.hexnity;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
public class UpdateTest {
    static byte[] jar(String version)throws Exception{
        var bytes=new ByteArrayOutputStream();
        try(var z=new ZipOutputStream(bytes)){
            z.putNextEntry(new ZipEntry("plugin.yml"));
            z.write(("name: CrFish\nmain: studio.hexnity.CrFish\nversion: "+version+"\n").getBytes());
            z.putNextEntry(new ZipEntry("studio/hexnity/CrFish.class"));
        }
        return bytes.toByteArray();
    }
    public static void main(String[] args)throws Exception{
        assert Updater.newer("2.0.9","2.0.10");
        for(String n:new String[]{"2.0.1-beta","2.0.0","1.9.9","3.0.0/evil"})assert !Updater.newer("2.0.0",n);
        Path plugins=Files.createTempDirectory("crfish-test");
        try{
            Path root=Files.createDirectory(plugins.resolve("CrFish")),dir=Files.createDirectory(plugins.resolve("update"));
            Path file=plugins.resolve("custom.jar"),pack=root.resolve("pack/CrFish-Pack.zip"),marker=root.resolve("data/marker");
            Files.write(file,jar("2.0.0"));
            Files.writeString(root.resolve("config.yml"),"language: id");
            byte[] data=jar("2.0.1");
            try{Updater.stage(root,dir,"2.0.0","2.0.1","",data);throw new AssertionError();}catch(IOException expected){}
            assert Updater.jars(dir).isEmpty();
            String sums=Updater.hash(data)+"  CrFish-2.0.1.jar";
            Updater.stage(root,dir,"2.0.0","2.0.1",sums,data);
            assert Updater.matches(dir.resolve("custom.jar"),"2.0.1")&&Updater.matches(file,"2.0.0");
            try(var paths=Files.list(root.resolve("backups"))){assert Files.mismatch(file,paths.findFirst().orElseThrow())==-1;}
            Updater.syncPack(pack,marker,new byte[]{1},root.resolve("backups"));
            Updater.syncPack(pack,marker,new byte[]{2},root.resolve("backups"));
            assert Files.readAllBytes(pack)[0]==2;
            Files.writeString(pack,"custom");
            Updater.syncPack(pack,marker,new byte[]{3},root.resolve("backups"));
            assert Files.readString(pack).equals("custom")&&Files.readString(root.resolve("config.yml")).equals("language: id");
        }finally{
            try(var paths=Files.walk(plugins)){for(Path p:paths.sorted(java.util.Comparator.reverseOrder()).toList())Files.delete(p);}
        }
    }
}
