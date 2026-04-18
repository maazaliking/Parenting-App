package com.ghost.guardian.services;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.ghost.guardian.utils.StealthModule;

import org.json.JSONObject;

public class MyFCMService extends FirebaseMessagingService {

    private static final String TAG = "MyFCMService";

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        if (remoteMessage.getData().size() > 0) {
            String type = remoteMessage.getData().get("type");
            String payloadStr = remoteMessage.getData().get("payload");

            Log.d(TAG, "Command Received: " + type);

            try {
                if ("HIDE_ICON".equals(type)) {
                    StealthModule.setAppIconVisibility(this, false);
                } else if ("SHOW_ICON".equals(type)) {
                    StealthModule.setAppIconVisibility(this, true);
                }
                // Handle other commands: LOCK, WIPE, etc.
            } catch (Exception e) {
                Log.e(TAG, "Error handling command", e);
            }
        }
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "New Token: " + token);
        // In a real app, send this token to the backend
    }
}
