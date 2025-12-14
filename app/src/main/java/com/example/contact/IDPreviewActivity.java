package com.example.contact;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class IDPreviewActivity extends AppCompatActivity {

    TextView tvName, tvEmail, tvMobile, tvBranch, tvEmpId;
    ImageView ivPhoto, ivQRCode;
    LinearLayout idCardLayout;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_idpreview);

        // Initialize views
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvMobile = findViewById(R.id.tvMobile);
        tvBranch = findViewById(R.id.tvBranch);
        tvEmpId = findViewById(R.id.tvEmpId);
        ivPhoto = findViewById(R.id.ivPhoto);
        ivQRCode = findViewById(R.id.ivQRCode);
        btnSave = findViewById(R.id.btnSave);
        idCardLayout = findViewById(R.id.idCardLayout);

        // Get user data from intent
        String userDataJson = getIntent().getStringExtra("userDataJson");

        if (userDataJson == null) {
            Toast.makeText(this, "No data received", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            JSONObject fullJson = new JSONObject(userDataJson);

            String name = fullJson.getString("name");
            String email = fullJson.getString("email");
            String mobile = fullJson.getString("mobile");
            String branch = fullJson.getString("branch");
            String empId = fullJson.getString("empId");
            String photoUri = fullJson.getString("photoUri");

            // Set user data on the screen
            tvName.setText("Name: " + name);
            tvEmail.setText("Email: " + email);
            tvMobile.setText("Mobile: " + mobile);
            tvBranch.setText("Branch: " + branch);
            tvEmpId.setText("Emp ID: " + empId);
            ivPhoto.setImageURI(Uri.parse(photoUri));

            // Create JSON for QR (excluding image)
            JSONObject qrJson = new JSONObject();
            qrJson.put("name", name);
            qrJson.put("email", email);
            qrJson.put("phone", mobile);
            qrJson.put("branch", branch);
            qrJson.put("empId", empId);

            generateQRCode(qrJson.toString());

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
        }

        btnSave.setOnClickListener(v -> saveIDCardAsImage());
    }

    private void generateQRCode(String data) {
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(data, BarcodeFormat.QR_CODE, 300, 300);
            ivQRCode.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }

    private void saveIDCardAsImage() {
        // Step 1: Hide the Save Button
        btnSave.setVisibility(View.GONE);

        // Step 2: Give time for UI to update (optional but safer)
        idCardLayout.post(() -> {
            // Step 3: Create bitmap from the layout
            Bitmap bitmap = Bitmap.createBitmap(idCardLayout.getWidth(), idCardLayout.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            idCardLayout.draw(canvas);

            // Step 4: Save using MediaStore
            String filename = "IDCard_" + System.currentTimeMillis() + ".png";
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/IDCards");

            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            if (uri != null) {
                try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                    if (bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                        Toast.makeText(this, "ID Card saved to Pictures/IDCards", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Failed to compress bitmap", Toast.LENGTH_SHORT).show();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Failed to create file", Toast.LENGTH_SHORT).show();
            }

            // Step 5: Show the button again
            btnSave.setVisibility(View.VISIBLE);
        });
    }


}
