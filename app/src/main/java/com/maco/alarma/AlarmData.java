package com.maco.alarma;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AlarmData {
    public String id, group, line1, line2;
    public int hour, minute, color, speed;
    public boolean twoLines, sound, active;
    public boolean[] days = new boolean[7]; // Calendar: Sunday=1 ... Saturday=7

    public JSONObject toJson() throws Exception {
        JSONObject o = new JSONObject();
        o.put("id", id); o.put("group", group); o.put("line1", line1); o.put("line2", line2);
        o.put("hour", hour); o.put("minute", minute); o.put("color", color); o.put("speed", speed);
        o.put("twoLines", twoLines); o.put("sound", sound); o.put("active", active);
        JSONArray a = new JSONArray(); for (boolean d : days) a.put(d); o.put("days", a);
        return o;
    }
    public static AlarmData fromJson(JSONObject o) throws Exception {
        AlarmData d = new AlarmData();
        d.id=o.getString("id"); d.group=o.optString("group","Casa");
        d.line1=o.optString("line1","RECORDATORIO"); d.line2=o.optString("line2","");
        d.hour=o.optInt("hour",7); d.minute=o.optInt("minute",0);
        d.color=o.optInt("color",0xffff2222); d.speed=o.optInt("speed",50);
        d.twoLines=o.optBoolean("twoLines",false); d.sound=o.optBoolean("sound",false);
        d.active=o.optBoolean("active",true);
        JSONArray a=o.optJSONArray("days"); if(a!=null) for(int i=0;i<Math.min(7,a.length());i++) d.days[i]=a.optBoolean(i);
        return d;
    }
    public static List<AlarmData> all() {
        ArrayList<AlarmData> out=new ArrayList<>();
        try {
            JSONArray a=new JSONArray(MainActivity.prefs().getString("alarms","[]"));
            for(int i=0;i<a.length();i++) out.add(fromJson(a.getJSONObject(i)));
        } catch(Exception ignored) {}
        return out;
    }
    public static void saveAll(List<AlarmData> list) {
        JSONArray a=new JSONArray(); try { for(AlarmData d:list) a.put(d.toJson()); } catch(Exception ignored) {}
        MainActivity.prefs().edit().putString("alarms",a.toString()).apply();
    }
    public static void scheduleAll(android.content.Context c) {
        android.app.AlarmManager am=(android.app.AlarmManager)c.getSystemService(android.content.Context.ALARM_SERVICE);
        for(AlarmData d:all()) {
            if(!d.active || !MainActivity.isGroupActive(d.group)) continue;
            for(int day=0;day<7;day++) if(d.days[day]) {
                Calendar now=Calendar.getInstance(); int calDay=day+1;
                now.set(Calendar.DAY_OF_WEEK,calDay); now.set(Calendar.HOUR_OF_DAY,d.hour);
                now.set(Calendar.MINUTE,d.minute); now.set(Calendar.SECOND,0); now.set(Calendar.MILLISECOND,0);
                if(now.getTimeInMillis()<=System.currentTimeMillis()) now.add(Calendar.WEEK_OF_YEAR,1);
                android.content.Intent i=new android.content.Intent(c,AlarmReceiver.class);
                i.putExtra("id",d.id);
                android.app.PendingIntent pi=android.app.PendingIntent.getBroadcast(c,
                    (d.id+day).hashCode(),i,android.app.PendingIntent.FLAG_UPDATE_CURRENT|android.app.PendingIntent.FLAG_IMMUTABLE);
                try { am.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP,now.getTimeInMillis(),pi); }
                catch(SecurityException ignored) {}
            }
        }
    }
}
