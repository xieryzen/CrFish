package studio.hexnity;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
public class PackTest {
    public static void main(String[] args)throws Exception{
        byte[] data=Files.readAllBytes(Path.of(args[0]));
        int port;
        try(PackHost h=new PackHost(data,0)){
            port=h.port();
            HttpClient client=HttpClient.newHttpClient();
            String url=h.url("127.0.0.1",port);
            System.out.println(url);
            assert h.url("play.example.net",8127).startsWith("http://play.example.net:8127/");
            assert h.url("::1",8127).startsWith("http://[::1]:8127/");
            for(String invalid:List.of("http://test","user@test","test/","a b","bad:9999","bad\n","")){
                try{h.url(invalid,8127);throw new AssertionError(invalid);}catch(IllegalArgumentException expected){}
            }
            var req=HttpRequest.newBuilder(URI.create(url)).build();
            var jobs=new ArrayList<CompletableFuture<HttpResponse<byte[]>>>();
            for(int i=0;i<15;i++)jobs.add(client.sendAsync(req,HttpResponse.BodyHandlers.ofByteArray()));
            for(var job:jobs){
                var reply=job.get(10,TimeUnit.SECONDS);
                assert reply.statusCode()==200;assert Arrays.equals(data,reply.body());
            }
            for(String verb:List.of("HEAD","POST")){
                var q=HttpRequest.newBuilder(URI.create(url)).method(verb,HttpRequest.BodyPublishers.noBody()).build();
                var res=client.send(q,HttpResponse.BodyHandlers.ofByteArray());
                assert res.statusCode()==(verb.equals("HEAD")?200:405);assert res.body().length==0;
                if(verb.equals("HEAD"))assert res.headers().firstValueAsLong("Content-Length").getAsLong()==data.length;
            }
            for(String path:List.of("/","/config.yml","/CrFish-Pack.zip",h.path+"?invalid=1")){
                var q=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path)).build();
                assert client.send(q,HttpResponse.BodyHandlers.discarding()).statusCode()==404;
            }
        }
        try(PackHost h=new PackHost(data,port)){assert h.port()==port;}
        System.out.println("15 concurrent downloads, HEAD, path restrictions and restart passed");
    }
}
