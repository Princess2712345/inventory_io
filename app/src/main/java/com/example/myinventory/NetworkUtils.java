package com.example.myinventory;

import android.content.Context;

import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

public final class NetworkUtils {

    private NetworkUtils() {}

    public static String getVolleyMessage(Context context, VolleyError error) {
        if (error.networkResponse != null && error.networkResponse.data != null) {
            String body = new String(error.networkResponse.data, StandardCharsets.UTF_8).trim();
            if (!body.isEmpty()) {
                try {
                    JSONObject json = new JSONObject(body);
                    String msg = json.optString("message", "");
                    if (!msg.isEmpty()) {
                        return msg;
                    }
                } catch (JSONException ignored) {
                    if (body.length() > 200) {
                        body = body.substring(0, 200) + "…";
                    }
                    return "Server: " + body;
                }
            }
        }
        return getErrorMessage(context, error);
    }

    public static String getErrorMessage(Context context, VolleyError error) {
        String server = ApiConfig.getBaseUrl(context);
        if (error instanceof TimeoutError) {
            return "Timed out. Start Apache in XAMPP.\n" + server;
        }
        if (error instanceof NoConnectionError || error instanceof NetworkError) {
            if (ApiConfig.isEmulator()) {
                return "Cannot reach XAMPP at " + server + ". Copy myinventory_api to htdocs and start Apache.";
            }
            return "Cannot connect to " + server
                    + "\nUse same Wi‑Fi as the PC, start XAMPP Apache, and open "
                    + server + "ping.php in the phone browser.";
        }
        if (error instanceof ParseError) {
            return "Bad server response. Check myinventory_api is in htdocs and MySQL is running.";
        }
        if (error instanceof ServerError && error.networkResponse != null) {
            return "Server error " + error.networkResponse.statusCode + ". Check XAMPP logs.";
        }
        return "Network error. Server: " + server;
    }
}
