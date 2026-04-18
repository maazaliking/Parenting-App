package com.ghost.guardian.utils;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;

public class NetworkManager {

    private static final String TAG = "NetworkManager";
    // For Production, use your public domain/IP. For testing, use Ngrok URL.
    public static String BASE_URL = "https://your-ngrok-url.ngrok-free.app"; 
    
    private final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public void registerDevice(Context context, String fcmToken) {
        try {
            JSONObject json = new JSONObject();
            json.put("deviceId", Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID));
            json.put("deviceName", Build.MODEL);
            json.put("osVersion", Build.VERSION.RELEASE);
            json.put("fcmToken", fcmToken);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(BASE_URL + "/api/devices/register")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Registration Failed: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    Log.d(TAG, "Registration Success: " + response.body().string());
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error building registration JSON", e);
        }
    }
}
