package id.arsip;
import android.app.*;import android.os.*;import android.view.*;import android.widget.*;import android.text.TextUtils;
import android.content.*;import android.content.res.Configuration;import android.graphics.Typeface;
import android.graphics.drawable.*;import android.content.res.ColorStateList;import android.net.Uri;
import android.webkit.MimeTypeMap;import java.io.*;import java.util.*;import java.text.SimpleDateFormat;

public class Main extends Activity {
 int bg,card,pri,onPri,cont,onCont,txt,sub;
 File root=Environment.getExternalStorageDirectory(),dir=root,arc;
 ArrayList<File> files=new ArrayList<File>(),sel=new ArrayList<File>(),clip=new ArrayList<File>();
 boolean cut,busy; String pass="";
 LinearLayout page,bar; TextView title,path,fab; ListView list; BaseAdapter ad;

 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 int col(String dyn,int fallback){
  if(Build.VERSION.SDK_INT>=31){int id=getResources().getIdentifier(dyn,"color","android");if(id!=0)return getColor(id);}
  return fallback;}
 void colors(){
  boolean d=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  bg=col(d?"system_neutral1_900":"system_neutral1_10",d?0xFF141218:0xFFFEF7FF);
  card=col(d?"system_neutral1_800":"system_neutral1_50",d?0xFF211F26:0xFFF3EDF7);
  pri=col(d?"system_accent1_200":"system_accent1_600",d?0xFFD0BCFF:0xFF6750A4);
  onPri=d?col("system_accent1_800",0xFF381E72):0xFFFFFFFF;
  cont=col(d?"system_accent2_700":"system_accent2_100",d?0xFF4A4458:0xFFE8DEF8);
  onCont=d?0xFFEADDFF:0xFF1D192B; txt=d?0xFFE6E0E9:0xFF1D1B20; sub=d?0xFFCAC4D0:0xFF49454F;}
 Drawable shape(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));
  return new RippleDrawable(ColorStateList.valueOf(0x33888888),g,null);}
 TextView tv(String s,int sp,int c){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(c);return t;}
 TextView btn(String s,int fill,int fg,final Runnable r){TextView t=tv(s,14,fg);t.setTypeface(Typeface.create("sans-serif-medium",0));
  t.setPadding(dp(20),dp(12),dp(20),dp(12));t.setBackground(shape(fill,28));t.setGravity(Gravity.CENTER);
  t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){r.run();}});return t;}

 public void onCreate(Bundle b){super.onCreate(b);StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());build();askPerm();}
 public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);}
 void build(){
  colors();getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  boolean d=(getResources().getConfiguration().uiMode&48)==32;
  getWindow().getDecorView().setSystemUiVisibility(d?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|0x10);
  page=new LinearLayout(this);page.setOrientation(1);page.setBackgroundColor(bg);
  title=tv("Arsip",28,txt);title.setPadding(dp(24),dp(24),dp(24),0);title.setSingleLine();title.setEllipsize(TextUtils.TruncateAt.MIDDLE);page.addView(title);
  path=tv("",13,sub);path.setPadding(dp(24),dp(2),dp(24),dp(12));path.setSingleLine();path.setEllipsize(TextUtils.TruncateAt.START);page.addView(path);
  list=new ListView(this);list.setDivider(null);list.setSelector(new ColorDrawable(0));
  page.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  HorizontalScrollView h=new HorizontalScrollView(this);bar=new LinearLayout(this);bar.setPadding(dp(12),dp(8),dp(12),dp(12));h.addView(bar);page.addView(h);
  ad=new BaseAdapter(){
   public int getCount(){return files.size();}public Object getItem(int i){return files.get(i);}public long getItemId(int i){return i;}
   public View getView(int i,View old,ViewGroup p){File f=files.get(i);boolean on=sel.contains(f);
    LinearLayout wrap=new LinearLayout(Main.this);wrap.setPadding(dp(12),dp(3),dp(12),dp(3));
    LinearLayout row=new LinearLayout(Main.this);row.setGravity(16);row.setPadding(dp(14),dp(12),dp(14),dp(12));row.setBackground(shape(on?cont:card,20));
    String tag=on?"✓":f.isDirectory()?"📁":isArc(f)?"🗜":"📄";
    TextView ic=tv(tag,18,on?onPri:onCont);ic.setGravity(17);ic.setBackground(shape(on?pri:cont,f.isDirectory()?14:22));row.addView(ic,dp(44),dp(44));
    LinearLayout c=new LinearLayout(Main.this);c.setOrientation(1);c.setPadding(dp(16),0,0,0);
    TextView n=tv(f.getName(),16,on?onCont:txt);n.setMaxLines(2);c.addView(n);
    c.addView(tv(new SimpleDateFormat("dd MMM yyyy").format(new Date(f.lastModified()))+(f.isFile()?"   "+size(f.length()):""),12,on?onCont:sub));
    row.addView(c);wrap.addView(row,-1,-2);return wrap;}};
  list.setAdapter(ad);
  list.setOnItemClickListener(new AdapterView.OnItemClickListener(){public void onItemClick(AdapterView<?> a,View v,int i,long id){
   File f=files.get(i);
   if(!sel.isEmpty())toggle(f);else if(f.isDirectory()){dir=f;load();}else if(isArc(f))arcMenu(f);else open(f);}});
  list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener(){public boolean onItemLongClick(AdapterView<?> a,View v,int i,long id){toggle(files.get(i));return true;}});
  setContentView(page);load();}
 void toggle(File f){if(!sel.remove(f))sel.add(f);refreshBar();ad.notifyDataSetChanged();}

 void load(){
  files.clear();sel.clear();File[] a=dir.listFiles();if(a!=null)files.addAll(Arrays.asList(a));
  Collections.sort(files,new Comparator<File>(){public int compare(File x,File y){
   if(x.isDirectory()!=y.isDirectory())return x.isDirectory()?-1:1;return x.getName().compareToIgnoreCase(y.getName());}});
  title.setText(dir.equals(root)?"Arsip":dir.getName());
  path.setText(files.isEmpty()?"Folder kosong atau izin penyimpanan belum aktif":dir.getPath());
  ad.notifyDataSetChanged();refreshBar();}
 void add(String s,boolean main,Runnable r){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.setMargins(dp(4),0,dp(4),0);
  bar.addView(btn(s,main?pri:cont,main?onPri:onCont,r),p);}
 void refreshBar(){
  bar.removeAllViews();
  if(!sel.isEmpty()){
   add("Kompres",true,new Runnable(){public void run(){compressDialog();}});
   add("Salin",false,new Runnable(){public void run(){hold(false);}});
   add("Pindah",false,new Runnable(){public void run(){hold(true);}});
   if(sel.size()==1)add("Ganti nama",false,new Runnable(){public void run(){final File f=sel.get(0);
    ask("Ganti nama",f.getName(),new Str(){public void ok(String s){File t=new File(dir,s);if(!valid(s)||t.exists()||!f.renameTo(t))toast("Gagal mengganti nama");load();}});}});
   add("Hapus",false,new Runnable(){public void run(){confirmDelete();}});
   add("Batal",false,new Runnable(){public void run(){load();}});
  }else{
   if(!clip.isEmpty())add("Tempel ("+clip.size()+")",true,new Runnable(){public void run(){paste();}});
   add("+ Folder baru",clip.isEmpty(),new Runnable(){public void run(){ask("Folder baru","",new Str(){public void ok(String s){
    if(!valid(s)||!new File(dir,s).mkdir())toast("Folder tidak bisa dibuat");load();}});}});
   add("Penyimpanan",false,new Runnable(){public void run(){dir=root;load();}});
   add("Muat ulang",false,new Runnable(){public void run(){load();}});
  }}
 boolean valid(String s){return s.length()>0&&!s.contains("/")&&!s.equals(".")&&!s.equals("..");}
 void hold(boolean c){clip.clear();clip.addAll(sel);cut=c;load();}

 interface Str{void ok(String s);}
 Dialog sheet(String head,View body){final Dialog d=new Dialog(this);d.requestWindowFeature(1);
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(24),dp(24),dp(24),dp(20));l.setBackground(shape(card,28));
  TextView h=tv(head,22,txt);h.setPadding(0,0,0,dp(16));l.addView(h);l.addView(body);d.setContentView(l);
  d.getWindow().setBackgroundDrawable(new ColorDrawable(0));d.show();d.getWindow().setLayout(getResources().getDisplayMetrics().widthPixels-dp(48),-2);return d;}
 void menu(String head,String[] items,final Str s){LinearLayout l=new LinearLayout(this);l.setOrientation(1);final Dialog[] d=new Dialog[1];
  for(final String it:items){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(4),0,dp(4));
   l.addView(btn(it,cont,onCont,new Runnable(){public void run(){d[0].dismiss();s.ok(it);}}),p);}
  d[0]=sheet(head,l);}
 EditText field(String v){EditText e=new EditText(this);e.setText(v);e.setSingleLine();e.setTextColor(txt);e.setHintTextColor(sub);e.setBackgroundTintList(ColorStateList.valueOf(pri));return e;}
 void ask(String head,String v,final Str s){LinearLayout l=new LinearLayout(this);l.setOrientation(1);final EditText e=field(v);l.addView(e);final Dialog[] d=new Dialog[1];
  l.addView(btn("Simpan",pri,onPri,new Runnable(){public void run(){d[0].dismiss();s.ok(e.getText().toString().trim());}}));d[0]=sheet(head,l);}
 void toast(String s){Toast.makeText(this,s,1).show();}

 void confirmDelete(){final ArrayList<File> t=new ArrayList<File>(sel);
  menu("Hapus permanen "+t.size()+" item?",new String[]{"Hapus","Batal"},new Str(){public void ok(String s){if(s.equals("Hapus"))
   job("Menghapus",new Job(){public void run()throws Exception{for(File f:t)Ops.delete(f);}});}});}
 void paste(){final ArrayList<File> t=new ArrayList<File>(clip);final File to=dir;final boolean mv=cut;
  job(mv?"Memindahkan":"Menyalin",new Job(){public void run()throws Exception{for(File f:t)Ops.copy(f,to,mv);}});clip.clear();}
 void compressDialog(){final ArrayList<File> t=new ArrayList<File>(sel);final File to=dir;
  menu("Format arsip",new String[]{"ZIP","7Z","TAR.GZ","TAR.XZ"},new Str(){public void ok(final String fmt){
   ask("Nama arsip",t.get(0).getName(),new Str(){public void ok(final String n){if(!valid(n)){toast("Nama tidak valid");return;}
    job("Mengompres",new Job(){public void run()throws Exception{Ops.compress(t,Ops.unique(to,n+"."+fmt.toLowerCase(Locale.ROOT)),fmt);}});}});}});}
 boolean isArc(File f){return f.isFile()&&f.getName().toLowerCase(Locale.ROOT).matches(".*\\.(zip|apk|jar|7z|tar|tgz|gz|bz2|xz)");}
 void arcMenu(final File f){menu(f.getName(),new String[]{"Ekstrak ke folder baru","Ekstrak di sini","Lihat isi","Buka dengan aplikasi lain"},new Str(){public void ok(String s){
  if(s.startsWith("Buka"))open(f);else if(s.startsWith("Lihat"))unpack(f,null,"");
  else{String n=f.getName();int i=n.lastIndexOf('.');unpack(f,s.endsWith("baru")?Ops.unique(dir,n.substring(0,i).replaceAll("\\.tar$","")):dir,"");}}});}
 void unpack(final File f,final File to,final String pw){final ArrayList<String> names=new ArrayList<String>();
  job(to==null?"Membaca arsip":"Mengekstrak",new Job(){public void run()throws Exception{
   try{Ops.extract(f,to,pw,names);}catch(org.apache.commons.compress.PasswordRequiredException e){
    runOnUiThread(new Runnable(){public void run(){ask("Sandi 7z","",new Str(){public void ok(String s){unpack(f,to,s);}});}});return;}
   if(to==null)runOnUiThread(new Runnable(){public void run(){ListView l=new ListView(Main.this);
    l.setAdapter(new ArrayAdapter<String>(Main.this,android.R.layout.simple_list_item_1,names){public View getView(int i,View v,ViewGroup p){
     TextView t=(TextView)super.getView(i,v,p);t.setTextColor(txt);t.setTextSize(14);return t;}});
    l.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(360)));sheet(names.size()+" item",l);}});}});}

 interface Job{void run()throws Exception;}
 void job(String name,final Job j){if(busy)return;busy=true;
  ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);p.setIndeterminate(true);p.setIndeterminateTintList(ColorStateList.valueOf(pri));
  final Dialog d=sheet(name+"…",p);d.setCancelable(false);getWindow().addFlags(128);
  new Thread(){public void run(){String err=null;try{j.run();}catch(Throwable e){err=e.getMessage()==null?e.toString():e.getMessage();}
   final String m=err;runOnUiThread(new Runnable(){public void run(){busy=false;getWindow().clearFlags(128);d.dismiss();load();toast(m==null?"Selesai":"Gagal: "+m);}});}}.start();}

 void open(File f){String n=f.getName(),x=n.substring(n.lastIndexOf('.')+1).toLowerCase(Locale.ROOT);
  String m=MimeTypeMap.getSingleton().getMimeTypeFromExtension(x);
  try{startActivity(Intent.createChooser(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.fromFile(f),m==null?"*/*":m).addFlags(1),"Buka dengan"));}
  catch(Exception e){toast("File ini tidak bisa dibuka");}}
 void askPerm(){
  if(Build.VERSION.SDK_INT>=30){try{
    if(!(Boolean)Environment.class.getMethod("isExternalStorageManager").invoke(null))
     startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION",Uri.parse("package:"+getPackageName())));
   }catch(Exception e){toast("Aktifkan akses semua file di Pengaturan");}}
  else requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"},1);}
 protected void onResume(){super.onResume();if(!busy&&sel.isEmpty())load();}
 public void onRequestPermissionsResult(int a,String[] b,int[] c){load();}
 public void onBackPressed(){if(!sel.isEmpty())load();else if(!dir.equals(root)){dir=dir.getParentFile();load();}else super.onBackPressed();}
 static String size(long n){if(n<1024)return n+" B";if(n<1<<20)return n/1024+" KB";if(n<1<<30)return String.format("%.1f MB",n/1048576.0);return String.format("%.2f GB",n/1073741824.0);}
}
