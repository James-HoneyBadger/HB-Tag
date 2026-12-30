package net.honeybadgeruniverse.label;

final class LocalIpv4 {
    private LocalIpv4() {}

    static byte[] parse(String input) {
        String[] parts=input.trim().split("\\.",-1);
        if(parts.length!=4)throw new IllegalArgumentException("Enter the printer's IPv4 address.");
        byte[] result=new byte[4];
        for(int i=0;i<4;i++){
            if(!parts[i].matches("[0-9]{1,3}"))throw new IllegalArgumentException("Invalid IPv4 address.");
            int n=Integer.parseInt(parts[i]);
            if(n>255)throw new IllegalArgumentException("Invalid IPv4 address.");
            result[i]=(byte)n;
        }
        if(!privateOrLinkLocal(result))throw new IllegalArgumentException("Use a private or link-local IPv4 address.");
        return result;
    }

    private static boolean privateOrLinkLocal(byte[] ip){
        if(ip.length!=4)return false;
        int a=ip[0]&255,b=ip[1]&255;
        return a==10||(a==172&&b>=16&&b<=31)||(a==192&&b==168)||(a==169&&b==254);
    }

    private static long number(byte[] ip){
        long n=0;
        for(byte b:ip)n=(n<<8)|(b&255);
        return n;
    }

    static boolean isLocalPeer(byte[] printer,byte[] phone,int prefix){
        if(!privateOrLinkLocal(printer)||phone.length!=4||prefix<1||prefix>31)return false;
        long target=number(printer),source=number(phone);
        long mask=(0xffffffffL<<(32-prefix))&0xffffffffL;
        if(target==source||(target&mask)!=(source&mask))return false;
        long network=source&mask,broadcast=network|(~mask&0xffffffffL);
        return prefix==31||(target!=network&&target!=broadcast);
    }
}
