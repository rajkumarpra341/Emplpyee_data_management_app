package com.example.contact;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    EditText name, email, phone, branch, empId;
    ImageView img;
    Button insert, showbtn, btnUpdate, btnDelete, btnGenerate;
    FirebaseHelper DB;

    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            startActivity(new Intent(MainActivity.this, Login.class));
            finish();
            return;
        }
        uid = user.getUid();

        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.phone);
        branch = findViewById(R.id.branch);
        empId = findViewById(R.id.empId);

        insert = findViewById(R.id.btnInsert);
        showbtn = findViewById(R.id.btnView);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnGenerate = findViewById(R.id.button);

        DB = new FirebaseHelper();

        insertData();
        updateData();
        deleteData();

        showbtn.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, UserList.class)));
        btnGenerate.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, IDcardActivity.class)));
    }

    public void insertData() {
        insert.setOnClickListener(view -> {
            if (isInputInvalid()) {
                showToast("⚠ Please fill valid details");
            } else {
                DB.insertData(uid,
                        name.getText().toString(),
                        email.getText().toString(),
                        phone.getText().toString(),
                        branch.getText().toString(),
                        empId.getText().toString(),
                        new FirebaseHelper.FirebaseCallback() {
                            @Override
                            public void onSuccess() {
                                showToast("✅ Record inserted");
                            }

                            @Override
                            public void onFailure(Exception e) {
                                showToast("❌ Insert failed: " + e.getMessage());
                            }
                        });
            }
        });
    }

    public void updateData() {
        btnUpdate.setOnClickListener(view -> {
            if (isInputInvalid()) {
                showToast("⚠ Please fill valid details");
            } else {
                DB.updateData(uid,
                        name.getText().toString(),
                        email.getText().toString(),
                        phone.getText().toString(),
                        branch.getText().toString(),
                        empId.getText().toString(),
                        new FirebaseHelper.FirebaseCallback() {
                            @Override
                            public void onSuccess() {
                                showToast("✅ Record updated");
                            }

                            @Override
                            public void onFailure(Exception e) {
                                showToast("❌ Update failed: " + e.getMessage());
                            }
                        });
            }
        });
    }

    public void deleteData() {
        btnDelete.setOnClickListener(view -> {
            String id = empId.getText().toString().trim();
            if (id.isEmpty()) {
                showToast("⚠ Please enter Employee ID");
            } else {
                DB.deleteData(uid, id, new FirebaseHelper.FirebaseCallback() {
                    @Override
                    public void onSuccess() {
                        showToast("✅ Record deleted");
                    }

                    @Override
                    public void onFailure(Exception e) {
                        showToast("❌ Deletion failed: " + e.getMessage());
                    }
                });
            }
        });
    }

    private boolean isInputInvalid() {
        return name.getText().toString().trim().isEmpty()
                || email.getText().toString().trim().isEmpty()
                || !email.getText().toString().contains("@")
                || phone.getText().toString().trim().length() != 10
                || branch.getText().toString().trim().isEmpty()
                || empId.getText().toString().trim().isEmpty();
    }

    private void showToast(String msg) {
        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
    }
}