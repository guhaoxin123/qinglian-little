package io.ql.little.core;
import io.ql.little.sub.Json;
import java.net.URI;
import java.util.*;
/** Little releases only. The dedicated Little repository is primary; the shared repository stays a migration channel. */
public final class UpdatePolicy {
 public static final String REPO="https://github.com/guhaoxin123/qinglian-little",LEGACY_REPO="https://github.com/guhaoxin123/qinglian";
 public static final String[] REPOS={REPO,LEGACY_REPO};
 public static final String API="https://api.github.com/repos/guhaoxin123/qinglian-little/releases",LEGACY_API="https://api.github.com/repos/guhaoxin123/qinglian/releases";
 public static final String[] APIS={API,LEGACY_API};
 /** Mirror prefixes change transport only; bytes must still match the GitHub digest and the original signer. */
 public static final String MIRROR_1="https://ghfast.top/",MIRROR_2="https://gh-proxy.com/",MIRROR_API="https://cdn.gh-proxy.com/";
 public static final String[] MIRRORS={MIRROR_1,MIRROR_2};
 public static final long MAX_APK=15000000L,INTERVAL=86400000L;
 public static final int PAGE_SIZE=20,MAX_PAGES=10,MAX_JSON=1048576;
 private UpdatePolicy(){}
 public static String normalize(String v){if(v==null||!v.matches("(0|[1-9][0-9]{0,5})(\\.(0|[1-9][0-9]{0,5})){1,3}"))throw new IllegalArgumentException("Invalid Little version");return v;}
 public static int compare(String a,String b){String[] x=normalize(a).split("\\."),y=normalize(b).split("\\.");for(int i=0;i<Math.max(x.length,y.length);i++){int l=i<x.length?Integer.parseInt(x[i]):0,r=i<y.length?Integer.parseInt(y[i]):0;if(l!=r)return l<r?-1:1;}return 0;}
 public static String page(int p){return page(0,p);}
 public static String page(int repo,int p){if(repo<0||repo>=APIS.length||p<1||p>MAX_PAGES)throw new IllegalArgumentException();return APIS[repo]+"?per_page="+PAGE_SIZE+"&page="+p;}
 public static boolean apiUrl(String url){for(int repo=0;repo<APIS.length;repo++)for(int i=1;i<=MAX_PAGES;i++){String u=page(repo,i);if(u.equals(url)||(MIRROR_API+u).equals(url))return true;}return false;}
 public static boolean due(boolean enabled,long last,long now){return enabled&&(last<=0||now<last||now-last>=INTERVAL);}
 public static boolean downloadHost(String url){try{URI u=new URI(url);return "https".equals(u.getScheme())&&u.getUserInfo()==null&&u.getFragment()==null&&(u.getPort()==-1||u.getPort()==443)&&Arrays.asList("github.com","release-assets.githubusercontent.com","objects.githubusercontent.com").contains(u.getHost());}catch(Exception e){return false;}}
 /** Direct GitHub first, then mirrors: a blocked or slow CDN must not stop a verified update. */
 public static String[] assetSources(String canonical){if(!downloadHost(canonical))throw new IllegalArgumentException("Invalid Little asset origin");String[] out=new String[MIRRORS.length+1];out[0]=canonical;for(int i=0;i<MIRRORS.length;i++)out[i+1]=MIRRORS[i]+canonical;return out;}
 public static boolean assetUrl(String url,String canonical){
  if(url==null||canonical==null)return false;
  // The first hop must be exactly the canonical asset or a mirror prefix of it; nothing else is a source.
  if(url.equals(canonical))return downloadHost(canonical);
  for(String mirror:MIRRORS)if((mirror+canonical).equals(url))return true;return false;}
 public static String hex(byte[] b){return Data.hex(b);}
 public static final class Release {
  public final String version,url,digest,notes;public final long size;
  public Release(String tag,String asset,String url,String digest,long size,String notes){
   if(tag==null||!tag.startsWith("little-v"))throw new IllegalArgumentException("Not Little");version=normalize(tag.substring(8));String name="qinglian-little_"+version+"-arm64.apk";
   if(!name.equals(asset))throw new IllegalArgumentException("Wrong Little asset");
   boolean known=false;for(String repo:REPOS)if((repo+"/releases/download/"+tag+"/"+name).equals(url))known=true;
   if(!known)throw new IllegalArgumentException("Wrong Little asset");
   if(digest==null||!digest.matches("sha256:[a-fA-F0-9]{64}")||size<=0||size>MAX_APK)throw new IllegalArgumentException("Invalid asset integrity metadata");
   this.url=url;this.digest=digest.substring(7).toLowerCase(Locale.ROOT);this.size=size;this.notes=notes==null?"":notes.substring(0,Math.min(6000,notes.length()));
  }
 }
 public static final class Page {public final Release newest;public final int count;Page(Release r,int n){newest=r;count=n;}}
 private static String string(Object v){return v instanceof String?(String)v:"";}
 public static Page parsePage(String json){
  if(json==null||json.length()>MAX_JSON)throw new IllegalArgumentException("Large response");Object v=Json.parse(json);if(!(v instanceof List))throw new IllegalArgumentException("Expected list");List<?> list=(List<?>)v;if(list.size()>PAGE_SIZE)throw new IllegalArgumentException("Large page");Release best=null;
  for(Object item:list){if(!(item instanceof Map))throw new IllegalArgumentException("Invalid release");Map<?,?> r=(Map<?,?>)item;String tag=string(r.get("tag_name"));if(!tag.startsWith("little-v")||!Boolean.FALSE.equals(r.get("draft")))continue;
   // Little deliberately uses prereleases; the full-app channel remains excluded.
   if(!(r.get("prerelease") instanceof Boolean))throw new IllegalArgumentException("Missing flags");String version=normalize(tag.substring(8)),name="qinglian-little_"+version+"-arm64.apk";Object assets=r.get("assets");if(!(assets instanceof List))throw new IllegalArgumentException("Missing assets");Release candidate=null;
   for(Object raw:(List<?>)assets){if(!(raw instanceof Map))throw new IllegalArgumentException("Invalid asset");Map<?,?> a=(Map<?,?>)raw;if(!name.equals(a.get("name")))continue;if(candidate!=null||!"uploaded".equals(a.get("state")))throw new IllegalArgumentException("Duplicate/incomplete asset");Object size=a.get("size");if(!(size instanceof Long))throw new IllegalArgumentException("Noninteger size");candidate=new Release(tag,name,string(a.get("browser_download_url")),string(a.get("digest")),(Long)size,string(r.get("body")));}
   if(candidate==null)throw new IllegalArgumentException("Little APK unavailable");if(best==null||compare(candidate.version,best.version)>0)best=candidate;
  }return new Page(best,list.size());
 }
}
