package id.arsip;
import android.content.SharedPreferences;import android.os.Bundle;import android.view.Gravity;import android.view.View;import android.widget.*;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.appbar.MaterialToolbar;import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;import com.google.android.material.transition.platform.MaterialSharedAxis;
import android.graphics.Color;import android.graphics.drawable.GradientDrawable;
import com.google.android.material.textfield.TextInputEditText;import com.google.android.material.textfield.TextInputLayout;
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
  toggle(g,"Warna kustom","Pakai satu warna sebagai dasar tema, menimpa warna dinamis saat aktif","customColorOn",false);
  g.addView(colorRow());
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
  g.addView(row("Tentang",getString(R.string.app_name)+" 3.0 · Material 3 · ketuk untuk cek pembaruan",null,()->checkUpdate(true)));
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
   if(key.equals("dyn")||key.equals("customColorOn"))sw.postDelayed(this::recreate,350);}));}
 View colorRow(){final GradientDrawable dot=new GradientDrawable();dot.setShape(GradientDrawable.OVAL);dot.setColor(pf.getInt("customColor",0xFF6750A4));
  android.widget.FrameLayout fr=new android.widget.FrameLayout(this);fr.setBackground(dot);
  android.widget.FrameLayout.LayoutParams lp=new android.widget.FrameLayout.LayoutParams(dp(28),dp(28));fr.setLayoutParams(lp);
  return row("Pilih warna","Warna dasar tampilan aplikasi: tombol, latar, dan aksen",fr,()->colorPicker(dot));}
 void colorPicker(final GradientDrawable dot){
  final int[] presets={0xFFF44336,0xFFE91E63,0xFF9C27B0,0xFF673AB7,0xFF3F51B5,0xFF2196F3,0xFF03A9F4,0xFF00BCD4,
   0xFF009688,0xFF4CAF50,0xFF8BC34A,0xFFCDDC39,0xFFFFC107,0xFFFF9800,0xFF795548,0xFF607D8B,0xFF9E9E9E,0xFF6750A4};
  final androidx.appcompat.app.AlertDialog[] ref=new androidx.appcompat.app.AlertDialog[1];
  android.widget.GridLayout grid=new android.widget.GridLayout(this);grid.setColumnCount(6);grid.setPadding(dp(16),dp(16),dp(16),0);
  for(int c:presets){View v=new View(this);GradientDrawable d=new GradientDrawable();d.setShape(GradientDrawable.OVAL);d.setColor(c);v.setBackground(d);
   android.widget.GridLayout.LayoutParams glp=new android.widget.GridLayout.LayoutParams();glp.width=dp(40);glp.height=dp(40);glp.setMargins(dp(6),dp(6),dp(6),dp(6));v.setLayoutParams(glp);
   v.setOnClickListener(x->{applyColor(c,dot);if(ref[0]!=null)ref[0].dismiss();});grid.addView(v);}
  TextInputLayout til=new TextInputLayout(this,null,com.google.android.material.R.attr.textInputOutlinedStyle);til.setHint("Hex, contoh #6750A4");
  final TextInputEditText hex=new TextInputEditText(til.getContext());til.addView(hex);
  LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.addView(grid);
  LinearLayout.LayoutParams hlp=new LinearLayout.LayoutParams(-1,-2);hlp.setMargins(dp(16),dp(16),dp(16),0);box.addView(til,hlp);
  androidx.appcompat.app.AlertDialog d=new MaterialAlertDialogBuilder(this).setTitle("Warna kustom").setView(box).setNegativeButton("Batal",null)
   .setPositiveButton("Terapkan",(x,w)->{String h=hex.getText().toString().trim();if(h.length()>0){
     try{applyColor(Color.parseColor(h.startsWith("#")?h:"#"+h),dot);}catch(Exception e){Toast.makeText(this,"Hex tidak valid",Toast.LENGTH_SHORT).show();}}}).show();
  ref[0]=d;}
 void applyColor(int c,GradientDrawable dot){dot.setColor(c);pf.edit().putInt("customColor",c).putBoolean("customColorOn",true).apply();recreate();}
 void choice(LinearLayout g,final String title,final String key,final String[] o,int def){final int cur=pf.getInt(key,def);
  final TextView val=text(o[Math.min(cur,o.length-1)],com.google.android.material.R.style.TextAppearance_Material3_LabelLarge,com.google.android.material.R.attr.colorPrimary);
  g.addView(row(title,null,val,()->new MaterialAlertDialogBuilder(this).setTitle(title).setSingleChoiceItems(o,pf.getInt(key,def),(d,w)->{
   pf.edit().putInt(key,w).apply();val.setText(o[w]);d.dismiss();
   if(key.equals("theme"))AppCompatDelegate.setDefaultNightMode(w==1?AppCompatDelegate.MODE_NIGHT_NO:w==2?AppCompatDelegate.MODE_NIGHT_YES:AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
   else if(key.equals("opt"))build();}).setNegativeButton("Batal",null).show()));}
}
