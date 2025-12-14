package com.example.contact;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EmployeeDetailsActivity extends AppCompatActivity {

    TextView tvName, tvEmail, tvPhone, tvBranch, tvEmpId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_details);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvBranch = findViewById(R.id.tvBranch);
        tvEmpId = findViewById(R.id.tvEmpId);

        String name = getIntent().getStringExtra("name");
        String email = getIntent().getStringExtra("email");
        String phone = getIntent().getStringExtra("phone");
        String branch = getIntent().getStringExtra("branch");
        String empId = getIntent().getStringExtra("empId");

        tvEmpId.setText("Emp ID: " + (empId == null ? "" : empId));
        tvName.setText("Name: " + (name == null ? "" : name));
        tvEmail.setText("Email: " + (email == null ? "" : email));
        tvPhone.setText("Phone: " + (phone == null ? "" : phone));
        tvBranch.setText("Branch: " + (branch == null ? "" : branch));
    }
}
