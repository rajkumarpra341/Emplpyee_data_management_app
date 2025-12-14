package com.example.contact;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class RegisterActivity extends AppCompatActivity {

    EditText edName, edPhone, edPass, edConPass;
    Button btn;
    TextView tv;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edName = findViewById(R.id.editTextName);
        edPhone = findViewById(R.id.editTextPhone);
        edPass = findViewById(R.id.editTextTextPassword);
        edConPass = findViewById(R.id.editTextTextConPass);
        btn = findViewById(R.id.RegistrationButton);
        tv = findViewById(R.id.textView5existingUser);

        auth = FirebaseAuth.getInstance();

        tv.setOnClickListener(view -> {
            startActivity(new Intent(RegisterActivity.this, Login.class));
        });

        btn.setOnClickListener(view -> {
            String name = edName.getText().toString().trim();
            String phone = edPhone.getText().toString().trim();
            String pass = edPass.getText().toString().trim();
            String conPassword = edConPass.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty() || pass.isEmpty() || conPassword.isEmpty()) {
                Toast.makeText(getApplicationContext(), "⚠ Please fill all details", Toast.LENGTH_SHORT).show();
                return;
            }
            if (phone.length() < 10) {
                Toast.makeText(getApplicationContext(), "⚠ Phone number must be at least 10 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pass.length() < 6) {
                Toast.makeText(getApplicationContext(), "⚠ Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(conPassword)) {
                Toast.makeText(getApplicationContext(), "❌ Passwords did not match", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = phone + "@example.com"; // Convert phone to pseudo-email

            auth.createUserWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = auth.getCurrentUser();
                            if (user != null) {
                                String uid = user.getUid();
                                Database db = new Database(RegisterActivity.this);
                                db.saveUserData(uid, name, phone);
                                Toast.makeText(getApplicationContext(), "✅ Registered Successfully", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(RegisterActivity.this, Login.class));
                                finish();
                            } else {
                                Toast.makeText(getApplicationContext(), "❌ User object is null", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            String error = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                            Toast.makeText(getApplicationContext(), "❌ Registration Failed: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}