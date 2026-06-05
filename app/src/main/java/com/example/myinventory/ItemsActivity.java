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

public class ItemsActivity extends AppCompatActivity {

    private RecyclerView rvItems;
    private ItemAdapter adapter;
    private List<InventoryItem> itemList;
    private ImageView ivMenu, ivBack;
    private FloatingActionButton fabAddItem;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_items);

        TextView appBarTitle = findViewById(R.id.tvAppBarTitle);
        if (appBarTitle != null) {
            appBarTitle.setText("Inventory items");
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        ivMenu = findViewById(R.id.ivMenu);
        ivBack = findViewById(R.id.ivBack);
        rvItems = findViewById(R.id.rvItems);
        fabAddItem = findViewById(R.id.fabAddItem);

        View header = findViewById(R.id.header);
        if (header != null) {
            ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), v.getPaddingBottom());
                return insets;
            });
        }

        setupNavigationDrawer();
        itemList = new ArrayList<>();
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(itemList, new ItemAdapter.OnItemActionListener() {
            @Override
            public void onViewDetails(InventoryItem item) {
                showItemDetailsDialog(item);
            }

            @Override
            public void onDeleteItem(InventoryItem item) {
                confirmDeleteItem(item);
            }
        });
        rvItems.setAdapter(adapter);

        loadItemsFromDatabase();

        if (ivMenu != null) ivMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
        if (fabAddItem != null) fabAddItem.setOnClickListener(v -> showAddItemDialog());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) drawerLayout.closeDrawer(GravityCompat.START);
                else finish();
            }
        });
    }

    private void loadItemsFromDatabase() {
        String url = ApiConfig.url(this, "fetch_items.php");
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                if (jsonObject.getString("status").equals("success")) {
                    itemList.clear();
                    JSONArray dataArray = jsonObject.getJSONArray("data");
                    for (int i = 0; i < dataArray.length(); i++) {
                        JSONObject itemObj = dataArray.getJSONObject(i);
                        itemList.add(new InventoryItem(
                                itemObj.optInt("id", 0),
                                itemObj.optString("sku", "—"),
                                itemObj.getString("item_name"),
                                itemObj.getString("quantity"),
                                itemObj.getString("category"),
                                itemObj.optString("unit", "pcs"),
                                itemObj.optInt("reorder_level", 10),
                                itemObj.optString("storage_location", "")
                        ));
                    }
                    adapter.notifyDataSetChanged();
                }
            } catch (JSONException e) { e.printStackTrace(); }
        }, error -> Log.e("FETCH_ITEMS_ERROR", error.toString()));
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void showAddItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_item, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        EditText etSku = dialogView.findViewById(R.id.etNewItemSku);
        EditText etName = dialogView.findViewById(R.id.etNewItemName);
        EditText etCategory = dialogView.findViewById(R.id.etNewItemCategory);
        EditText etQuantity = dialogView.findViewById(R.id.etNewItemQuantity);
        EditText etReorder = dialogView.findViewById(R.id.etReorderLevel);
        android.widget.Spinner spStatus = dialogView.findViewById(R.id.spItemStatus);
        android.widget.Spinner spUnit = dialogView.findViewById(R.id.spItemUnit);
        android.widget.Button btnSave = dialogView.findViewById(R.id.btnSaveItem);

        android.widget.ArrayAdapter<String> statusAdapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"IN", "OUT"});
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(statusAdapter);

        android.widget.ArrayAdapter<CharSequence> unitAdapter = android.widget.ArrayAdapter.createFromResource(this, R.array.units_array, android.R.layout.simple_spinner_item);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUnit.setAdapter(unitAdapter);

        btnSave.setOnClickListener(v -> {
            String sku = etSku.getText().toString().trim();
            String name = etName.getText().toString().trim();
            String cat = etCategory.getText().toString().trim();
            String qty = etQuantity.getText().toString().trim();
            String reorder = etReorder.getText().toString().trim();
            String status = spStatus.getSelectedItem().toString();
            String unit = spUnit.getSelectedItem().toString();

            if (!name.isEmpty() && !cat.isEmpty() && !qty.isEmpty()) {
                saveItemToDatabase(sku, name, cat, qty, reorder, unit, status, dialog);
            } else {
                Toast.makeText(this, "Please fill in name, category, and quantity", Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }

    private void saveItemToDatabase(final String sku, final String name, final String category, final String quantity,
                                  final String reorderLevel, final String unit, final String status, final AlertDialog dialog) {
        String url = ApiConfig.url(this, "add_item.php");
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                if (jsonObject.getString("status").equals("success")) {
                    Toast.makeText(ItemsActivity.this, "Stock movement saved", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadItemsFromDatabase();
                }
            } catch (JSONException e) { e.printStackTrace(); }
        }, error -> Log.e("ADD_ITEM_ERROR", error.toString())) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                if (!sku.isEmpty()) params.put("sku", sku);
                params.put("item_name", name);
                params.put("category", category);
                params.put("quantity", quantity);
                params.put("reorder_level", reorderLevel.isEmpty() ? "10" : reorderLevel);
                params.put("unit", unit);
                params.put("status", status);
                SharedPreferences prefs = getSharedPreferences("InventyPrefs", MODE_PRIVATE);
                params.put("performed_by", prefs.getString("user_fullname", "Staff"));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void showItemDetailsDialog(InventoryItem item) {
        View view = getLayoutInflater().inflate(R.layout.dialog_item_details, null);
        TextView title = view.findViewById(R.id.tvDetailTitle);
        TextView body = view.findViewById(R.id.tvDetailBody);
        title.setText(item.getItemName());
        body.setText(item.getDetailsText());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setPositiveButton("Close", null)
                .create();

        view.findViewById(R.id.btnDetailDelete).setOnClickListener(v -> {
            dialog.dismiss();
            confirmDeleteItem(item);
        });
        dialog.show();
    }

    private void confirmDeleteItem(InventoryItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete item")
                .setMessage("Remove \"" + item.getItemName() + "\" from inventory?")
                .setPositiveButton("Delete", (d, w) -> deleteItem(item))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(InventoryItem item) {
        String url = ApiConfig.url(this, "delete_item.php");
        StringRequest request = new StringRequest(Request.Method.POST, url, response -> {
            try {
                JSONObject json = new JSONObject(response);
                if ("success".equals(json.getString("status"))) {
                    Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                    loadItemsFromDatabase();
                } else {
                    Toast.makeText(this, json.optString("message", "Delete failed"), Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
            }
        }, error -> Toast.makeText(this, NetworkUtils.getErrorMessage(this, error), Toast.LENGTH_LONG).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("item_id", String.valueOf(item.getId()));
                SharedPreferences prefs = getSharedPreferences("InventyPrefs", MODE_PRIVATE);
                p.put("performed_by", prefs.getString("user_fullname", "Staff"));
                return p;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void logToAudit(String itemName, int qty, String status) {
        String url = ApiConfig.url(this, "log_activity.php");
        SharedPreferences prefs = getSharedPreferences("InventyPrefs", MODE_PRIVATE);
        String username = prefs.getString("user_fullname", "System");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, response -> {
            Log.d("AUDIT_LOG", "Log success for: " + itemName);
        }, error -> Log.e("LOG_ERROR", error.toString())) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("item_name", itemName);
                params.put("quantity", String.valueOf(qty));
                params.put("status", status);
                params.put("performed_by", username);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void setupNavigationDrawer() {
        bindNavHeader();
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) finish();
            else if (id == R.id.nav_users) { startActivity(new Intent(this, UsersActivity.class)); finish(); }
            else if (id == R.id.nav_audit_logs) { startActivity(new Intent(this, AuditLogsActivity.class)); finish(); }
            else if (id == R.id.nav_logout) showLogoutConfirmation();
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void bindNavHeader() {
        if (navigationView != null) {
            View header = navigationView.getHeaderView(0);
            if (header == null) header = navigationView.inflateHeaderView(R.layout.nav_header);
            ProfileHelper.bindNavHeader(header, this);
        }
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout").setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (d, w) -> performLogout())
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