package com.findmate.android;
import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import org.json.JSONObject;
import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets; import java.util.concurrent.*;

public class MainActivity extends AppCompatActivity {
    private static final String BASE="https://qnmqtzhvoxdmrsalmoor.supabase.co/functions/v1/";
    private static final String PREFS="com.findmate.android_preferences";
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private EditText codeInput,nameInput; private TextView status; private SharedPreferences prefs;
    @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_main);prefs=getSharedPreferences(PREFS,MODE_PRIVATE);
        codeInput=findViewById(R.id.code);nameInput=findViewById(R.id.phone_name);status=findViewById(R.id.status);
        ((Button)findViewById(R.id.pair)).setOnClickListener(v->pairDevice());
        ((Button)findViewById(R.id.start)).setOnClickListener(v->requestLocationAndStart());
        ((Button)findViewById(R.id.stop)).setOnClickListener(v->{stopService(new Intent(this,LocationService.class));status.setText("Location sharing stopped.");});
        if(prefs.getString("device_token",null)!=null)status.setText("This phone is paired.");
    }
    private void pairDevice(){String code=codeInput.getText().toString().trim().toUpperCase();String name=nameInput.getText().toString().trim();if(code.length()!=6){toast("Enter the 6-character pairing code.");return;}if(name.isEmpty())name="My phone";final String n=name;status.setText("Pairing...");
        executor.execute(()->{try{JSONObject body=new JSONObject();body.put("code",code);body.put("device_name",n);body.put("manufacturer",Build.MANUFACTURER);body.put("model",Build.MODEL);body.put("platform","android");JSONObject result=post("pair-device",body);String token=result.optString("device_token","");String id=result.optString("device_id","");if(token.isEmpty()||id.isEmpty())throw new Exception("Pairing failed");prefs.edit().putString("device_token",token).putString("device_id",id).apply();runOnUiThread(()->status.setText("Paired successfully. You can start sharing location."));}catch(Exception e){runOnUiThread(()->status.setText("Pairing failed: "+e.getMessage()));}});
    }
    private void requestLocationAndStart(){if(prefs.getString("device_token",null)==null){toast("Pair this phone first.");return;}if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},10);return;}if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(this,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.POST_NOTIFICATIONS},11);}ContextCompat.startForegroundService(this,new Intent(this,LocationService.class));status.setText("Location sharing is on.");}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==10&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)requestLocationAndStart();}
    private JSONObject post(String ep,JSONObject body)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(BASE+ep).openConnection();c.setRequestMethod("POST");c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("apikey","sb_publishable_ch4VN1q9YOYUNJ6-X-eedw_R91eK3HO");c.setDoOutput(true);byte[] d=body.toString().getBytes(StandardCharsets.UTF_8);try(OutputStream o=c.getOutputStream()){o.write(d);}int code=c.getResponseCode();BufferedReader r=new BufferedReader(new InputStreamReader(code>=400?c.getErrorStream():c.getInputStream(),StandardCharsets.UTF_8));StringBuilder s=new StringBuilder();String line;while((line=r.readLine())!=null)s.append(line);if(code>=400)throw new Exception("Server "+code+": "+s);return new JSONObject(s.toString());}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}@Override protected void onDestroy(){executor.shutdownNow();super.onDestroy();}
}
