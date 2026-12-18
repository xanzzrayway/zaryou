package id.arsip;
import android.content.SharedPreferences;import android.os.Bundle;import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.color.DynamicColors;import com.google.android.material.color.DynamicColorsOptions;

public abstract class BaseActivity extends AppCompatActivity{
 boolean dynAtCreate,customOnAtCreate;int customColorAtCreate;
 @Override protected void onCreate(Bundle b){
  SharedPreferences pf=getSharedPreferences("s",0);
  dynAtCreate=pf.getBoolean("dyn",true);customOnAtCreate=pf.getBoolean("customColorOn",false);customColorAtCreate=pf.getInt("customColor",0xFF6750A4);
  if(customOnAtCreate){DynamicColorsOptions o=new DynamicColorsOptions.Builder().setContentBasedSource(customColorAtCreate).build();DynamicColors.applyToActivityIfAvailable(this,o);}
  else if(dynAtCreate)DynamicColors.applyToActivityIfAvailable(this);
  super.onCreate(b);}
 boolean themeChanged(){SharedPreferences pf=getSharedPreferences("s",0);
  return pf.getBoolean("dyn",true)!=dynAtCreate||pf.getBoolean("customColorOn",false)!=customOnAtCreate||pf.getInt("customColor",0xFF6750A4)!=customColorAtCreate;}
}
