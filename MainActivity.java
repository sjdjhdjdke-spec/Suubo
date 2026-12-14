package com.carrom.ai.overlay;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.functions.FirebaseFunctions;
import java.util.*;

public class MainActivity extends Activity {
    EditText keyInput;
    TextView status;
    ProgressBar loading;
    Button verifyButton, overlayButton, gameButton;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseOptions options = new FirebaseOptions.Builder()
                .setApiKey("AIzaSyDB0kI2qW1-U75Btc-hyrXpBfrmx1mnXoc")
                .setApplicationId("1:491450763858:web:f4dd8d6e8bfa8d640a6d8b")
                .setProjectId("koscheat-keygen")
                .setDatabaseUrl("https://koscheat-keygen-default-rtdb.firebaseio.com")
                .build();
            FirebaseApp.initializeApp(this, options);
        }
        LinearLayout page = new LinearLayout(this); page.setOrientation(1); page.setPadding(28,36,28,28); page.setBackgroundColor(Color.rgb(10,10,10));
        TextView title = new TextView(this); title.setText("CARROM AI"); title.setTextColor(Color.WHITE); title.setTextSize(28); title.setPadding(0,0,0,18); page.addView(title);
        TextView sub = new TextView(this); sub.setText("Real Carrom Pool • Floating guidance panel"); sub.setTextColor(0xffbbbbbb); sub.setTextSize(14); page.addView(sub);
        keyInput = new EditText(this); keyInput.setSingleLine(true); keyInput.setHint("Enter your license key"); keyInput.setHintTextColor(0xff888888); keyInput.setTextColor(Color.WHITE); keyInput.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffff3030)); page.addView(keyInput);
        verifyButton = makeButton("VERIFY LICENSE"); page.addView(verifyButton);
        loading = new ProgressBar(this); loading.setIndeterminate(true); loading.setVisibility(View.GONE); page.addView(loading);
        status = new TextView(this); status.setText("Enter your key to continue."); status.setTextColor(0xffdddddd); status.setPadding(0,16,0,16); page.addView(status);
        overlayButton = makeButton("START FLOATING PANEL"); overlayButton.setEnabled(false); page.addView(overlayButton);
        gameButton = makeButton("OPEN REAL CARROM POOL"); gameButton.setEnabled(false); page.addView(gameButton);
        TextView note = new TextView(this); note.setText("The panel provides manual angle/power guidance. It does not read or control the game, auto-aim, or auto-shoot."); note.setTextColor(0xffaaaaaa); note.setPadding(0,22,0,0); page.addView(note);
        setContentView(page);
        verifyButton.setOnClickListener(v -> verifyKey());
        overlayButton.setOnClickListener(v -> startOverlay());
        gameButton.setOnClickListener(v -> openGame());
    }
    Button makeButton(String t) { Button b=new Button(this); b.setText(t); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffb51220)); return b; }
    void verifyKey() {
        String key=keyInput.getText().toString().trim();
        if(key.isEmpty()){ status.setText("Please enter a license key."); return; }
        status.setText("Checking license securely…");
        verifyButton.setEnabled(false); loading.setVisibility(View.VISIBLE); overlayButton.setEnabled(false); gameButton.setEnabled(false);
        FirebaseAuth.getInstance().signInAnonymously().addOnSuccessListener(auth -> {
            Map<String,Object> data=new HashMap<>(); data.put("key",key);
            FirebaseFunctions.getInstance("asia-south1").getHttpsCallable("verifyLicense").call(data)
                .addOnSuccessListener(result -> {
                    Map<?,?> out=(Map<?,?>)result.getData();
                    loading.setVisibility(View.GONE); verifyButton.setEnabled(true);
                    if(Boolean.TRUE.equals(out.get("valid"))) {
                        getSharedPreferences("carrom",MODE_PRIVATE).edit().putString("license",key).putBoolean("valid",true).apply();
                        status.setText("License active. You can start the panel.");
                        overlayButton.setEnabled(true); gameButton.setEnabled(true);
                    } else {
                        String reason=String.valueOf(out.get("reason"));
                        String message="License rejected.";
                        if("not-found".equals(reason)) message="This license key was not found.";
                        else if("disabled".equals(reason)) message="This license key has been disabled by admin.";
                        else if("expired".equals(reason)) message="This license key has expired.";
                        else if("device-limit".equals(reason)) message="This key is already used on another device.";
                        status.setText(message);
                    }
                }).addOnFailureListener(e -> { loading.setVisibility(View.GONE); verifyButton.setEnabled(true); status.setText("Verification failed: "+e.getLocalizedMessage()); });
        }).addOnFailureListener(e -> { loading.setVisibility(View.GONE); verifyButton.setEnabled(true); status.setText("Network/Auth error: "+e.getLocalizedMessage()); });
    }
    void startOverlay() {
        if(!Settings.canDrawOverlays(this)) {
            Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()));
            startActivity(i); status.setText("Allow 'Display over other apps', then return and tap START again."); return;
        }
        Intent service=new Intent(this,OverlayService.class);
        if(Build.VERSION.SDK_INT>=26) startForegroundService(service); else startService(service);
        status.setText("Floating panel started. Open Carrom Pool.");
    }
    void openGame() {
        Intent launch=getPackageManager().getLaunchIntentForPackage("com.miniclip.carrom");
        if(launch!=null) startActivity(launch);
        else startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.miniclip.carrom")));
    }
}