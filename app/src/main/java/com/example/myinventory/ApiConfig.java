package com.example.myinventory;

import android.content.Context;
import android.os.Build;

/**
 * API server URL. Emulator uses 10.0.2.2; physical devices use the PC LAN IP below.
 */
public final class ApiConfig {

    public static final String PREF_NAME = "InventyPrefs";

    public static final String DEVICE_BASE_URL = "http://10.27.246.16/myinventory_api/";

    public static final String EMULATOR_BASE_URL = "http://10.0.2.2/myinventory_api/";

    private ApiConfig() {}

    public static String getBaseUrl(Context context) {
        return isEmulator() ? EMULATOR_BASE_URL : DEVICE_BASE_URL;
    }

    public static String url(Context context, String endpoint) {
        return getBaseUrl(context) + endpoint;
    }

    public static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MODEL.contains("sdk_gphone")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk".equals(Build.PRODUCT);
    }
}
