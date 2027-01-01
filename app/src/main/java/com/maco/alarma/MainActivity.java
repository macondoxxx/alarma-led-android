package com.maco.alarma;

import android.app.*;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import java.util.*;

public class MainActivity extends Activity {
    static android.content.SharedPreferences prefs() { return AppHolder.ctx.getSharedPreferences("alarma",0); }
    static boolean isGroupActive(String g) { return prefs().getBoolean("group_"+g,true); }
    EditText group, line1, line2; TimePicker time; CheckBox twoLines, sound;
    CheckBox[] days = new CheckBox[7]; SeekBar speed; Spinner color;
    LinearLayout root, list;
    String[] dayNames={"Dom","Lun","Mar","Mié","Jue","Vie","Sáb"};
    int[] colors={0xffff2222,0xff00ff66,0xff168bff,0xffffff00,0xffffffff,0xffff00dd};
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); AppHolder.ctx=getApplicationContext();
        getWindow().setStatusBarColor(Color.BLACK); getWindow().setNavigationBarColor(Color.BLACK);
        ScrollView sc=new ScrollView(this); root=new LinearLayout(this); root.setPadding(22,22,22,22); root.setOrientation(1); sc.addView(root);
        sc.setBackgroundColor(0xfff4f4f4); setContentView(sc);
        TextView title=txt("ALARMA LED",26,0xffb00000); root.addView(title);
        root.addView(txt("Crear una alarma",19,Color.BLACK));
        group=edit("Nombre del grupo (por ejemplo: Casa)"); root.addView(group);
        line1=edit("Mensaje principal"); root.addView(line1);
        line2=edit("Segunda línea (opcional)"); root.addView(line2);
        twoLines=new CheckBox(this); twoLines.setText("Mostrar dos líneas"); root.addView(twoLines);
        time=new TimePicker(this); time.setIs24HourView(true); root.addView(time);
        root.addView(txt("Repetir los días seleccionados:",16,Color.BLACK));
        LinearLayout row=new LinearLayout(this); root.addView(row);
        for(int i=0;i<7;i++){ days[i]=new CheckBox(this); days[i].setText(dayNames[i]); days[i].setTextSize(11); row.addView(days[i]); }
        root.addView(txt("Velocidad del desplazamiento",15,Color.BLACK));
        speed=new SeekBar(this); speed.setMax(99); speed.setProgress(49); root.addView(speed);
        color=new Spinner(this); color.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Rojo","Verde","Azul","Amarillo","Blanco","Magenta"})); root.addView(color);
        sound=new CheckBox(this); sound.setText("Activar sonido (inicialmente desactivado)"); root.addView(sound);
        Button save=button("GUARDAR ALARMA"); root.addView(save); save.setOnClickListener(v->saveAlarm());
        root.addView(txt("Grupos y alarmas guardadas",19,Color.BLACK));
        list=new LinearLayout(this); list.setOrientation(1); root.addView(list); refreshList();
        if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},10);
        if(android.os.Build.VERSION.SDK_INT>=31) {
            android.app.AlarmManager am=(android.app.AlarmManager)getSystemService(ALARM_SERVICE);
            if(!am.canScheduleExactAlarms()) startActivity(new android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
        }
    }
    TextView txt(String s,int size,int c){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(c);t.setPadding(0,12,0,8);return t;}
    EditText edit(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);return e;}
    Button button(String s){Button b=new Button(this);b.setText(s);return b;}
    void saveAlarm(){
        String g=group.getText().toString().trim(); if(g.isEmpty())g="Casa";
        String m=line1.getText().toString().trim(); if(m.isEmpty()){line1.setError("Escribí un mensaje");return;}
        AlarmData d=new AlarmData(); d.id=UUID.randomUUID().toString(); d.group=g; d.line1=m; d.line2=line2.getText().toString();
        d.twoLines=twoLines.isChecked(); d.sound=sound.isChecked(); d.hour=time.getHour(); d.minute=time.getMinute();
        d.speed=speed.getProgress()+1; d.color=colors[color.getSelectedItemPosition()];
        for(int i=0;i<7;i++) d.days[i]=days[i].isChecked();
        if(!anyDay(d.days)){Toast.makeText(this,"Seleccioná al menos un día",Toast.LENGTH_LONG).show();return;}
        List<AlarmData> all=AlarmData.all(); all.add(d); AlarmData.saveAll(all); AlarmData.scheduleAll(this);
        Toast.makeText(this,"Alarma guardada",Toast.LENGTH_SHORT).show(); line1.setText(""); line2.setText(""); refreshList();
    }
    boolean anyDay(boolean[] a){for(boolean b:a)if(b)return true;return false;}
    void refreshList(){
        list.removeAllViews(); List<AlarmData> all=AlarmData.all();
        if(all.isEmpty()){list.addView(txt("Todavía no hay alarmas.",14,Color.DKGRAY));return;}
        Set<String> groups=new LinkedHashSet<>(); for(AlarmData d:all)groups.add(d.group);
        for(String g:groups){
            CheckBox active=new CheckBox(this); active.setText("Grupo: "+g+" (activar/desactivar)");
            active.setChecked(isGroupActive(g)); active.setOnCheckedChangeListener((v,checked)->{prefs().edit().putBoolean("group_"+g,checked).apply();AlarmData.scheduleAll(this);});
            list.addView(active);
            for(AlarmData d:all)if(d.group.equals(g)){
                TextView t=txt(String.format(Locale.getDefault(),"%02d:%02d  %s",d.hour,d.minute,d.line1),14,Color.BLACK); list.addView(t);
            }
        }
    }
}
