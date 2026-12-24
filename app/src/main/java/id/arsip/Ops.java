package id.arsip;
import java.io.*;import java.util.*;
import org.apache.commons.compress.archivers.*;import org.apache.commons.compress.archivers.zip.*;
import org.apache.commons.compress.archivers.sevenz.*;import org.apache.commons.compress.archivers.tar.*;
import org.apache.commons.compress.compressors.gzip.*;import org.apache.commons.compress.compressors.bzip2.*;import org.apache.commons.compress.compressors.xz.*;

class Ops{
 static int BUF=65536;static boolean fast;
 static void pipe(InputStream i,OutputStream o)throws IOException{byte[] b=new byte[BUF];int n;while((n=i.read(b))>0)o.write(b,0,n);}
 static File unique(File d,String n){File f=new File(d,n);for(int i=1;f.exists();i++)f=new File(d,"("+i+") "+n);return f;}
 static boolean link(File f){return java.nio.file.Files.isSymbolicLink(f.toPath());}
 static void delete(File f)throws IOException{File[] a=link(f)?null:f.listFiles();if(a!=null)for(File c:a)delete(c);if(!f.delete())throw new IOException("Tidak bisa menghapus "+f.getName());}
 static void copy(File f,File dir,boolean move)throws IOException{
  if((dir.getCanonicalPath()+"/").startsWith(f.getCanonicalPath()+"/"))throw new IOException("Tidak bisa menempel ke dalam folder itu sendiri");
  if(move&&f.getParentFile().equals(dir))return;
  File t=unique(dir,f.getName());if(move&&f.renameTo(t))return;
  clone(f,t);if(move)delete(f);}
 static void clone(File f,File t)throws IOException{
  if(f.isDirectory()){if(!t.mkdirs())throw new IOException("Gagal membuat folder");File[] a=f.listFiles();if(a==null)throw new IOException("Folder tidak terbaca");for(File c:a)clone(c,new File(t,c.getName()));}
  else try(InputStream i=new FileInputStream(f);OutputStream o=new FileOutputStream(t)){pipe(i,o);}}

 // to==null hanya membaca daftar isi
 static void out(File to,String name,boolean isDir,InputStream in,List<String> names)throws IOException{
  names.add(name);if(to==null)return;
  File f=new File(to,name);String base=to.getCanonicalPath();
  if(!f.getCanonicalPath().startsWith(base+"/")){if(f.getCanonicalPath().equals(base))return;throw new IOException("Path berbahaya di arsip: "+name);}
  if(isDir){f.mkdirs();return;}
  File p=f.getParentFile();p.mkdirs();f=unique(p,f.getName());
  try(OutputStream o=new FileOutputStream(f)){pipe(in,o);}}
 static boolean tryPw(File a,String pw)throws IOException{
  try(SevenZFile z=pw.length()>0?new SevenZFile(a,pw.getBytes("UTF-16LE")):new SevenZFile(a)){
   SevenZArchiveEntry best=null;for(SevenZArchiveEntry e:z.getEntries())if(!e.isDirectory()&&(best==null||e.getSize()<best.getSize()))best=e;
   if(best==null)return true;
   try(InputStream in=z.getInputStream(best)){byte[] b=new byte[65536];while(in.read(b)>0){}}
   return true;
  }catch(org.apache.commons.compress.PasswordRequiredException ex){return false;}
  catch(IOException ex){return false;}}
 static boolean tryPwZip(File a,String pw){
  try{net.lingala.zip4j.ZipFile zf=new net.lingala.zip4j.ZipFile(a);
   if(!zf.isEncrypted())return pw.length()==0;
   zf.setPassword(pw.toCharArray());
   net.lingala.zip4j.model.FileHeader best=null;
   for(net.lingala.zip4j.model.FileHeader h:zf.getFileHeaders())if(!h.isDirectory()&&(best==null||h.getUncompressedSize()<best.getUncompressedSize()))best=h;
   if(best==null)return true;
   try(InputStream i=zf.getInputStream(best)){byte[] b=new byte[65536];while(i.read(b)>0){}}
   return true;
  }catch(Exception e){return false;}}
 static boolean tryAnyPw(File f,String pw){String n=f.getName().toLowerCase(Locale.ROOT);
  try{if(n.endsWith(".7z"))return tryPw(f,pw);if(n.matches(".*\\.(zip|apk|jar)"))return tryPwZip(f,pw);}catch(Exception e){}
  return false;}
 static void compressZipPw(List<File> src,File dest,String pw)throws Exception{
  Map<String,File> m=new LinkedHashMap<String,File>();for(File f:src)collect(f,f.getName(),m);boolean ok=false;
  try{net.lingala.zip4j.ZipFile zf=new net.lingala.zip4j.ZipFile(dest,pw.toCharArray());
   for(Map.Entry<String,File> e:m.entrySet()){File f=e.getValue();if(!f.isFile())continue;
    net.lingala.zip4j.model.ZipParameters p=new net.lingala.zip4j.model.ZipParameters();
    p.setEncryptFiles(true);p.setEncryptionMethod(net.lingala.zip4j.model.enums.EncryptionMethod.AES);
    p.setAesKeyStrength(net.lingala.zip4j.model.enums.AesKeyStrength.KEY_STRENGTH_256);
    p.setFileNameInZip(e.getKey());zf.addFile(f,p);}
   ok=true;}finally{if(!ok)dest.delete();}}
 static void extract(File a,File to,String pw,List<String> names)throws Exception{
  String n=a.getName().toLowerCase(Locale.ROOT);if(to!=null)to.mkdirs();
  if(n.matches(".*\\.(zip|apk|jar)")){net.lingala.zip4j.ZipFile zf=new net.lingala.zip4j.ZipFile(a);boolean enc=zf.isEncrypted();
   if(enc){if(pw.length()==0)throw new org.apache.commons.compress.PasswordRequiredException(a.getPath());zf.setPassword(pw.toCharArray());}
   try{for(net.lingala.zip4j.model.FileHeader h:zf.getFileHeaders()){String nm=h.getFileName();
    if(h.isDirectory())out(to,nm,true,null,names);else if(to==null)names.add(nm);else try(InputStream i=zf.getInputStream(h)){out(to,nm,false,i,names);}}
   }catch(net.lingala.zip4j.exception.ZipException ze){if(enc)throw new IOException("Sandi salah atau arsip rusak",ze);throw ze;}}
  else if(n.endsWith(".7z")){try(final SevenZFile z=pw.length()>0?new SevenZFile(a,pw.getBytes("UTF-16LE")):new SevenZFile(a)){SevenZArchiveEntry e;
     while((e=z.getNextEntry())!=null)out(to,e.getName(),e.isDirectory(),new InputStream(){
      public int read()throws IOException{return z.read();}public int read(byte[] b,int o,int l)throws IOException{return z.read(b,o,l);}},names);}}
  else{InputStream in=new BufferedInputStream(new FileInputStream(a));
    try{if(n.endsWith("gz"))in=new GzipCompressorInputStream(in,true);else if(n.endsWith(".bz2"))in=new BZip2CompressorInputStream(in,true);else if(n.endsWith(".xz"))in=new XZCompressorInputStream(in,true);
     if(n.matches(".*(\\.tar|\\.tgz|\\.tar\\.(gz|bz2|xz))")){TarArchiveInputStream t=new TarArchiveInputStream(in);TarArchiveEntry e;
      while((e=t.getNextTarEntry())!=null){if(e.isSymbolicLink()||e.isLink())continue;out(to,e.getName(),e.isDirectory(),t,names);}}
     else out(to,a.getName().substring(0,a.getName().lastIndexOf('.')),false,in,names);
    }finally{in.close();}}}

 static void collect(File f,String name,Map<String,File> m){if(link(f))return;
  if(f.isDirectory()){m.put(name+"/",f);File[] a=f.listFiles();if(a!=null)for(File c:a)collect(c,name+"/"+c.getName(),m);}else m.put(name,f);}
 static void single(List<File> src,File dest,String fmt)throws Exception{
  if(src.size()!=1||!src.get(0).isFile())throw new IOException("Format "+fmt+" hanya untuk satu file");
  boolean ok=false;
  try{OutputStream o=new BufferedOutputStream(new FileOutputStream(dest));OutputStream cs;
   if(fmt.equals("GZ")){GzipParameters gp=new GzipParameters();if(fast)gp.setCompressionLevel(1);cs=new GzipCompressorOutputStream(o,gp);}
   else if(fmt.equals("BZ2"))cs=new BZip2CompressorOutputStream(o);else cs=fast?new XZCompressorOutputStream(o,1):new XZCompressorOutputStream(o);
   try(InputStream i=new FileInputStream(src.get(0))){pipe(i,cs);}finally{cs.close();}
   ok=true;}finally{if(!ok)dest.delete();}}
 static void compress(List<File> src,File dest,String fmt)throws Exception{
  if(fmt.equals("GZ")||fmt.equals("BZ2")||fmt.equals("XZ")){single(src,dest,fmt);return;}
  final boolean zp=fmt.equals("ZIP")||fmt.equals("JAR");
  Map<String,File> m=new LinkedHashMap<String,File>();for(File f:src)collect(f,f.getName(),m);boolean ok=false;
  try{
   if(fmt.equals("7Z")){try(SevenZOutputFile z=new SevenZOutputFile(dest)){if(fast)z.setContentMethods(Arrays.asList(new SevenZMethodConfiguration(SevenZMethod.LZMA2,new org.tukaani.xz.LZMA2Options(1))));for(Map.Entry<String,File> e:m.entrySet()){
      File f=e.getValue();z.putArchiveEntry(z.createArchiveEntry(f,e.getKey().replaceAll("/$","")));
      if(f.isFile())try(InputStream i=new FileInputStream(f)){byte[] b=new byte[BUF];int k;while((k=i.read(b))>0)z.write(b,0,k);}z.closeArchiveEntry();}}}
   else{OutputStream o=new BufferedOutputStream(new FileOutputStream(dest));
    ArchiveOutputStream z;
    if(zp){ZipArchiveOutputStream zz=new ZipArchiveOutputStream(o);if(fast)zz.setLevel(1);z=zz;}
    else{OutputStream cs;if(fmt.endsWith("GZ")){GzipParameters gp=new GzipParameters();if(fast)gp.setCompressionLevel(1);cs=new GzipCompressorOutputStream(o,gp);}else if(fmt.endsWith("BZ2"))cs=new BZip2CompressorOutputStream(o);else if(fmt.endsWith("XZ"))cs=fast?new XZCompressorOutputStream(o,1):new XZCompressorOutputStream(o);else cs=o;
     TarArchiveOutputStream t=new TarArchiveOutputStream(cs,"UTF-8");
     t.setLongFileMode(TarArchiveOutputStream.LONGFILE_POSIX);t.setBigNumberMode(TarArchiveOutputStream.BIGNUMBER_POSIX);z=t;}
    try{for(Map.Entry<String,File> e:m.entrySet()){File f=e.getValue();
      ArchiveEntry en=zp?new ZipArchiveEntry(f,e.getKey()):new TarArchiveEntry(f,e.getKey());
      z.putArchiveEntry(en);if(f.isFile())try(InputStream i=new FileInputStream(f)){pipe(i,z);}z.closeArchiveEntry();}
    }finally{z.close();}}
   ok=true;}finally{if(!ok)dest.delete();}}
}
