package tr.hopla.summit;
import static java.lang.Math.*;
import static tr.hopla.summit.Sim.check;

final class Rotation {
 // Use a camera ray through the model's center. It must meet the exterior
 // of the box, even when the front points away from the camera.
 static float centerDepth(Mesh m){
  float best=-Float.MAX_VALUE;
  for(int j=0;j<m.n;j+=18){
   float x=m.data[j],y=m.data[j+1]+25,ax=m.data[j+6]-x,ay=m.data[j+7]+25-y;
   float bx=m.data[j+12]-x,by=m.data[j+13]+25-y,d=ax*by-ay*bx;
   if(abs(d)<.00001f)continue;
   float a=(bx*y-by*x)/d,b=(ay*x-ax*y)/d;
   if(a>=-.0001f&&b>=-.0001f&&a+b<=1.0001f)
    best=max(best,(1-a-b)*m.data[j+2]+a*m.data[j+8]+b*m.data[j+14]-6.25f);
  }
  return best;
 }
 public static void main(String[] args){
  Mesh m=new Mesh();int count=0;
  for(int i=0;i<360;i+=3)for(int k=0;k<360;k+=6){
   m.n=0;m.space(0,0,1,(float)toRadians(i),(float)toRadians(k),1);
   m.box(0,25,0,35,28,23,6,0xffffff);
   float z=centerDepth(m);
   if(z<11.4f||z>26.5f)throw new AssertionError("Open face at yaw "+i+" roll "+k+" z "+z);
   count++;
  }
  m.n=0;m.space(0,0,1,0,0,1);m.box(0,25,0,4,8,9,4,0xffffff);
  for(int i=0;i<3;i++)check(m.X[i]<=m.X[i+1]);
  System.out.println(count+" head rotations with a solid exterior OK");
 }
}
