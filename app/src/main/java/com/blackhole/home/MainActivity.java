package com.blackhole.home;
import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.util.HashSet;
public class MainActivity extends Activity {
 WebView w;
 class Bridge {
  @JavascriptInterface public String apps(){
   try{
    PackageManager pm=getPackageManager();
    Intent q=new Intent(Intent.ACTION_MAIN,null);
    q.addCategory(Intent.CATEGORY_LAUNCHER);
    JSONArray a=new JSONArray();
    HashSet<String> seen=new HashSet<String>();
    for(ResolveInfo r:pm.queryIntentActivities(q,0)){
     String p=r.activityInfo.packageName;
     if(p.equals(getPackageName())||!seen.add(p)) continue;
     JSONObject o=new JSONObject();
     o.put("n",r.loadLabel(pm).toString());
     o.put("p",p);
     Drawable d=r.loadIcon(pm);
     Bitmap b=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);
     d.setBounds(0,0,96,96);
     d.draw(new Canvas(b));
     ByteArrayOutputStream bs=new ByteArrayOutputStream();
     b.compress(Bitmap.CompressFormat.PNG,100,bs);
     o.put("i",Base64.encodeToString(bs.toByteArray(),Base64.NO_WRAP));
     a.put(o);
    }
    return a.toString();
   }catch(Exception e){return "[]";}
  }
  @JavascriptInterface public void launch(String p){
   Intent i=getPackageManager().getLaunchIntentForPackage(p);
   if(i!=null){i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}
  }
  @JavascriptInterface public String battery(){
   Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
   if(i==null) return "100,0";
   int l=i.getIntExtra("level",100),sc=i.getIntExtra("scale",100),st=i.getIntExtra("status",0);
   return (100*l/sc)+","+((st==2||st==5)?1:0);
  }
 }
 @Override protected void onCreate(Bundle b){
  super.onCreate(b);
  getWindow().setStatusBarColor(Color.BLACK);
  getWindow().setNavigationBarColor(Color.BLACK);
  w=new WebView(this);
  w.setBackgroundColor(Color.BLACK);
  w.setOverScrollMode(View.OVER_SCROLL_NEVER);
  WebSettings s=w.getSettings();
  s.setJavaScriptEnabled(true);
  s.setDomStorageEnabled(true);
  w.addJavascriptInterface(new Bridge(),"Android");
  w.loadUrl("file:///android_asset/index.html");
  setContentView(w);
 }
 @Override public void onBackPressed(){}
}
