package com.m4dm4x100.norddialer;

import android.content.Intent;
import android.telecom.Call;
import android.telecom.InCallService;

public class NordInCallService extends InCallService {
    static Call currentCall;
    @Override public void onCallAdded(Call call) {
        super.onCallAdded(call);
        currentCall = call;
        Intent intent = new Intent(this, InCallActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }
    @Override public void onCallRemoved(Call call) {
        if (currentCall == call) currentCall = null;
        super.onCallRemoved(call);
    }
}