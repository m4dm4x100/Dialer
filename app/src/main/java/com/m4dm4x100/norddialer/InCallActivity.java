package com.m4dm4x100.norddialer;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.telecom.Call;
import android.view.Gravity;
import android.widget.*;

public class InCallActivity extends Activity {
    private TextView status;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(15,23,42));
        getWindow().setNavigationBarColor(Color.rgb(15,23,42));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(24,24,24,24);
        root.setBackgroundColor(Color.rgb(15,23,42));
        setContentView(root);
        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(25);
        status.setGravity(Gravity.CENTER);
        root.addView(status, new LinearLayout.LayoutParams(-1,120));
        Button answer = new Button(this); answer.setText("Answer");
        answer.setOnClickListener(v -> { Call c=NordInCallService.currentCall; if(c!=null)c.answer(android.telecom.VideoProfile.STATE_AUDIO_ONLY); refresh(); });
        Button decline = new Button(this); decline.setText("Decline");
        decline.setOnClickListener(v -> { Call c=NordInCallService.currentCall; if(c!=null)c.reject(false,null); finish(); });
        Button hangup = new Button(this); hangup.setText("End call");
        hangup.setOnClickListener(v -> { Call c=NordInCallService.currentCall; if(c!=null)c.disconnect(); finish(); });
        root.addView(answer); root.addView(decline); root.addView(hangup);
        refresh();
    }
    private void refresh() {
        Call c=NordInCallService.currentCall;
        if(c==null){ status.setText("No active call"); return; }
        CharSequence display=c.getDetails().getHandle()==null ? "Unknown number" : c.getDetails().getHandle().getSchemeSpecificPart();
        status.setText(display + "\n" + (c.getState()==Call.STATE_RINGING ? "Incoming call" : "Call in progress"));
    }
}