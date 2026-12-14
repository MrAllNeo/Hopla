package tr.hopla.summit;
import static tr.hopla.summit.Game.*;
import static java.lang.Math.*;
class Mesh extends Art {
 static final float DOT_U=(DOT[0]+DOT[2]/2f)/1024f,DOT_V=(DOT[1]+DOT[3]/2f)/2048f;
 // Position, packed ABGR, UV. Reuse one array for the entire scene.
 final float[] data=new float[6*16000];
 int n,solid,overlay;
 static final int WHITE=0xffffff,NAVY=0x141543;
 static float col(int c,int alpha){return Float.intBitsToFloat((alpha<<24)|((c&255)<<16)|(c&65280)|(c>>16));}
 static int shade(int c,float v){return (min(255,(int)((c>>16)*v))<<16)|(min(255,(int)(((c>>8)&255)*v))<<8)|min(255,(int)((c&255)*v));}
 static int mix(int c,int m,float v){
  int a=(int)(v*256),b=256-a;
  return (((c&0xff00ff)*b+(m&0xff00ff)*a)>>>8&0xff00ff)|(((c&65280)*b+(m&65280)*a)>>8&65280);
 }
 final void v(float x,float y,float z,float color,float u,float w){
  data[n++]=x;data[n++]=y;data[n++]=z;data[n++]=color;data[n++]=u;data[n++]=w;
 }
 void tex(float x,float y,float w,float h,float u,float t,float s,float r,int c,float opacity){
  float k=col(c,(int)(255*clamp(opacity,0,1)));
  v(x,y,0,k,u,t);v(x+w,y,0,k,s,t);v(x,y+h,0,k,u,r);
  v(x+w,y,0,k,s,t);v(x+w,y+h,0,k,s,r);v(x,y+h,0,k,u,r);
 }
 void img(int[] m,float x,float y,float w,float h,int c,float a){
  tex(x-w/2,y-h/2,w,h,m[0]/1024f,m[1]/2048f,(m[0]+m[2])/1024f,(m[1]+m[3])/2048f,c,a);
 }
 void img(int[] m,float x,float y,float w){img(m,x,y,w,w*m[3]/m[2],WHITE,1);}
 void icon(int[] m,float x,float y,float size,int c,float a){img(m,x,y,size,size,c,a);}
 void label(int[] m,float x,float y,float h,int c){img(m,x,y,h*m[2]/m[3],h,c,1);}
 final float[] X=new float[32],Y=new float[32],Z=new float[32];
 float ox,oy,scale,cy,sy,cr,sr,stretch;
 void word(String text,float x,float y,float size,float width,int color){
  int len=0;
  for(int i=0;i<text.length();i++){int j=alphabet.indexOf(text.charAt(i));len+=j<0?9:advances[j];}
  float scale=Math.min(size/32,width/Math.max(1,len));x-=scale*len/2;
  for(int i=0;i<text.length();i++){
   int j=alphabet.indexOf(text.charAt(i));
   if(j>=0)img(glyphs[j],x+19*scale,y+scale,42*scale,47*scale,color,1);
   x+=scale*(j<0?9:advances[j]);
  }
 }
 void treasure(float x,float y,boolean jewel,float time){
  int c=jewel?0x26e5ff:0xffc124;
  space(x,y,1,time,0,1);
  if(jewel){
   box(0,0,0,14,14,9,1,0x1161ce,.785f);
   box(0,0,4,12,12,3,1,c,.785f);
   box(-2,2,6,5,5,1,1,WHITE,.785f);
  }else{
   box(0,0,0,20,20,5,6,0xc56715);
   box(0,0,3,18,18,3,6,c);box(0,0,5,9,9,2,2,0xfff6a9,.785f);
  }
 }
 void space(float x,float y,float size,float yaw,float roll,float squash){
  ox=x;oy=y;scale=size;cy=(float)cos(yaw);sy=(float)sin(yaw);cr=(float)cos(roll);sr=(float)sin(roll);stretch=squash;
 }
 void point(int i,float a,float b,float z){
  float f=a*cy+z*sy,g=z*cy-a*sy,xx=f*cr+(b-25)*sr,yy=(25+(b-25)*cr-f*sr)*stretch;
  X[i]=ox+scale*xx;Y[i]=oy-scale*(yy-.25f*g);Z[i]=scale*(g+.25f*yy);
 }
 void p(int i,float c){v(X[i],Y[i],Z[i],c,0,0);}
 void q(int i,int j,int k,int l,int color){float c=col(color,255);p(i,c);p(j,c);p(k,c);p(i,c);p(k,c);p(l,c);}
 void cap(int i,int color){q(i,i+1,i+2,i+3,color);q(i,i+3,i+4,i+7,color);q(i+4,i+5,i+6,i+7,color);}
 static final int[] DX={-1,1,1,1,1,-1,-1,-1},DY={1,1,1,-1,-1,-1,-1,1};
 static final float[] L={1.16f,.98f,.76f,.65f,.56f,.68f,.87f,1.14f};
 void box(float x,float y,float z,float width,float height,float depth,float r,int color){box(x,y,z,width,height,depth,r,color,0);}
 void box(float x,float y,float z,float width,float height,float depth,float r,int color,float turn){
  r=min(r,min(width,height)*.49f);
  float b=min(depth*.32f,r*.58f),ct=turn==0?1:(float)cos(turn),st=turn==0?0:(float)sin(turn);
  for(int layer=0;layer<3;layer++){
   float bevel=layer==0?b:0,cut=min(r-bevel*.52f,min(width,height)*.5f-bevel),u=width/2-bevel,v=height/2-bevel;
   float zz=z+(layer==0?depth/2:layer==1?depth/2-b:-depth/2);
   for(int j=0;j<8;j++){
    float a=(u-((j&2)==0?cut:0))*DX[j],d=(v-((j&2)==0?0:cut))*DY[j];
    point(layer*8+j,x+a*ct-d*st,y+a*st+d*ct,zz);
   }
  }
  // Project the front normal onto the camera axis after both rotations.
  // Only the facing cap is needed. Using the front cap for a rear view
  // exposes interior pieces and leaves the back of every box open.
  if(cy-.25f*sy*sr>=0)cap(0,color);
  else cap(16,shade(color,.87f));
  for(int i=0;i<16;i++){
   int j=(i&8)+((i+1)&7);
   if((X[j]-X[i])*(Y[i+8]-Y[i])-(Y[j]-Y[i])*(X[i+8]-X[i])>=0)continue;
   float power=L[i&7];int tint=i>=8?shade(color,power):power>1?mix(color,WHITE,.48f):shade(color,power+.14f);
   q(i,j,j+8,i+8,tint);
  }
 }
 void disc(float x,float y,float z,float w,float d,int color){
  float c=col(color,255);point(16,x,y,z);
  for(int i=0;i<16;i++)point(i,x+w*(float)cos(i*.392699),y,z+d*(float)sin(i*.392699));
  for(int i=0;i<16;i++){p(16,c);p(i,c);p((i+1)&15,c);}
 }
 static final int[] TOP={0x54f6ca,0xffb3db,0x96f6ff,0x73cbff,0xffce4d,0xd39aff},
 SIDE={0x1365aa,0x8c3a91,0x2866ce,0x6026b0,0xaa2e42,0x682bb4},
 RIM={0xc7ff89,0xffebc8,0xeeffff,0xff81fb,0xfff682,0x51f8ff};
 // Only the top and three forward faces are visible from this fixed angle.
 void slab(float w,float halfDepth,float y,float h,float edge,int top,int front){
  float r=w*.5f;
  for(int k=0;k<8;k++){
   float x=(r-((k&2)==0?edge:0))*DX[k],z=-(halfDepth-((k&2)==0?0:edge))*DY[k];
   point(k,x,y,z);if(k>=3&&k<=6)point(k+8,x,y-h,z);
  }
  cap(0,top);q(3,4,12,11,shade(front,.74f));q(4,5,13,12,front);q(5,6,14,13,mix(front,WHITE,.22f));
 }
 void marking(float x,float y,float z,float w,float h,float slope,int color){
  point(0,x-w/2,y+slope+h/2,z);point(1,x+w/2,y-slope+h/2,z);
  point(2,x+w/2,y-slope-h/2,z);point(3,x-w/2,y+slope-h/2,z);q(0,1,2,3,color);
 }
 int finish;
 void deck(float x,float y,float w,int t,boolean special,boolean home,float shadow,float jump){
  space(x,y,1,0,0,1);
  int a=special?0xffc831:TOP[t],b=special?0xe26719:SIDE[t],l=special?0xfff89b:RIM[t];
  if(finish>0&&!special){a=Wardrobe.color[finish];b=shade(a,.51f);l=mix(a,WHITE,.65f);}
  float d=home?55:21,f=home?2:1;
  slab(w-17*f,d-4,-13*f,8*f,7*f,0x151344,0x242052);
  slab(w-4*f,d-2,-6*f,11*f,6*f,shade(b,.83f),b);
  slab(w,d,0,7*f,6*f,mix(a,WHITE,.16f),a);
  marking(0,-1.6f*f,d+.3f,w-12*f,2.6f*f,0,l);
  marking(0,-5.9f*f,d+.3f,w-12*f,2*f,0,shade(a,.84f));
  for(int sign=-1;sign<=1;sign+=2){
   marking(sign*(w/2-16*f),-11.8f*f,d-1,12*f,5*f,0,0x152064);
   marking(sign*(w/2-16*f),-11.8f*f,d,8*f,2*f,0,l);
   marking(sign*5*f,-12*f,d,10.2f*f,3*f,sign*2.5f*f,l);
  }
  if(shadow>=-w/2&&shadow<=w/2){
   float size=min(w/2-abs(shadow),home?62:max(8,18-jump*.058f));
   disc(shadow,.3f,0,size,size*.67f,mix(a,b,.7f));disc(shadow,.5f,0,size*.7f,size*.45f,mix(a,b,.94f));
  }
 }
 final Trick trick=new Trick();
 void hero(Game g,float x,float y,float size,boolean menu){
  int id=g.showHero(),c=MAIN[id],l=LIGHT[id],a=TRIM[id],dark=0x171942;
  int suit=g.gear(0),hat=g.gear(1),wings=g.gear(2),move=g.gear(7);
  if(suit>0){c=Wardrobe.color[suit];a=Wardrobe.color[1+(suit+7)%15];}
  if(g.effect()>=50&&wings==0)wings=1+id%15;
  if(g.form()){a=0xffdb39;c=mix(c,l,.38f);}
  float yaw=menu?.39f*(float)sin(g.t*1.65f)+.21f:g.face*.38f;
  float walk=menu?0:g.grounded?min(1,abs(g.vx)/230)*(float)sin(22*g.age):1;
  float bounce=menu?1.3f*(float)sin(g.t*3.9f):abs(walk)*1.6f;
  float roll=menu?0:g.tilt+g.vx*.00024f;
  trick.set(g,menu,x,y,size);
  if(move!=0){
   roll=trick.roll;yaw+=trick.yaw;
   if(menu){size=trick.size;y-=trick.lift;}
   else if(g.flip&&!g.grounded){
    float blend=clamp((g.airPhase-1)*2,0,1);
    yaw=trick.yaw+.38f*(g.launchFace+(g.face-g.launchFace)*blend);
   }
  }
  space(x,y,size,yaw,roll,menu?1:1-.17f*(float)sin(g.pose*22.44f));
  if(wings>0)for(int s=-1;s<=1;s+=2){
   int tint=Wardrobe.color[wings],kind=(wings-1)%4;
   for(int i=0;i<4;i++){
    float wave=(float)sin(g.t*6+i*.5)*3;
    box(s*(19+i*3),19+i*5+wave,-11,kind==3?16:9,10+i*2+kind*2,4,kind==3?1:3,mix(tint,WHITE,i*.14f),-s*(.42f+kind*.12f));
   }
  }
  if(g.form()){
   int count=id==0?9:3+id%5;
   for(int i=0;i<count;i++){
    float u=(i-(count-1)*.5f)/(count-1),angle=-u*2.4f;
    float w=(float)sin(g.t*7+i)*2;
    box(u*73,23+17*abs(u)+w,-17,5,26,4,2,mix(l,c,.4f),angle);
    box(u*91,37+9*abs(u)+w,-18,5,11,4,2,l,angle);
   }
   box(0,61,0,25,3,12,1,0xffdb38);
   box(0,61,5,9,9,4,2,l,.785f);
  }
  box(0,19,-9,22,15,8,3,a);
  for(int s=-1;s<=1;s+=2){
   float k=walk*s;
   box(6*s,10+abs(k),k*4,7,12,7,2,dark,k*.22f);
   box(6.5f*s,4+max(0,k*4),2+k*7,11,8,15,2.6f,c,k*.26f);
   box(6.5f*s,2+max(0,k*4),2+k*7,11.3f,3,15.3f,1,WHITE,k*.26f);
   box(13*s,20+bounce,-k*4,7,13,9,2.5f,dark,s*.32f+k*.4f);
   box(15*s,15+bounce+abs(k)*4,-k*7,8,9,10,3,c,s*.26f);
   box(15*s,15+bounce+abs(k)*4,5-k*7,5,3,1,1,WHITE);
  }
  box(0,18+bounce,0,20,17,15,4,c);box(0,18+bounce,7,13,12,4,3,0xf3f8ff);
  box(0,18+bounce,9.5f,6,6,1,1,a,.785f);box(0,25+bounce,0,24,6,19,2,a);
  box(-15,24+bounce,-7,19,5,4,1.5f,a,.2f*(float)sin(g.t*9));
  float b=39+bounce;
  for(int s=-1;s<=1;s+=2){
   switch(id){
    case 10:box(s*15,b+10,7,5,22,6,2,a,-.68f*s);break;
    case 11:box(s*14,b+7,2,7,12,14,2,dark);break;
    case 12:box(s*18,b,0,9,17,14,4,a);box(s*20,b+11,1,2,14,2,1,l);break;
    case 13:box(s*13,b+12,1,6,18,6,2,dark,-.45f*s);box(s*14,b-10,4,7,16,6,2,a);break;
    case 14:box(s*17,b,0,6,26,16,2,a);break;
    case 0:case 5:
     box(12*s,b+11,0,11,12,10,1.8f,c,.74f*s);
     box(12*s,b+11,5,6,7,2,1,id==0?0xffd27e:0xffa9e0,.74f*s);break;
    case 1:
     box(9*s,b+17,-2,9,23,8,4,c,-.22f*s);box(9*s,b+18,2,4,16,2,1.9f,0xffd2e8,-.22f*s);break;
    case 2:case 4:
     box(14*s,b+10,-2,12,13,9,5,id==4?a:c,.24f*s);box(14*s,b+10,3,7,7,2,3,id==4?0x615383:WHITE);break;
    case 3:
     box(s*17,b+7,0,6,19,6,2,c,-.56f*s);box(s*21,b+12,0,5,7,6,2,dark,-.56f*s);break;
    case 6:
     box(s*18,b,0,7,16,13,3,WHITE);box(s*21,b+1,1,3,11,9,1,a);break;
    case 7:
     box(s*17,b+6,0,7,15,9,3,a,-s*.31f);box(s*19,b+13,0,5,10,6,2,l,-s*.3f);break;
    case 8:box(s*6,b+16,0,8,15,5,3,s==1?0x32c553:0xbfff45,-s*.82f);break;
    case 9:box(s*18,b+1,0,10,16,6,3,0xffba31,-s*.6f);box(s*18,b-3,0,9,11,5,3,0xff9122,s*.56f);break;
   }
  }
  if(id==6||id==9){box(2,b+15,0,3,11,3,1,WHITE,-.38f);box(4,b+20,0,7,7,7,3,id==6?a:l);}
  box(0,b,0,35,28,23,6,c);box(0,b-1,10.7f,31,21,6,5,id==4?0x363250:shade(c,.68f));
  box(0,b-1,13,29,18.5f,4,5,0x101332);box(-2,b+6.3f,15.1f,18,1.4f,.5f,.6f,0x3c467e);
  if(suit>=13){
   float z=(float)sin(g.t*4);
   for(int s=-1;s<=1;s+=2)box(s*(20+2*z),b+z*3,0,4,6,4,1,l,g.t*2);
  }
  if(id==10)box(0,b+9,11,38,4,12,1,dark);
  if(id==11)box(0,b-7,16,29,8,3,2,a);
  if(id==14)for(int i=-1;i<=1;i++)box(i*4,b-5,16,2,8,3,1,a);
  if(hat>0){
   int color=Wardrobe.color[hat],style=(hat-1)%4;
   box(0,b+14,3,style==1?45:34,5,27,2,color);
   if(style==0)for(int i=-1;i<=1;i++)box(i*11,b+19,10,8,10,6,2,color,.7f);
   if(style==1)box(0,b+20,0,25,11,17,3,color);
   if(style==2)box(0,b+21,0,7,12,23,3,a);
   if(style==3)for(int s=-1;s<=1;s+=2)box(s*18,b,2,8,25,16,3,color);
  }
  boolean blink=g.t%3.8f<.115f;
  for(int s=-1;s<=1;s+=2){
   box(6.4f*s,b,15.6f,4.8f,blink?1.5f:8,2,blink?.7f:2,menu||g.combo<3?0x5cffff:l);
   if(!blink)box(6.4f*s-.6f,b+1.5f,16.8f,2.5f,3,1,1,WHITE);
   box(10*s,b-4.5f,15.5f,3.5f,1.6f,1,.7f,id==0?0xff8b4b:0xff74ac);
   box(s*1.5f,b-4.6f,15.5f,3.6f,1.2f,1,.5f,WHITE,s*.39f);
  }
  box(-6,b+12,8,9,2,4,1,mix(c,WHITE,.59f));
  if(id==3||id==7||id==5)box(0,b+11,11,5,5,2,1,l,.785f);
 }
}
