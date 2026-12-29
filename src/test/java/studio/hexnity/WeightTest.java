package studio.hexnity;
import java.util.*;
import java.math.*;
public class WeightTest {
 public static void main(String[] args)throws Exception{
  int cases=0;
  for(int cm=15;cm<=100;cm++){
   String old=String.format(Locale.ROOT,"KOI FISH - %dCM - %.2fKG",cm,.000022*cm*cm*cm);
   int w=Weighing.units(cm);
   assert Weighing.legacy(old)==w:old;
   for(int price:new int[]{1,80,125,250,10000,99999}){
    long expected=new BigDecimal(Weighing.kg(w)).multiply(BigDecimal.valueOf(price)).setScale(0,RoundingMode.HALF_UP).longValueExact();
    assert Weighing.value(price,w)==Math.max(1L,expected);
    cases++;
   }
  }
  assert Weighing.legacy("KOI FISH - 47CM - 22.00KG")==0;
  assert Weighing.legacy("")==0;
  assert Weighing.value(250,228)==570;
  var stock=List.of(new Weighing.Lot(0,1,228),new Weighing.Lot(8,3,275));
  var sale=Weighing.quote(stock,3,250);
  assert sale.weight()==778 && sale.coins()==1946 && sale.lots().get(1).count()==2;
  assert !sale.equals(Weighing.quote(stock,2,250));
  assert Weighing.quote(stock,5,250)==null;
  assert Weighing.quote(List.of(new Weighing.Lot(1,64,2200)),64,99999).coins()==140798592L;
  System.out.println(cases+" rates, 86 legacy lengths, mixed sale, changed quantity, missing fish and upper bound verified");
 }
}
