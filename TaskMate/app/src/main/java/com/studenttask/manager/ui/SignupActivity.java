package com.studenttask.manager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.studenttask.manager.R;

public class SignupActivity extends AppCompatActivity {
    private EditText name, email, password, confirm;
    private View progress, button;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_signup);
        name = findViewById(R.id.inputName);
        email = findViewById(R.id.inputEmail);
        password = findViewById(R.id.inputPassword);
        confirm = findViewById(R.id.inputConfirm);
        progress = findViewById(R.id.progress);
        button = findViewById(R.id.buttonCreate);

        button.setOnClickListener(v -> signup());
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
    }

    private void signup() {
        String fullName = name.getText().toString().trim();
        String mail = email.getText().toString().trim();
        String pass = password.getText().toString();

        if (fullName.isEmpty()) { name.setError(getString(R.string.error_required)); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            email.setError(getString(R.string.error_email));
            return;
        }
        if (pass.length() < 6) { password.setError(getString(R.string.error_password)); return; }
        if (!pass.equals(confirm.getText().toString())) {
            confirm.setError(getString(R.string.error_match));
            return;
        }
        setLoading(true);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(mail, pass)
                .addOnSuccessListener(this, result -> saveName(result.getUser(), fullName))
                .addOnFailureListener(this, e -> {
                    setLoading(false);
                    Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void saveName(FirebaseUser user, String fullName) {
        if (user == null) { openDashboard(); return; }
        user.updateProfile(new UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName).build())
                .addOnCompleteListener(this, task -> openDashboard());
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        button.setEnabled(!loading);
    }

    private void openDashboard() {
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
