package com.maco.alarma;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;
import java.util.Random;

public class AlarmDisplayActivity extends Activity {
    AlarmData data; int answer;
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON|WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        String id=getIntent().getStringExtra("id"); for(AlarmData d:AlarmData.all())if(d.id.equals(id)){data=d;break;}
        if(data==null){finish();return;}
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setGravity(Gravity.CENTER); box.setPadding(18,20,18,20); box.setBackgroundColor(Color.BLACK);
        TextView msg=new TextView(this); msg.setText(data.line1); msg.setTextColor(data.color); msg.setTextSize(data.twoLines?34:28);
        msg.setSingleLine(true); msg.setEllipsize(android.text.TextUtils.TruncateAt.MARQUEE); msg.setMarqueeRepeatLimit(-1); msg.setSelected(true); msg.setGravity(Gravity.CENTER);
        box.addView(msg,new LinearLayout.LayoutParams(-1,-2));
        if(data.twoLines && !data.line2.trim().isEmpty()){TextView sub=new TextView(this);sub.setText(data.line2);sub.setTextColor(data.color);sub.setTextSize(20);sub.setSingleLine(true);sub.setEllipsize(android.text.TextUtils.TruncateAt.MARQUEE);sub.setMarqueeRepeatLimit(-1);sub.setSelected(true);sub.setGravity(Gravity.CENTER);box.addView(sub,new LinearLayout.LayoutParams(-1,-2));}
        TextView q=new TextView(this); q.setTextColor(Color.WHITE);q.setTextSize(28);q.setGravity(Gravity.CENTER);q.setPadding(0,45,0,15);
        Random r=new Random(); int a=r.nextInt(8)+2, segundo=r.nextInt(8)+2; answer=a+segundo; q.setText(a+" + "+segundo+" = ?");
        box.addView(q);
        EditText input=new EditText(this);input.setTextColor(Color.WHITE);input.setHintTextColor(0xffaaaaaa);input.setHint("Resultado");input.setInputType(2);box.addView(input);
        Button close=new Button(this);close.setText("RESOLVER Y CERRAR");box.addView(close);
        close.setOnClickListener(v->{try{if(Integer.parseInt(input.getText().toString())==answer){finish();}else{input.setError("No es correcto. Probá otra vez.");newQuestion(q);}}catch(Exception e){input.setError("Escribí el resultado");}});
        setContentView(box);
    }
    void newQuestion(TextView q){Random r=new Random();int a=r.nextInt(8)+2,b=r.nextInt(8)+2;answer=a+b;q.setText(a+" + "+b+" = ?");}
}
