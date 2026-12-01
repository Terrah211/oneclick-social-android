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
 WebView web; LinearLayout bar; TextView footer; FrameLayout frame; TextView exit; boolean immersive=false; boolean desktop=true; String original;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable surface(int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 void full(){immersive=!immersive;bar.setVisibility(immersive?View.GONE:View.VISIBLE);footer.setVisibility(immersive?View.GONE:View.VISIBLE);exit.setVisibility(immersive?View.VISIBLE:View.GONE);getWindow().getDecorView().setSystemUiVisibility(immersive?5894:0);}
 boolean trusted(Uri u){String h=u.getHost();return "https".equalsIgnoreCase(u.getScheme()) && h!=null && (h.equalsIgnoreCase("facebook.com")||h.toLowerCase(java.util.Locale.ROOT).endsWith(".facebook.com"));}
 void button(String name,String desc,Runnable action){TextView b=new TextView(this);b.setText(name);b.setContentDescription(desc);b.setTextColor(0xffdbeafe);b.setTextSize(18);b.setGravity(Gravity.CENTER);b.setBackground(surface(0xff20344f,10));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(44),dp(34));p.setMargins(dp(3),0,dp(3),0);bar.addView(b,p);b.setOnClickListener(v->action.run());}
 @Override public void onCreate(Bundle state){super.onCreate(state);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff0b1424);getWindow().setStatusBarColor(0xff0b1424);getWindow().setNavigationBarColor(0xff0b1424);
 bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(12),dp(5),dp(12),dp(5));bar.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xff142b4d,0xff0b1424,0xff183658}));root.addView(bar);ImageView mark=new ImageView(this);mark.setImageResource(com.oneclickinnovations.social.R.drawable.oneclick_logo);bar.addView(mark,new LinearLayout.LayoutParams(dp(72),dp(42)));
 TextView title=new TextView(this);title.setText("  OneClick Social  ·  Signature");title.setTextColor(Color.WHITE);title.setTextSize(16);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
 web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);original=s.getUserAgentString();desktopMode();
 CookieManager.getInstance().setAcceptCookie(true);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(trusted(u))return false;if("https".equals(u.getScheme())||"http".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}}return true;}});
 web.setWebChromeClient(new WebChromeClient());
 button("‹","Back",()->{if(web.canGoBack())web.goBack();});button("⌂","Home",()->web.loadUrl("https://www.facebook.com/"));button("↻","Refresh",()->web.reload());button("▣","Fullscreen",()->full());button("⋯","More options",()->{PopupMenu menu=new PopupMenu(this,bar.getChildAt(bar.getChildCount()-1));menu.getMenu().add(desktop?"Mobile view":"Desktop view");menu.getMenu().add("Videos");menu.getMenu().add("Marketplace");menu.getMenu().add("Groups");menu.getMenu().add("Open in browser");menu.getMenu().add("About OneClick Social");menu.setOnMenuItemClickListener(item->{String label=item.getTitle().toString();if(label.endsWith("view")){desktop=!desktop;desktopMode();web.reload();}else if(label.equals("Videos")||label.equals("Marketplace")||label.equals("Groups")){web.loadUrl("https://www.facebook.com/"+(label.equals("Videos")?"watch":label.toLowerCase(java.util.Locale.ROOT))+"/");}else if(label.equals("Open in browser")){startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.facebook.com/")));}else{new android.app.AlertDialog.Builder(this).setTitle("OneClick Social").setMessage("OneClick Innovations Ltd\nTechnology That Connects. Solutions That Empower.\nUnofficial Facebook web client").setPositiveButton("Close",null).show();}return true;});menu.show();});
 frame=new FrameLayout(this);frame.addView(web,new FrameLayout.LayoutParams(-1,-1));exit=new TextView(this);exit.setText("⤢");exit.setContentDescription("Exit fullscreen");exit.setTextColor(Color.WHITE);exit.setTextSize(22);exit.setGravity(Gravity.CENTER);exit.setBackground(surface(0xdd20344f,12));FrameLayout.LayoutParams ep=new FrameLayout.LayoutParams(dp(44),dp(44),Gravity.BOTTOM|Gravity.END);ep.setMargins(0,0,dp(12),dp(12));frame.addView(exit,ep);exit.setVisibility(View.GONE);exit.setOnClickListener(v->full());root.addView(frame,new LinearLayout.LayoutParams(-1,0,1));
 footer=new TextView(this);footer.setText("OneClick Innovations Ltd  •  Technology That Connects. Solutions That Empower.");footer.setTextColor(0xff91a7c4);footer.setTextSize(10);footer.setGravity(Gravity.CENTER);footer.setPadding(0,dp(3),0,dp(3));root.addView(footer);setContentView(root);
 if(state==null||web.restoreState(state)==null)web.loadUrl("https://www.facebook.com/");
 }
 void desktopMode(){web.getSettings().setUserAgentString(desktop?original.replace("Mobile","").replaceAll("Android[^;)]*","X11; Linux x86_64"):original);}
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override protected void onPause(){CookieManager.getInstance().flush();super.onPause();}
 @Override public void onBackPressed(){if(immersive)full();else if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
