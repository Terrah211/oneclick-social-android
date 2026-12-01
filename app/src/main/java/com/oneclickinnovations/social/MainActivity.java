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
 WebView web; LinearLayout bar; boolean desktop=true; String original;
 boolean trusted(Uri u){String h=u.getHost();return "https".equalsIgnoreCase(u.getScheme()) && h!=null && (h.equalsIgnoreCase("facebook.com")||h.toLowerCase(java.util.Locale.ROOT).endsWith(".facebook.com"));}
 void button(String name,Runnable action){Button b=new Button(this);b.setText(name);b.setTextColor(Color.WHITE);b.setAllCaps(false);bar.addView(b);b.setOnClickListener(v->action.run());}
 @Override public void onCreate(Bundle state){super.onCreate(state);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff102a50);
 bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);root.addView(bar);
 TextView title=new TextView(this);title.setText("  OneClick Social  ");title.setTextColor(Color.WHITE);title.setTextSize(19);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
 web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);original=s.getUserAgentString();desktopMode();
 CookieManager.getInstance().setAcceptCookie(true);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(trusted(u))return false;if("https".equals(u.getScheme())||"http".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}}return true;}});
 web.setWebChromeClient(new WebChromeClient());
 button("Back",()->{if(web.canGoBack())web.goBack();});button("Home",()->web.loadUrl("https://www.facebook.com/"));button("Refresh",()->web.reload());button("Desktop / Mobile",()->{desktop=!desktop;desktopMode();web.reload();});button("Browser",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.facebook.com/"))));
 root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
 TextView footer=new TextView(this);footer.setText("OneClick Innovations Ltd  •  Technology That Connects. Solutions That Empower.  |  Unofficial Facebook web client");footer.setTextColor(0xffcbd5e1);footer.setGravity(Gravity.CENTER);root.addView(footer);setContentView(root);
 if(state==null||web.restoreState(state)==null)web.loadUrl("https://www.facebook.com/");
 }
 void desktopMode(){web.getSettings().setUserAgentString(desktop?original.replace("Mobile","").replaceAll("Android[^;)]*","X11; Linux x86_64"):original);}
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override protected void onPause(){CookieManager.getInstance().flush();super.onPause();}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
