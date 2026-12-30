package net.honeybadgeruniverse.label;
import java.util.Arrays;
public class RasterTest {
 public static void main(String[] args) {
  int[] p=new int[256];Arrays.fill(p,0xffffffff);p[0]=0xff000000;p[255]=0xff000000;
  byte[] b=Raster.encode(p,2,128);
  int raster=100+19+19;
  if(b.length!=raster+38+1||b[raster]!=0x47||b[raster+1]!=16||b[raster+3]!=(byte)0x80||b[raster+19+18]!=1||b[b.length-1]!=0x1a)throw new AssertionError("Raster framing and bits");
  try {Raster.encode(new int[10],1,10);throw new AssertionError("Invalid height accepted");}catch(IllegalArgumentException expected){}
  System.out.println("PASS: raster framing, first/last pixel, invalid height");
 }
}
