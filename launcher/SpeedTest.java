package local.sever.rio;
public class SpeedTest {
 static void check(int expected, float v,float err,long age){
 int actual=Speed.kmh(v,err,age);
 if(expected!=actual)throw new AssertionError(expected+" vs "+actual);
 }
 public static void main(String[] args) {
 check(0,0,0,0);check(36,10,0,10);check(68,18.89f,1,1000);check(108,30,1,2999);
 check(-1,30,1,3000);check(-1,30,1,-1);check(-1,-1,0,50);check(-1,30,4,0);
 check(-1,Float.NaN,0,0);check(-1,Float.POSITIVE_INFINITY,0,0);check(-1,5,Float.NaN,0);check(-1,500,0,0);
 check(0,.3f,1,1);check(0,.66f,1,5);check(3,.84f,1,0);
 System.out.println("15 tests passed");
 }
}
