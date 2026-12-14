package tr.hopla.summit;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.opengl.*;
import android.view.*;
import android.os.*;
import java.io.*;
import java.nio.*;
import javax.microedition.khronos.opengles.GL10;
import javax.microedition.khronos.egl.EGLConfig;
import static android.opengl.GLES20.*;
import static java.lang.Math.*;
public class Main extends Activity {
 Screen screen;
 void immersive(){getWindow().getDecorView().setSystemUiVisibility(5894);}
 public void onCreate(Bundle b){
  super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  immersive();screen=new Screen(this);setContentView(screen);setVolumeControlStream(AudioManager.STREAM_MUSIC);
 }
 public void onWindowFocusChanged(boolean focus){
  super.onWindowFocusChanged(focus);if(focus)immersive();else if(screen!=null)screen.suspendGame();
 }
 public void onBackPressed(){if(screen.mode==Game.HOME)finish();else screen.queueEvent(()->screen.g.back());}
 protected void onResume(){super.onResume();screen.audible=true;screen.onResume();screen.running=true;Choreographer.getInstance().postFrameCallback(screen);}
 protected void onPause(){
  screen.audible=false;screen.changeTrack(-1);screen.running=false;Choreographer.getInstance().removeFrameCallback(screen);
  screen.suspendGame();screen.onPause();super.onPause();
 }
 protected void onDestroy(){screen.io.shutdownNow();screen.audio.release();super.onDestroy();}
 static final class Screen extends GLSurfaceView implements GLSurfaceView.Renderer,Choreographer.FrameCallback {
  // Network is opt-in. A random key is scoped to each manually selected host.
  final java.util.concurrent.ExecutorService io=java.util.concurrent.Executors.newSingleThreadExecutor();
  void setup(){
   if(((Activity)getContext()).isFinishing())return;
   android.widget.EditText field=new android.widget.EditText(getContext());
   field.setSingleLine(true);field.setHint("https://...");field.setText(prefs.getString("origin",""));
   new AlertDialog.Builder(getContext()).setTitle("Dünya sıralaması")
    .setMessage("Bir Hopla sunucusunun HTTPS adresini yaz. Listeyi okumak skor göndermez. Gönder düğmesi klasik rekorunu ve rastgele oyuncu anahtarını sunucuya iletir. Otomatik takma adın listede görünür.")
    .setView(field).setPositiveButton("Bağlan",(dialog,which)->{
      String raw=field.getText().toString().trim();
      try{
       java.net.URI u=new java.net.URI(raw);
       if(!"https".equals(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null||u.getFragment()!=null||u.getQuery()!=null||u.getPath().length()>1)throw new Exception();
       prefs.edit().putString("origin","https://"+u.getRawAuthority()).apply();queueEvent(()->g.net=1);
      }catch(Exception e){android.widget.Toast.makeText(getContext(),"Geçerli bir HTTPS adresi gir",1).show();}
     }).setNegativeButton("Vazgeç",null).setNeutralButton("Bağlantıyı sil",(d,w)->{
      prefs.edit().remove("origin").apply();queueEvent(()->{g.board=null;g.info="Sunucu seçilmedi";});
     }).show();
  }
  void network(int op){
   String origin=prefs.getString("origin","");
   if(origin.isEmpty()||op==3){post(this::setup);return;}
   int points=g.save[260];
   if(op==2&&points==0){g.info="Önce klasik modda bir rekor kır";return;}
   g.busy=true;g.info="Bağlanıyor...";
   io.execute(()->{
    java.net.HttpURLConnection con=null;
    try{
     con=(java.net.HttpURLConnection)new java.net.URL(origin+"/v1/classic").openConnection();
     con.setConnectTimeout(5000);con.setReadTimeout(5000);con.setInstanceFollowRedirects(false);
     if(op==2){
      String key=prefs.getString("key:"+origin,null);
      if(key==null){key=java.util.UUID.randomUUID().toString().replace("-","");prefs.edit().putString("key:"+origin,key).apply();}
      byte[] bytes=new org.json.JSONObject().put("key",key).put("score",points).toString().getBytes("UTF-8");
      con.setDoOutput(true);con.setFixedLengthStreamingMode(bytes.length);con.setRequestProperty("Content-Type","application/json");
      try(OutputStream out=con.getOutputStream()){out.write(bytes);}
     }
     if(con.getResponseCode()!=200)throw new IOException();
     ByteArrayOutputStream out=new ByteArrayOutputStream();
     try(InputStream in=con.getInputStream()){
      byte[] b=new byte[1024];int n;
      while((n=in.read(b))!=-1){if(out.size()+n>8192)throw new IOException();out.write(b,0,n);}
     }
     org.json.JSONObject response=new org.json.JSONObject(out.toString("UTF-8"));
     org.json.JSONArray rows=response.getJSONArray("board");
     String[] names=new String[Math.min(rows.length(),7)];
     for(int i=0;i<names.length;i++){
      org.json.JSONArray row=rows.getJSONArray(i);
      String name=row.getString(0);if(!name.matches("Hop-[A-F0-9]{8}"))throw new IOException();
      names[i]=(i+1)+".   "+name+"     "+row.getInt(1)+" kat";
     }
     String me=response.optString("me","");
     queueEvent(()->{g.busy=false;g.board=names;g.info=me.matches("Hop-[A-F0-9]{8}")?"Sen • "+me:names.length>0?"Klasik • Gök Adalar":"Henüz skor yok";});
    }catch(Exception e){queueEvent(()->{g.busy=false;g.info="Sunucuya ulaşılamadı";});}
    finally{if(con!=null)con.disconnect();}
   });
  }
  int musicIndex=-1;
  volatile boolean audible;
  MediaPlayer player;
  final int[] tracks={R.raw.music0,R.raw.music1,R.raw.music2,R.raw.music3,R.raw.music4,R.raw.music5,R.raw.music6,R.raw.music7,R.raw.music8,R.raw.music9,R.raw.music10};
  void changeTrack(int index){
   if(player!=null){player.release();player=null;}
   if(index<0||!audible)return;
   player=MediaPlayer.create(getContext(),tracks[index]);
   if(player!=null){player.setLooping(true);player.setVolume(.25f,.25f);player.start();}
  }
  final Game g=new Game();
  final Scene scene=new Scene();
  final FloatBuffer buf=ByteBuffer.allocateDirect(scene.data.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
  final int[] textures=new int[11],sounds=new int[6];
  final SharedPreferences prefs;
  final SoundPool audio;
  volatile int mode;
  volatile float vh=800,pad,bottom;
  long last,scheduled;
  int program,sz,mat,perf,slow,targetWidth;
  float debt;
  boolean running;
  volatile boolean small;
  final boolean low;
  final Runnable resize=()->resizeSurface(getWidth(),getHeight());
  Screen(Context ctx){
   super(ctx);prefs=ctx.getSharedPreferences("hopla",0);
   g.profile.load(prefs.getString("profile",null));g.hero=prefs.getInt("who",0);g.best=prefs.getInt("record",0);g.eco=prefs.getBoolean("low",false);g.mute=prefs.getBoolean("mute",false);
   ActivityManager am=(ActivityManager)ctx.getSystemService(ACTIVITY_SERVICE);
   low=am.isLowRamDevice()||am.getMemoryClass()<=128;g.light=low;small=low||g.eco;
   audio=new SoundPool.Builder().setMaxStreams(5).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build()).build();
   int[] ids={R.raw.s0,R.raw.s1,R.raw.s2,R.raw.s3,R.raw.s4,R.raw.s5};
   for(int i=0;i<6;i++)sounds[i]=audio.load(ctx,ids[i],1);
   setEGLContextClientVersion(2);setEGLConfigChooser(8,8,8,0,16,0);
   setPreserveEGLContextOnPause(true);setRenderer(this);setRenderMode(RENDERMODE_WHEN_DIRTY);
  }
  protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);resizeSurface(w,h);}
  void resizeSurface(int w,int h){
   if(w<=0||h<=0)return;
   int target=min(w,small?540:720);
   if(targetWidth!=0||target<w){targetWidth=target;getHolder().setFixedSize(target,Math.round(target*h/(float)w));}
  }
  public WindowInsets onApplyWindowInsets(WindowInsets i){
   if(Build.VERSION.SDK_INT>=28&&i.getDisplayCutout()!=null){
    float k=400f/max(1,getResources().getDisplayMetrics().widthPixels);
    pad=min(38,i.getDisplayCutout().getSafeInsetTop()*k);bottom=min(25,i.getDisplayCutout().getSafeInsetBottom()*k);
   }
   return super.onApplyWindowInsets(i);
  }
  void suspendGame(){queueEvent(()->{g.pause();musicIndex=-1;g.clear();last=0;debt=0;});}
  public void doFrame(long nanos){
   if(!running)return;
   long period=mode==Game.PLAY?16600000L:33200000L;
   if(nanos>=scheduled){requestRender();scheduled=max(nanos+period/2,scheduled+period);}
   Choreographer.getInstance().postFrameCallback(this);
  }
  public boolean onTouchEvent(MotionEvent e){
   int action=e.getActionMasked(),index=e.getActionIndex(),w=max(1,getWidth()),h=max(1,getHeight());
   boolean down=action==0||action==5;
   float x=e.getX(index)*400/w,y=e.getY(index)*vh/h;
   boolean left=false,right=false,jump=false;
   if(action!=3)for(int i=0;i<e.getPointerCount();i++){
    if((action==1||action==6)&&i==index)continue;
    if(e.getY(i)*vh/h<vh-166-bottom)continue;
    float a=e.getX(i)*400/w;
    if(a<112)left=true;else if(a<242)right=true;else jump=true;
   }
   final int dir=(right?1:0)-(left?1:0);final boolean held=jump;
   queueEvent(()->{
    int before=g.state;
    if(down)g.click(x,y);
    if(g.state==Game.PLAY&&before==Game.PLAY){
     g.dir=dir;if(held&&!g.held)g.buffer=.145f;g.held=held;
    }
   });return true;
  }
  int shader(int type,String source){
   int s=glCreateShader(type);glShaderSource(s,source);glCompileShader(s);
   int[] ok=new int[1];glGetShaderiv(s,GL_COMPILE_STATUS,ok,0);
   if(ok[0]==0)throw new RuntimeException(glGetShaderInfoLog(s));return s;
  }
  public void onSurfaceCreated(GL10 ignored,EGLConfig config){
   int vs=shader(GL_VERTEX_SHADER,"attribute vec3 p;attribute vec4 c;attribute vec2 uv;uniform vec2 size;varying lowp vec4 col;varying mediump vec2 st;void main(){gl_Position=vec4(p.xy*size+vec2(-1.,1.),-p.z/512.,1.);col=vec4(c.rgb*c.a,c.a);st=uv;}");
   int fs=shader(GL_FRAGMENT_SHADER,"precision mediump float;varying lowp vec4 col;varying mediump vec2 st;uniform sampler2D tex;uniform bool solid;void main(){if(solid)gl_FragColor=col;else gl_FragColor=texture2D(tex,st)*col;}");
   program=glCreateProgram();glAttachShader(program,vs);glAttachShader(program,fs);
   glBindAttribLocation(program,0,"p");glBindAttribLocation(program,1,"c");glBindAttribLocation(program,2,"uv");
   glLinkProgram(program);int[] ok=new int[1];glGetProgramiv(program,GL_LINK_STATUS,ok,0);
   if(ok[0]==0)throw new RuntimeException(glGetProgramInfoLog(program));
   glDeleteShader(vs);glDeleteShader(fs);glUseProgram(program);
   mat=glGetUniformLocation(program,"solid");sz=glGetUniformLocation(program,"size");
   glGenTextures(11,textures,0);
   for(int i=0;i<11;i++){
    glBindTexture(GL_TEXTURE_2D,textures[i]);
    glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);
    try(InputStream stream=getContext().getAssets().open(i==10?"ui.png":"sky"+i+".jpg")){
     BitmapFactory.Options o=new BitmapFactory.Options();
     if(i!=10){o.inPreferredConfig=Bitmap.Config.RGB_565;if(low)o.inSampleSize=2;}
     Bitmap bitmap=BitmapFactory.decodeStream(stream,null,o);GLUtils.texImage2D(GL_TEXTURE_2D,0,bitmap,0);bitmap.recycle();
    }catch(IOException e){throw new RuntimeException(e);}
   }
   glBlendFunc(GL_ONE,GL_ONE_MINUS_SRC_ALPHA);
   glEnableVertexAttribArray(0);glEnableVertexAttribArray(1);glEnableVertexAttribArray(2);glDepthFunc(GL_LEQUAL);last=0;
  }
  public void onSurfaceChanged(GL10 ignored,int w,int h){
   glViewport(0,0,w,h);vh=g.h=Game.clamp(400f*h/max(1,w),605,1020);glUniform2f(sz,.005f,-2/g.h);last=0;
  }
  public void onDrawFrame(GL10 ignored){
   long now=System.nanoTime();float dt=last==0?0:(now-last)*1e-9f;last=now;
   if(g.state==Game.PLAY&&!low){
    if(dt>.023f)slow++;if(++perf>=100){if(slow>24)g.light=true;perf=slow=0;}
   }
   int today=(int)(System.currentTimeMillis()/86400000L);if(today!=g.route.day&&g.state!=Game.PLAY&&g.state!=Game.PAUSE){g.route.day=today;g.goals.reset(g);if(g.save[330]!=today){g.save[330]=today;g.save[320]=0;if(g.save[9]==6)g.best=0;g.dirty=true;}}g.cut=pad;g.foot=bottom;debt+=min(.1f,dt);
   while(debt>=Game.STEP){g.tick();debt-=Game.STEP;}
   if(g.sfx>=0){if(!g.mute)audio.play(sounds[g.sfx],.65f,.65f,1,0,g.sfx==2?1+min(g.combo,12)*.04f:1);g.sfx=-1;}
   if(g.dirty){
    prefs.edit().putString("profile",g.profile.encode()).putInt("record",g.best).putInt("who",g.hero).putBoolean("low",g.eco).putBoolean("mute",g.mute).apply();g.dirty=false;
   }
   if(small!=(g.eco||g.light)){small=g.eco||g.light;post(resize);}
   if(g.net!=0){int op=g.net;g.net=0;network(op);}
   int track=g.mute||g.state!=Game.PLAY?-1:g.combo>=100?10:g.route.map;
   if(track!=musicIndex){musicIndex=track;post(()->changeTrack(track));}
   mode=g.state;scene.build(g);
   buf.clear();buf.put(scene.data,0,scene.n);buf.flip();
   buf.position(0);glVertexAttribPointer(0,3,GL_FLOAT,false,24,buf);
   buf.position(3);glVertexAttribPointer(1,4,GL_UNSIGNED_BYTE,true,24,buf);
   buf.position(4);glVertexAttribPointer(2,2,GL_FLOAT,false,24,buf);
   glClear(GL_DEPTH_BUFFER_BIT);glUniform1i(mat,0);glBindTexture(GL_TEXTURE_2D,textures[scene.sky]);glDrawArrays(GL_TRIANGLES,0,6);
   glEnable(GL_DEPTH_TEST);glUniform1i(mat,1);
   glDepthRangef(.5f,1);glDrawArrays(GL_TRIANGLES,6,scene.heroStart/6-6);
   glDepthRangef(0,.49f);glDrawArrays(GL_TRIANGLES,scene.heroStart/6,(scene.overlay-scene.heroStart)/6);
   glDisable(GL_DEPTH_TEST);glEnable(GL_BLEND);glUniform1i(mat,0);
   glBindTexture(GL_TEXTURE_2D,textures[10]);glDrawArrays(GL_TRIANGLES,scene.overlay/6,(scene.n-scene.overlay)/6);
   glDisable(GL_BLEND);
  }
 }
}
