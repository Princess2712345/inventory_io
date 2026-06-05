package com.example.myinventory;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePhoto;
    private EditText etProfileName, etProfileUsername, etProfileEmail, etProfilePassword;
    private TextView tvProfileRole;
    private String pendingImageBase64;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) uploadImageFromUri(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView title = findViewById(R.id.tvAppBarTitle);
        if (title != null) title.setText("My profile");

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivMenu).setVisibility(android.view.View.GONE);

        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        etProfileName = findViewById(R.id.etProfileName);
        etProfileUsername = findViewById(R.id.etProfileUsername);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfilePassword = findViewById(R.id.etProfilePassword);
        tvProfileRole = findViewById(R.id.tvProfileRole);

        FloatingActionButton fabChangePhoto = findViewById(R.id.fabChangePhoto);
        if (fabChangePhoto != null) {
            fabChangePhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        }

        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> saveProfile());

        loadProfileFromServer();
    }

    private void loadProfileFromServer() {
        SharedPreferences prefs = getSharedPreferences(ApiConfig.PREF_NAME, MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        if (userId.isEmpty()) {
            fillFromPrefs(prefs);
            return;
        }

        String url = ApiConfig.url(this, "fetch_profile.php?user_id=" + userId);
        StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONObject json = new JSONObject(response);
                if ("success".equals(json.getString("status"))) {
                    JSONObject data = json.getJSONObject("data");
                    etProfileName.setText(data.getString("full_name"));
                    etProfileUsername.setText(data.optString("username", ""));
                    etProfileEmail.setText(data.getString("email"));
                    tvProfileRole.setText("Role: " + data.getString("role"));

                    String photo = data.optString("profile_photo", "");
                    if (!photo.isEmpty()) {
                        loadPhotoUrl(photo);
                        prefs.edit().putString("profile_photo", photo).apply();
                    }
                }
            } catch (JSONException e) {
                fillFromPrefs(prefs);
            }
        }, error -> fillFromPrefs(prefs));
        Volley.newRequestQueue(this).add(request);
    }

    private void fillFromPrefs(SharedPreferences prefs) {
        etProfileName.setText(prefs.getString("user_fullname", ""));
        etProfileUsername.setText(prefs.getString("user_username", ""));
        etProfileEmail.setText(prefs.getString("user_email", ""));
        tvProfileRole.setText("Role: " + prefs.getString("user_role", "Staff"));
        String photo = prefs.getString("profile_photo", "");
        if (!photo.isEmpty()) loadPhotoUrl(photo);
    }

    private void loadPhotoUrl(String url) {
        ImageRequest request = new ImageRequest(url,
                bitmap -> {
                    ivProfilePhoto.setImageBitmap(bitmap);
                    ivProfilePhoto.setPadding(0, 0, 0, 0);
                },
                0, 0, ImageView.ScaleType.CENTER_CROP, Bitmap.Config.RGB_565,
                error -> Log.e("PROFILE_IMG", error.toString()));
        Volley.newRequestQueue(this).add(request);
    }

    private void uploadImageFromUri(Uri uri) {
        try {
            InputStream stream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(stream);
            if (stream != null) stream.close();
            if (bitmap == null) {
                Toast.makeText(this, "Could not read image", Toast.LENGTH_SHORT).show();
                return;
            }
            ivProfilePhoto.setImageBitmap(bitmap);
            ivProfilePhoto.setPadding(0, 0, 0, 0);

            int maxSide = Math.max(bitmap.getWidth(), bitmap.getHeight());
            float scale = maxSide > 320 ? 320f / maxSide : 1f;
            int w = Math.max(1, Math.round(bitmap.getWidth() * scale));
            int h = Math.max(1, Math.round(bitmap.getHeight() * scale));
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, w, h, true);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, baos);
            pendingImageBase64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);

            uploadPhotoToServer(pendingImageBase64);
        } catch (Exception e) {
            Toast.makeText(this, "Image error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadPhotoToServer(String base64) {
        SharedPreferences prefs = getSharedPreferences(ApiConfig.PREF_NAME, MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        if (userId.isEmpty()) {
            Toast.makeText(this, "Log in again to upload photo", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.url(this, "upload_profile_photo.php");
        try {
            JSONObject body = new JSONObject();
            body.put("user_id", userId);
            body.put("image_base64", base64);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, body,
                    json -> {
                        if ("success".equals(json.optString("status"))) {
                            String photoUrl = json.optString("profile_photo", "");
                            prefs.edit().putString("profile_photo", photoUrl).apply();
                            Toast.makeText(this, "Photo updated", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, json.optString("message", "Upload failed"), Toast.LENGTH_LONG).show();
                        }
                    },
                    error -> Toast.makeText(this, NetworkUtils.getVolleyMessage(this, error), Toast.LENGTH_LONG).show()
            );
            request.setRetryPolicy(new DefaultRetryPolicy(30_000, 0, 1f));
            Volley.newRequestQueue(this).add(request);
        } catch (JSONException e) {
            Toast.makeText(this, "Could not prepare upload", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveProfile() {
        SharedPreferences prefs = getSharedPreferences(ApiConfig.PREF_NAME, MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        if (userId.isEmpty()) {
            Toast.makeText(this, "Log in again to save profile", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.url(this, "update_profile.php");
        StringRequest request = new StringRequest(Request.Method.POST, url, response -> {
            try {
                JSONObject json = new JSONObject(response);
                if ("success".equals(json.getString("status"))) {
                    prefs.edit()
                            .putString("user_fullname", etProfileName.getText().toString().trim())
                            .putString("user_username", etProfileUsername.getText().toString().trim())
                            .putString("user_email", etProfileEmail.getText().toString().trim())
                            .apply();
                    Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, json.optString("message", "Save failed"), Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                Toast.makeText(this, "Save response error", Toast.LENGTH_SHORT).show();
            }
        }, error -> Toast.makeText(this, NetworkUtils.getErrorMessage(this, error), Toast.LENGTH_LONG).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("user_id", userId);
                p.put("full_name", etProfileName.getText().toString().trim());
                p.put("username", etProfileUsername.getText().toString().trim());
                p.put("email", etProfileEmail.getText().toString().trim());
                String pass = etProfilePassword.getText().toString().trim();
                if (!pass.isEmpty()) p.put("password", pass);
                return p;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }
}
