package com.example.myinventory;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final boolean ENABLE_AUTO_LOGIN = false;

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvSignUp, tvForgotPassword;
    private boolean isPasswordVisible = false;

    private static final String PREF_NAME = "InventyPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (ENABLE_AUTO_LOGIN) {
            SharedPreferences preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
            if (preferences.getBoolean(KEY_IS_LOGGED_IN, false)) {
                goToDashboard();
                return;
            }
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        setupPasswordToggle();

        if (tvSignUp != null) {
            tvSignUp.setOnClickListener(v -> startActivity(new Intent(this, SignUpActivity.class)));
        }
        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v -> startActivity(new Intent(this, ForgotPasswordActivity.class)));
        }

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                String user = etUsername.getText().toString().trim();
                String pass = etPassword.getText().toString().trim();
                if (!user.isEmpty() && !pass.isEmpty()) {
                    loginUserThroughApi(user, pass);
                } else {
                    Toast.makeText(this, "Please enter both fields", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loginUserThroughApi(final String username, final String password) {
        String url = ApiConfig.url(this, "login.php");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getString("status").equals("success")) {
                            SharedPreferences.Editor editor = getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit();
                            editor.putBoolean(KEY_IS_LOGGED_IN, true);
                            editor.putString("user_id", jsonObject.optString("user_id", ""));
                            editor.putString("user_fullname", jsonObject.getString("fullname"));
                            editor.putString("user_username", jsonObject.optString("username", username));
                            editor.putString("user_email", jsonObject.getString("email"));
                            editor.putString("user_role", jsonObject.getString("role"));
                            editor.apply();

                            Toast.makeText(MainActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            goToDashboard();
                        } else {
                            Toast.makeText(MainActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "JSON Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("VOLLEY_DIAGNOSTICS", ApiConfig.getBaseUrl(MainActivity.this) + " " + error);
                    Toast.makeText(MainActivity.this, NetworkUtils.getErrorMessage(MainActivity.this, error), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("password", password);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void goToDashboard() {
        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupPasswordToggle() {
        if (etPassword != null) {
            etPassword.setOnTouchListener((v, event) -> {
                final int DRAWABLE_RIGHT = 2;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (etPassword.getCompoundDrawables()[DRAWABLE_RIGHT] != null) {
                        if (event.getRawX() >= (etPassword.getRight() - etPassword.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width() - etPassword.getPaddingEnd())) {
                            isPasswordVisible = !isPasswordVisible;
                            int inputType = isPasswordVisible ?
                                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD :
                                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
                            etPassword.setInputType(inputType);
                            etPassword.setSelection(etPassword.getText().length());
                            return true;
                        }
                    }
                }
                return false;
            });
        }
    }
}
