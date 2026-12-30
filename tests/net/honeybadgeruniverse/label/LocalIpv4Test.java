package net.honeybadgeruniverse.label;
public class LocalIpv4Test {
    private static byte[] ip(String s){return LocalIpv4.parse(s);}
    private static void expect(boolean wanted,String target,String phone,int prefix){
        if(LocalIpv4.isLocalPeer(ip(target),ip(phone),prefix)!=wanted)
            throw new AssertionError(target+" / "+phone+"/"+prefix);
    }
    private static void rejects(String s){
        try{ip(s);throw new AssertionError("Accepted "+s);}catch(IllegalArgumentException expected){}
    }
    public static void main(String[] args){
        expect(true,"192.168.50.50","192.168.50.65",24);
        expect(true,"192.168.1.50","192.168.1.12",24);
        expect(true,"10.42.0.5","10.42.0.12",24);
        expect(true,"172.20.1.5","172.20.0.12",23);
        expect(true,"169.254.1.5","169.254.2.8",16);
        expect(true,"192.168.0.255","192.168.1.10",23);
        expect(false,"192.168.50.50","192.168.1.12",24);
        expect(false,"10.42.0.0","10.42.0.12",24);
        expect(false,"10.42.0.255","10.42.0.12",24);
        expect(false,"192.168.1.12","192.168.1.12",24);
        expect(false,"192.168.1.50","192.168.1.12",0);
        expect(false,"192.168.1.50","192.168.1.12",32);
        expect(true,"10.42.0.1","10.42.0.0",31);
        for(String s:new String[]{"8.8.8.8","127.0.0.1","224.0.0.1","0.0.0.0","255.255.255.255","example.com","192.168.1.256","192.168.1","192.168.1.-1"})rejects(s);
        System.out.println("PASS: private and link-local Wi-Fi subnets, invalid addresses, off-subnet and reserved addresses");
    }
}
