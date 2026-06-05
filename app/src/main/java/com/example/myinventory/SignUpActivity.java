package com.example.myinventory;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private EditText etName, etUsername, etEmail, etPass, etConfirmPass;
    private Spinner spinnerRole;
    private Button btnSignUp;
    private TextView tvBackToLogin;
    private boolean isPassVisible = false;
    private boolean isConfirmVisible = false;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);

        // UI Padding
        if (findViewById(R.id.main_signup) != null) {
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_signup), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // Initialization
        etName = findViewById(R.id.etSignUpUser);
        etUsername = findViewById(R.id.etSignUpUsername);
        etEmail = findViewById(R.id.etSignUpEmail);
        etPass = findViewById(R.id.etSignUpPass);
        etConfirmPass = findViewById(R.id.etSignUpConfirmPass);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Setup Role Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.roles_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        // Toggles
        setupPasswordToggle(etPass, true);
        setupPasswordToggle(etConfirmPass, false);

        if (tvBackToLogin != null) tvBackToLogin.setOnClickListener(v -> finish());

        // Registration Logic
        if (btnSignUp != null) {
            btnSignUp.setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String username = etUsername.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String pass = etPass.getText().toString().trim();
                String confirmPass = etConfirmPass.getText().toString().trim();
                String role = spinnerRole.getSelectedItem().toString();

                if (name.isEmpty() || username.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!pass.equals(confirmPass)) {
                    Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                    return;
                }

                registerUserInDatabase(name, username, email, pass, role);
            });
        }
    }

    private void registerUserInDatabase(final String fullName, final String username, final String email, final String password, final String role) {
        final String url = ApiConfig.url(SignUpActivity.this, "register.php");
        if (btnSignUp != null) btnSignUp.setEnabled(false);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getString("status").equals("success")) {
                            getSharedPreferences(ApiConfig.PREF_NAME, MODE_PRIVATE).edit()
                                    .putString("user_id", jsonObject.optString("user_id", ""))
                                    .putString("user_fullname", fullName)
                                    .putString("user_username", username)
                                    .putString("user_email", email)
                                    .putString("user_role", role)
                                    .apply();
                            Toast.makeText(SignUpActivity.this, jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(SignUpActivity.this, jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(SignUpActivity.this, "Invalid server response", Toast.LENGTH_LONG).show();
                    } finally {
                        if (btnSignUp != null) btnSignUp.setEnabled(true);
                    }
                },
                error -> {
                    Log.e("REG_ERROR", "URL=" + url + " " + error.toString());
                    Toast.makeText(SignUpActivity.this, NetworkUtils.getErrorMessage(SignUpActivity.this, error), Toast.LENGTH_LONG).show();
                    if (btnSignUp != null) btnSignUp.setEnabled(true);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("full_name", fullName);
                params.put("fullname", fullName);
                params.put("username", username);
                params.put("email", email);
                params.put("password", password);
                params.put("role", role);
                return params;
            }
        };
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(30_000, 1, 1f));
        Volley.newRequestQueue(this).add(stringRequest);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupPasswordToggle(EditText editText, boolean isPrimary) {
        if (editText != null) {
            editText.setOnTouchListener((v, event) -> {
                final int DRAWABLE_RIGHT = 2;
                if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                    if (editText.getCompoundDrawables()[DRAWABLE_RIGHT] != null) {
                        if (event.getRawX() >= (editText.getRight() - editText.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width() - editText.getPaddingEnd())) {
                            boolean visible = isPrimary ? isPassVisible : isConfirmVisible;
                            editText.setInputType(visible ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                            if (isPrimary) isPassVisible = !isPassVisible; else isConfirmVisible = !isConfirmVisible;
                            editText.setSelection(editText.getText().length());
                            return true;
                        }
                    }
                }
                return false;
            });
        }
    }
}