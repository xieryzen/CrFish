package studio.hexnity;
final class MarinMenu {
 // Custom confirmation buttons occupy row five, columns 3–5 and 6–8.
 static int rodAction(boolean plain,int slot){
  if(plain)return slot==30||slot==32?slot:-1;
  if(slot>=38&&slot<=40)return 30;
  if(slot>=41&&slot<=43)return 32;
  return -1;
 }
 static int pageSlot(int mode,boolean simple,int slot){
  if(!simple&&(mode==5||mode==6)&&slot>=28&&slot<=34&&slot%2==0)return slot-9;
  return slot;
 }
 static final int[] HOME_SLOTS={0,3,6,36,39,18,9,15,12,21,27,30,42,33,24};
 static final String[] EN={"Me","Daily","Marin","Tide","Cup","Dex","Buy","Rods","Sell","Bag","Perks","Auto","Exit","Goals","Log"};
 static final String[] ID={"Saya","Misi","Marin","Event","Lomba","Dex","Beli","Joran","Jual","Tas","Skill","Auto","Tutup","Trofi","Log"};
 static final int[] DEST={1,9,16,30,10,2,3,4,17,7,5,6,-1,8,11};
}
