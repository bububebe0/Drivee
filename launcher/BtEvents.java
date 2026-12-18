package local.sever.rio;
import android.bluetooth.*;
import android.content.*;
import android.os.Build;

final class BtEvents extends BroadcastReceiver {
 // Optional AOSP receiver profile signals, absent on some vendor Bluetooth stacks.
 static final String SINK="android.bluetooth.a2dp-sink.profile.action.";
 final Dashboard host;
 boolean registered;
 BtEvents(Dashboard h){host=h;}
 boolean permitted(){return Build.VERSION.SDK_INT<31||host.checkSelfPermission("android.permission.BLUETOOTH_CONNECT")==0;}
 void start(){
  if(registered||!permitted())return;
  IntentFilter f=new IntentFilter();
  f.addAction(SINK+"CONNECTION_STATE_CHANGED");
  f.addAction(SINK+"PLAYING_STATE_CHANGED");
  f.addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED);
  f.addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED);
  f.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
  f.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
  f.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
  try{
   if(Build.VERSION.SDK_INT>=33)host.registerReceiver(this,f,Context.RECEIVER_EXPORTED);
   else host.registerReceiver(this,f);
   registered=true;
  }catch(RuntimeException ignored){}
 }
 void stop(){
  if(registered)try{host.unregisterReceiver(this);}catch(RuntimeException ignored){}
  registered=false;
 }
 @Override public void onReceive(Context c,Intent intent){
  String a=intent.getAction();
  if((SINK+"PLAYING_STATE_CHANGED").equals(a)){
   int state=intent.getIntExtra(BluetoothProfile.EXTRA_STATE,-1);
   if(state==10||state==11)host.sessions.stream(state==10);
  }else if(BluetoothAdapter.ACTION_STATE_CHANGED.equals(a)){
   if(intent.getIntExtra(BluetoothAdapter.EXTRA_STATE,-1)==BluetoothAdapter.STATE_OFF)host.sessions.bluetooth(false);
  }else if(BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(a)||BluetoothDevice.ACTION_ACL_CONNECTED.equals(a)){
   BluetoothDevice device=intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
   try{
    if(device!=null&&device.getBluetoothClass()!=null&&device.getBluetoothClass().getMajorDeviceClass()!=BluetoothClass.Device.Major.PHONE)return;
   }catch(RuntimeException ignored){return;}
   host.sessions.bluetooth(BluetoothDevice.ACTION_ACL_CONNECTED.equals(a));
  }else{
   int state=BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED.equals(a)?
    intent.getIntExtra(BluetoothAdapter.EXTRA_CONNECTION_STATE,-1):intent.getIntExtra(BluetoothProfile.EXTRA_STATE,-1);
   if(state==BluetoothProfile.STATE_CONNECTED||state==BluetoothProfile.STATE_DISCONNECTED)
    host.sessions.bluetooth(state==BluetoothProfile.STATE_CONNECTED);
  }
 }
}
