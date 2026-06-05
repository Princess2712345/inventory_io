package com.example.myinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AuditLogsActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private RecyclerView rvAuditLogs;
    private ActivityAdapter adapter;
    private final List<ActivityItem> auditList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_audit_logs);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        rvAuditLogs = findViewById(R.id.rvAuditLogs);

        TextView title = findViewById(R.id.tvAppBarTitle);
        if (title != null) {
            title.setText("Audit logs");
        }

        ImageView ivMenu = findViewById(R.id.ivMenu);
        ImageView ivBack = findViewById(R.id.ivBack);
        if (ivMenu != null) {
            ivMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        }
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        }

        View header = findViewById(R.id.header);
        if (header != null) {
            ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(v.getPaddingLeft(), bars.top, v.getPaddingRight(), v.getPaddingBottom());
                return insets;
            });
        }

        adapter = new ActivityAdapter(auditList);
        rvAuditLogs.setLayoutManager(new LinearLayoutManager(this));
        rvAuditLogs.setAdapter(adapter);

        setupNavigationDrawer();
        fetchAuditLogs();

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

    @Override
    protected void onResume() {
        super.onResume();
        fetchAuditLogs();
    }

    private void fetchAuditLogs() {
        String url = ApiConfig.url(this, "fetch_audit_logs.php");
        StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONObject json = new JSONObject(response);
                if ("success".equals(json.optString("status"))) {
                    JSONArray arr = json.optJSONArray("data");
                    auditList.clear();
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject obj = arr.getJSONObject(i);
                            String status = obj.optString("status", "IN");
                            int qty = obj.optInt("quantity", 0);
                            String action = obj.optString("action", "");
                            int color;
                            String signedQty;
                            String title;

                            if ("IN".equals(status)) {
                                color = Color.parseColor("#2E7D32");
                                signedQty = "+" + qty;
                            } else if ("OUT".equals(status)) {
                                color = Color.parseColor("#C62828");
                                signedQty = "-" + qty;
                            } else {
                                color = Color.parseColor("#F57F17");
                                signedQty = qty == 0 ? "0" : String.valueOf(qty);
                            }

                            switch (action) {
                                case "ITEM_DELETE":
                                    title = "Item Deleted: " + obj.optString("item_name", "Item");
                                    break;
                                case "LOGIN_SUCCESS":
                                    title = "Login Success";
                                    break;
                                case "LOGIN_FAILED":
                                    title = "Login Failed";
                                    break;
                                case "REGISTER_SUCCESS":
                                    title = "Account Created";
                                    break;
                                case "REGISTER_DUPLICATE":
                                    title = "Register Duplicate";
                                    break;
                                case "USER_ADD_SUCCESS":
                                    title = "User Added: " + obj.optString("item_name", "User");
                                    break;
                                case "USER_DELETE_SUCCESS":
                                    title = "User Removed: " + obj.optString("item_name", "User");
                                    break;
                                case "SUPPLIER_ADD_SUCCESS":
                                    title = "Supplier Added: " + obj.optString("item_name", "Supplier");
                                    break;
                                case "PROFILE_UPDATE_SUCCESS":
                                    title = "Profile Updated";
                                    break;
                                case "PROFILE_PHOTO_UPLOAD_SUCCESS":
                                    title = "Profile Photo Updated";
                                    break;
                                case "FORGOT_PASSWORD_REQUEST":
                                    title = "Password Reset Requested";
                                    break;
                                case "SYNC_MANUAL":
                                    title = "Manual Sync";
                                    break;
                                default:
                                    title = ("IN".equals(status) ? "Stock In: " : "OUT".equals(status) ? "Stock Out: " : "Activity: ")
                                            + obj.optString("item_name", action.isEmpty() ? "Event" : action);
                                    break;
                            }
                            auditList.add(new ActivityItem(
                                    title,
                                    obj.optString("time", ""),
                                    signedQty,
                                    "By: " + obj.optString("performed_by", "System"),
                                    color
                            ));
                        }
                    }
                    adapter.notifyDataSetChanged();
                }
            } catch (JSONException e) {
                Log.e("AUDIT_PARSE", e.getMessage() == null ? "Parse failed" : e.getMessage());
            }
        }, error -> Log.e("AUDIT_FETCH", error.toString()));
        Volley.newRequestQueue(this).add(request);
    }

    private void setupNavigationDrawer() {
        if (navigationView == null) return;
        View navHeader = navigationView.getHeaderView(0);
        if (navHeader == null) {
            navHeader = navigationView.inflateHeaderView(R.layout.nav_header);
        }
        ProfileHelper.bindNavHeader(navHeader, this);
        navigationView.setCheckedItem(R.id.nav_audit_logs);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));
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
            } else if (id == R.id.nav_sync) {
                startActivity(new Intent(this, SyncActivity.class));
                finish();
            } else if (id == R.id.nav_logout) {
                showLogoutConfirmation();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    SharedPreferences.Editor editor = getSharedPreferences("InventyPrefs", MODE_PRIVATE).edit();
                    editor.putBoolean("isLoggedIn", false).apply();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
