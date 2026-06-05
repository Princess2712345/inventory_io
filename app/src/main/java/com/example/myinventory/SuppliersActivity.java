package com.example.myinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Volley & JSON Engine Imports
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuppliersActivity extends AppCompatActivity {

    private RecyclerView rvSuppliers;
    private SupplierAdapter adapter;
    private List<Supplier> supplierList;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private FloatingActionButton fabAddSupplier;
    private ImageView ivMenu, ivBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_suppliers);

        TextView appBarTitle = findViewById(R.id.tvAppBarTitle);
        if (appBarTitle != null) {
            appBarTitle.setText("Suppliers");
        }

        // 1. UI Initialization
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        ivMenu = findViewById(R.id.ivMenu);
        ivBack = findViewById(R.id.ivBack);
        rvSuppliers = findViewById(R.id.rvSuppliers);
        fabAddSupplier = findViewById(R.id.fabAddSupplier);

        // 2. Padding logic for the glass header
        View header = findViewById(R.id.header);
        if (header != null) {
            ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), v.getPaddingBottom());
                return insets;
            });
        }

        // 3. Setup Layout Framework Components
        setupNavigationDrawer();

        // Initialize empty runtime array lists for the adapter
        supplierList = new ArrayList<>();
        rvSuppliers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SupplierAdapter(supplierList, supplier -> new AlertDialog.Builder(SuppliersActivity.this)
                .setTitle(supplier.getName())
                .setMessage(supplier.getDetailsText())
                .setPositiveButton("Close", null)
                .show());
        rvSuppliers.setAdapter(adapter);

        // 4. Request Supplier Directory directly from DB API
        loadSuppliersFromDatabase();

        // 5. Click Listeners
        if (ivMenu != null) {
            ivMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        }

        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        }

        if (fabAddSupplier != null) {
            fabAddSupplier.setOnClickListener(v -> showAddSupplierDialog());
        }

        // Modern Back Press Handling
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

    // --- READ OPERATION (Fetch suppliers list) ---
    private void loadSuppliersFromDatabase() {
        String url = ApiConfig.url(this, "fetch_suppliers.php");

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getString("status").equals("success")) {
                            supplierList.clear(); // Empty current runtime list
                            JSONArray dataArray = jsonObject.getJSONArray("data");

                            for (int i = 0; i < dataArray.length(); i++) {
                                JSONObject supObj = dataArray.getJSONObject(i);
                                supplierList.add(new Supplier(
                                        supObj.optInt("id", 0),
                                        supObj.getString("supplier_name"),
                                        supObj.optString("supplier_contact", ""),
                                        supObj.optString("contact_name", ""),
                                        supObj.optString("phone", ""),
                                        supObj.optString("email", "")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(SuppliersActivity.this, "Data processing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("FETCH_SUPPLIERS_ERROR", error.toString());
                    Toast.makeText(SuppliersActivity.this, "Network error updating suppliers", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(stringRequest);
    }

    // --- CREATE OPERATION (Add dialog view builder) ---
    private void showAddSupplierDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_supplier, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText etSupplierName = dialogView.findViewById(R.id.etNewSupplierName);
        EditText etSupplierContact = dialogView.findViewById(R.id.etNewSupplierContact);
        android.widget.Button btnSave = dialogView.findViewById(R.id.btnSaveSupplier);

        btnSave.setOnClickListener(v -> {
            String name = etSupplierName.getText().toString().trim();
            String contact = etSupplierContact.getText().toString().trim();

            if (!name.isEmpty() && !contact.isEmpty()) {
                saveSupplierToDatabase(name, contact, dialog);
            } else {
                Toast.makeText(this, "Please enter all details", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void saveSupplierToDatabase(final String name, final String contact, final AlertDialog dialog) {
        String url = ApiConfig.url(this, "add_supplier.php");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getString("status").equals("success")) {
                            Toast.makeText(SuppliersActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                            loadSuppliersFromDatabase(); // Triggers display updates instantly
                        } else {
                            Toast.makeText(SuppliersActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e("ADD_SUPPLIER_ERROR", error.toString());
                    Toast.makeText(SuppliersActivity.this, "Failed to connect to backend", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("supplier_name", name);
                params.put("supplier_contact", contact);
                SharedPreferences prefs = getSharedPreferences("InventyPrefs", MODE_PRIVATE);
                params.put("performed_by", prefs.getString("user_fullname", "Staff"));
                return params;
            }
        };

        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void setupNavigationDrawer() {
        if (navigationView != null) {
            View header = navigationView.getHeaderView(0);
            if (header == null) header = navigationView.inflateHeaderView(R.layout.nav_header);
            ProfileHelper.bindNavHeader(header, this);
            navigationView.setCheckedItem(R.id.nav_suppliers);
            navigationView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    finish();
                } else if (id == R.id.nav_users) {
                    startActivity(new Intent(this, UsersActivity.class));
                    finish();
                } else if (id == R.id.nav_items) {
                    startActivity(new Intent(this, ItemsActivity.class));
                    finish();
                } else if (id == R.id.nav_audit_logs) {
                    startActivity(new Intent(this, AuditLogsActivity.class));
                    finish();
                } else if (id == R.id.nav_sync) {
                    startActivity(new Intent(this, SyncActivity.class));
                    finish();
                } else if (id == R.id.nav_logout) {
                    performLogout();
                }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            });
        }
    }

    private void performLogout() {
        SharedPreferences.Editor editor = getSharedPreferences("InventyPrefs", MODE_PRIVATE).edit();
        editor.putBoolean("isLoggedIn", false).apply();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}