package com.example.myinventory;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;

import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.Volley;

import android.graphics.Bitmap;
import android.widget.TextView;

public final class ProfileHelper {

    private ProfileHelper() {}

    public static void openProfile(Context context) {
        context.startActivity(new Intent(context, ProfileActivity.class));
    }

    public static void bindNavHeader(View headerView, Context context) {
        if (headerView == null) return;
        headerView.setOnClickListener(v -> openProfile(context));

        TextView name = headerView.findViewById(R.id.tvNavHeaderName);
        TextView email = headerView.findViewById(R.id.tvNavHeaderEmail);
        ImageView avatar = headerView.findViewById(R.id.ivNavAvatar);

        android.content.SharedPreferences prefs = context.getSharedPreferences(ApiConfig.PREF_NAME, Context.MODE_PRIVATE);
        if (name != null) name.setText(prefs.getString("user_fullname", "User"));
        if (email != null) email.setText(prefs.getString("user_email", ""));

        String photo = prefs.getString("profile_photo", "");
        if (avatar != null && photo != null && !photo.isEmpty()) {
            ImageRequest request = new ImageRequest(photo,
                    bitmap -> {
                        avatar.setImageBitmap(bitmap);
                        avatar.setPadding(0, 0, 0, 0);
                    },
                    0, 0, ImageView.ScaleType.CENTER_CROP, Bitmap.Config.RGB_565, null);
            Volley.newRequestQueue(context).add(request);
        }
    }
}
