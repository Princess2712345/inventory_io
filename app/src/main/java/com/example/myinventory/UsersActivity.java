package com.example.myinventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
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

public class UsersActivity extends AppCompatActivity {

    private RecyclerView rvUsers;
    private UserAdapter adapter;
    private List<User> userList;
    private ImageView ivMenu, ivBack;
    private FloatingActionButton fabAddUser;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_users);

        TextView appBarTitle = findViewById(R.id.tvAppBarTitle);
        if (appBarTitle != null) {
            appBarTitle.setText("Team members");
        }

        // Security Access Check
        SharedPreferences prefs = getSharedPreferences("InventyPrefs", MODE_PRIVATE);
        if (!"Admin".equals(prefs.getString("user_role", "Staff"))) {
            Toast.makeText(this, "Access Denied: Admins Only", Toast.LENGTH_SHORT).show();
            finish(); return;
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        ivMenu = findViewById(R.id.ivMenu);
        ivBack = findViewById(R.id.ivBack);
        rvUsers = findViewById(R.id.rvUsers);
        fabAddUser = findViewById(R.id.fabAddUser);

        // Padding logic for status bar
        View header = findViewById(R.id.header);
        if (header != null) {
            ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), v.getPaddingBottom());
                return insets;
            });
        }

        userList = new ArrayList<>();
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        // Initialize Adapter with Listeners
        adapter = new UserAdapter(userList, new UserAdapter.OnUserActionListener() {
            @Override
            public void onViewDetails(User user) { showUserDetailsDialog(user); }
            @Override
            public void onDeleteUser(User user) { confirmDelete(user); }
        });
        rvUsers.setAdapter(adapter);

        setupNavigationDrawer();
        loadUsersFromDatabase();

        if (ivMenu != null) ivMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());
        if (fabAddUser != null) fabAddUser.setOnClickListener(v -> showAddUserDialog());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) drawerLayout.closeDrawer(GravityCompat.START);
                else finish();
            }
        });
    }

    private void loadUsersFromDatabase() {
        String url = ApiConfig.url(this, "fetch_users.php");
        StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                if (jsonObject.getString("status").equals("success")) {
                    userList.clear();
                    JSONArray dataArray = jsonObject.getJSONArray("data");
                    for (int i = 0; i < dataArray.length(); i++) {
                        JSONObject u = dataArray.getJSONObject(i);
                        // Correctly passing 3 arguments (ID, Name, Role)
                        userList.add(new User(
                                u.getString("id"),
                                u.getString("user_name"),
                                u.getString("user_role"),
                                u.optString("username", ""),
                                u.optString("email", "")
                        ));
                    }
                    adapter.notifyDataSetChanged();
                }
            } catch (JSONException e) { e.printStackTrace(); }
        }, error -> Log.e("FETCH_USERS", error.toString()));
        Volley.newRequestQueue(this).add(request);
    }

    private void showAddUserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_user, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        EditText etName = dialogView.findViewById(R.id.etNewUserName);
        EditText etRole = dialogView.findViewById(R.id.etNewUserRole);
        dialogView.findViewById(R.id.btnSaveUser).setOnClickListener(v -> {
            saveUserToDatabase(etName.getText().toString(), etRole.getText().toString(), dialog);
        });
        dialog.show();
    }

    private void saveUserToDatabase(final String name, final String role, final AlertDialog dialog) {
        String url = ApiConfig.url(this, "add_user.php");
        StringRequest request = new StringRequest(Request.Method.POST, url, response -> {
            loadUsersFromDatabase(); dialog.dismiss();
        }, error -> Log.e("ADD_USER", error.toString())) {
            @Override protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("user_name", name);
                p.put("user_role", role);
                SharedPreferences prefs = getSharedPreferences("InventyPrefs", MODE_PRIVATE);
                p.put("performed_by", prefs.getString("user_fullname", "Admin"));
                return p;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void confirmDelete(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Remove User").setMessage("Remove " + user.getName() + "?")
                .setPositiveButton("Remove", (d, w) -> deleteUser(user.getId()))
                .setNegativeButton("Cancel", null).show();
    }

    private void deleteUser(String userId) {
        String url = ApiConfig.url(this, "delete_user.php");
        StringRequest request = new StringRequest(Request.Method.POST, url, response -> loadUsersFromDatabase(),
                error -> Log.e("DEL_USER", error.toString())) {
            @Override protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("user_id", userId);
                SharedPreferences prefs = getSharedPreferences("InventyPrefs", MODE_PRIVATE);
                p.put("performed_by", prefs.getString("user_fullname", "Admin"));
                return p;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void showUserDetailsDialog(User user) {
        new AlertDialog.Builder(this)
                .setTitle(user.getName())
                .setMessage(user.getDetailsText())
                .setPositiveButton("Close", null)
                .show();
    }

    private void setupNavigationDrawer() {
        if (navigationView != null) {
            View header = navigationView.getHeaderView(0);
            if (header == null) header = navigationView.inflateHeaderView(R.layout.nav_header);
            ProfileHelper.bindNavHeader(header, this);
            navigationView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) finish();
                else if (id == R.id.nav_items) { startActivity(new Intent(this, ItemsActivity.class)); finish(); }
                else if (id == R.id.nav_audit_logs) { startActivity(new Intent(this, AuditLogsActivity.class)); finish(); }
                else if (id == R.id.nav_logout) { /* Logout logic */ }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            });
        }
    }
}