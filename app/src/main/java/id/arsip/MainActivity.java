package id.arsip;
import android.app.ActivityOptions;import android.content.*;import android.content.res.ColorStateList;import android.net.Uri;import android.os.*;import android.provider.Settings;
import android.view.*;import android.view.animation.AnimationUtils;import android.webkit.MimeTypeMap;import android.widget.*;
import androidx.activity.OnBackPressedCallback;import androidx.annotation.NonNull;import androidx.appcompat.view.ActionMode;
import androidx.core.content.FileProvider;import androidx.recyclerview.widget.*;
import com.google.android.material.appbar.CollapsingToolbarLayout;import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetDialog;import com.google.android.material.bottomsheet.BottomSheetDragHandleView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;import com.google.android.material.floatingactionbutton.*;
import com.google.android.material.progressindicator.LinearProgressIndicator;import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.transition.platform.MaterialSharedAxis;
import com.google.android.material.chip.Chip;import com.google.android.material.chip.ChipGroup;
import android.app.DownloadManager;import android.content.BroadcastReceiver;import android.content.Context;import android.content.IntentFilter;import android.os.Environment;import androidx.core.content.ContextCompat;import androidx.core.content.pm.PackageInfoCompat;
import java.io.File;import java.text.SimpleDateFormat;import java.util.*;import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends BaseActivity{
 interface Str{void ok(String s);}
 interface Job{void run()throws Exception;}
 SharedPreferences pf;final File root=Environment.getExternalStorageDirectory();File dir=root;
 final ArrayList<File> files=new ArrayList<>(),sel=new ArrayList<>(),clip=new ArrayList<>();boolean cut,busy;
 RecyclerView rv;FileAdapter ad;MaterialToolbar tb;FloatingActionButton fab;ExtendedFloatingActionButton pasteFab;boolean quiet;

 @Override protected void onCreate(Bundle b){
  super.onCreate(b);pf=getSharedPreferences("s",0);
  getWindow().setExitTransition(new MaterialSharedAxis(MaterialSharedAxis.X,true));
  getWindow().setReenterTransition(new MaterialSharedAxis(MaterialSharedAxis.X,false));
  setContentView(R.layout.activity_main);
  int st=pf.getInt("start",0);
  if(b!=null&&b.getString("dir")!=null)dir=new File(b.getString("dir"));
  else if(st==1)dir=new File(root,"Download");else if(st==2)dir=new File(pf.getString("last",root.getPath()));
  if(!dir.isDirectory())dir=root;
  tune();
  tb=findViewById(R.id.tb);fab=findViewById(R.id.fab);pasteFab=findViewById(R.id.pasteFab);rv=findViewById(R.id.rv);
  rv.setLayoutManager(new LinearLayoutManager(this));ad=new FileAdapter();rv.setAdapter(ad);
  rv.addOnScrollListener(new RecyclerView.OnScrollListener(){public void onScrolled(@NonNull RecyclerView r,int dx,int dy){
   if(!sel.isEmpty())return;if(dy>8){fab.hide();pasteFab.hide();}else if(dy<-8||!r.canScrollVertically(-1)){fab.show();if(!clip.isEmpty())pasteFab.show();}}});
    tb.setNavigationOnClickListener(v->{if(!sel.isEmpty())clearSel();else up();});
  tb.setOnMenuItemClickListener(it->{int id=it.getItemId();
   if(!sel.isEmpty())return selAct(id);
   if(id==R.id.m_home){dir=root;load();}
   else if(id==R.id.m_settings)startActivity(new Intent(this,SettingsActivity.class),ActivityOptions.makeSceneTransitionAnimation(this).toBundle());
   return true;});
  fab.setOnClickListener(v->grid("Buat baru",new String[]{"Buat file","Buat folder","Buat Zip"},new int[]{R.drawable.newfile,R.drawable.newdir,R.drawable.i_zip},s->{if(s.equals("Buat Zip"))pickArchive();else create(s.equals("Buat folder"));}));
  pasteFab.setOnClickListener(v->paste());
  getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true){public void handleOnBackPressed(){
   if(!sel.isEmpty())clearSel();else if(!dir.equals(root))up();else{setEnabled(false);getOnBackPressedDispatcher().onBackPressed();}}});
  askPerm();load();}
 @Override protected void onSaveInstanceState(@NonNull Bundle o){super.onSaveInstanceState(o);o.putString("dir",dir.getPath());}
 @Override protected void onResume(){super.onResume();
  if(themeChanged()){recreate();return;}
  if(!busy&&sel.isEmpty())load();
  if(!checkedUpdate){checkedUpdate=true;checkUpdate();}}
 boolean checkedUpdate;
 void checkUpdate(){new Thread(()->{try{
   Updater.Info r=Updater.check("xanzzrayway","zaryou");
   long local=PackageInfoCompat.getLongVersionCode(getPackageManager().getPackageInfo(getPackageName(),0));
   if(r.url!=null&&r.code>local)runOnUiThread(()->showUpdateDialog(r));
  }catch(Exception e){}}).start();}
 void showUpdateDialog(final Updater.Info r){
  String msg=(r.notes==null||r.notes.trim().isEmpty())?"Versi baru sudah tersedia.":r.notes.trim();
  new MaterialAlertDialogBuilder(this).setTitle("Pembaruan tersedia").setMessage(msg).setCancelable(true)
   .setNegativeButton("Nanti",null).setPositiveButton("Unduh & Pasang",(d,w)->downloadUpdate(r.url)).show();}
 void downloadUpdate(String url){try{
   final DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
   DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url)).setTitle(getString(R.string.app_name))
    .setDescription("Mengunduh pembaruan").setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,"ZCManager-update.apk")
    .setMimeType("application/vnd.android.package-archive");
   final long id=dm.enqueue(req);snack("Mengunduh pembaruan…");
   BroadcastReceiver br=new BroadcastReceiver(){public void onReceive(Context ctx,Intent it){
    if(it.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID,-1)!=id)return;
    try{unregisterReceiver(this);}catch(Exception ex){}
    Uri apkUri=dm.getUriForDownloadedFile(id);
    if(apkUri==null){snack("Unduhan gagal");return;}
    try{startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(apkUri,"application/vnd.android.package-archive")
     .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_GRANT_READ_URI_PERMISSION));}
    catch(Exception ex){snack("Tidak bisa membuka installer");}}};
   ContextCompat.registerReceiver(this,br,new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),ContextCompat.RECEIVER_EXPORTED);
  }catch(Exception e){snack("Gagal mengunduh: "+e.getMessage());}}
 int lvl(){return pf.getInt("opt",0);}
 boolean an(){return pf.getBoolean("anim",true)&&lvl()<2;}
 void tune(){int[] k={64,128,256,512};Ops.BUF=k[lvl()]*1024;Ops.fast=lvl()>=2;}
 void up(){if(!dir.equals(root)){dir=dir.getParentFile();load();}}
 void snack(String s){Snackbar.make(rv,s,Snackbar.LENGTH_LONG).setAnchorView(fab).show();}
 boolean valid(String s){return s.length()>0&&!s.contains("/")&&!s.equals(".")&&!s.equals("..");}
 String ext(File f){String n=f.getName();int i=n.lastIndexOf('.');return i>0?n.substring(i+1):"";}
 boolean isArc(File f){return f.isFile()&&f.getName().toLowerCase(Locale.ROOT).matches(".*\\.(zip|apk|jar|7z|tar|tgz|gz|bz2|xz)");}
 boolean isHtml(File f){return f.getName().toLowerCase(Locale.ROOT).matches(".*\\.(html?|xhtml)");}
 boolean isText(File f){if(!f.isFile()||isArc(f)||isHtml(f))return false;String n=f.getName().toLowerCase(Locale.ROOT);
  if(n.matches("readme|license|licence|makefile|dockerfile|changelog|\\.gitignore|\\.gitattributes|\\.editorconfig|\\.npmrc|\\.env.*"))return true;
  String x=ext(f).toLowerCase(Locale.ROOT);
  return x.matches("txt|log|md|markdown|json|json5|xml|ya?ml|csv|tsv|ini|conf|cfg|properties|gradle|java|kt|kts|py|js|mjs|cjs|jsx|ts|tsx|css|scss|less|c|h|cpp|cc|hpp|cs|go|rs|rb|php|sh|bash|zsh|bat|ps1|sql|toml|env|pl|lua|swift|m|mm|vue|svelte|dart|groovy|r|asm|s|proto|graphql|tf|lock");}

 void load(){
  files.clear();File[] a=dir.listFiles();
  if(a!=null)for(File f:a)if(pf.getBoolean("hidden",false)||!f.getName().startsWith("."))files.add(f);
  final int by=pf.getInt("sort",0);final boolean asc=pf.getBoolean("asc",true),ff=pf.getBoolean("ff",true);
  Collections.sort(files,(x,y)->{
   if(ff&&x.isDirectory()!=y.isDirectory())return x.isDirectory()?-1:1;
   int c=0;if(by==1)c=Long.compare(x.length(),y.length());else if(by==2)c=Long.compare(x.lastModified(),y.lastModified());else if(by==3)c=ext(x).compareToIgnoreCase(ext(y));
   if(c==0)c=x.getName().compareToIgnoreCase(y.getName());return asc?c:-c;});
  pf.edit().putString("last",dir.getPath()).apply();
  bar();
  rv.setLayoutAnimation(an()?AnimationUtils.loadLayoutAnimation(this,R.anim.layout_list):null);
  ad.notifyDataSetChanged();if(an())rv.scheduleLayoutAnimation();
  updateFabs();}
 void updateFabs(){if(!sel.isEmpty()){fab.hide();pasteFab.hide();return;}fab.show();if(clip.isEmpty())pasteFab.hide();else{pasteFab.setText("Tempel ("+clip.size()+")");pasteFab.show();}}

 int iconFor(File f){String n=f.getName().toLowerCase(Locale.ROOT);
  if(f.isDirectory()){
   if(n.equals("download")||n.equals("downloads"))return R.drawable.d_download;if(n.equals("dcim"))return R.drawable.d_camera;
   if(n.equals("pictures"))return R.drawable.d_pictures;if(n.equals("music"))return R.drawable.d_music;if(n.equals("movies"))return R.drawable.d_movies;
   if(n.equals("documents"))return R.drawable.d_docs;if(n.equals("android"))return R.drawable.d_android;if(n.equals("alarms"))return R.drawable.d_alarm;
   return R.drawable.folder;}
  String x=ext(f).toLowerCase(Locale.ROOT);
  if(x.equals("apk"))return R.drawable.d_android;if(isArc(f))return R.drawable.zip;
  if(x.matches("jpe?g|png|gif|webp|bmp|heic|svg"))return R.drawable.d_pictures;
  if(x.matches("mp4|mkv|webm|3gp|avi|mov"))return R.drawable.d_movies;
  if(x.matches("mp3|wav|ogg|m4a|flac|aac|opus"))return R.drawable.d_music;
  if(x.matches("html?|xhtml|js|css|java|kt|py|php"))return R.drawable.f_code;
  if(x.matches("txt|log|md|json|xml|csv|pdf|docx?"))return R.drawable.d_docs;
  return R.drawable.file;}

 class VH extends RecyclerView.ViewHolder{View row;ImageView ic;TextView name,sub;
  VH(View v){super(v);row=v.findViewById(R.id.row);ic=v.findViewById(R.id.ic);name=v.findViewById(R.id.name);sub=v.findViewById(R.id.sub);}}
 class FileAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{
  public int getItemCount(){return files.size()+1;}
  public int getItemViewType(int p){return p==0?0:1;}
  public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p,int t){
   if(t==0){TextView h=new TextView(p.getContext());h.setLayoutParams(new RecyclerView.LayoutParams(-1,-2));
    h.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium);
    h.setTextColor(Util.color(p.getContext(),com.google.android.material.R.attr.colorOnSurfaceVariant));
    h.setPadding(Util.dp(p.getContext(),24),Util.dp(p.getContext(),4),Util.dp(p.getContext(),24),Util.dp(p.getContext(),12));
    h.setSingleLine();h.setEllipsize(android.text.TextUtils.TruncateAt.START);return new RecyclerView.ViewHolder(h){};}
   return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_file,p,false));}
  public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h,int pos){
   android.content.Context c=h.itemView.getContext();
   if(pos==0){TextView t=(TextView)h.itemView;boolean empty=files.isEmpty();
    t.setText(empty?"Folder kosong atau izin penyimpanan belum aktif":dir.getPath());t.setVisibility(empty||pf.getBoolean("showpath",true)?View.VISIBLE:View.GONE);return;}
   VH v=(VH)h;final File f=files.get(pos-1);boolean on=sel.contains(f);
   int fill=Util.color(c,on?com.google.android.material.R.attr.colorSecondaryContainer:com.google.android.material.R.attr.colorSurfaceContainer);
   int fg=Util.color(c,on?com.google.android.material.R.attr.colorOnSecondaryContainer:com.google.android.material.R.attr.colorOnSurface);
   int fv=Util.color(c,on?com.google.android.material.R.attr.colorOnSecondaryContainer:com.google.android.material.R.attr.colorOnSurfaceVariant);
   int ac=Util.color(c,on?com.google.android.material.R.attr.colorOnSecondaryContainer:(f.isDirectory()||isArc(f)?com.google.android.material.R.attr.colorPrimary:com.google.android.material.R.attr.colorOnSurfaceVariant));
   v.row.setBackground(Util.seg(c,fill,pos-1,files.size()));
   int pv=Util.dp(c,pf.getBoolean("compact",false)?8:12);v.row.setPadding(Util.dp(c,16),pv,Util.dp(c,16),pv);
   v.ic.setImageResource(on?R.drawable.check:iconFor(f));v.ic.setImageTintList(ColorStateList.valueOf(ac));
   v.name.setText(f.getName());v.name.setTextColor(fg);v.name.setTextSize(new int[]{14,16,18}[pf.getInt("txt",1)]);
   String sb="";if(pf.getBoolean("date",true))sb+=new SimpleDateFormat("dd MMM yyyy").format(new Date(f.lastModified()));
   if(f.isFile()&&pf.getBoolean("size",true))sb+=(sb.length()>0?"   ":"")+Util.size(f.length());
   v.sub.setText(sb);v.sub.setTextColor(fv);v.sub.setVisibility(sb.length()>0?View.VISIBLE:View.GONE);
   v.row.setOnClickListener(x->click(f));v.row.setOnLongClickListener(x->{toggle(f);return true;});}}
 void click(File f){if(!sel.isEmpty())toggle(f);else if(f.isDirectory()){dir=f;load();}else fileMenu(f);}
 void toggle(File f){if(!sel.remove(f))sel.add(f);bar();ad.notifyDataSetChanged();updateFabs();}
 void clearSel(){sel.clear();bar();ad.notifyDataSetChanged();updateFabs();}
 void bar(){boolean rt=dir.equals(root),s=!sel.isEmpty();
  tb.getMenu().clear();tb.inflateMenu(s?R.menu.select:R.menu.main);
  tb.setTitle(s?sel.size()+" dipilih":rt?getString(R.string.app_name):dir.getName());
  if(s)tb.setNavigationIcon(R.drawable.close);else if(rt)tb.setNavigationIcon(null);else tb.setNavigationIcon(R.drawable.i_back);
  tb.setNavigationIconTint(Util.color(this,com.google.android.material.R.attr.colorOnSurface));
  android.graphics.drawable.Drawable mo=getDrawable(R.drawable.i_more).mutate();mo.setTint(Util.color(this,com.google.android.material.R.attr.colorOnSurfaceVariant));tb.setOverflowIcon(mo);
  if(s)tb.getMenu().findItem(R.id.m_edit).setVisible(sel.size()==1);else tb.getMenu().findItem(R.id.m_home).setVisible(!rt);}
 boolean selAct(int id){final ArrayList<File> t=new ArrayList<>(sel);
  if(id==R.id.m_copy){clearSel();hold(t,false);}
  else if(id==R.id.m_cut){clearSel();hold(t,true);}
  else if(id==R.id.m_edit){clearSel();rename(t.get(0));}
  else if(id==R.id.m_zip){clearSel();compressDialog(t);}
  else if(id==R.id.m_del){clearSel();confirmDelete(t);}
  else if(id==R.id.m_all){sel.clear();sel.addAll(files);bar();ad.notifyDataSetChanged();}
  return true;}
 void hold(ArrayList<File> t,boolean c){clip.clear();clip.addAll(t);cut=c;updateFabs();snack(clip.size()+" item "+(c?"dipindah":"disalin")+". Buka folder tujuan lalu tekan Tempel");}

 // ---------- komponen Material 3 ----------
 void grid(String head,String[] lab,int[] ic,final Str st){
  final BottomSheetDialog d=new BottomSheetDialog(this);
  LinearLayout all=new LinearLayout(this);all.setOrientation(LinearLayout.VERTICAL);all.setPadding(Util.dp(this,16),0,Util.dp(this,16),Util.dp(this,24));
  all.addView(new BottomSheetDragHandleView(this));
  TextView h=new TextView(this);h.setText(head);h.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium);
  h.setTextColor(Util.color(this,com.google.android.material.R.attr.colorOnSurface));h.setSingleLine();h.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
  h.setPadding(Util.dp(this,8),Util.dp(this,4),Util.dp(this,8),Util.dp(this,8));all.addView(h);
  int on=Util.color(this,com.google.android.material.R.attr.colorOnSurface),er=Util.color(this,com.google.android.material.R.attr.colorError);
  TypedValueHolder tv=new TypedValueHolder(this);
  for(int i=0;i<lab.length;i+=4){LinearLayout row=new LinearLayout(this);
   for(int j=i;j<i+4;j++){
    if(j>=lab.length){row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));continue;}
    final String L=lab[j];int c=L.equals("Hapus")?er:on;
    LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER_HORIZONTAL);
    cell.setPadding(Util.dp(this,2),Util.dp(this,12),Util.dp(this,2),Util.dp(this,12));cell.setBackgroundResource(tv.selectable);
    ImageView im=new ImageView(this);im.setImageResource(ic[j]);im.setImageTintList(ColorStateList.valueOf(c));cell.addView(im,Util.dp(this,26),Util.dp(this,26));
    TextView t=new TextView(this);t.setText(L);t.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelMedium);t.setTextColor(c);
    t.setGravity(Gravity.CENTER);t.setMaxLines(2);t.setPadding(0,Util.dp(this,6),0,0);cell.addView(t,-1,-2);
    cell.setOnClickListener(v->{d.dismiss();st.ok(L);});
    row.addView(cell,new LinearLayout.LayoutParams(0,-2,1));}
   all.addView(row,-1,-2);}
  d.setContentView(all);d.show();}
 static class TypedValueHolder{int selectable;TypedValueHolder(android.content.Context c){android.util.TypedValue v=new android.util.TypedValue();
  c.getTheme().resolveAttribute(android.R.attr.selectableItemBackground,v,true);selectable=v.resourceId;}}
 void ask(String head,String v,final Str s){ask(head,v,null,s);}
 void ask(String head,String v,String hint,final Str s){
  TextInputLayout til=new TextInputLayout(this,null,com.google.android.material.R.attr.textInputOutlinedStyle);
  final TextInputEditText e=new TextInputEditText(til.getContext());e.setText(v);e.setSingleLine();if(hint!=null)til.setHint(hint);til.addView(e);
  FrameLayout box=new FrameLayout(this);box.setPadding(Util.dp(this,24),Util.dp(this,8),Util.dp(this,24),0);box.addView(til);
  new MaterialAlertDialogBuilder(this).setTitle(head).setView(box).setNegativeButton("Batal",null)
   .setPositiveButton("Simpan",(d,w)->s.ok(e.getText().toString().trim())).show();
  e.requestFocus();e.setSelection(e.getText().length());}
 void confirmDel(String name,final Job j){
  new MaterialAlertDialogBuilder(this).setTitle("Hapus permanen?").setMessage("\""+name+"\" akan dihapus permanen dan tidak bisa dikembalikan.")
   .setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->job("Menghapus",j)).show();}
 void job(String name,final Job j){if(busy)return;busy=true;
  LinearProgressIndicator p=new LinearProgressIndicator(this);p.setIndeterminate(true);
  FrameLayout box=new FrameLayout(this);box.setPadding(Util.dp(this,24),Util.dp(this,16),Util.dp(this,24),Util.dp(this,8));box.addView(p);
  final androidx.appcompat.app.AlertDialog d=new MaterialAlertDialogBuilder(this).setTitle(name+"…").setView(box).setCancelable(false).show();
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  new Thread(()->{String err=null;try{j.run();}catch(Throwable e){err=e.getMessage()==null?e.toString():e.getMessage();}
   final String m=err;runOnUiThread(()->{busy=false;getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);d.dismiss();load();if(quiet)quiet=false;else snack(m==null?"Selesai":"Gagal: "+m);});}).start();}

 // ---------- aksi file ----------
 void create(final boolean folder){ask(folder?"Folder baru":"File baru","","Nama",s->{
  boolean done=false;File f=new File(dir,s);if(valid(s))try{done=folder?f.mkdir():f.createNewFile();}catch(java.io.IOException e){}
  if(!done)snack("Gagal, nama tidak valid atau sudah ada");load();});}
 void rename(final File f){ask("Ganti nama",f.getName(),"Nama",n->{File t=new File(dir,n);if(!valid(n)||t.exists()||!f.renameTo(t))snack("Gagal mengganti nama");load();});}
 void confirmDelete(final ArrayList<File> t){
  final Job j=()->{for(File f:t)Ops.delete(f);};
  if(!pf.getBoolean("confirm",true))job("Menghapus",j);else confirmDel(t.size()==1?t.get(0).getName():t.size()+" item",j);}
 void paste(){final ArrayList<File> t=new ArrayList<>(clip);final File to=dir;final boolean mv=cut;clip.clear();updateFabs();
  job(mv?"Memindahkan":"Menyalin",()->{for(File f:t)Ops.copy(f,to,mv);});}
 static final String[] FMT={"ZIP","7Z","TAR","TAR.GZ","TAR.BZ2","TAR.XZ","JAR","GZ","BZ2","XZ"};
 void compressDialog(final ArrayList<File> t){archiveDialog(t,"ZIP");}
 void pickArchive(){
  if(files.isEmpty()){snack("Folder kosong");return;}
  final String[] nm=new String[files.size()];final boolean[] ck=new boolean[nm.length];
  for(int i=0;i<nm.length;i++)nm[i]=files.get(i).getName()+(files.get(i).isDirectory()?"/":"");
  new MaterialAlertDialogBuilder(this).setTitle("Pilih isi arsip").setMultiChoiceItems(nm,ck,(d,i,c)->ck[i]=c)
   .setNegativeButton("Batal",null).setPositiveButton("Lanjut",(d,w)->{ArrayList<File> t=new ArrayList<>();
    for(int i=0;i<ck.length;i++)if(ck[i])t.add(files.get(i));
    if(t.isEmpty())snack("Belum ada yang dipilih");else archiveDialog(t,"ZIP");}).show();}
 void archiveDialog(final ArrayList<File> t,String pre){
  final File to=dir;final boolean one=t.size()==1&&t.get(0).isFile();
  View v=getLayoutInflater().inflate(R.layout.dialog_archive,null);
  final TextInputEditText nm=v.findViewById(R.id.aNameE);final ChipGroup g=v.findViewById(R.id.aFmt);final TextInputEditText pwE=v.findViewById(R.id.aPwE);
  nm.setText(t.size()==1?t.get(0).getName():dir.getName());
  for(String f:FMT){Chip c=(Chip)getLayoutInflater().inflate(R.layout.chip_fmt,g,false);c.setId(View.generateViewId());c.setText(f);c.setTag(f);
   c.setEnabled(one||!(f.equals("GZ")||f.equals("BZ2")||f.equals("XZ")));g.addView(c);if(f.equals(pre))c.setChecked(true);}
  new MaterialAlertDialogBuilder(this).setTitle("Buat arsip").setView(v).setNegativeButton("Batal",null)
   .setPositiveButton("Buat",(d,w)->{String n=nm.getText().toString().trim();Chip c=g.findViewById(g.getCheckedChipId());
    if(c==null||!valid(n)){snack("Nama atau format tidak valid");return;}final String fmt=(String)c.getTag();final String pw=pwE.getText().toString();
    job("Mengompres",()->{if(fmt.equals("ZIP")&&pw.length()>0)Ops.compressZipPw(t,Ops.unique(to,n+".zip"),pw);else Ops.compress(t,Ops.unique(to,n+"."+fmt.toLowerCase(Locale.ROOT)),fmt);});}).show();}
 void arcMenu(final File f){final String[] o={"Ekstrak ke folder baru","Ekstrak di sini","Lihat isi","Buka dengan aplikasi lain"};
  new MaterialAlertDialogBuilder(this).setTitle(f.getName()).setItems(o,(d,i)->{
   if(i==3)open(f);else if(i==2)unpack(f,null,"");
   else{String n=f.getName();int k=n.lastIndexOf('.');unpack(f,i==0?Ops.unique(dir,n.substring(0,k).replaceAll("\\.tar$","")):dir,"");}}).show();}
 void unpack(final File f,final File to,final String pw){final ArrayList<String> names=new ArrayList<>();
  job(to==null?"Membaca arsip":"Mengekstrak",()->{
   try{Ops.extract(f,to,pw,names);}catch(org.apache.commons.compress.PasswordRequiredException e){
    quiet=true;runOnUiThread(()->askPw(f,to,"Arsip ini diberi sandi"));return;}
   catch(java.io.IOException e){if(pw.length()>0&&f.getName().toLowerCase(Locale.ROOT).matches(".*\\.(7z|zip|apk|jar)")){quiet=true;runOnUiThread(()->askPw(f,to,"Sandi salah atau arsip rusak, coba lagi"));return;}throw e;}
   if(to!=null&&pf.getBoolean("delarc",false))f.delete();
   if(to==null)runOnUiThread(()->new MaterialAlertDialogBuilder(this).setTitle(names.size()+" item").setItems(names.toArray(new String[0]),null).setPositiveButton("Tutup",null).show());});}
 void askPw(final File f,final File to,String msg){
  TextInputLayout til=new TextInputLayout(this,null,com.google.android.material.R.attr.textInputOutlinedStyle);til.setHint("Sandi");
  final TextInputEditText e=new TextInputEditText(til.getContext());e.setSingleLine();
  e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);til.addView(e);til.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
  FrameLayout box=new FrameLayout(this);box.setPadding(Util.dp(this,24),Util.dp(this,8),Util.dp(this,24),0);box.addView(til);
  new MaterialAlertDialogBuilder(this).setTitle("Sandi arsip").setMessage(msg).setView(box).setNegativeButton("Batal",null)
   .setNeutralButton("Temukan sandi",(d,w)->crackDialog(f,to))
   .setPositiveButton("Buka",(d,w)->unpack(f,to,e.getText().toString())).show();e.requestFocus();}
 static final String[] PW_COMMON={"123456","password","12345678","qwerty","123456789","12345","1234","111111","1234567","dragon",
  "123123","baseball","iloveyou","trustno1","sunshine","master","welcome","shadow","ashley","football",
  "jesus","michael","ninja","mustang","password1","000000","abc123","11111111","1qaz2wsx","qwertyuiop",
  "admin","administrator","letmein","login","princess","monkey","starwars","freedom","whatever","superman",
  "charlie","donald","1q2w3e4r","hello","password123","zxcvbnm","1111","2222","9999","0000"};
 void crackDialog(final File f,final File to){
  final AtomicBoolean stop=new AtomicBoolean(false);
  final TextView st=new TextView(this);st.setText("Menyiapkan…");st.setPadding(Util.dp(this,24),Util.dp(this,16),Util.dp(this,24),Util.dp(this,8));
  LinearProgressIndicator p=new LinearProgressIndicator(this);p.setIndeterminate(true);p.setPadding(Util.dp(this,24),0,Util.dp(this,24),Util.dp(this,8));
  LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.addView(st);box.addView(p);
  final androidx.appcompat.app.AlertDialog d=new MaterialAlertDialogBuilder(this).setTitle("Mencari sandi").setView(box).setCancelable(false)
   .setNegativeButton("Berhenti",(x,w)->stop.set(true)).show();
  new Thread(()->{
   String found=null;
   for(String w:PW_COMMON){if(stop.get())break;try{if(Ops.tryAnyPw(f,w)){found=w;break;}}catch(Exception ex){}}
   if(found==null)for(int i=0;i<10000&&found==null&&!stop.get();i++){final int fi=i;
    if(i%40==0)runOnUiThread(()->st.setText("Mencoba PIN 4 digit… ("+fi+"/10000)"));
    try{String w=String.format(Locale.ROOT,"%04d",i);if(Ops.tryAnyPw(f,w)){found=w;break;}}catch(Exception ex){}}
   final String fw=found;final boolean st2=stop.get();
   runOnUiThread(()->{if(d.isShowing())d.dismiss();
    if(fw!=null){snack("Sandi ditemukan: "+fw);unpack(f,to,fw);}
    else if(st2)snack("Pencarian dihentikan");
    else offerLonger(f,to);});
  }).start();}
 void offerLonger(final File f,final File to){
  new MaterialAlertDialogBuilder(this).setTitle("Belum ditemukan")
   .setMessage("Sandi tidak ada di daftar umum atau PIN 4 digit. Lanjutkan ke PIN 6 digit? Ini bisa makan waktu lama dan bisa dihentikan kapan saja.")
   .setNegativeButton("Batal",null).setPositiveButton("Lanjutkan",(d,w)->crackLonger(f,to)).show();}
 void crackLonger(final File f,final File to){
  final AtomicBoolean stop=new AtomicBoolean(false);
  final TextView st=new TextView(this);st.setText("Menyiapkan…");st.setPadding(Util.dp(this,24),Util.dp(this,16),Util.dp(this,24),Util.dp(this,8));
  LinearProgressIndicator p=new LinearProgressIndicator(this);p.setIndeterminate(true);p.setPadding(Util.dp(this,24),0,Util.dp(this,24),Util.dp(this,8));
  LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.addView(st);box.addView(p);
  final androidx.appcompat.app.AlertDialog d=new MaterialAlertDialogBuilder(this).setTitle("Mencari sandi").setView(box).setCancelable(false)
   .setNegativeButton("Berhenti",(x,w)->stop.set(true)).show();
  new Thread(()->{
   String found=null;
   for(int i=0;i<1000000&&found==null&&!stop.get();i++){final int fi=i;
    if(i%500==0)runOnUiThread(()->st.setText("Mencoba PIN 6 digit… ("+fi+"/1.000.000)"));
    try{String w=String.format(Locale.ROOT,"%06d",i);if(Ops.tryAnyPw(f,w)){found=w;break;}}catch(Exception ex){}}
   final String fw=found;final boolean st2=stop.get();
   runOnUiThread(()->{if(d.isShowing())d.dismiss();
    if(fw!=null){snack("Sandi ditemukan: "+fw);unpack(f,to,fw);}
    else if(st2)snack("Pencarian dihentikan");
    else snack("Sandi tidak ditemukan");});
  }).start();}
 void info(File f){String n=f.getName(),x=n.lastIndexOf('.')>0?n.substring(n.lastIndexOf('.')+1).toLowerCase(Locale.ROOT):"";String m=MimeTypeMap.getSingleton().getMimeTypeFromExtension(x);
  String s="Nama\n"+n+"\n\nLokasi\n"+f.getParent()+"\n\nUkuran\n"+Util.size(f.length())+" ("+f.length()+" byte)\n\nJenis\n"+(m==null?"Tidak diketahui":m)
   +"\n\nDiubah\n"+new SimpleDateFormat("dd MMM yyyy, HH:mm").format(new Date(f.lastModified()))+"\n\nAkses\n"+(f.canRead()?"Baca":"-")+(f.canWrite()?", Tulis":"");
  new MaterialAlertDialogBuilder(this).setTitle("Informasi").setMessage(s).setPositiveButton("Tutup",null).show();}
 void fileMenu(final File f){
  final boolean apk=f.getName().toLowerCase(Locale.ROOT).endsWith(".apk");final boolean txt=isText(f);final String first=isHtml(f)?"Jalankan":isArc(f)?"Ekstrak":"Buka";
  ArrayList<String> L=new ArrayList<>();ArrayList<Integer> I=new ArrayList<>();
  if(apk){L.add("Install");I.add(R.drawable.i_install);}
  L.add(first);I.add(isHtml(f)?R.drawable.i_play:isArc(f)?R.drawable.i_extract:txt?R.drawable.f_code:R.drawable.i_open);
  String[] n={"Kompres Zip","Kompres 7z","Salin","Ubah nama","Hapus","Informasi"};int[] k={R.drawable.i_zip,R.drawable.i_zip,R.drawable.i_copy,R.drawable.i_edit,R.drawable.i_delete,R.drawable.i_info};
  for(int i=0;i<6;i++){L.add(n[i]);I.add(k[i]);}
  int[] ic=new int[I.size()];for(int i=0;i<ic.length;i++)ic[i]=I.get(i);
  grid(f.getName(),L.toArray(new String[0]),ic,s->{
   final ArrayList<File> one=new ArrayList<>();one.add(f);
   if(s.equals("Install"))install(f);
   else if(s.equals(first)){if(isHtml(f))startActivity(new Intent(this,HtmlActivity.class).putExtra("path",f.getPath()),ActivityOptions.makeSceneTransitionAnimation(this).toBundle());
    else if(isArc(f))arcMenu(f);else if(txt)startActivity(new Intent(this,TextActivity.class).putExtra("path",f.getPath()),ActivityOptions.makeSceneTransitionAnimation(this).toBundle());else open(f);}
   else if(s.startsWith("Kompres"))archiveDialog(one,s.endsWith("Zip")?"ZIP":"7Z");
   else if(s.equals("Salin"))hold(one,false);
   else if(s.equals("Ubah nama"))rename(f);
   else if(s.equals("Hapus"))confirmDelete(one);
   else info(f);});}
 Uri uri(File f){return FileProvider.getUriForFile(this,getPackageName()+".fp",f);}
 void install(File f){
  if(!getPackageManager().canRequestPackageInstalls()){snack("Izinkan Arsip memasang aplikasi, lalu ketuk Install lagi");
   startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));return;}
  try{startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(uri(f),"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}
  catch(Exception e){snack("Tidak bisa memulai instalasi");}}
 void open(File f){String x=ext(f).toLowerCase(Locale.ROOT);String m=MimeTypeMap.getSingleton().getMimeTypeFromExtension(x);
  try{startActivity(Intent.createChooser(new Intent(Intent.ACTION_VIEW).setDataAndType(uri(f),m==null?"*/*":m).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),"Buka dengan"));}
  catch(Exception e){snack("File ini tidak bisa dibuka");}}
 void askPerm(){
  if(Build.VERSION.SDK_INT>=30){if(!Environment.isExternalStorageManager())
    startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,Uri.parse("package:"+getPackageName())));}
  else requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"},1);}
 @Override public void onRequestPermissionsResult(int a,@NonNull String[] b,@NonNull int[] c){super.onRequestPermissionsResult(a,b,c);load();}
}
