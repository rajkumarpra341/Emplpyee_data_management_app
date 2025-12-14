package com.example.contact;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Login extends AppCompatActivity {

    EditText edPhone, edPassword;
    Button btnLogin;
    TextView tvRegister;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edPhone = findViewById(R.id.editTextPhone);
        edPassword = findViewById(R.id.editTextTextPassword);
        btnLogin = findViewById(R.id.LoginButton);
        tvRegister = findViewById(R.id.textView5NewUser);

        auth = FirebaseAuth.getInstance();

        btnLogin.setOnClickListener(view -> {
            String phone = edPhone.getText().toString().trim();
            String pass = edPassword.getText().toString().trim();

            if (phone.isEmpty() || pass.isEmpty()) {
                Toast.makeText(getApplicationContext(), "⚠ Please fill all details", Toast.LENGTH_SHORT).show();
            } else {
                String email = phone + "@example.com";
                auth.signInWithEmailAndPassword(email, pass)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser user = auth.getCurrentUser();
                                String uid = user.getUid();

                                Database db = new Database(this);
                                db.getUserName(uid, new Database.LoginCallback() {
                                    @Override
                                    public void onSuccess(String userName) {
                                        Toast.makeText(getApplicationContext(), "✅ Welcome " + userName, Toast.LENGTH_SHORT).show();

                                        SharedPreferences sharedPreferences = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
                                        SharedPreferences.Editor editor = sharedPreferences.edit();
                                        editor.putString("uid", uid);
                                        editor.putString("name", userName);
                                        editor.apply();

                                        startActivity(new Intent(Login.this, homeActivity.class));
                                        finish();
                                    }

                                    @Override
                                    public void onFailure(String errorMessage) {
                                        Toast.makeText(getApplicationContext(), errorMessage, Toast.LENGTH_SHORT).show();
                                    }
                                });
                            } else {
                                Toast.makeText(getApplicationContext(), "❌ Login Failed", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        tvRegister.setOnClickListener(view -> {
            startActivity(new Intent(Login.this, RegisterActivity.class));
        });
    }
}