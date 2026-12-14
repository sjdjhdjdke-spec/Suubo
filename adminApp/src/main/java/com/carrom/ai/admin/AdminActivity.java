package com.carrom.ai.admin;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.functions.FirebaseFunctions;
import java.util.*;

public class AdminActivity extends Activity {\n    interface ResultCallback { void accept(Map result); }
    private final String API_KEY="AIzaSyDB0kI2qW1-U75Btc-hyrXpBfrmx1mnXoc";
    private final String APP_ID="1:491450763858:web:f4dd8d6e8bfa8d640a6d8b";
    private FirebaseAuth auth;
    private FirebaseFunctions functions;
    private LinearLayout root, list;
    private EditText email,password;
    private TextView message,stats;
    private ProgressBar progress;
    private int red=0xffc51b2b;
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        if(FirebaseApp.getApps(this).isEmpty()){
            FirebaseOptions options=new FirebaseOptions.Builder().setApiKey(API_KEY).setApplicationId(APP_ID).setProjectId("koscheat-keygen").setDatabaseUrl("https://koscheat-keygen-default-rtdb.firebaseio.com").build();
            FirebaseApp.initializeApp(this,options);
        }
        auth=FirebaseAuth.getInstance(); functions=FirebaseFunctions.getInstance("asia-south1");
        showLogin();
    }
    private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setPadding(8,10,8,10);return t;}
    private Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red));b.setOnClickListener(v->r.run());return b;}
    private void base(String title){
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,22,22,22);root.setBackgroundColor(0xff101010);
        ScrollView sc=new ScrollView(this);sc.addView(root);setContentView(sc);root.addView(text(title,25));
        message=text("",14);root.addView(message);progress=new ProgressBar(this);progress.setVisibility(View.GONE);root.addView(progress);
    }
    private void showLogin(){
        base("CARROM AI ADMIN");
        email=new EditText(this);email.setSingleLine(true);email.setHint("Admin email");email.setText("jiten6490@gmail.com");root.addView(email);
        password=new EditText(this);password.setSingleLine(true);password.setHint("Firebase password");password.setInputType(129);root.addView(password);
        root.addView(button("LOGIN",()->login()));
        message.setText("Sign in with your Firebase Admin account.");
    }
    private void busy(boolean v){progress.setVisibility(v?View.VISIBLE:View.GONE);}
    private void login(){
        String e=email.getText().toString().trim(),p=password.getText().toString();
        if(e.isEmpty()||p.isEmpty()){message.setText("Enter email and password.");return;}
        busy(true);auth.signInWithEmailAndPassword(e,p).addOnCompleteListener(t->{
            busy(false);
            if(!t.isSuccessful()){message.setText("Login failed: "+t.getException().getMessage());return;}
            if(!"jiten6490@gmail.com".equalsIgnoreCase(auth.getCurrentUser().getEmail())){auth.signOut();message.setText("This account is not authorized as admin.");return;}
            showDashboard();
        });
    }
    private void call(String name,Map<String,Object> data,ResultCallback success){
        busy(true);functions.getHttpsCallable(name).call(data).addOnCompleteListener(t->{busy(false);if(!t.isSuccessful()){message.setText(name+": "+t.getException().getMessage());return;}Object d=t.getResult().getData();success.accept(d instanceof Map?(Map)d:new HashMap());});
    }
    private void showDashboard(){
        base("CARROM AI ADMIN • DASHBOARD");
        root.addView(button("LOG OUT",()->{auth.signOut();showLogin();}));
        stats=text("Loading key statistics…",17);root.addView(stats);
        Spinner durations=new Spinner(this);String[] ds={"1 Day","7 Days","15 Days","30 Days","60 Days","90 Days","Lifetime"};durations.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,ds));root.addView(durations);
        root.addView(button("GENERATE LICENSE KEY",()->{int[] days={1,7,15,30,60,90,0};Map<String,Object>d=new HashMap<>();d.put("days",days[durations.getSelectedItemPosition()]);call("createLicense",d,r->{message.setText("NEW KEY: "+r.get("key"));loadKeys();});}));
        root.addView(button("REFRESH KEYS",()->loadKeys()));
        list=new LinearLayout(this);list.setOrientation(1);root.addView(list);loadKeys();
    }
    private void loadKeys(){
        Map<String,Object>d=new HashMap<>();call("listLicenses",d,r->{
            list.removeAllViews();Object raw=r.get("licenses");List rows=raw instanceof List?(List)raw:new ArrayList();
            int active=0;for(Object o:rows)if(o instanceof Map&&"ACTIVE".equals(((Map)o).get("status")))active++;
            stats.setText("Total Keys: "+rows.size()+"    Active: "+active);
            for(Object o:rows){if(!(o instanceof Map))continue;Map k=(Map)o;String key=String.valueOf(k.get("key")),status=String.valueOf(k.get("status"));int count=k.get("deviceCount") instanceof Number?((Number)k.get("deviceCount")).intValue():0;
                TextView item=text(key+"\n"+status+" • Devices: "+count,15);list.addView(item);
                LinearLayout actions=new LinearLayout(this);
                Button toggle=button("ACTIVE".equals(status)?"BLOCK":"ACTIVATE",()->{Map<String,Object>x=new HashMap<>();x.put("key",key);x.put("status","ACTIVE".equals(status)?"DISABLED":"ACTIVE");call("setLicenseStatus",x,z->loadKeys());});
                Button reset=button("RESET DEVICE",()->{Map<String,Object>x=new HashMap<>();x.put("key",key);call("resetLicenseDevices",x,z->loadKeys());});
                Button del=button("DELETE",()->new AlertDialog.Builder(this).setMessage("Delete "+key+"?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(a,b)->{Map<String,Object>x=new HashMap<>();x.put("key",key);call("deleteLicense",x,z->loadKeys());}).show());
                actions.addView(toggle);actions.addView(reset);actions.addView(del);list.addView(actions);
            }
        });
    }
}