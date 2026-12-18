package id.arsip;
import android.animation.ValueAnimator;import android.app.Application;import android.content.SharedPreferences;import android.provider.Settings;
import androidx.appcompat.app.AppCompatDelegate;

public class App extends Application{
 @Override public void onCreate(){super.onCreate();
  SharedPreferences p=getSharedPreferences("s",0);int th=p.getInt("theme",0);
  AppCompatDelegate.setDefaultNightMode(th==1?AppCompatDelegate.MODE_NIGHT_NO:th==2?AppCompatDelegate.MODE_NIGHT_YES:AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
  try{float sc=Settings.Global.getFloat(getContentResolver(),"animator_duration_scale",1f);
   if(sc==0f)ValueAnimator.class.getMethod("setDurationScale",float.class).invoke(null,1f);}catch(Throwable e){}}
}
