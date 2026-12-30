package net.honeybadgeruniverse.label;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.content.SharedPreferences;
import android.graphics.*;
import android.widget.*;
import android.view.*;
import android.text.*;
import java.net.*;
import java.io.*;

public class MainActivity extends Activity {
    private EditText label, address;
    private ImageView preview;
    private TextView status;
    private Button print, check;
    private Switch bold;
    private SeekBar size;
    private Bitmap bitmap;
    private SharedPreferences prefs;
    private boolean busy;
    private final int ink=Color.rgb(37,43,40), muted=Color.rgb(88,97,93), bg=Color.rgb(244,245,239);
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private TextView text(String s,int sp,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);return t;}
    private void gap(LinearLayout l,int n){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(n)));}
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        prefs=getSharedPreferences("local",MODE_PRIVATE);
        ScrollView sc=new ScrollView(this); sc.setFillViewport(true); sc.setBackgroundColor(bg);
        LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(22),dp(26),dp(22),dp(22));sc.addView(l);setContentView(sc);
        TextView title=text("HB Label",30,ink);title.setTypeface(null,Typeface.BOLD);l.addView(title);
        l.addView(text("Local label printing",15,muted));gap(l,22);
        l.addView(text("Label text",18,ink)); label=new EditText(this);label.setTextSize(22);label.setSingleLine(false);label.setMaxLines(3);label.setFilters(new InputFilter[]{new InputFilter.LengthFilter(120)});label.setText(prefs.getString("label","HONEY BADGER"));l.addView(label);
        gap(l,10);bold=new Switch(this);bold.setText("Bold lettering");bold.setChecked(true);l.addView(bold);
        l.addView(text("Text size",16,ink));size=new SeekBar(this);size.setMax(60);size.setProgress(36);l.addView(size);
        gap(l,12);l.addView(text("Preview · 24 mm TZe tape",17,ink));
        preview=new ImageView(this);preview.setBackgroundColor(Color.WHITE);preview.setScaleType(ImageView.ScaleType.FIT_CENTER);l.addView(preview,new LinearLayout.LayoutParams(-1,dp(110)));
        gap(l,20);l.addView(text("Printer IPv4 address",16,ink));address=new EditText(this);address.setSingleLine(true);address.setInputType(android.text.InputType.TYPE_CLASS_TEXT);address.setHint("e.g. 192.168.1.50");address.setText(prefs.getString("ip",""));l.addView(address);
        check=new Button(this);check.setText("Check connection");l.addView(check);
        print=new Button(this);print.setText("Print one label");l.addView(print);gap(l,12);
        status=text("Ready. Connect to the printer’s Wi-Fi network.",16,muted);l.addView(status);
        label.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int a,int b,int c){render();}public void afterTextChanged(Editable e){}});
        bold.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){public void onCheckedChanged(CompoundButton button,boolean checked){render();}});
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean u){render();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
        check.setOnClickListener(new View.OnClickListener(){public void onClick(View v){operate(false);}});
        print.setOnClickListener(new View.OnClickListener(){public void onClick(View v){new AlertDialog.Builder(MainActivity.this).setTitle("Print one label?").setMessage("Confirm 24 mm tape is loaded and the printer is ready.").setNegativeButton("Cancel",null).setPositiveButton("Print",new android.content.DialogInterface.OnClickListener(){public void onClick(android.content.DialogInterface d,int w){operate(true);}}).show();}});
        render();
    }
    private void render(){
        String[] lines=label.getText().toString().split("\\n",-1);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.BLACK);p.setTypeface(Typeface.create("sans-serif",bold.isChecked()?Typeface.BOLD:Typeface.NORMAL));
        float fs=Math.min(28+size.getProgress(),100f/Math.max(1,lines.length));
        p.setTextSize(fs);
        float widest=0;for(String s:lines)widest=Math.max(widest,p.measureText(s));
        if(widest>1340){p.setTextSize(fs*1340/widest);widest=0;for(String s:lines)widest=Math.max(widest,p.measureText(s));}
        int w=Math.max(64,Math.min(1400,(int)Math.ceil(widest)+32));
        Bitmap b=Bitmap.createBitmap(w,128,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(Color.WHITE);
        Paint.FontMetrics fm=p.getFontMetrics();float step=fm.descent-fm.ascent;float y=(128-lines.length*step)/2-fm.ascent;
        for(String s:lines){c.drawText(s,(w-p.measureText(s))/2,y,p);y+=step;}
        Bitmap old=bitmap;bitmap=b;preview.setImageBitmap(b);if(old!=null)old.recycle();
        print.setEnabled(!busy&&!label.getText().toString().trim().isEmpty()&&lines.length<=3);
    }
    private Network localWifi(InetAddress printer) {
        ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        for(Network network:cm.getAllNetworks()){
            NetworkCapabilities caps=cm.getNetworkCapabilities(network);
            if(caps==null||!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))continue;
            LinkProperties links=cm.getLinkProperties(network);
            if(links==null)continue;
            for(LinkAddress link:links.getLinkAddresses()){
                if(link.getAddress() instanceof Inet4Address &&
                   LocalIpv4.isLocalPeer(printer.getAddress(),link.getAddress().getAddress(),link.getPrefixLength()))
                    return network;
            }
        }
        throw new IllegalArgumentException("Use a printer IPv4 address on your phone's current Wi-Fi subnet.");
    }
    private void operate(final boolean send){
        if(busy)return;
        final InetAddress ip; final Network network;
        try{ip=InetAddress.getByAddress(LocalIpv4.parse(address.getText().toString())); network=localWifi(ip);}
        catch(Exception e){status.setText(e.getMessage());return;}
        if(send&&(label.getText().toString().trim().isEmpty()||label.getText().toString().split("\\n",-1).length>3))return;
        final byte[] packet;
        if(send){int w=bitmap.getWidth();int[] px=new int[w*128];bitmap.getPixels(px,0,w,0,0,w,128);packet=Raster.encode(px,w,128);}else packet=null;
        prefs.edit().putString("ip",ip.getHostAddress()).putString("label",label.getText().toString()).apply();
        busy=true;print.setEnabled(false);check.setEnabled(false);status.setText(send?"Sending one label…":"Checking local printer…");
        new Thread(new Runnable(){public void run(){
            String result;
            try(Socket s=network.getSocketFactory().createSocket()){
                s.connect(new InetSocketAddress(ip,9100),3000);s.setSoTimeout(4000);
                if(send){s.getOutputStream().write(packet);s.getOutputStream().flush();s.shutdownOutput();result="Label sent. Check the printer for physical output or a red error light.";}
                else result="Printer TCP port is reachable. No label sent.";
            }catch(Exception e){result=(send?"Print not confirmed: ":"Connection failed: ")+e.getClass().getSimpleName()+". Check power, Wi-Fi and printer address.";}
            final String msg=result;runOnUiThread(new Runnable(){public void run(){if(isFinishing())return;busy=false;check.setEnabled(true);render();status.setText(msg);}});
        }}).start();
    }
}
