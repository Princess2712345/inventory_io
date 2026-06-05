package com.example.myinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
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

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private RecyclerView rvRecentActivity;
    private CardView cardUsers, cardSuppliers, cardItems, cardSync, cardAuditLogs;
    private ProgressBar pbStockIn, pbStockOut;
    private TextView tvStockIn, tvStockOut;
    private List<ActivityItem> recentList = new ArrayList<>();
    private ActivityAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // UI Initialization
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        rvRecentActivity = findViewById(R.id.rvRecentActivity);
        ImageView ivMenu = findViewById(R.id.ivMenu);
        ImageView ivProfile = findViewById(R.id.ivProfile);
        if (ivProfile != null) {
            ivProfile.setOnClickListener(v -> ProfileHelper.openProfile(this));
        }

        pbStockIn = findViewById(R.id.pbStockIn);
        pbStockOut = findViewById(R.id.pbStockOut);
        tvStockIn = findViewById(R.id.tvStockIn);
        tvStockOut = findViewById(R.id.tvStockOut);

        cardUsers = findViewById(R.id.cardUsers);
        cardSuppliers = findViewById(R.id.cardSuppliers);
        cardItems = findViewById(R.id.cardItems);
        cardSync = findViewById(R.id.cardSync);
        cardAuditLogs = findViewById(R.id.cardAuditLogs);

        // Role-Based Restriction
        SharedPreferences prefs = getSharedPreferences("InventyPrefs", MODE_PRIVATE);
        String userRole = prefs.getString("user_role", "Staff");
        if (!"Admin".equals(userRole)) {
            if (cardUsers != null) cardUsers.setVisibility(View.GONE);
            if (navigationView != null) navigationView.getMenu().findItem(R.id.nav_users).setVisible(false);
        }

        setupNavigationDrawer();
        updateNavigationHeader();

        // Setup RecyclerView
        adapter = new ActivityAdapter(recentList);
        rvRecentActivity.setLayoutManager(new LinearLayoutManager(this));
        rvRecentActivity.setAdapter(adapter);

        if (ivMenu != null) ivMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        setupCardListeners();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) drawerLayout.closeDrawer(GravityCompat.START);
                else moveTaskToBack(true);
            }
        });
    }

    private void updateNavigationHeader() {
        if (navigationView != null) {
            View headerView = navigationView.getHeaderView(0);
            if (headerView == null) headerView = navigationView.inflateHeaderView(R.layout.nav_header);
            ProfileHelper.bindNavHeader(headerView, this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchDashboardMetrics();
        setupRecentActivity(); // Automatically refreshes on return
        if (navigationView != null) navigationView.setCheckedItem(R.id.nav_home);
        updateNavigationHeader();
    }

    private void fetchDashboardMetrics() {
        String url = ApiConfig.url(this, "dashboard_stats.php");
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                if (jsonObject.getString("status").equals("success")) {
                    updateStockStats(
                            jsonObject.getInt("stock_in"),
                            jsonObject.getInt("stock_out"),
                            jsonObject.getInt("total"),
                            jsonObject.optInt("item_count", 0),
                            jsonObject.optInt("low_stock_count", 0)
                    );
                }
            } catch (JSONException e) { e.printStackTrace(); }
        }, error -> Log.e("DASHBOARD_ERROR", error.toString()));
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void updateStockStats(int inUnits, int outUnits, int total, int itemCount, int lowStock) {
        if (total <= 0) total = 1;
        int progressIn = (inUnits * 100) / total;
        int progressOut = (outUnits * 100) / total;
        tvStockIn.setText("Stock received: " + inUnits + " units (" + progressIn + "% of movement)");
        tvStockOut.setText("Stock issued: " + outUnits + " units (" + progressOut + "% of movement)");
        pbStockIn.setProgress(progressIn);
        pbStockOut.setProgress(progressOut);
        if (itemCount > 0 && navigationView != null) {
            navigationView.getMenu().findItem(R.id.nav_items).setTitle("Items (" + itemCount + ")");
        }
    }

    private void setupRecentActivity() {
        String url = ApiConfig.url(this, "fetch_recent_activity.php");
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                if (jsonObject.getString("status").equals("success")) {
                    JSONArray dataArray = jsonObject.getJSONArray("data");
                    recentList.clear();
                    for (int i = 0; i < dataArray.length(); i++) {
                        JSONObject obj = dataArray.getJSONObject(i);
                        recentList.add(new ActivityItem(
                                (obj.getString("status").equals("IN") ? "Stock In: " : "Stock Out: ") + obj.getString("item_name"),
                                obj.getString("time"),
                                (obj.getString("status").equals("IN") ? "+" : "-") + obj.getInt("quantity"),
                                "By: " + obj.getString("performed_by"),
                                obj.getString("status").equals("IN") ? Color.GREEN : Color.RED
                        ));
                    }
                    adapter.notifyDataSetChanged();
                }
            } catch (JSONException e) { Log.e("ACTIVITY_ERROR", e.getMessage()); }
        }, error -> Log.e("ACTIVITY_ERROR", error.toString()));
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void setupNavigationDrawer() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_users) startActivity(new Intent(this, UsersActivity.class));
            else if (id == R.id.nav_suppliers) startActivity(new Intent(this, SuppliersActivity.class));
            else if (id == R.id.nav_items) startActivity(new Intent(this, ItemsActivity.class));
            else if (id == R.id.nav_audit_logs) startActivity(new Intent(this, AuditLogsActivity.class));
            else if (id == R.id.nav_sync) startActivity(new Intent(this, SyncActivity.class));
            else if (id == R.id.nav_logout) showLogoutConfirmation();
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupCardListeners() {
        cardUsers.setOnClickListener(v -> startActivity(new Intent(this, UsersActivity.class)));
        cardSuppliers.setOnClickListener(v -> startActivity(new Intent(this, SuppliersActivity.class)));
        cardItems.setOnClickListener(v -> startActivity(new Intent(this, ItemsActivity.class)));
        cardSync.setOnClickListener(v -> startActivity(new Intent(this, SyncActivity.class)));
        if (cardAuditLogs != null) {
            cardAuditLogs.setOnClickListener(v -> startActivity(new Intent(this, AuditLogsActivity.class)));
        }
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout").setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null).show();
    }

    private void performLogout() {
        getSharedPreferences("InventyPrefs", MODE_PRIVATE).edit().putBoolean("isLoggedIn", false).apply();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}