import io.ql.little.core.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Synthetic only: injected connections never open a socket and no mirror is contacted. */
public final class Update16Test {
 static int checks;interface Test{void run()throws Exception;}static void ok(boolean b,String s){checks++;if(!b)throw new AssertionError(s);}static void reject(Test r)throws Exception{boolean fail=false;try{r.run();}catch(Exception e){fail=true;}ok(fail,"must reject");}
 static final byte[] APK="synthetic-apk-16".getBytes(StandardCharsets.UTF_8);static final String DIGEST="sha256:"+Data.hex(Data.digest(APK));
 static String url(String repo,String v){return repo+"/releases/download/little-v"+v+"/qinglian-little_"+v+"-arm64.apk";}
 static Map<String,Object> asset(String repo,String v){return Data.obj("name","qinglian-little_"+v+"-arm64.apk","state","uploaded","size",(long)APK.length,"digest",DIGEST,"browser_download_url",url(repo,v));}
 static Map<String,Object> release(String repo,String v){return Data.obj("tag_name","little-v"+v,"draft",false,"prerelease",true,"body","synthetic release","assets",Arrays.asList(asset(repo,v)));}
 static String page(Object... releases){return Data.json(Arrays.asList(releases));}
 static class Fake extends HttpURLConnection {
  final byte[] bytes;final int code;Map<String,String> headers=new HashMap<>();
  Fake(URL u,byte[] b,int c){super(u);bytes=b;code=c;}
  Fake(URL u,String s,int c){this(u,s.getBytes(StandardCharsets.UTF_8),c);}
  public void connect(){}public boolean usingProxy(){return false;}public void disconnect(){}
  public int getResponseCode(){return code;}public long getContentLengthLong(){return -1;}public String getHeaderField(String k){return headers.get(k);}
  public InputStream getInputStream()throws IOException{if(code!=200)throw new IOException("no body");return new ByteArrayInputStream(bytes);}
 }
 static class Mock implements UpdateRequest.Factory {final List<URL> urls=new ArrayList<>();final java.util.function.Function<URL,Fake> responder;Mock(java.util.function.Function<URL,Fake> f){responder=f;}public HttpURLConnection open(URL u){urls.add(u);return responder.apply(u);}}
 static void policy()throws Exception {
  String direct=url(UpdatePolicy.REPO,"1.6");
  String[] sources=UpdatePolicy.assetSources(direct);
  ok(sources.length==UpdatePolicy.MIRRORS.length+1,"source count");
  ok(sources[0].equals(direct),"direct first");
  for(int i=0;i<UpdatePolicy.MIRRORS.length;i++)ok(sources[i+1].equals(UpdatePolicy.MIRRORS[i]+direct),"mirror order "+i);
  ok(UpdatePolicy.assetUrl(direct,direct),"direct allowed");
  for(String m:UpdatePolicy.MIRRORS)ok(UpdatePolicy.assetUrl(m+direct,direct),"mirror allowed");
  for(String bad:new String[]{"http://ghfast.top/"+direct,"https://ghfast.top.evil.invalid/"+direct,"https://evil.invalid/"+direct,direct+"?x=1","https://ghfast.top/"+url(UpdatePolicy.LEGACY_REPO,"1.6")})ok(!UpdatePolicy.assetUrl(bad,direct),"reject foreign source");
  reject(()->UpdatePolicy.assetSources("https://evil.invalid/x.apk"));
  ok(UpdatePolicy.apiUrl(UpdatePolicy.page(0,1)),"primary api page");
  ok(UpdatePolicy.apiUrl(UpdatePolicy.page(1,1)),"legacy api page");
  ok(UpdatePolicy.apiUrl(UpdatePolicy.MIRROR_API+UpdatePolicy.page(0,2)),"mirrored api page");
  ok(!UpdatePolicy.apiUrl(UpdatePolicy.MIRROR_API+"https://evil.invalid/p"),"mirror of foreign api rejected");
  ok(UpdatePolicy.API.startsWith("https://api.github.com/repos/guhaoxin123/qinglian-little/"),"dedicated repository is primary");
  ok(UpdatePolicy.APIS[1].equals(UpdatePolicy.LEGACY_API),"legacy channel kept as fallback");
  ok(UpdatePolicy.REPOS[1].equals("https://github.com/guhaoxin123/qinglian"),"legacy repo reference");
  UpdatePolicy.Release modern=new UpdatePolicy.Release("little-v1.6","qinglian-little_1.6-arm64.apk",direct,DIGEST,APK.length,"");
  ok(modern.version.equals("1.6")&&modern.size==APK.length,"primary release accepted");
  ok(new UpdatePolicy.Release("little-v1.6","qinglian-little_1.6-arm64.apk",url(UpdatePolicy.LEGACY_REPO,"1.6"),DIGEST,APK.length,"").version.equals("1.6"),"legacy release accepted");
  for(String bad:new String[]{"https://github.com/evil/x/releases/download/little-v1.6/qinglian-little_1.6-arm64.apk","http://github.com/guhaoxin123/qinglian-little/releases/download/little-v1.6/qinglian-little_1.6-arm64.apk","https://github.com/guhaoxin123/qinglian-little/releases/download/little-v1.5/qinglian-little_1.6-arm64.apk"})reject(()->new UpdatePolicy.Release("little-v1.6","qinglian-little_1.6-arm64.apk",bad,DIGEST,APK.length,""));
 }
 static void metadataFallback()throws Exception {
  Mock modern=new Mock(u->new Fake(u,page(release(UpdatePolicy.REPO,"1.6")),200));
  UpdatePolicy.Release r=new UpdateRequest(modern).latest();
  ok(r.version.equals("1.6")&&modern.urls.size()==1,"primary wins with a single request");
  ok(modern.urls.get(0).toString().equals(UpdatePolicy.page(0,1)),"primary scanned first");
  Mock degraded=new Mock(u->u.toString().equals(UpdatePolicy.page(0,1))?new Fake(u,"{\"message\":\"Not Found\"}",404):new Fake(u,page(release(UpdatePolicy.LEGACY_REPO,"1.6")),200));
  UpdatePolicy.Release legacy=new UpdateRequest(degraded).latest();
  ok(legacy.version.equals("1.6")&&legacy.url.startsWith(UpdatePolicy.LEGACY_REPO),"404 on the primary defers to the migration bridge");
  ok(degraded.urls.size()==2,"exactly two metadata requests");
  for(int code:new int[]{403,429,500,503}){Mock broken=new Mock(u->new Fake(u,"x",code));
  reject(()->new UpdateRequest(broken).latest());
  ok(broken.urls.size()==1&&broken.urls.get(0).toString().equals(UpdatePolicy.page(0,1)),"outage is not laundered through the legacy repository");}
  Mock absent=new Mock(u->new Fake(u,"{\"message\":\"Not Found\"}",404));
  reject(()->new UpdateRequest(absent).latest());ok(absent.urls.size()==UpdatePolicy.APIS.length,"both channels absent = failure");
  Mock empty=new Mock(u->new Fake(u,"[]",200));reject(()->new UpdateRequest(empty).latest());ok(empty.urls.size()==2,"empty primary list defers to the bridge once");
   }
 static void downloadFallback()throws Exception {
  Path base=Paths.get(System.getProperty("mirror.testdir","."));Files.createDirectories(base);Path dir=Files.createTempDirectory(base,"little-mirror-16-");Path partial=dir.resolve("payload.part.apk");
  String direct=url(UpdatePolicy.REPO,"1.6");
  UpdatePolicy.Release target=new UpdatePolicy.Release("little-v1.6","qinglian-little_1.6-arm64.apk",direct,DIGEST,APK.length,"");
  byte[] corrupt="corrupted-bytes".getBytes(StandardCharsets.UTF_8);
  Mock m=new Mock(u->u.toString().equals(direct)?new Fake(u,corrupt,200):new Fake(u,APK,200));
  new UpdateRequest(m).download(target,partial.toFile(),null);
  ok(Arrays.equals(Files.readAllBytes(partial),APK),"mirror bytes adopted after a corrupt direct source");
  ok(m.urls.size()==2&&m.urls.get(0).toString().equals(direct)&&m.urls.get(1).toString().equals(UpdatePolicy.MIRRORS[0]+direct),"direct then first mirror");
  Mock http=new Mock(u->u.toString().equals(direct)?new Fake(u,"x",502):new Fake(u,APK,200));
  new UpdateRequest(http).download(target,partial.toFile(),null);
  ok(Arrays.equals(Files.readAllBytes(partial),APK),"HTTP failure falls through to a mirror");
  Mock dead=new Mock(u->new Fake(u,"x",503));
  reject(()->new UpdateRequest(dead).download(target,partial.toFile(),null));
  ok(dead.urls.size()==UpdatePolicy.MIRRORS.length+1,"every source attempted once");
  Mock truncated=new Mock(u->new Fake(u,Arrays.copyOf(APK,4),200));
  reject(()->new UpdateRequest(truncated).download(target,partial.toFile(),null));
  UpdatePolicy.Release legacyRelease=new UpdatePolicy.Release("little-v1.6","qinglian-little_1.6-arm64.apk",url(UpdatePolicy.LEGACY_REPO,"1.6"),DIGEST,APK.length,"");
  Mock legacy=new Mock(u->u.toString().equals(legacyRelease.url)?new Fake(u,"x",404):new Fake(u,APK,200));
  new UpdateRequest(legacy).download(legacyRelease,partial.toFile(),null);
  ok(Arrays.equals(Files.readAllBytes(partial),APK),"legacy asset also gains the mirror fallback");
  Files.deleteIfExists(partial);Files.deleteIfExists(dir);
 }
 public static void main(String[] a)throws Exception{if(a.length>0)System.setProperty("mirror.testdir",a[0]);policy();metadataFallback();downloadFallback();System.out.println("Update16Test: "+checks+" checks passed; synthetic mirror transport only, no sockets, no install, no VPN");}
}
