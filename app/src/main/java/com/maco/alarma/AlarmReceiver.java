package com.maco.alarma;

import android.app.*;
import android.content.*;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        String id=i.getStringExtra("id"); AlarmData d=null;
        for(AlarmData x:AlarmData.all()) if(x.id.equals(id)){d=x;break;}
        if(d==null || !d.active || !MainActivity.isGroupActive(d.group)) return;
        Intent full=new Intent(c,AlarmDisplayActivity.class);
        full.putExtra("id",id); full.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi=PendingIntent.getActivity(c,id.hashCode(),full,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel("alarma_led","Alarmas LED",NotificationManager.IMPORTANCE_HIGH));
        Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"alarma_led"):new Notification.Builder(c);
        nb.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Alarma LED")
          .setContentText(d.line1).setCategory(Notification.CATEGORY_ALARM).setPriority(Notification.PRIORITY_MAX)
          .setFullScreenIntent(pi,true).setContentIntent(pi).setAutoCancel(true);
        nm.notify(id.hashCode(),nb.build());
    }
}
