package id.arsip;
import android.annotation.SuppressLint;import android.net.Uri;import android.os.Bundle;import android.text.InputType;import android.view.View;import android.webkit.*;import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import com.google.android.material.appbar.MaterialToolbar;import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;import com.google.android.material.textfield.TextInputLayout;import com.google.android.material.transition.platform.MaterialSharedAxis;
import java.io.File;

/** Jalankan file HTML. Hanya halaman yang dirender WebView; seluruh UI aplikasi native. */
public class HtmlActivity extends BaseActivity{
 static final String UA_LIN="Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
 static final String UA_MAC="Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
 WebView web;FrameLayout holder;String defUA,resName="HP";int resW,resH;
 @SuppressLint("SetJavaScriptEnabled") @Override protected void onCreate(Bundle b){super.onCreate(b);
  getWindow().setEnterTransition(new MaterialSharedAxis(MaterialSharedAxis.X,true));getWindow().setReturnTransition(new MaterialSharedAxis(MaterialSharedAxis.X,false));
  setContentView(R.layout.activity_html);String path=getIntent().getStringExtra("path");File f=new File(path==null?"/":path);
  MaterialToolbar tb=findViewById(R.id.tb);tb.setTitle(f.getName());tb.setNavigationOnClickListener(v->finishAfterTransition());
  tb.inflateMenu(R.menu.html);tb.setOnMenuItemClickListener(it->{if(it.getItemId()==R.id.m_refresh)web.reload();else resMenu();return true;});
  holder=findViewById(R.id.holder);web=new WebView(this);WebSettings w=web.getSettings();
  w.setJavaScriptEnabled(true);w.setDomStorageEnabled(true);w.setAllowFileAccess(true);w.setAllowFileAccessFromFileURLs(true);w.setAllowUniversalAccessFromFileURLs(true);
  w.setMediaPlaybackRequiresUserGesture(false);w.setBuiltInZoomControls(true);w.setDisplayZoomControls(false);w.setUseWideViewPort(true);w.setLoadWithOverviewMode(true);
  w.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);if(getSharedPreferences("s",0).getInt("opt",0)>=3)w.setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
  web.setWebViewClient(new WebViewClient());web.setWebChromeClient(new WebChromeClient());defUA=w.getUserAgentString();
  holder.addView(web,new FrameLayout.LayoutParams(-1,-1));web.loadUrl(Uri.fromFile(f).toString());
  getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true){public void handleOnBackPressed(){if(web.canGoBack())web.goBack();else finishAfterTransition();}});}
 @Override protected void onDestroy(){if(web!=null){web.loadUrl("about:blank");web.destroy();}super.onDestroy();}
 void resMenu(){final String[] key={"HP","Laptop","PC","MacBook","Custom"};
  final String[] lab={"Layar HP (bawaan)","Laptop  1366×768","PC  1920×1080","MacBook  1440×900",resName.equals("Custom")?"Custom  "+resW+"×"+resH:"Custom"};
  int cur=0;for(int i=0;i<5;i++)if(key[i].equals(resName))cur=i;
  new MaterialAlertDialogBuilder(this).setTitle("Resolusi tampilan").setSingleChoiceItems(lab,cur,(d,i)->{d.dismiss();
   if(i==0)setRes("HP",0,0,null);else if(i==1)setRes("Laptop",1366,768,UA_LIN);else if(i==2)setRes("PC",1920,1080,UA_LIN);else if(i==3)setRes("MacBook",1440,900,UA_MAC);else customRes();}).show();}
 TextInputEditText field(LinearLayout l,String hint,String v){TextInputLayout til=new TextInputLayout(this,null,com.google.android.material.R.attr.textInputOutlinedStyle);til.setHint(hint);
  TextInputEditText e=new TextInputEditText(til.getContext());e.setText(v);e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setSingleLine();til.addView(e);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=Util.dp(this,8);l.addView(til,lp);return e;}
 void customRes(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(Util.dp(this,24),Util.dp(this,8),Util.dp(this,24),0);
  final TextInputEditText w=field(l,"Lebar (320 – 7680)",""+(resW>0?resW:1280)),h=field(l,"Tinggi (240 – 4320)",""+(resH>0?resH:720));
  new MaterialAlertDialogBuilder(this).setTitle("Resolusi custom").setView(l).setNegativeButton("Batal",null).setPositiveButton("Terapkan",(d,x)->{int a=0,c=0;
   try{a=Integer.parseInt(w.getText().toString().trim());c=Integer.parseInt(h.getText().toString().trim());}catch(Exception e){}
   if(a<320||a>7680||c<240||c>4320)Toast.makeText(this,"Ukuran tidak valid",Toast.LENGTH_SHORT).show();else setRes("Custom",a,c,UA_LIN);}).show();}
 void setRes(String name,final int cw,final int ch,String ua){resName=name;resW=cw;resH=ch;WebSettings w=web.getSettings();
  if(cw==0){w.setUserAgentString(defUA);w.setUseWideViewPort(true);w.setLoadWithOverviewMode(true);
   web.setScaleX(1);web.setScaleY(1);web.setTranslationX(0);web.setTranslationY(0);web.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));}
  else{w.setUserAgentString(ua);w.setUseWideViewPort(false);w.setLoadWithOverviewMode(false);
   holder.post(()->{float d=getResources().getDisplayMetrics().density;int pw=(int)(cw*d),ph=(int)(ch*d);
    float sc=Math.min((float)holder.getWidth()/pw,(float)holder.getHeight()/ph);
    web.setLayoutParams(new FrameLayout.LayoutParams(pw,ph));web.setPivotX(0);web.setPivotY(0);web.setScaleX(sc);web.setScaleY(sc);
    web.setTranslationX((holder.getWidth()-pw*sc)/2f);web.setTranslationY((holder.getHeight()-ph*sc)/2f);});}
  web.reload();}
}
