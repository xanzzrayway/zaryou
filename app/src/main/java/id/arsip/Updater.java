package id.arsip;
import org.json.JSONArray;import org.json.JSONObject;
import java.io.*;import java.net.HttpURLConnection;import java.net.URL;import java.util.regex.*;

/** Cek rilis terbaru di GitHub Releases dan ambil link APK-nya. */
class Updater{
 static class Info{int code;String url,notes;}
 static Info check(String owner,String repo)throws Exception{
  URL u=new URL("https://api.github.com/repos/"+owner+"/"+repo+"/releases/latest");
  HttpURLConnection c=(HttpURLConnection)u.openConnection();
  c.setRequestProperty("Accept","application/vnd.github+json");c.setRequestProperty("User-Agent","ZCManager-App");
  c.setConnectTimeout(8000);c.setReadTimeout(8000);
  int rc=c.getResponseCode();if(rc!=200)throw new IOException("HTTP "+rc);
  ByteArrayOutputStream bo=new ByteArrayOutputStream();InputStream in=c.getInputStream();byte[] buf=new byte[4096];int n;
  while((n=in.read(buf))>0)bo.write(buf,0,n);in.close();
  JSONObject o=new JSONObject(bo.toString("UTF-8"));
  String body=o.optString("body","");
  Matcher m=Pattern.compile("VERSION:(\\d+)").matcher(body);
  Info r=new Info();r.code=m.find()?Integer.parseInt(m.group(1)):0;r.notes=body;
  JSONArray as=o.getJSONArray("assets");
  for(int i=0;i<as.length();i++){JSONObject a=as.getJSONObject(i);String name=a.optString("name","");
   if(name.toLowerCase(java.util.Locale.ROOT).endsWith(".apk")){r.url=a.getString("browser_download_url");break;}}
  return r;}
}
