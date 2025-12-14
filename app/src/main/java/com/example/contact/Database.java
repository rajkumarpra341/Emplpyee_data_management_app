package com.example.contact;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

public class Database {
    private final Context context;
    private final DatabaseReference reference;

    public Database(Context context) {
        this.context = context;
        this.reference = FirebaseDatabase.getInstance("https://employee-management-syst-fe56e-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("Users");
    }

    // 🔹 Save user data under UID
    public void saveUserData(String uid, String name, String phone) {
        if (uid == null || uid.isEmpty()) {
            Toast.makeText(context, "❌ UID is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("phone", phone);
        user.put("timestamp", System.currentTimeMillis()); // Optional: track registration time

        reference.child(uid).setValue(user)
                .addOnSuccessListener(unused ->
                        Toast.makeText(context, "✅ Data saved successfully", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(context, "❌ Failed to save data: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // 🔹 Get user name from UID
    public void getUserName(String uid, LoginCallback callback) {
        if (uid == null || uid.isEmpty()) {
            callback.onFailure("❌ UID is missing");
            return;
        }

        reference.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    if (name != null && !name.isEmpty()) {
                        callback.onSuccess(name);
                    } else {
                        callback.onFailure("❌ Name not found in user data");
                    }
                } else {
                    callback.onFailure("❌ No data found for this UID");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure("❌ Database error: " + error.getMessage());
            }
        });
    }

    // 🔹 Callback interface for login result
    public interface LoginCallback {
        void onSuccess(String userName);
        void onFailure(String errorMessage);
    }
}