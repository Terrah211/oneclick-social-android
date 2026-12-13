package com.oneclickinnovations.social;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.*;
import android.view.*;
public class MainActivity extends Activity {
 WebView web; LinearLayout bar; TextView footer; FrameLayout frame; TextView exit; boolean immersive=false; boolean desktop=true; String original; ValueCallback<Uri[]> picker; View video; WebChromeClient.CustomViewCallback videoCallback; View offline; boolean portrait; android.content.SharedPreferences prefs;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable surface(int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 void full(){immersive=!immersive;bar.setVisibility(immersive?View.GONE:View.VISIBLE);footer.setVisibility(immersive?View.GONE:View.VISIBLE);exit.setVisibility(immersive?View.VISIBLE:View.GONE);getWindow().getDecorView().setSystemUiVisibility(immersive?5894:0);}
 boolean trusted(Uri u){String h=u.getHost();return "https".equalsIgnoreCase(u.getScheme()) && h!=null && (h.equalsIgnoreCase("facebook.com")||h.toLowerCase(java.util.Locale.ROOT).endsWith(".facebook.com"));}
 void button(String name,String desc,Runnable action){TextView b=new TextView(this);b.setText(name);b.setContentDescription(desc);b.setTextColor(0xffdbeafe);b.setTextSize(18);b.setGravity(Gravity.CENTER);b.setBackground(surface(0xff20344f,10));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(44),dp(34));p.setMargins(dp(3),0,dp(3),0);bar.addView(b,p);b.setOnClickListener(v->action.run());}
 @Override public void onCreate(Bundle state){super.onCreate(state);prefs=getSharedPreferences("settings",0);desktop=prefs.getBoolean("desktop",true);portrait=prefs.getBoolean("portrait",false);setRequestedOrientation(portrait?1:6);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff0b1424);getWindow().setStatusBarColor(0xff0b1424);getWindow().setNavigationBarColor(0xff0b1424);
 bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(12),dp(5),dp(12),dp(5));bar.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xff142b4d,0xff0b1424,0xff183658}));root.addView(bar);ImageView mark=new ImageView(this);mark.setImageResource(com.oneclickinnovations.social.R.drawable.oneclick_logo);bar.addView(mark,new LinearLayout.LayoutParams(dp(72),dp(42)));
 TextView title=new TextView(this);title.setText("  OneClick Social  ·  Final");title.setTextColor(Color.WHITE);title.setTextSize(16);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
 web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);original=s.getUserAgentString();desktopMode();
 CookieManager.getInstance().setAcceptCookie(true);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(trusted(u))return false;if("https".equals(u.getScheme())||"http".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}}return true;} @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError err){if(req.isForMainFrame()&&offline!=null)offline.setVisibility(View.VISIBLE);} @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){if(offline!=null)offline.setVisibility(View.GONE);}});
 web.setWebChromeClient(new WebChromeClient(){
 @Override public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams p){if(picker!=null)picker.onReceiveValue(null);picker=cb;try{startActivityForResult(p.createIntent(),42);}catch(Exception e){picker.onReceiveValue(null);picker=null;}return true;}
 @Override public void onShowCustomView(View v,CustomViewCallback cb){if(video!=null){cb.onCustomViewHidden();return;}video=v;videoCallback=cb;frame.addView(v,new FrameLayout.LayoutParams(-1,-1));if(!immersive)full();}
 @Override public void onHideCustomView(){closeVideo();}
 });
 web.setDownloadListener((url,ua,disposition,mime,length)->saveFile(url,ua,disposition,mime));
 web.setOnLongClickListener(v->{WebView.HitTestResult hit=web.getHitTestResult();int type=hit.getType();String url=hit.getExtra();if(url==null||!(type==WebView.HitTestResult.IMAGE_TYPE||type==WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE||type==WebView.HitTestResult.SRC_ANCHOR_TYPE))return false;if(type==WebView.HitTestResult.SRC_ANCHOR_TYPE&&directVideo(Uri.parse(url))){confirmVideo(url);return true;}boolean img=type!=WebView.HitTestResult.SRC_ANCHOR_TYPE;new android.app.AlertDialog.Builder(this).setItems(new String[]{img?"Save image":"Download linked file","Cancel"},(d,i)->{if(i==0)saveFile(url,web.getSettings().getUserAgentString(),null,img?"image/*":null);}).show();return true;});
 /* download handler moved below */
 
 button("‹","Back",()->{if(web.canGoBack())web.goBack();});button("⌂","Home",()->web.loadUrl("https://www.facebook.com/"));button("↻","Refresh",()->web.reload());button("▣","Fullscreen",()->full());button("⋯","More options",()->{PopupMenu menu=new PopupMenu(this,bar.getChildAt(bar.getChildCount()-1));menu.getMenu().add(desktop?"Mobile view":"Desktop view");menu.getMenu().add(portrait?"Landscape orientation":"Portrait orientation");menu.getMenu().add("Videos");menu.getMenu().add("Download video");menu.getMenu().add("Marketplace");menu.getMenu().add("Groups");menu.getMenu().add("Open in browser");menu.getMenu().add("About OneClick Social");menu.setOnMenuItemClickListener(item->{String label=item.getTitle().toString();if(label.endsWith("view")){desktop=!desktop;prefs.edit().putBoolean("desktop",desktop).apply();desktopMode();web.reload();}else if(label.endsWith("orientation")){portrait=!portrait;prefs.edit().putBoolean("portrait",portrait).apply();setRequestedOrientation(portrait?1:6);}else if(label.equals("Download video")){downloadVisibleVideo();}else if(label.equals("Videos")||label.equals("Marketplace")||label.equals("Groups")){web.loadUrl("https://www.facebook.com/"+(label.equals("Videos")?"watch":label.toLowerCase(java.util.Locale.ROOT))+"/");}else if(label.equals("Open in browser")){startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.facebook.com/")));}else{new android.app.AlertDialog.Builder(this).setTitle("OneClick Social").setMessage("OneClick Innovations Ltd\nTechnology That Connects. Solutions That Empower.\nUnofficial Facebook web client\nVersion 4.2\nDeveloped by Mawa Francis Modi (Jek Terrah)").setPositiveButton("Close",null).show();}return true;});menu.show();});
 frame=new FrameLayout(this);frame.addView(web,new FrameLayout.LayoutParams(-1,-1));exit=new TextView(this);exit.setText("⤢");exit.setContentDescription("Exit fullscreen");exit.setTextColor(Color.WHITE);exit.setTextSize(22);exit.setGravity(Gravity.CENTER);exit.setBackground(surface(0xdd20344f,12));FrameLayout.LayoutParams ep=new FrameLayout.LayoutParams(dp(44),dp(44),Gravity.BOTTOM|Gravity.END);ep.setMargins(0,0,dp(12),dp(12));frame.addView(exit,ep);exit.setVisibility(View.GONE);exit.setOnClickListener(v->full());LinearLayout error=new LinearLayout(this);error.setOrientation(1);error.setGravity(Gravity.CENTER);error.setBackgroundColor(0xff0b1424);ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.oneclick_logo);error.addView(logo,new LinearLayout.LayoutParams(dp(160),dp(100)));TextView msg=new TextView(this);msg.setText("Unable to connect · Check your internet");msg.setTextColor(Color.WHITE);error.addView(msg);Button retry=new Button(this);retry.setText("Retry");error.addView(retry);retry.setOnClickListener(v->{error.setVisibility(View.GONE);web.reload();});offline=error;frame.addView(error,new FrameLayout.LayoutParams(-1,-1));error.setVisibility(View.GONE);root.addView(frame,new LinearLayout.LayoutParams(-1,0,1));
 footer=new TextView(this);footer.setText("OneClick Innovations Ltd  •  Technology That Connects. Solutions That Empower.");footer.setTextColor(0xff91a7c4);footer.setTextSize(10);footer.setGravity(Gravity.CENTER);footer.setPadding(0,dp(3),0,dp(3));root.addView(footer);setContentView(root);
 if(state==null||web.restoreState(state)==null)web.loadUrl("https://www.facebook.com/");if(!connected())offline.setVisibility(View.VISIBLE);
 }
 boolean connected(){android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);return cm.getActiveNetwork()!=null;}
 void closeVideo(){if(video==null)return;frame.removeView(video);video=null;WebChromeClient.CustomViewCallback cb=videoCallback;videoCallback=null;if(cb!=null)cb.onCustomViewHidden();if(immersive)full();}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==42&&picker!=null){picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));picker=null;}}
 // Only download a direct, complete HTTPS MP4 exposed by the visible player.
 boolean directVideo(Uri u){
  if(u==null||!"https".equalsIgnoreCase(u.getScheme())||u.getUserInfo()!=null) return false;
  String host=u.getHost(),path=u.getPath();
  if(host==null||path==null) return false;
  host=host.toLowerCase(java.util.Locale.ROOT);
  boolean cdn=host.equals("fbcdn.net")||host.endsWith(".fbcdn.net")||host.equals("fbsbx.com")||host.endsWith(".fbsbx.com");
  if(!trusted(u)&&!cdn) return false;
  if(!path.toLowerCase(java.util.Locale.ROOT).endsWith(".mp4")) return false;
  String q=u.getEncodedQuery();
  if(q!=null){
   q=q.toLowerCase(java.util.Locale.ROOT);
   if(q.contains("bytestart=")||q.contains("byteend=")||q.contains("range=")||q.contains("dash")||q.contains("segment=")) return false;
  }
  return true;
 }
 void videoUnavailable(){
  new android.app.AlertDialog.Builder(this).setTitle("Video not available for download")
   .setMessage("Open one video and try again. Only direct MP4 files are supported. Streaming or restricted videos cannot be saved here.")
   .setPositiveButton("OK",null).show();
 }
 void confirmVideo(String url){
  if(!directVideo(Uri.parse(url))){videoUnavailable();return;}
  new android.app.AlertDialog.Builder(this).setTitle("Download video")
   .setMessage("Save this MP4 to Downloads? Only save videos you own or have permission to download.")
   .setNegativeButton("Cancel",null)
   .setPositiveButton("Download",(d,i)->saveFile(url,web.getSettings().getUserAgentString(),null,"video/mp4")).show();
 }
 void downloadVisibleVideo(){
  String page=web.getUrl();
  if(page==null||!trusted(Uri.parse(page))){videoUnavailable();return;}
  String script="(function(){var a=Array.from(document.querySelectorAll('video')).map(function(v){var r=v.getBoundingClientRect();var w=Math.max(0,Math.min(r.right,innerWidth)-Math.max(r.left,0));var h=Math.max(0,Math.min(r.bottom,innerHeight)-Math.max(r.top,0));return {v:v,area:w*h};}).filter(function(x){return x.area>0;});var playing=a.filter(function(x){return !x.v.paused&&!x.v.ended;});if(playing.length===1)return playing[0].v.currentSrc||'';if(playing.length===0&&a.length===1)return a[0].v.currentSrc||'';return '';})()";
  web.evaluateJavascript(script,result->{
   if(isFinishing()||isDestroyed())return;
   if(!page.equals(web.getUrl())){videoUnavailable();return;}
   try{
    Object value=new org.json.JSONTokener(result).nextValue();
    if(value instanceof String&&directVideo(Uri.parse((String)value))){confirmVideo((String)value);return;}
   }catch(Exception ignored){}
   videoUnavailable();
  });
 }
 void saveFile(String url,String ua,String disposition,String mime){try{Uri u=Uri.parse(url);if(!"https".equalsIgnoreCase(u.getScheme()))throw new IllegalArgumentException();String host=u.getHost();boolean cdn=host!=null&&(host.equals("fbcdn.net")||host.endsWith(".fbcdn.net")||host.equals("fbsbx.com")||host.endsWith(".fbsbx.com"));if(!trusted(u)&&!cdn){startActivity(new Intent(Intent.ACTION_VIEW,u));return;}android.app.DownloadManager.Request req=new android.app.DownloadManager.Request(u);String name=URLUtil.guessFileName(url,disposition,mime).replaceAll("[^a-zA-Z0-9._-]","_");if("video/mp4".equals(mime)&&!name.toLowerCase(java.util.Locale.ROOT).endsWith(".mp4"))name+=".mp4";req.setTitle(name);if(mime!=null&&!mime.endsWith("/*"))req.setMimeType(mime);req.addRequestHeader("User-Agent",ua);String cookie=CookieManager.getInstance().getCookie(url);if(cookie!=null)req.addRequestHeader("Cookie",cookie);req.setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);req.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS,System.currentTimeMillis()+"-"+name);((android.app.DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(req);Toast.makeText(this,"Download started",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Download unavailable",Toast.LENGTH_SHORT).show();}}
 void desktopMode(){web.getSettings().setUserAgentString(desktop?original.replace("Mobile","").replaceAll("Android[^;)]*","X11; Linux x86_64"):original);}
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override protected void onPause(){CookieManager.getInstance().flush();super.onPause();}
 @Override public void onBackPressed(){if(video!=null)closeVideo();else if(immersive)full();else if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
