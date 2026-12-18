package id.arsip;
import android.os.Bundle;import androidx.appcompat.app.AppCompatActivity;import com.google.android.material.color.DynamicColors;

public abstract class BaseActivity extends AppCompatActivity{
 boolean dynAtCreate;
 @Override protected void onCreate(Bundle b){
  dynAtCreate=getSharedPreferences("s",0).getBoolean("dyn",true);
  if(dynAtCreate)DynamicColors.applyToActivityIfAvailable(this);
  super.onCreate(b);}
}
