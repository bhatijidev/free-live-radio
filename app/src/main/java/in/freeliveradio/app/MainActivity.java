package in.freeliveradio.app;
import android.app.*;import android.content.*;import android.graphics.*;import android.media.*;import android.media.audiofx.*;
import android.net.Uri;import android.os.*;import android.text.*;import android.view.*;import android.widget.*;
import org.json.*;import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;
public class MainActivity extends Activity{
 static class St{String name="",url="",tags="",country="",lang="",codec="",fav="",state="",city="";int bitrate,clicks;}
 List<St> all=new ArrayList<>(),view=new ArrayList<>();St cur;MediaPlayer mp;int vol=100;
 TextView now,meta,status;LinearLayout playerBox,rootBox;Button playBtn,favBtn;EditText search;ListView list;ArrayAdapter<String> ad;SeekBar volBar;
 SharedPreferences prefs;Set<String> favs;boolean favOnly=false;String country="IN",lang="all",stateSel="all",citySel="all";Spinner langSp,stateSp,citySp;List<String> langVals=new ArrayList<>(),stateVals=new ArrayList<>(),cityVals=new ArrayList<>();
 String[][] countries={{"IN","India"},{"hindi","Hindi Radio"},{"PK","Pakistan"},{"BD","Bangladesh"},{"NP","Nepal"},{"AE","UAE"},{"GB","UK"},{"US","USA"},{"world","World Top"},{"soma","SomaFM"}};
 ExecutorService ex=Executors.newSingleThreadExecutor();Handler h=new Handler(Looper.getMainLooper());Runnable searchRun=()->apply();
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 TextView tv(String s,int sp,int col,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(col);if(b)t.setTypeface(Typeface.DEFAULT_BOLD);return t;}
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(13);b.setMinWidth(0);b.setMinimumWidth(0);b.setSingleLine(true);b.setPadding(dp(6),0,dp(6),0);return b;}
 LinearLayout.LayoutParams wlp(int h){return new LinearLayout.LayoutParams(0,dp(h),1);}
 void setIcon(TextView v,String name,int color){int id=getResources().getIdentifier("ic_"+name,"drawable",getPackageName());if(id==0)return;android.graphics.drawable.Drawable d=getDrawable(id);if(d==null)return;d=d.mutate();d.setTint(color);int s=dp(18);d.setBounds(0,0,s,s);v.setCompoundDrawables(d,null,null,null);v.setCompoundDrawablePadding(dp(6));}
 protected void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("flr",MODE_PRIVATE);
  favs=new HashSet<>(prefs.getStringSet("favs",new HashSet<>()));vol=prefs.getInt("vol",100);country=prefs.getString("country",tzCountry());
  ScrollView sv=new ScrollView(this);LinearLayout root=new LinearLayout(this);rootBox=root;root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(12),dp(12),dp(12),dp(12));root.setBackgroundColor(0xFF0B1020);sv.addView(root);
  TextView title=tv("Free Live Radio  LIVE",20,0xFFFFFFFF,true);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);setIcon(title,"radio",0xFFFB7185);root.addView(title);
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
  Button themeBtn=btn("Theme");themeBtn.setOnClickListener(v->{int th=(prefs.getInt("theme",0)+1)%7;prefs.edit().putInt("theme",th).apply();applyTheme(th);themeBtn.setText("Theme");Toast.makeText(this,"Theme: "+themeName(th),Toast.LENGTH_SHORT).show();});Button tvb=btn("Live TV");setIcon(tvb,"tv",Color.WHITE);tvb.setOnClickListener(v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://bhatijidev.github.io/free-live-tv/"))));
  Button set=btn("Settings");setIcon(set,"gear",Color.WHITE);set.setOnClickListener(v->settings());
  Button fav=btn("Favorites");setIcon(fav,"star",0xFFFACC15);fav.setOnClickListener(v->{favOnly=!favOnly;apply();});
  LinearLayout.LayoutParams rlp=wlp(46);rlp.rightMargin=dp(6);tvb.setLayoutParams(rlp);LinearLayout.LayoutParams rlp2=wlp(46);rlp2.rightMargin=dp(6);fav.setLayoutParams(rlp2);LinearLayout.LayoutParams rlp3=wlp(46);rlp3.rightMargin=dp(6);set.setLayoutParams(rlp3);themeBtn.setLayoutParams(wlp(46));row.addView(tvb);row.addView(fav);row.addView(set);row.addView(themeBtn);root.addView(row);
  search=new EditText(this);search.setHint("Search stations… Hindi, Bollywood, news");search.setTextColor(Color.WHITE);search.setHintTextColor(0xFF94A3B8);search.setSingleLine(true);root.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
  Spinner sp=new Spinner(this);List<String> names=new ArrayList<>();int sel=0;for(int i=0;i<countries.length;i++){names.add(countries[i][1]);if(countries[i][0].equals(country))sel=i;}
  sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));sp.setSelection(sel);root.addView(sp,new LinearLayout.LayoutParams(-1,dp(48)));
  langSp=new Spinner(this);stateSp=new Spinner(this);citySp=new Spinner(this);root.addView(langSp,new LinearLayout.LayoutParams(-1,dp(48)));root.addView(stateSp,new LinearLayout.LayoutParams(-1,dp(48)));root.addView(citySp,new LinearLayout.LayoutParams(-1,dp(48)));
  langSp.setOnItemSelectedListener(selListener(0));stateSp.setOnItemSelectedListener(selListener(1));citySp.setOnItemSelectedListener(selListener(2));
  sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?>p,View v,int i,long id){String c=countries[i][0];if(!c.equals(country)||all.isEmpty()){country=c;lang="all";stateSel="all";citySel="all";prefs.edit().putString("country",c).apply();load();}}public void onNothingSelected(AdapterView<?>p){}});
  LinearLayout player=new LinearLayout(this);playerBox=player;player.setOrientation(LinearLayout.VERTICAL);player.setPadding(dp(14),dp(14),dp(14),dp(14));player.setBackgroundColor(0xFF6B3F22);TextView dial=tv("FM 87.5  92  96  100  104  108 MHz",12,0xFF451A03,true);dial.setSingleLine(true);dial.setEllipsize(android.text.TextUtils.TruncateAt.END);dial.setBackgroundColor(0xFFFDE68A);dial.setPadding(dp(10),dp(10),dp(10),dp(10));dial.setGravity(Gravity.CENTER);player.addView(dial);TextView grill=tv("SPEAKER",16,0xFFFFEDD5,true);setIcon(grill,"vol",0xFFFFEDD5);grill.setGravity(Gravity.CENTER);player.addView(grill);
  now=tv("Select a station to play",19,0xFFFDE68A,true);now.setMaxLines(2);now.setEllipsize(android.text.TextUtils.TruncateAt.END);now.setBackgroundColor(0xFF111827);now.setPadding(dp(10),dp(10),dp(10),dp(10));meta=tv("",14,0xFFFFEDD5,false);status=tv("Loading…",14,0xFFE2E8F0,false);
  player.addView(now);player.addView(meta);
  LinearLayout ctr=new LinearLayout(this);ctr.setOrientation(LinearLayout.HORIZONTAL);ctr.setGravity(Gravity.CENTER);
  Button prev=btn("Prev"),next=btn("Next");setIcon(prev,"prev",Color.WHITE);setIcon(next,"next",Color.WHITE);playBtn=btn("Play");setIcon(playBtn,"play",Color.WHITE);favBtn=btn("Fav");favBtn.setContentDescription("Add to favorites");setIcon(favBtn,"star",0xFFFACC15);
  prev.setOnClickListener(v->step(-1));next.setOnClickListener(v->step(1));playBtn.setOnClickListener(v->toggle());favBtn.setOnClickListener(v->{if(cur!=null){if(favs.contains(cur.url))favs.remove(cur.url);else favs.add(cur.url);prefs.edit().putStringSet("favs",favs).apply();syncFav();apply();}});
  LinearLayout.LayoutParams c1=wlp(48);c1.rightMargin=dp(6);prev.setLayoutParams(c1);LinearLayout.LayoutParams c2=wlp(48);c2.rightMargin=dp(6);playBtn.setLayoutParams(c2);LinearLayout.LayoutParams c3=wlp(48);c3.rightMargin=dp(6);next.setLayoutParams(c3);favBtn.setLayoutParams(wlp(48));ctr.addView(prev);ctr.addView(playBtn);ctr.addView(next);ctr.addView(favBtn);player.addView(ctr);
  player.addView(tv("VOLUME knob — up to 200%",14,Color.WHITE,false));
  volBar=new SeekBar(this);volBar.setMax(200);volBar.setProgress(vol);player.addView(volBar);
  volBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){vol=p;prefs.edit().putInt("vol",p).apply();applyVol();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
  player.addView(status);root.addView(player);
  root.addView(tv("Stations — tap to play",18,Color.WHITE,true));
  list=new ListView(this);list.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(420)));ad=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,new ArrayList<>());list.setAdapter(ad);root.addView(list);
  list.setOnItemClickListener((p,v,i,id)->{if(i<view.size())play(view.get(i));});
  root.addView(tv("Only public free streams. We do not host or re-stream — audio comes directly from the station. Made in India",12,0xFF94A3B8,false));
  FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(0xFF0B1020);
  frame.addView(sv,new FrameLayout.LayoutParams(-1,-1));
  frame.addView(makeSplash(),new FrameLayout.LayoutParams(-1,-1));
  setContentView(frame);applyTheme(prefs.getInt("theme",0));
  search.addTextChangedListener(new TextWatcher(){public void afterTextChanged(Editable e){h.removeCallbacks(searchRun);h.postDelayed(searchRun,140);}public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){}});
  load();
 }


 View makeSplash(){
  LinearLayout s=new LinearLayout(this);s.setOrientation(LinearLayout.VERTICAL);s.setGravity(Gravity.CENTER);
  s.setPadding(dp(36),dp(36),dp(36),dp(36));
  android.graphics.drawable.GradientDrawable gd=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
    new int[]{0xFF070B18,0xFF1B1030,0xFF4A0E1E});
  s.setBackground(gd);
  ImageView logo=new ImageView(this);
  int lid=getResources().getIdentifier("ic_radio","drawable",getPackageName());
  if(lid!=0){android.graphics.drawable.Drawable d=getDrawable(lid).mutate();d.setTint(Color.WHITE);logo.setImageDrawable(d);}
  logo.setPadding(dp(22),dp(22),dp(22),dp(22));
  android.graphics.drawable.GradientDrawable lb=new android.graphics.drawable.GradientDrawable();lb.setColor(0xFFE11D48);lb.setCornerRadius(dp(26));logo.setBackground(lb);
  logo.setElevation(dp(12));
  s.addView(logo,new LinearLayout.LayoutParams(dp(96),dp(96)));
  logo.setScaleX(0.7f);logo.setScaleY(0.7f);logo.setAlpha(0f);
  logo.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(550).start();
  TextView name=tv("Free Live Radio",32,Color.WHITE,true);name.setGravity(Gravity.CENTER);name.setPadding(0,dp(22),0,0);s.addView(name);
  TextView live=tv("LIVE",12,Color.WHITE,true);setIcon(live,"dot",Color.WHITE);live.setGravity(Gravity.CENTER);
  android.graphics.drawable.GradientDrawable pill=new android.graphics.drawable.GradientDrawable();pill.setColor(0xFFE11D48);pill.setCornerRadius(dp(999));live.setBackground(pill);
  live.setPadding(dp(14),dp(5),dp(14),dp(5));
  LinearLayout.LayoutParams llp=new LinearLayout.LayoutParams(-2,-2);llp.topMargin=dp(12);s.addView(live,llp);
  TextView tag=tv("Radio stations from around the world",14,0xFF9AA4BD,false);
  tag.setGravity(Gravity.CENTER);tag.setPadding(0,dp(16),0,0);s.addView(tag);
  ProgressBar pb=new ProgressBar(this);
  pb.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(0xFFFB7185));
  LinearLayout.LayoutParams plp=new LinearLayout.LayoutParams(dp(44),dp(44));plp.topMargin=dp(30);s.addView(pb,plp);
  TextView loading=tv("Loading stations...",13,0xFF9AA4BD,false);
  loading.setGravity(Gravity.CENTER);loading.setPadding(0,dp(12),0,0);s.addView(loading);
  TextView foot=tv("Made in India",12,0xFF9AA4BD,false);
  foot.setGravity(Gravity.CENTER);foot.setPadding(0,dp(42),0,0);s.addView(foot);
  s.postDelayed(()->s.animate().alpha(0f).setDuration(420)
    .withEndAction(()->{if(s.getParent() instanceof ViewGroup)((ViewGroup)s.getParent()).removeView(s);})
    .start(),1500);
  return s;
 }
 String themeName(int th){return new String[]{"Classic Wood","Midnight Neon","Royal Gold","Ocean Blue","Sunset","Mint Retro","Black Chrome"}[th%7];}
 void applyTheme(int th){int[] pc={0xFF6B3F22,0xFF1E1B4B,0xFF713F12,0xFF164E63,0xFF831843,0xFF059669,0xFF111827};int[] rc={0xFF0B1020,0xFF020617,0xFF1C0A00,0xFF082F49,0xFF2A0A1A,0xFFECFDF5,0xFF000000};if(playerBox!=null)playerBox.setBackgroundColor(pc[th%7]);if(rootBox!=null)rootBox.setBackgroundColor(rc[th%7]);}
 String tzCountry(){String tz=TimeZone.getDefault().getID();if(tz.equals("Asia/Karachi"))return"PK";if(tz.equals("Asia/Dhaka"))return"BD";if(tz.equals("Asia/Kathmandu"))return"NP";if(tz.equals("Asia/Dubai"))return"AE";if(tz.equals("Europe/London"))return"GB";if(tz.startsWith("America/"))return"US";return"IN";}
 String http(String u)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();c.setRequestProperty("User-Agent","FreeLiveRadio/1.0");c.setConnectTimeout(15000);c.setReadTimeout(20000);BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"));StringBuilder s=new StringBuilder();String l;while((l=r.readLine())!=null)s.append(l);return s.toString();}
 void load(){status.setText("Loading stations…");ex.execute(()->{List<St> out=new ArrayList<>();
  try{if(country.equals("soma")){String[][] sm={{"Groove Salad","groovesalad"},{"Drone Zone","dronezone"},{"Lush","lush"},{"Secret Agent","secretagent"},{"Sonic Universe","sonicuniverse"},{"Metal Detector","metal"}};for(String[] x:sm){St s=new St();s.name="SomaFM "+x[0];s.url="https://ice1.somafm.com/"+x[1]+"-128-mp3";s.country="USA";s.lang="english";s.tags="music";s.bitrate=128;out.add(s);}}
  else{String base="https://de1.api.radio-browser.info/json/stations/";String u=country.equals("world")?base+"topclick/500?hidebroken=true":country.equals("hindi")?base+"bylanguageexact/hindi?order=clickcount&reverse=true&hidebroken=true&limit=1000":base+"bycountrycodeexact/"+country+"?order=clickcount&reverse=true&hidebroken=true&limit=1000";
   JSONArray j=new JSONArray(http(u));for(int i=0;i<j.length();i++){JSONObject o=j.getJSONObject(i);St s=new St();s.name=o.optString("name").trim();s.url=o.optString("url_resolved",o.optString("url"));s.tags=o.optString("tags");s.country=o.optString("country");s.lang=o.optString("language");s.codec=o.optString("codec");s.bitrate=o.optInt("bitrate");s.clicks=o.optInt("clickcount");s.state=o.optString("state").trim();placeOf(s);if(!s.url.isEmpty())out.add(s);}}
  }catch(Exception e){}
  h.post(()->{all=out;buildFilters();apply();status.setText(out.size()+" stations found. Tap to play.");
   if(prefs.getBoolean("autoplay",true)&&cur==null&&!out.isEmpty())play(out.get(new Random().nextInt(Math.min(40,out.size()))));});});}

 AdapterView.OnItemSelectedListener selListener(int kind){return new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?>p,View v,int i,long id){if(kind==0&&i<langVals.size())lang=langVals.get(i);if(kind==1&&i<stateVals.size())stateSel=stateVals.get(i);if(kind==2&&i<cityVals.size())citySel=cityVals.get(i);apply();}public void onNothingSelected(AdapterView<?>p){}};}
 List<String> langsOf(St s){List<String>o=new ArrayList<>();for(String x:s.lang.toLowerCase().split("[,/]")){x=x.trim();if(!x.isEmpty())o.add(x);}return o;}
 void fillSpinner(Spinner sp,List<String>vals,String label,int kind){Map<String,Integer>c=new TreeMap<>();for(St s:all){List<String>ks=kind==0?langsOf(s):Arrays.asList(kind==1?s.state:s.city);for(String k:ks)if(k!=null&&!k.isEmpty())c.put(k,c.getOrDefault(k,0)+1);}vals.clear();vals.add("all");List<String>names=new ArrayList<>();names.add(label+": All");List<Map.Entry<String,Integer>>e=new ArrayList<>(c.entrySet());Collections.sort(e,(a,b)->b.getValue()-a.getValue());for(Map.Entry<String,Integer>x:e){vals.add(x.getKey());names.add(label+": "+x.getKey()+" ("+x.getValue()+")");}sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));}
 void buildFilters(){fillSpinner(langSp,langVals,"Language",0);fillSpinner(stateSp,stateVals,"State",1);fillSpinner(citySp,cityVals,"City",2);lang="all";stateSel="all";citySel="all";}
 void placeOf(St s){String hay=(s.name+" "+s.tags+" "+s.state).toLowerCase();String[][]pl={{"Delhi","New Delhi"},{"Delhi","Delhi"},{"Maharashtra","Mumbai"},{"Maharashtra","Pune"},{"Maharashtra","Nagpur"},{"Madhya Pradesh","Indore"},{"Madhya Pradesh","Bhopal"},{"Madhya Pradesh","Jabalpur"},{"Madhya Pradesh","Gwalior"},{"Uttar Pradesh","Lucknow"},{"Uttar Pradesh","Kanpur"},{"Uttar Pradesh","Agra"},{"Uttar Pradesh","Varanasi"},{"Uttar Pradesh","Meerut"},{"Uttar Pradesh","Noida"},{"Uttar Pradesh","Ghaziabad"},{"Rajasthan","Jaipur"},{"Rajasthan","Jodhpur"},{"Rajasthan","Udaipur"},{"Rajasthan","Kota"},{"Gujarat","Ahmedabad"},{"Gujarat","Surat"},{"Gujarat","Vadodara"},{"Gujarat","Rajkot"},{"West Bengal","Kolkata"},{"Tamil Nadu","Chennai"},{"Tamil Nadu","Coimbatore"},{"Tamil Nadu","Madurai"},{"Karnataka","Bengaluru"},{"Karnataka","Bangalore"},{"Karnataka","Mysuru"},{"Kerala","Kochi"},{"Kerala","Thiruvananthapuram"},{"Telangana","Hyderabad"},{"Andhra Pradesh","Visakhapatnam"},{"Andhra Pradesh","Vijayawada"},{"Punjab","Ludhiana"},{"Punjab","Amritsar"},{"Punjab","Jalandhar"},{"Haryana","Gurugram"},{"Haryana","Faridabad"},{"Bihar","Patna"},{"Odisha","Bhubaneswar"},{"Assam","Guwahati"},{"Jharkhand","Ranchi"},{"Chhattisgarh","Raipur"},{"Uttarakhand","Dehradun"},{"Goa","Goa"},{"Chandigarh","Chandigarh"}};for(String[]x:pl)if(hay.contains(x[1].toLowerCase())){s.city=x[1];if(s.state.isEmpty())s.state=x[0];break;}}
 void apply(){String q=search==null?"":search.getText().toString().trim().toLowerCase();view=new ArrayList<>();
  for(St s:all){if(favOnly&&!favs.contains(s.url))continue;if(!lang.equals("all")&&!langsOf(s).contains(lang))continue;if(!stateSel.equals("all")&&!stateSel.equals(s.state))continue;if(!citySel.equals("all")&&!citySel.equals(s.city))continue;if(!q.isEmpty()&&!(s.name+" "+s.tags+" "+s.country+" "+s.lang).toLowerCase().contains(q))continue;view.add(s);}
  Collections.sort(view,(a,b)->b.clicks-a.clicks);List<String> rows=new ArrayList<>();
  for(St s:view.subList(0,Math.min(300,view.size())))rows.add((favs.contains(s.url)?"(Favourite) ":"")+s.name+"\n"+(s.city.isEmpty()?"":s.city+", ")+(s.state.isEmpty()?"":s.state+" · ")+s.country+(s.lang.isEmpty()?"":" · "+s.lang)+(s.bitrate>0?" · "+s.bitrate+" kbps":""));
  ad.clear();ad.addAll(rows);ad.notifyDataSetChanged();}
 void play(St s){cur=s;now.setText(s.name);meta.setText(s.country+" · "+s.lang+" · "+s.bitrate+" kbps");syncFav();status.setText("Loading…");
  ex.execute(()->{try{if(loud!=null){loud.release();loud=null;}if(mp!=null){mp.release();}mp=new MediaPlayer();mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());mp.setDataSource(s.url);mp.prepare();applyVol();mp.start();h.post(()->{playBtn.setText("Pause");setIcon(playBtn,"pause",Color.WHITE);status.setText("Playing");});}
  catch(Exception e){h.post(()->status.setText("This station is not playing right now — choose another."));}});}
 LoudnessEnhancer loud;
 void applyVol(){if(mp!=null){float v=Math.min(1f,vol/100f);mp.setVolume(v,v);try{if(vol>100){if(loud==null)loud=new LoudnessEnhancer(mp.getAudioSessionId());loud.setTargetGain((vol-100)*12);loud.setEnabled(true);}else if(loud!=null)loud.setEnabled(false);}catch(Exception e){}}}
 void toggle(){if(cur==null){if(!view.isEmpty())play(view.get(0));return;}if(mp==null){play(cur);return;}if(mp.isPlaying()){mp.pause();playBtn.setText("Play");setIcon(playBtn,"play",Color.WHITE);}else{mp.start();playBtn.setText("Pause");setIcon(playBtn,"pause",Color.WHITE);}}
 void step(int d){if(view.isEmpty())return;int i=cur==null?-1:view.indexOf(cur);play(view.get((i+d+view.size())%view.size()));}
 void syncFav(){favBtn.setText(cur!=null&&favs.contains(cur.url)?"Saved":"Fav");setIcon(favBtn,"star",0xFFFACC15);}
 void settings(){String[] items={"Audio: Normal","Audio: Voice Clear","Audio: Bass Boost","Audio: Extra Loud","Sleep 15 min","Sleep 30 min","Sleep Off","Auto-play random: "+(prefs.getBoolean("autoplay",true)?"ON":"OFF"),"Live TV"};
  new AlertDialog.Builder(this).setTitle("Settings — everything is here").setItems(items,(d,w)->{
   if(w<=3){vol=new int[]{100,120,110,180}[w];volBar.setProgress(vol);applyVol();}
   else if(w==4||w==5){int m=w==4?15:30;h.postDelayed(()->{if(mp!=null&&mp.isPlaying())mp.pause();},m*60000L);Toast.makeText(this,"Sleep "+m+" min",Toast.LENGTH_SHORT).show();}
   else if(w==7)prefs.edit().putBoolean("autoplay",!prefs.getBoolean("autoplay",true)).apply();
   else if(w==8)startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://bhatijidev.github.io/free-live-tv/")));
  }).setNegativeButton("Close",null).show();}
 boolean playingNow(){try{return mp!=null&&mp.isPlaying();}catch(Exception e){return false;}}
 boolean enterPip(){if(Build.VERSION.SDK_INT<26||!playingNow())return false;
  try{if(!getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE))return false;
  PictureInPictureParams.Builder b=new PictureInPictureParams.Builder().setAspectRatio(new android.util.Rational(16,9));
  if(Build.VERSION.SDK_INT>=31)b.setAutoEnterEnabled(true);
  return enterPictureInPictureMode(b.build());}catch(Exception e){return false;}}
 protected void onUserLeaveHint(){super.onUserLeaveHint();enterPip();}
 public void onBackPressed(){if(!enterPip())super.onBackPressed();}
 public void onPictureInPictureModeChanged(boolean inPip,android.content.res.Configuration c){
  super.onPictureInPictureModeChanged(inPip,c);
  if(rootBox!=null)for(int i=0;i<rootBox.getChildCount();i++){
   View v=rootBox.getChildAt(i);v.setVisibility(inPip&&v!=playerBox?View.GONE:View.VISIBLE);}}
 protected void onDestroy(){if(loud!=null)loud.release();if(mp!=null)mp.release();super.onDestroy();}
}
