package studio.hexnity;
import java.lang.reflect.Proxy;
import org.bukkit.entity.*;
import java.util.*;
public class MarinTest{
 public static void main(String[] args){
 List<String> calls=new ArrayList<>();
 Mannequin m=(Mannequin) Proxy.newProxyInstance(MarinTest.class.getClassLoader(),new Class[]{Mannequin.class},(o,f,a)->{calls.add(f.getName()+Arrays.toString(a));return null;});
 Market.applyBody(null);
 Market.applyBody(m);Market.applyBody(m);
 assert calls.equals(List.of("setDescription[null]","setImmovable[true]","setDescription[null]","setImmovable[true]")):calls;
 System.out.println(calls);
 }
}
