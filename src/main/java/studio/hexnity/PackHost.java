package studio.hexnity;
import java.io.*;
import java.net.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import com.sun.net.httpserver.*;

final class PackHost implements AutoCloseable {
    static final UUID ID=UUID.fromString("84c1552f-aeee-446e-a035-23c0a3b18def");
    final byte[] hash;
    final String path;
    private final HttpServer server;
    private final ThreadPoolExecutor workers;
    PackHost(byte[] data,int port)throws IOException{
        try{hash=MessageDigest.getInstance("SHA-1").digest(data);}
        catch(NoSuchAlgorithmException ex){throw new IllegalStateException(ex);}
        path="/crfish/"+HexFormat.of().formatHex(hash)+".zip";
        if(port<0){server=null;workers=null;return;}
        server=HttpServer.create(new InetSocketAddress(port),32);
        workers=new ThreadPoolExecutor(2,6,10,TimeUnit.SECONDS,new ArrayBlockingQueue<>(32),
            job->{Thread t=new Thread(job,"CrFish-Pack");t.setDaemon(true);return t;},new ThreadPoolExecutor.AbortPolicy());
        server.setExecutor(workers);
        server.createContext("/",x->{
            try(x){
                URI u=x.getRequestURI();
                if(!path.equals(u.getRawPath())||u.getRawQuery()!=null||u.isAbsolute()){
                    x.sendResponseHeaders(404,-1);return;
                }
                String verb=x.getRequestMethod();
                if(!verb.equals("GET")&&!verb.equals("HEAD")){
                    x.getResponseHeaders().set("Allow","GET, HEAD");x.sendResponseHeaders(405,-1);return;
                }
                Headers h=x.getResponseHeaders();
                h.set("Content-Type","application/zip");h.set("Content-Length",Integer.toString(data.length));
                h.set("Cache-Control","public, max-age=86400, immutable");h.set("X-Content-Type-Options","nosniff");
                h.set("Connection","close");
                if(verb.equals("HEAD")){x.sendResponseHeaders(200,-1);return;}
                x.sendResponseHeaders(200,data.length);x.getResponseBody().write(data);
            }
        });
        server.start();
    }
    int port(){return server.getAddress().getPort();}
    String url(String hostname,int port){
        if(port<1||port>65535||hostname==null||hostname.isBlank()||!hostname.matches("[a-zA-Z0-9.:_-]+"))throw new IllegalArgumentException("Invalid host or port");
        try{
            URI u=new URI("http",null,hostname,port,path,null,null);
            if(u.getHost()==null||u.getPort()!=port||!path.equals(u.getRawPath())||u.getUserInfo()!=null)throw new IllegalArgumentException("Invalid host");
            return u.toASCIIString();
        }catch(URISyntaxException ex){throw new IllegalArgumentException("Invalid hostname",ex);}
    }
    public void close(){if(server!=null){server.stop(0);workers.shutdownNow();}}
}
