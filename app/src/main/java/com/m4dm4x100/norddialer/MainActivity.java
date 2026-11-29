package com.m4dm4x100.norddialer;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private EditText number;
    private static final int ROLE_REQUEST = 42;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(15, 23, 42));
        getWindow().setNavigationBarColor(Color.rgb(15, 23, 42));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        root.setBackgroundColor(Color.rgb(248, 250, 252));
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("Nord Dialer");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(15, 23, 42));
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, 64));

        Button setDefault = new Button(this);
        setDefault.setText("Set as default phone app");
        setDefault.setOnClickListener(v -> requestDialerRole());
        root.addView(setDefault);

        number = new EditText(this);
        number.setSingleLine(true);
        number.setTextSize(28);
        number.setGravity(Gravity.CENTER);
        number.setHint("Enter phone number");
        number.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        String incoming = getIntent().getDataString();
        if (incoming != null && incoming.startsWith("tel:")) number.setText(Uri.decode(incoming.substring(4)));
        root.addView(number, new LinearLayout.LayoutParams(-1, 76));

        String[][] keys = {{"1","2","3"},{"4","5","6"},{"7","8","9"},{"*","0","#"}};
        for (String[] row : keys) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);
            for (String key : row) {
                Button b = new Button(this);
                b.setText(key);
                b.setTextSize(24);
                b.setOnClickListener(v -> number.append(key));
                line.addView(b, new LinearLayout.LayoutParams(0, 68, 1));
            }
            root.addView(line);
        }
        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        Button erase = new Button(this); erase.setText("⌫");
        erase.setOnClickListener(v -> { int n=number.length(); if(n>0) number.getText().delete(n-1,n); });
        Button call = new Button(this); call.setText("Call");
        call.setTextColor(Color.WHITE); call.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(22,163,74)));
        call.setOnClickListener(v -> placeCall());
        actions.addView(erase, new LinearLayout.LayoutParams(0,64,1));
        actions.addView(call, new LinearLayout.LayoutParams(0,64,2));
        root.addView(actions);
        TextView note = new TextView(this);
        note.setText("Simple, private dial pad • Calls handled by Android Telecom");
        note.setGravity(Gravity.CENTER);
        note.setTextColor(Color.GRAY);
        root.addView(note, new LinearLayout.LayoutParams(-1, 56));
    }

    private void requestDialerRole() {
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            RoleManager rm = getSystemService(RoleManager.class);
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER))
                startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_DIALER), ROLE_REQUEST);
            else Toast.makeText(this, "Already the default phone app (or role unavailable)", Toast.LENGTH_SHORT).show();
        }
    }

    private void placeCall() {
        String value = number.getText().toString().trim();
        if (value.isEmpty()) { Toast.makeText(this, "Enter a number first", Toast.LENGTH_SHORT).show(); return; }
        try {
            TelecomManager telecom = getSystemService(TelecomManager.class);
            telecom.placeCall(Uri.fromParts("tel", value, null), new Bundle());
        } catch (Exception e) {
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", value, null));
            startActivity(dial);
        }
    }
}