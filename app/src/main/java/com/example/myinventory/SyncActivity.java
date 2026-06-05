package com.example.myinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

// Volley and JSON engine structures
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONException;
import org.json.JSONObject;

public class SyncActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageView ivMenu, ivBack;
    private FloatingActionButton fabSyncNow;
    private TextView tvLastSync;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sync);

        TextView appBarTitle = findViewById(R.id.tvAppBarTitle);
        if (appBarTitle != null) {
            appBarTitle.setText("Data sync");
        }

        // 1. Initialize UI Components
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        ivMenu = findViewById(R.id.ivMenu);
        ivBack = findViewById(R.id.ivBack);
        fabSyncNow = findViewById(R.id.fabSyncNow);
        tvLastSync = findViewById(R.id.tvLastSync);

        // 2. Handle Glass Header Padding
        View header = findViewById(R.id.header);
        if (header != null) {
            ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), v.getPaddingBottom());
                return insets;
            });
        }

        // 3. Navigation Drawer Setup
        setupNavigationDrawer();

        // 4. Dual Navigation Listeners
        if (ivMenu != null) {
            ivMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        }

        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        }

        // 5. FAB Sync Network Action
        if (fabSyncNow != null) {
            fabSyncNow.setOnClickListener(v -> triggerCloudSynchronization());
        }

        // 6. Back Press Handling
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });
    }

    // --- LIVE SYNCHRONIZATION PIPELINE ---
    private void triggerCloudSynchronization() {
        // Trigger Rotation Animation
        RotateAnimation rotate = new RotateAnimation(
                0, 360,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        rotate.setDuration(1000);
        rotate.setRepeatCount(Animation.INFINITE); // Spin continuously until data arrives
        fabSyncNow.startAnimation(rotate);

        if (tvLastSync != null) {
            tvLastSync.setText("Connecting to server...");
        }
        fabSyncNow.setEnabled(false);

        String url = ApiConfig.url(this, "sync_status.php");

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    // Halt layout rotation animation safely
                    fabSyncNow.clearAnimation();
                    fabSyncNow.setEnabled(true);

                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getString("status").equals("success")) {
                            String serverSyncedTime = jsonObject.getString("sync_time");

                            if (tvLastSync != null) {
                                tvLastSync.setText("Last synced: " + serverSyncedTime);
                            }
                            Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        } else {
                            if (tvLastSync != null) tvLastSync.setText("Sync failed");
                            Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Response mapping error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    // Handle network timeout or disconnect fallback
                    fabSyncNow.clearAnimation();
                    fabSyncNow.setEnabled(true);
                    Log.e("SYNC_ERROR", error.toString());

                    if (tvLastSync != null) {
                        tvLastSync.setText("Sync failed — check network");
                    }
                    Toast.makeText(this, NetworkUtils.getErrorMessage(SyncActivity.this, error), Toast.LENGTH_LONG).show();
                });

        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void setupNavigationDrawer() {
        if (navigationView != null) {
            View header = navigationView.getHeaderView(0);
            if (header == null) header = navigationView.inflateHeaderView(R.layout.nav_header);
            ProfileHelper.bindNavHeader(header, this);
            navigationView.setCheckedItem(R.id.nav_sync);
            navigationView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    finish();
                } else if (id == R.id.nav_users) {
                    startActivity(new Intent(this, UsersActivity.class));
                    finish();
                } else if (id == R.id.nav_suppliers) {
                    startActivity(new Intent(this, SuppliersActivity.class));
                    finish();
                } else if (id == R.id.nav_items) {
                    startActivity(new Intent(this, ItemsActivity.class));
                    finish();
                } else if (id == R.id.nav_audit_logs) {
                    startActivity(new Intent(this, AuditLogsActivity.class));
                    finish();
                } else if (id == R.id.nav_logout) {
                    showLogoutConfirmation();
                }

                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            });
        }
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    SharedPreferences.Editor editor = getSharedPreferences("InventyPrefs", MODE_PRIVATE).edit();
                    editor.putBoolean("isLoggedIn", false).apply();
                    startActivity(new Intent(this, MainActivity.class)
                            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }
}