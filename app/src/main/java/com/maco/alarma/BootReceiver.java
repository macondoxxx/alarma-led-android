package com.maco.alarma;
public class BootReceiver extends android.content.BroadcastReceiver {
 @Override public void onReceive(android.content.Context c, android.content.Intent i) {
   if(android.content.Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) AlarmData.scheduleAll(c);
 }
}
