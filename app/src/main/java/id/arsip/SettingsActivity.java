package id.arsip;
import android.content.SharedPreferences;import android.os.Bundle;import android.view.Gravity;import android.view.View;import android.widget.*;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.appbar.MaterialToolbar;import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;import com.google.android.material.transition.platform.MaterialSharedAxis;
import java.util.ArrayList;

public class SettingsActivity extends BaseActivity{
 SharedPreferences pf;LinearLayout col;final ArrayList<LinearLayout> groups=new ArrayList<>();
 @Override protected void onCreate(Bundle b){super.onCreate(b);pf=getSharedPreferences("s",0);
  getWindow().setEnterTransition(new MaterialSharedAxis(MaterialSharedAxis.X,true));
  getWindow().setReturnTransition(new MaterialSharedAxis(MaterialSharedAxis.X,false));
  setContentView(R.layout.activity_settings);
  MaterialToolbar tb=findViewById(R.id.tb);tb.setNavigationOnClickListener(v->finishAfterTransition());
  col=findViewById(R.id.col);build();}
 int dp(float v){return Util.dp(this,v);}
 int attr(int a){return Util.color(this,a);}
 TextView text(String s,int style,int colorAttr){TextView t=new TextView(this);t.setText(s);t.setTextAppearance(style);t.setTextColor(attr(colorAttr));return t;}
 void build(){col.removeAllViews();groups.clear();
  LinearLayout g=grp("Tampilan");
  choice(g,"Tema","theme",new String[]{"Ikuti sistem","Terang","Gelap"},0);
  toggle(g,"Warna dinamis","Warna Material You dari wallpaper (Android 12 ke atas)","dyn",true);
  choice(g,"Ukuran teks","txt",new String[]{"Kecil","Normal","Besar"},1);
  toggle(g,"Tampilan kompak","Daftar file lebih rapat","compact",false);
  toggle(g,"Animasi","Animasi daftar dan tombol","anim",true);
  g=grp("Optimasi");
  choice(g,"Tingkat optimasi","opt",new String[]{"Lemah","Sedang","Ultra","Max"},0);
  String[] od={"Semua animasi dan efek aktif. Paling mulus, cocok untuk HP kencang.","Buffer file lebih besar untuk salin dan kompres. Animasi tetap aktif.","Animasi dimatikan, kompres ZIP, 7Z, dan TAR lebih cepat.","Seperti Ultra, dengan buffer file terbesar. Paling ringan dan cepat."};
  TextView n=text(od[Math.min(pf.getInt("opt",0),3)],com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,com.google.android.material.R.attr.colorOnSurfaceVariant);
  n.setPadding(dp(20),dp(8),dp(20),dp(14));g.addView(n);
  g=grp("File manager");
  toggle(g,"Tampilkan file tersembunyi","File dan folder berawalan titik, seperti .nomedia","hidden",false);
  toggle(g,"Tampilkan ukuran file",null,"size",true);
  toggle(g,"Tampilkan tanggal",null,"date",true);
  toggle(g,"Tampilkan lokasi folder","Jalur folder di bawah judul","showpath",true);
  choice(g,"Urutkan berdasarkan","sort",new String[]{"Nama","Ukuran","Tanggal diubah","Jenis"},0);
  toggle(g,"Urutan naik","Matikan untuk urutan terbalik (Z ke A, terbesar dulu)","asc",true);
  toggle(g,"Folder di atas",null,"ff",true);
  choice(g,"Folder awal","start",new String[]{"Penyimpanan internal","Download","Folder terakhir"},0);
  toggle(g,"Konfirmasi sebelum hapus",null,"confirm",true);
  g=grp("Arsip");
  toggle(g,"Hapus arsip setelah diekstrak","Arsip asli dihapus kalau ekstrak berhasil","delarc",false);
  g=grp("Lainnya");
  g.addView(row("Atur ulang pengaturan","Kembalikan semua ke bawaan",null,()->{pf.edit().clear().apply();
   AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);recreate();}));
  g.addView(row("Tentang","Arsip 3.0 · Material 3",null,null));
  for(LinearLayout x:groups){int c=x.getChildCount();for(int i=0;i<c;i++){View v=x.getChildAt(i);
   v.setBackground(Util.seg(this,attr(com.google.android.material.R.attr.colorSurfaceContainer),i,c));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(1),0,dp(1));v.setLayoutParams(lp);}}}
 LinearLayout grp(String name){TextView t=text(name,com.google.android.material.R.style.TextAppearance_Material3_LabelLarge,com.google.android.material.R.attr.colorPrimary);
  t.setPadding(dp(28),dp(20),dp(24),dp(8));col.addView(t);LinearLayout g=new LinearLayout(this);g.setOrientation(LinearLayout.VERTICAL);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(dp(16),0,dp(16),0);col.addView(g,lp);groups.add(g);return g;}
 View row(String title,String desc,View right,final Runnable r){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(20),dp(14),dp(16),dp(14));
  LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
  l.addView(text(title,com.google.android.material.R.style.TextAppearance_Material3_BodyLarge,com.google.android.material.R.attr.colorOnSurface));
  if(desc!=null)l.addView(text(desc,com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,com.google.android.material.R.attr.colorOnSurfaceVariant));
  row.addView(l,new LinearLayout.LayoutParams(0,-2,1));if(right!=null)row.addView(right);
  if(r!=null)row.setOnClickListener(v->r.run());return row;}
 void toggle(LinearLayout g,String title,String desc,final String key,boolean def){
  final MaterialSwitch sw=new MaterialSwitch(this);sw.setChecked(pf.getBoolean(key,def));sw.setClickable(false);
  g.addView(row(title,desc,sw,()->{boolean nv=!sw.isChecked();sw.setChecked(nv);pf.edit().putBoolean(key,nv).apply();
   if(key.equals("dyn"))sw.postDelayed(this::recreate,350);}));}
 void choice(LinearLayout g,final String title,final String key,final String[] o,int def){final int cur=pf.getInt(key,def);
  final TextView val=text(o[Math.min(cur,o.length-1)],com.google.android.material.R.style.TextAppearance_Material3_LabelLarge,com.google.android.material.R.attr.colorPrimary);
  g.addView(row(title,null,val,()->new MaterialAlertDialogBuilder(this).setTitle(title).setSingleChoiceItems(o,pf.getInt(key,def),(d,w)->{
   pf.edit().putInt(key,w).apply();val.setText(o[w]);d.dismiss();
   if(key.equals("theme"))AppCompatDelegate.setDefaultNightMode(w==1?AppCompatDelegate.MODE_NIGHT_NO:w==2?AppCompatDelegate.MODE_NIGHT_YES:AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
   else if(key.equals("opt"))build();}).setNegativeButton("Batal",null).show()));}
}
