package com.example.contact;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class homeActivity extends AppCompatActivity {

    CardView card1, card2, card3;
    TextView welcomeText;
    Button logoutBtn;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        // 🔐 Auth check
        if (user == null) {
            startActivity(new Intent(homeActivity.this, Login.class));
            finish();
            return;
        }

        String uid = user.getUid();

        // 👤 Welcome message
        welcomeText = findViewById(R.id.welcomeText);
        SharedPreferences prefs = getSharedPreferences("shared_prefs", MODE_PRIVATE);
        String name = prefs.getString("name", "User");
        welcomeText.setText("Welcome, " + name);

        // 🚪 Logout button
        logoutBtn = findViewById(R.id.logoutButton);
        logoutBtn.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(homeActivity.this, Login.class));
            finish();
        });

        // 📦 Navigation cards
        card1 = findViewById(R.id.card1); // Data Entry
        card2 = findViewById(R.id.card2); // ID Card
        card3 = findViewById(R.id.card3); // Attendance

        card1.setOnClickListener(view -> {
            Intent intent = new Intent(homeActivity.this, MainActivity.class);
            intent.putExtra("uid", uid);
            startActivity(intent);
        });

        card2.setOnClickListener(view -> {
            Intent intent = new Intent(homeActivity.this, IDcardActivity.class);
            intent.putExtra("uid", uid);
            startActivity(intent);
        });

        card3.setOnClickListener(view -> {
            Intent intent = new Intent(homeActivity.this, AttendActivity.class);
            intent.putExtra("uid", uid);
            startActivity(intent);
        });
    }
}