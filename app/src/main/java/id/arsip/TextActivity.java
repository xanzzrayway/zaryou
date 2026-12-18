package id.arsip;
import android.net.Uri;import android.os.Bundle;import android.text.Editable;import android.text.InputType;import android.text.TextWatcher;
import android.text.method.ScrollingMovementMethod;import android.view.MenuItem;import android.webkit.MimeTypeMap;import android.widget.EditText;import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;import androidx.core.content.FileProvider;
import com.google.android.material.appbar.MaterialToolbar;import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;import com.google.android.material.transition.platform.MaterialSharedAxis;
import java.io.*;import java.nio.charset.StandardCharsets;import java.util.Locale;

/** Lihat dan edit file teks/kode langsung di dalam aplikasi, tanpa aplikasi lain. */
public class TextActivity extends BaseActivity{
 static final long MAX=2L*1024*1024;
 File file;EditText ed;boolean changed,wrap=true;
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  getWindow().setEnterTransition(new MaterialSharedAxis(MaterialSharedAxis.X,true));getWindow().setReturnTransition(new MaterialSharedAxis(MaterialSharedAxis.X,false));
  setContentView(R.layout.activity_text);String path=getIntent().getStringExtra("path");file=new File(path==null?"/":path);
  MaterialToolbar tb=findViewById(R.id.tb);tb.setTitle(file.getName());tb.setNavigationOnClickListener(v->confirmClose());
  tb.inflateMenu(R.menu.text);
  tb.setOnMenuItemClickListener(it->{int id=it.getItemId();
   if(id==R.id.m_save)save();
   else if(id==R.id.m_wrap){wrap=!wrap;ed.setHorizontallyScrolling(!wrap);it.setChecked(wrap);}
   else if(id==R.id.m_other)other();
   return true;});
  ed=findViewById(R.id.ed);ed.setMovementMethod(new ScrollingMovementMethod());
  ed.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int c,int d){}
   public void onTextChanged(CharSequence s,int a,int b2,int c){changed=true;}
   public void afterTextChanged(Editable s){}});
  if(file.length()>MAX){ed.setText("File lebih dari 2 MB, terlalu besar untuk dibuka sebagai teks. Pakai \"Buka dengan aplikasi lain\" di menu.");ed.setEnabled(false);changed=false;}
  else try{byte[] data=new byte[(int)file.length()];
    try(FileInputStream in=new FileInputStream(file)){int o=0,n;while(o<data.length&&(n=in.read(data,o,data.length-o))>0)o+=n;}
    ed.setText(new String(data,StandardCharsets.UTF_8));changed=false;}
   catch(Exception e){ed.setText("Gagal membaca file: "+e.getMessage());ed.setEnabled(false);changed=false;}
  getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true){public void handleOnBackPressed(){confirmClose();}});}
 void confirmClose(){if(!changed){finishAfterTransition();return;}
  new MaterialAlertDialogBuilder(this).setTitle("Buang perubahan?").setMessage("Perubahan belum disimpan.")
   .setNegativeButton("Batal",null).setPositiveButton("Buang",(d,w)->finishAfterTransition()).show();}
 void save(){try(FileOutputStream o=new FileOutputStream(file)){o.write(ed.getText().toString().getBytes(StandardCharsets.UTF_8));}
  catch(Exception e){Snackbar.make(ed,"Gagal menyimpan: "+e.getMessage(),Snackbar.LENGTH_LONG).show();return;}
  changed=false;Snackbar.make(ed,"Disimpan",Snackbar.LENGTH_SHORT).show();}
 void other(){String n=file.getName();int i=n.lastIndexOf('.');String x=i>0?n.substring(i+1).toLowerCase(Locale.ROOT):"";
  String m=MimeTypeMap.getSingleton().getMimeTypeFromExtension(x);
  Uri u=FileProvider.getUriForFile(this,getPackageName()+".fp",file);
  try{startActivity(android.content.Intent.createChooser(new android.content.Intent(android.content.Intent.ACTION_VIEW)
   .setDataAndType(u,m==null?"text/plain":m).addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION),"Buka dengan"));}
  catch(Exception e){Toast.makeText(this,"Tidak bisa membuka",Toast.LENGTH_SHORT).show();}}
}
