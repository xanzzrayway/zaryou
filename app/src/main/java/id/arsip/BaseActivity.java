package id.arsip;
import android.app.DownloadManager;import android.content.BroadcastReceiver;import android.content.Context;import android.content.Intent;
import android.content.IntentFilter;import android.content.SharedPreferences;import android.net.Uri;import android.os.Bundle;import android.os.Environment;
import android.widget.Toast;import androidx.appcompat.app.AppCompatActivity;import androidx.core.content.ContextCompat;import androidx.core.content.pm.PackageInfoCompat;
import com.google.android.material.color.DynamicColors;import com.google.android.material.color.DynamicColorsOptions;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public abstract class BaseActivity extends AppCompatActivity{
 boolean dynAtCreate,customOnAtCreate;int customColorAtCreate;boolean checkingUpdate;
 @Override protected void onCreate(Bundle b){
  SharedPreferences pf=getSharedPreferences("s",0);
  dynAtCreate=pf.getBoolean("dyn",true);customOnAtCreate=pf.getBoolean("customColorOn",false);customColorAtCreate=pf.getInt("customColor",0xFF6750A4);
  if(customOnAtCreate){DynamicColorsOptions o=new DynamicColorsOptions.Builder().setContentBasedSource(customColorAtCreate).build();DynamicColors.applyToActivityIfAvailable(this,o);}
  else if(dynAtCreate)DynamicColors.applyToActivityIfAvailable(this);
  super.onCreate(b);}
 boolean themeChanged(){SharedPreferences pf=getSharedPreferences("s",0);
  return pf.getBoolean("dyn",true)!=dynAtCreate||pf.getBoolean("customColorOn",false)!=customOnAtCreate||pf.getInt("customColor",0xFF6750A4)!=customColorAtCreate;}

 void checkUpdate(final boolean manual){
  if(checkingUpdate)return;checkingUpdate=true;
  new Thread(()->{
   Updater.Info r=null;Exception err=null;
   try{r=Updater.check("xanzzrayway","zaryou");}catch(Exception e){err=e;}
   final Updater.Info fr=r;final Exception fe=err;
   runOnUiThread(()->{checkingUpdate=false;
    long local=0;try{local=PackageInfoCompat.getLongVersionCode(getPackageManager().getPackageInfo(getPackageName(),0));}catch(Exception ex){}
    if(fr!=null&&fr.url!=null&&fr.code>local)showUpdateDialog(fr);
    else if(manual){
     if(fe!=null)Toast.makeText(this,"Gagal memeriksa pembaruan: "+fe.getMessage(),Toast.LENGTH_LONG).show();
     else Toast.makeText(this,"Sudah versi terbaru",Toast.LENGTH_SHORT).show();}});
  }).start();}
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
   final long id=dm.enqueue(req);Toast.makeText(this,"Mengunduh pembaruan…",Toast.LENGTH_SHORT).show();
   BroadcastReceiver br=new BroadcastReceiver(){public void onReceive(Context ctx,Intent it){
    if(it.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID,-1)!=id)return;
    try{unregisterReceiver(this);}catch(Exception ex){}
    Uri apkUri=dm.getUriForDownloadedFile(id);
    if(apkUri==null){Toast.makeText(ctx,"Unduhan gagal",Toast.LENGTH_SHORT).show();return;}
    try{startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(apkUri,"application/vnd.android.package-archive")
     .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_GRANT_READ_URI_PERMISSION));}
    catch(Exception ex){Toast.makeText(ctx,"Tidak bisa membuka installer",Toast.LENGTH_SHORT).show();}}};
   ContextCompat.registerReceiver(this,br,new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),ContextCompat.RECEIVER_EXPORTED);
  }catch(Exception e){Toast.makeText(this,"Gagal mengunduh: "+e.getMessage(),Toast.LENGTH_LONG).show();}}
}
