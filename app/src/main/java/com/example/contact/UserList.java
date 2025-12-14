package com.example.contact;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import org.json.JSONObject;

import java.util.ArrayList;

public class UserList extends AppCompatActivity {

    RecyclerView recyclerView;
    SearchView searchView;
    Button btnScan;

    ArrayList<String> name, email, phone, branch, empId;
    ArrayList<String> nameFiltered, emailFiltered, phoneFiltered, branchFiltered, empIdFiltered;

    MyAdapter adapter;
    DatabaseReference dbRef;
    String uid;

    ActivityResultLauncher<ScanOptions> scanLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            startActivity(new Intent(UserList.this, Login.class));
            finish();
            return;
        }
        uid = user.getUid();
        dbRef = FirebaseDatabase.getInstance("https://employee-management-syst-fe56e-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("Users").child(uid).child("profile");

        recyclerView = findViewById(R.id.recyclerview);
        searchView = findViewById(R.id.searchView);
        btnScan = findViewById(R.id.btnScanQR);

        name = new ArrayList<>();
        email = new ArrayList<>();
        phone = new ArrayList<>();
        branch = new ArrayList<>();
        empId = new ArrayList<>();

        nameFiltered = new ArrayList<>();
        emailFiltered = new ArrayList<>();
        phoneFiltered = new ArrayList<>();
        branchFiltered = new ArrayList<>();
        empIdFiltered = new ArrayList<>();

        adapter = new MyAdapter(this, nameFiltered, emailFiltered, phoneFiltered, branchFiltered, empIdFiltered);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        displayData();
        setupSearch();

        scanLauncher = registerForActivityResult(new ScanContract(), result -> {
            if (result.getContents() != null) {
                try {
                    JSONObject json = new JSONObject(result.getContents());
                    String scannedId = normalizeId(json.getString("empId"));
                    dbRef.child(scannedId).get().addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            Employee emp = snapshot.getValue(Employee.class);
                            openDetailsDirect(emp);
                        } else {
                            showToast("Employee not found in your account");
                        }
                    }).addOnFailureListener(e -> showToast("Error accessing Firebase"));
                } catch (Exception e) {
                    showToast("Invalid QR Code format");
                }
            } else {
                showToast("Scan Cancelled");
            }
        });

        btnScan.setOnClickListener(v -> startQrScanner());
    }

    private void displayData() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                clearAllLists();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Employee emp = snap.getValue(Employee.class);
                    if (emp != null) {
                        name.add(emp.getName());
                        email.add(emp.getEmail());
                        phone.add(emp.getPhone());
                        branch.add(emp.getBranch());
                        empId.add(emp.getEmpId());
                    }
                }
                syncFilteredLists();
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
                showToast("Failed to read data.");
            }
        });
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return tryOpenDetailsIfExactEmpId(query);
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterData(newText);
                return false;
            }
        });
    }

    private boolean tryOpenDetailsIfExactEmpId(String input) {
        String query = normalizeId(input);
        dbRef.child(query).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                Employee emp = snapshot.getValue(Employee.class);
                openDetailsDirect(emp);
            } else {
                showToast("No employee found with ID: " + input);
            }
        });
        return true;
    }

    private void filterData(String query) {
        nameFiltered.clear();
        emailFiltered.clear();
        phoneFiltered.clear();
        branchFiltered.clear();
        empIdFiltered.clear();

        if (query == null || query.trim().isEmpty()) {
            syncFilteredLists();
        } else {
            String q = query.trim().toLowerCase();
            for (int i = 0; i < empId.size(); i++) {
                String id = empId.get(i).toLowerCase();
                String nm = name.get(i).toLowerCase();
                String em = email.get(i).toLowerCase();
                if (id.contains(q) || nm.contains(q) || em.contains(q)) {
                    nameFiltered.add(name.get(i));
                    emailFiltered.add(email.get(i));
                    phoneFiltered.add(phone.get(i));
                    branchFiltered.add(branch.get(i));
                    empIdFiltered.add(empId.get(i));
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void startQrScanner() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Scan Employee QR Code");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        scanLauncher.launch(options);
    }

    private String normalizeId(String id) {
        if (id == null) return "";
        return id.trim().replaceAll("\\s+", "").toLowerCase();
    }

    private void openDetailsDirect(Employee emp) {
        Intent intent = new Intent(UserList.this, EmployeeDetailsActivity.class);
        intent.putExtra("name", emp.getName());
        intent.putExtra("email", emp.getEmail());
        intent.putExtra("phone", emp.getPhone());
        intent.putExtra("branch", emp.getBranch());
        intent.putExtra("empId", emp.getEmpId());
        startActivity(intent);
    }

    private void clearAllLists() {
        name.clear();
        email.clear();
        phone.clear();
        branch.clear();
        empId.clear();
    }

    private void syncFilteredLists() {
        nameFiltered.clear();
        emailFiltered.clear();
        phoneFiltered.clear();
        branchFiltered.clear();
        empIdFiltered.clear();

        nameFiltered.addAll(name);
        emailFiltered.addAll(email);
        phoneFiltered.addAll(phone);
        branchFiltered.addAll(branch);
        empIdFiltered.addAll(empId);
    }

    private void showToast(String msg) {
        Toast.makeText(UserList.this, msg, Toast.LENGTH_SHORT).show();
    }
}