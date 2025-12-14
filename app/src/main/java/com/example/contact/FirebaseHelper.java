package com.example.contact;

import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class FirebaseHelper {

    private static final String TAG = "FirebaseHelper";
    private final DatabaseReference rootRef;

    public FirebaseHelper() {
        rootRef = FirebaseDatabase.getInstance("https://employee-management-syst-fe56e-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("Users");
    }

    private String normalizeEmpId(String empId) {
        return empId == null ? "" : empId.trim().replaceAll("\\s+", "").toLowerCase();
    }

    public void insertData(String uid, String name, String email, String phone, String branch, String empId,
                           final FirebaseCallback callback) {
        String normalizedId = normalizeEmpId(empId);

        HashMap<String, String> empData = new HashMap<>();
        empData.put("name", name == null ? "" : name.trim());
        empData.put("email", email == null ? "" : email.trim());
        empData.put("phone", phone == null ? "" : phone.trim());
        empData.put("branch", branch == null ? "" : branch.trim());
        empData.put("empId", normalizedId);

        rootRef.child(uid).child("profile").child(normalizedId).setValue(empData)
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Data inserted for empId=" + normalizedId);
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Insert failed: " + e.getMessage());
                    callback.onFailure(e);
                });
    }

    public void updateData(String uid, String name, String email, String phone, String branch, String empId,
                           final FirebaseCallback callback) {
        String normalizedId = normalizeEmpId(empId);

        HashMap<String, Object> updatedData = new HashMap<>();
        updatedData.put("name", name == null ? "" : name.trim());
        updatedData.put("email", email == null ? "" : email.trim());
        updatedData.put("phone", phone == null ? "" : phone.trim());
        updatedData.put("branch", branch == null ? "" : branch.trim());

        rootRef.child(uid).child("profile").child(normalizedId).updateChildren(updatedData)
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Data updated for empId=" + normalizedId);
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Update failed: " + e.getMessage());
                    callback.onFailure(e);
                });
    }

    public void deleteData(String uid, String empId, final FirebaseCallback callback) {
        String normalizedId = normalizeEmpId(empId);

        rootRef.child(uid).child("profile").child(normalizedId).removeValue()
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Data deleted for empId=" + normalizedId);
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Delete failed: " + e.getMessage());
                    callback.onFailure(e);
                });
    }

    public void getAllData(String uid, final DataCallback callback) {
        rootRef.child(uid).child("profile").get()
                .addOnSuccessListener(callback::onDataReceived)
                .addOnFailureListener(callback::onError);
    }

    public void getEmployeeByEmpId(String uid, String empId, final DataCallback callback) {
        String normalizedId = normalizeEmpId(empId);

        rootRef.child(uid).child("profile").child(normalizedId).get()
                .addOnSuccessListener(callback::onDataReceived)
                .addOnFailureListener(callback::onError);
    }

    // Callback interfaces
    public interface FirebaseCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public interface DataCallback {
        void onDataReceived(DataSnapshot snapshot);
        void onError(Exception e);
    }
}