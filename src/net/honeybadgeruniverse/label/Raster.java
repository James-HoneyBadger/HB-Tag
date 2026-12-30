package net.honeybadgeruniverse.label;
import java.io.ByteArrayOutputStream;

final class Raster {
    static byte[] encode(int[] pixels, int width, int height) {
        if (height != 128 || width < 1 || width > 1400 || pixels.length != width * height)
            throw new IllegalArgumentException("Invalid label dimensions");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i=0;i<100;i++) out.write(0);
        emit(out, 0x1b,0x40,0x1b,0x69,0x61,1,0x1b,0x69,0x7a,0x84,0,24,0,
          width&255,(width>>8)&255,(width>>16)&255,(width>>24)&255,0,0);
        emit(out,0x1b,0x69,0x4d,0x40,0x1b,0x69,0x41,1,0x1b,0x69,0x4b,8,
          0x1b,0x69,0x64,14,0,0x4d,0);
        for(int x=0;x<width;x++){
            emit(out,0x47,16,0);
            for(int b=0;b<16;b++){
                int v=0;
                for(int k=0;k<8;k++){
                    int c=pixels[(b*8+k)*width+x];
                    if (((c>>16)&255)+((c>>8)&255)+(c&255)<384) v|=128>>k;
                }
                out.write(v);
            }
        }
        out.write(0x1a);
        return out.toByteArray();
    }
    private static void emit(ByteArrayOutputStream out,int... values){for(int v:values)out.write(v);}
}
