package com.example.giftplanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword, etFullName;
    TextView tvError, tvSwitchMode, tvFullNameLabel;
    Button btnTabLogin, btnTabRegister, btnLoginAction;
    AppDatabase db;
    boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AppDatabase.getInstance(this);

        // If already logged in skip to main
        SharedPreferences prefs = getSharedPreferences("GiftPlannerPrefs", MODE_PRIVATE);
        String savedUser = prefs.getString("loggedInUser", null);
        if (savedUser != null) {
            goToMain();
            return;
        }

        etUsername      = findViewById(R.id.etUsername);
        etPassword      = findViewById(R.id.etPassword);
        etFullName      = findViewById(R.id.etFullName);
        tvFullNameLabel = findViewById(R.id.tvFullNameLabel);
        tvError         = findViewById(R.id.tvLoginError);
        tvSwitchMode    = findViewById(R.id.tvSwitchMode);
        btnTabLogin     = findViewById(R.id.btnTabLogin);
        btnTabRegister  = findViewById(R.id.btnTabRegister);
        btnLoginAction  = findViewById(R.id.btnLoginAction);

        btnTabLogin.setOnClickListener(v -> switchToLogin());
        btnTabRegister.setOnClickListener(v -> switchToRegister());
        tvSwitchMode.setOnClickListener(v -> {
            if (isLoginMode) switchToRegister();
            else switchToLogin();
        });

        btnLoginAction.setOnClickListener(v -> {
            if (isLoginMode) performLogin();
            else performRegister();
        });
    }

    void switchToLogin() {
        isLoginMode = true;
        btnTabLogin.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFFAD1457));
        btnTabLogin.setTextColor(0xFFFFFFFF);
        btnTabRegister.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF2A1020));
        btnTabRegister.setTextColor(0xFFAD1457);
        btnLoginAction.setText("Login");
        tvSwitchMode.setText("Don't have an account? Register");
        etFullName.setVisibility(View.GONE);
        tvFullNameLabel.setVisibility(View.GONE);
        tvError.setText("");
    }

    void switchToRegister() {
        isLoginMode = false;
        btnTabRegister.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFFAD1457));
        btnTabRegister.setTextColor(0xFFFFFFFF);
        btnTabLogin.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF2A1020));
        btnTabLogin.setTextColor(0xFFAD1457);
        btnLoginAction.setText("Create Account");
        tvSwitchMode.setText("Already have an account? Login");
        etFullName.setVisibility(View.VISIBLE);
        tvFullNameLabel.setVisibility(View.VISIBLE);
        tvError.setText("");
    }

    void performLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty()) { tvError.setText("Please enter username"); return; }
        if (password.isEmpty()) { tvError.setText("Please enter password"); return; }

        User user = db.userDao().login(username, password);
        if (user != null) {
            SharedPreferences prefs = getSharedPreferences("GiftPlannerPrefs", MODE_PRIVATE);
            prefs.edit()
                    .putString("loggedInUser", username)
                    .putString("loggedInName", user.fullName)
                    .apply();
            Toast.makeText(this, "Welcome back, " + user.fullName + "!", Toast.LENGTH_SHORT).show();
            goToMain();
        } else {
            tvError.setText("Incorrect username or password");
        }
    }

    void performRegister() {
        String fullName = etFullName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (fullName.isEmpty()) { tvError.setText("Please enter your full name"); return; }
        if (username.length() < 3) { tvError.setText("Username must be at least 3 characters"); return; }
        if (password.length() < 4) { tvError.setText("Password must be at least 4 characters"); return; }

        User existing = db.userDao().findByUsername(username);
        if (existing != null) { tvError.setText("Username already taken — try another"); return; }

        User newUser = new User();
        newUser.username = username;
        newUser.password = password;
        newUser.fullName = fullName;
        db.userDao().insert(newUser);

        SharedPreferences prefs = getSharedPreferences("GiftPlannerPrefs", MODE_PRIVATE);
        prefs.edit()
                .putString("loggedInUser", username)
                .putString("loggedInName", fullName)
                .apply();

        Toast.makeText(this, "Welcome, " + fullName + "!", Toast.LENGTH_SHORT).show();
        goToMain();
    }

    void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}