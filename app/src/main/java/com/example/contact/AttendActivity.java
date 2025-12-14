package com.example.contact;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.prolificinteractive.materialcalendarview.*;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.*;

public class AttendActivity extends AppCompatActivity {

    private MaterialCalendarView calendarView;
    private Button btnScan;
    private SearchView searchView;
    private TextView summaryText;

    private String uid;
    private String selectedEmpId = "";
    private final HashMap<String, String> currentMonthAttendance = new HashMap<>();
    private DatabaseReference attendanceRef;

    // ✅ QR scanner registered once at class level
    private final ActivityResultLauncher<ScanOptions> scanLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    try {
                        JSONObject json = new JSONObject(result.getContents());

                        if (json.has("empId")) {
                            selectedEmpId = json.getString("empId").trim().toLowerCase();
                            markTodayAttendance(selectedEmpId);
                        } else {
                            showToast("QR missing empId");
                        }

                    } catch (Exception e) {
                        showToast("Invalid QR format");
                    }
                } else {
                    showToast("Scan cancelled");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attend);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        uid = user.getUid();
        attendanceRef = FirebaseDatabase.getInstance("https://employee-management-syst-fe56e-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(uid).child("attendance");

        calendarView = findViewById(R.id.materialCalendarView);
        btnScan = findViewById(R.id.btnScanQR);
        searchView = findViewById(R.id.searchView);
        summaryText = findViewById(R.id.summaryText);

        btnScan.setOnClickListener(v -> launchQrScanner());
        setupSearch();
    }

    private void launchQrScanner() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Scan Employee QR");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        scanLauncher.launch(options);
    }

    private void markTodayAttendance(String empId) {
        String date = new SimpleDateFormat("dd", Locale.getDefault()).format(new Date());
        String month = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

        attendanceRef.child(empId).child(month).child(date).setValue("Present")
                .addOnSuccessListener(unused -> {
                    showToast("Attendance marked for " + empId);
                    loadAttendance(empId);
                })
                .addOnFailureListener(e -> showToast("Failed to mark attendance"));
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                selectedEmpId = query.trim().toLowerCase();
                loadAttendance(selectedEmpId);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    private void loadAttendance(String empId) {
        String month = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        attendanceRef.child(empId).child(month).get().addOnSuccessListener(snapshot -> {
            currentMonthAttendance.clear();
            int presentCount = 0;

            HashSet<CalendarDay> presentDays = new HashSet<>();
            HashSet<CalendarDay> absentDays = new HashSet<>();

            for (DataSnapshot snap : snapshot.getChildren()) {
                String dayStr = snap.getKey();
                String status = snap.getValue(String.class);
                currentMonthAttendance.put(dayStr, status);

                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(dayStr));
                CalendarDay day = CalendarDay.from(cal);

                if ("Present".equalsIgnoreCase(status)) {
                    presentDays.add(day);
                    presentCount++;
                } else {
                    absentDays.add(day);
                }
            }

            summaryText.setText("Total Present Days: " + presentCount);
            calendarView.removeDecorators();
            calendarView.addDecorator(new ColorDecorator(presentDays, "#4CAF50")); // Green
            calendarView.addDecorator(new ColorDecorator(absentDays, "#F44336"));  // Red
        }).addOnFailureListener(e -> showToast("Failed to load attendance"));
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    // 🔧 Custom Day Decorator
    public static class ColorDecorator implements DayViewDecorator {
        private final HashSet<CalendarDay> dates;
        private final ColorDrawable color;

        public ColorDecorator(Collection<CalendarDay> dates, String hexColor) {
            this.dates = new HashSet<>(dates);
            this.color = new ColorDrawable(Color.parseColor(hexColor));
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            return dates.contains(day);
        }

        @Override
        public void decorate(DayViewFacade view) {
            view.setBackgroundDrawable(color);
        }
    }
}