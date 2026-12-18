package com.studenttask.manager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.studenttask.manager.R;

public class LoginActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private EditText email, password;
    private View progress, button;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {   // stay logged in
            openDashboard();
            return;
        }
        setContentView(R.layout.activity_login);
        email = findViewById(R.id.inputEmail);
        password = findViewById(R.id.inputPassword);
        progress = findViewById(R.id.progress);
        button = findViewById(R.id.buttonLogin);

        button.setOnClickListener(v -> login());
        findViewById(R.id.buttonSignup).setOnClickListener(v ->
                startActivity(new Intent(this, SignupActivity.class)));
        findViewById(R.id.buttonForgot).setOnClickListener(v -> resetPassword());
    }

    private void login() {
        String mail = email.getText().toString().trim();
        String pass = password.getText().toString();
        if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            email.setError(getString(R.string.error_email));
            return;
        }
        if (pass.isEmpty()) {
            password.setError(getString(R.string.error_required));
            return;
        }
        setLoading(true);
        auth.signInWithEmailAndPassword(mail, pass)
                .addOnSuccessListener(this, result -> openDashboard())
                .addOnFailureListener(this, e -> {
                    setLoading(false);
                    toast(e.getLocalizedMessage());
                });
    }

    private void resetPassword() {
        String mail = email.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            email.setError(getString(R.string.error_email));
            return;
        }
        auth.sendPasswordResetEmail(mail)
                .addOnSuccessListener(this, v -> toast(getString(R.string.reset_sent)))
                .addOnFailureListener(this, e -> toast(e.getLocalizedMessage()));
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        button.setEnabled(!loading);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private void openDashboard() {
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
