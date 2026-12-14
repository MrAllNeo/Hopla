package tr.hopla.summit;

import static java.lang.Math.*;

/** Shared pose and ribbon renderer for the fitting room and the actual jump.
 * Only visual state lives here. No allocations, RNG or changes to game physics. */
final class Trick {
 static final float TAU=6.283185307f;
 int item,kind,direction;
 float phase,roll,yaw,lift,x,y,size,alpha,spin;
 boolean preview;

 void set(Game g,boolean menu,float cx,float feet,float scale){
  item=g.gear(7);
  preview=menu&&g.state==Game.SHOP&&g.shop.cat==7;
  alpha=lift=roll=yaw=0;size=scale;
  if(item==0||(menu&&!preview)||(!menu&&(!g.flip||g.grounded)))return;
  kind=(item-1)%4;
  direction=preview?1:g.launchFace;
  if(preview){
   // Leave enough space under the category name, even for long ears.
   size=min(scale,(g.h-g.top()-g.foot-16)*.00262f);
   phase=min(1,(g.t%1.65f)/1.22f);
   alpha=min(1,10*min(phase,1-phase));
  }else{
   phase=abs(g.tilt)/TAU;
   alpha=Game.clamp((1.65f-g.airPhase)*2.6f,0,1);
  }
  float p=Game.clamp(phase,0,1);
  float t=TAU*direction*p*p*(3-2*p);
  float wave=(float)sin(t),bend=(float)sin(p*PI);
  int style=(item-1)/4;
  switch(kind){
   case 0:roll=t;yaw=wave*style*.30f;break;
   case 1:yaw=t;roll=wave*(.09f+style*.20f);break;
   case 2:roll=t*2;yaw=wave*(.22f+style*.27f);break;
   default:roll=-t;yaw=t+wave*style*.36f;break;
  }
  spin=(kind==3?-t:t)+(preview?0:direction*g.airPhase*.9f);
  if(preview)lift=size*(13*bend+10*(1-(float)cos(roll))*.5f);
  x=cx;y=feet-lift-25*size;
 }

 // A tapered arc follows the rotation. A second, narrow strip forms its highlight.
 void ribbon(Mesh m,float x1,float y1,float x2,float y2,float width,float end,int rgb,float opacity){
  float dx=x2-x1,dy=y2-y1;
  float inv=1/(float)sqrt(dx*dx+dy*dy+.001f),nx=dy*inv,ny=-dx*inv;
  float c=Mesh.col(rgb,(int)(255*opacity)),u=Mesh.DOT_U,v=Mesh.DOT_V;
  m.v(x1-nx*width,y1-ny*width,0,c,u,v);m.v(x1+nx*width,y1+ny*width,0,c,u,v);m.v(x2-nx*end,y2-ny*end,0,c,u,v);
  m.v(x1+nx*width,y1+ny*width,0,c,u,v);m.v(x2+nx*end,y2+ny*end,0,c,u,v);m.v(x2-nx*end,y2-ny*end,0,c,u,v);
 }
 void draw(Scene m,Game g){
  if(alpha<=0)return;
  boolean eco=g.eco||g.light;
  int streams=kind==2?3:2,steps=eco?6:10;
  float radius=(preview?42:44)*size;
  for(int k=0;k<streams;k++){
   float slant=kind==1?-.24f:kind==3?(k==0?.85f:-.85f):0;
   float cs=(float)cos(slant),sn=(float)sin(slant);
   float ry=kind==1?.56f:kind==3?.68f:1;
   float start=spin+k*TAU/streams;
   float length=(kind==2?1.35f:2.04f)*direction*(kind==3?-1:1);
   float ox=0,oy=0;
   int tint=Wardrobe.color[item];
   for(int j=0;j<=steps;j++){
    float f=j/(float)steps,a=start-length*(1-f);
    float r=radius*(.9f+.1f*f),dx=r*(float)cos(a),dy=r*ry*(float)sin(a);
    float px=x+dx*cs-dy*sn,py=y+dx*sn+dy*cs;
    if(item==13)tint=Wardrobe.color[1+(j+5*k)%12];
    if(j>0){
     float w=(kind==2?2.35f:3f)*size;
     ribbon(m,ox,oy,px,py,w*(f-1f/steps),w*f,tint,alpha*(.3f+.65f*f));
     if(!eco)ribbon(m,ox,oy,px,py,w*.34f*(f-1f/steps),w*.34f*f,Mesh.WHITE,alpha*.9f*f);
    }
    ox=px;oy=py;
   }
   if(!eco)m.icon(Art.GLOW,ox,oy,26*size,tint,.8f*alpha);
   m.icon(Scene.symbols[(item-1)%10],ox,oy,12*size,tint,alpha);
   m.icon(Art.SPARK,ox,oy,7*size,Mesh.WHITE,alpha);
  }
 }
}
