package com.example.contact;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

public class IDcardActivity extends AppCompatActivity {

    EditText etName, etEmail, etMobile, etBranch, etEmpId;
    Button btnGenerate, btnSelectPhoto;
    ImageView ivProfile;
    Uri selectedImageUri = null;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivProfile.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_idcard);

        // Initialize EditTexts
        etName = findViewById(R.id.name);
        etEmail = findViewById(R.id.email);
        etMobile = findViewById(R.id.mobile);
        etBranch = findViewById(R.id.branch);
        etEmpId = findViewById(R.id.empId);
        ivProfile = findViewById(R.id.ivProfile);
        btnGenerate = findViewById(R.id.button);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);

        // Image Picker
        btnSelectPhoto.setOnClickListener(v -> imagePicker.launch("image/*"));

        // Button click to generate JSON
        btnGenerate.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String branch = etBranch.getText().toString().trim();
            String empId = etEmpId.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || mobile.isEmpty() ||
                    branch.isEmpty() || empId.isEmpty() || selectedImageUri == null) {
                Toast.makeText(this, "Please fill all fields and select a photo", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create JSON object
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("name", name);
                jsonObject.put("email", email);
                jsonObject.put("mobile", mobile);
                jsonObject.put("branch", branch);
                jsonObject.put("empId", empId);
                jsonObject.put("photoUri", selectedImageUri.toString());
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error creating JSON", Toast.LENGTH_SHORT).show();
                return;
            }

            // Optionally send this JSON to another activity
            Intent intent = new Intent(this, IDPreviewActivity.class);
            intent.putExtra("userDataJson", jsonObject.toString());
            startActivity(intent);
        });
    }
}
