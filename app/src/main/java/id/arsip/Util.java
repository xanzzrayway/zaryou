package id.arsip;
import android.content.Context;import android.content.res.ColorStateList;import android.graphics.drawable.*;
import com.google.android.material.color.MaterialColors;

final class Util{
 static int dp(Context c,float v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
 static int color(Context c,int attr){return MaterialColors.getColor(c,attr,0xFF888888);}
 /** Bentuk item daftar: atas melengkung besar, tengah melengkung kecil, bawah melengkung besar. */
 static Drawable seg(Context c,int fill,int pos,int n){
  float B=dp(c,20),S=dp(c,4),t=pos==0?B:S,b=pos==n-1?B:S;float[] r={t,t,t,t,b,b,b,b};
  GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadii(r);
  GradientDrawable m=new GradientDrawable();m.setColor(0xFF000000);m.setCornerRadii(r);
  int on=color(c,com.google.android.material.R.attr.colorOnSurface);
  return new RippleDrawable(ColorStateList.valueOf((on&0xFFFFFF)|0x1F000000),g,m);}
 static String size(long n){if(n<1024)return n+" B";if(n<1<<20)return n/1024+" KB";if(n<1<<30)return String.format("%.1f MB",n/1048576.0);return String.format("%.2f GB",n/1073741824.0);}
}
