package com.example.projectexpensetracker;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    TextView txtProjectCount;
    Button btnCreateProject, btnViewList, btnSyncCloud, btnResetCloud;
    DatabaseHelper dbHelper;

    FirebaseDatabase firebaseDatabase;
    DatabaseReference projectsRef, expensesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtProjectCount = findViewById(R.id.txtProjectCount);
        btnCreateProject = findViewById(R.id.btnCreateProject);
        btnViewList = findViewById(R.id.btnViewList);
        btnSyncCloud = findViewById(R.id.btnSyncCloud);
        btnResetCloud = findViewById(R.id.btnResetCloud);

        dbHelper = new DatabaseHelper(this);

        String firebaseUrl = "https://projectexpensetracker-29f1e-default-rtdb.asia-southeast1.firebasedatabase.app/";
        firebaseDatabase = FirebaseDatabase.getInstance(firebaseUrl);
        projectsRef = firebaseDatabase.getReference("Projects");
        expensesRef = firebaseDatabase.getReference("Expenses");

        updateProjectCount();

        btnCreateProject.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddProjectActivity.class);
            startActivity(intent);
        });

        btnViewList.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProjectListActivity.class);
            startActivity(intent);
        });

        btnSyncCloud.setOnClickListener(v -> {
            if (isNetworkAvailable()) {
                syncDataToCloud();
            } else {
                Toast.makeText(MainActivity.this, "No Internet! You can only sync to cloud when connected to the internet.", Toast.LENGTH_LONG).show();
            }
        });

        btnResetCloud.setOnClickListener(v -> {
            if (isNetworkAvailable()) {
                showResetConfirmation();
            } else {
                Toast.makeText(MainActivity.this, "No Internet! Cannot reset cloud database without a connection.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager != null ? connectivityManager.getActiveNetworkInfo() : null;
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void showResetConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Cloud Database")
                .setMessage("Are you sure you want to PERMANENTLY delete ALL data on Firebase? This action cannot be undone.")
                .setPositiveButton("Reset Now", (dialog, which) -> {
                    projectsRef.removeValue();
                    expensesRef.removeValue();
                    Toast.makeText(MainActivity.this, "Cloud Database has been Reset!", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateProjectCount();
    }

    private void updateProjectCount() {
        int count = dbHelper.getProjectCount();
        txtProjectCount.setText(String.valueOf(count));
    }

    private void syncDataToCloud() {
        Set<String> localProjectIds = new HashSet<>();
        android.database.Cursor localCursor = dbHelper.getAllProjectsCursor();
        if (localCursor != null) {
            while (localCursor.moveToNext()) {
                localProjectIds.add(localCursor.getString(1));
            }
            localCursor.close();
        }

        projectsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot projectSnap : snapshot.getChildren()) {
                    String fbProjectId = projectSnap.getKey();
                    if (!localProjectIds.contains(fbProjectId)) {
                        projectsRef.child(fbProjectId).removeValue();
                        expensesRef.child(fbProjectId).removeValue();
                    }
                }
                uploadLocalDataToCloud();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this, "Sync failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadLocalDataToCloud() {
        android.database.Cursor cursor = dbHelper.getAllProjectsCursor();
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                String rowId = cursor.getString(0);
                String id = cursor.getString(1); 
                
                Map<String, Object> projectMap = new HashMap<>();
                projectMap.put("project_id", id);
                projectMap.put("name", cursor.getString(2));
                projectMap.put("description", cursor.getString(3));
                projectMap.put("manager", cursor.getString(4));
                projectMap.put("budget", cursor.getString(5));
                projectMap.put("start_date", cursor.getString(6));
                projectMap.put("end_date", cursor.getString(7));
                projectMap.put("status", cursor.getString(8));
                projectMap.put("department", cursor.getString(9));
                projectMap.put("special_notes", cursor.getString(10));
                
                projectsRef.child(id).updateChildren(projectMap);

                syncExpensesCarefully(id, rowId);
            }
            cursor.close();
            Toast.makeText(this, "Sync Complete: Admin data updated, User data preserved!", Toast.LENGTH_SHORT).show();
        } else {
            projectsRef.removeValue();
            expensesRef.removeValue();
            Toast.makeText(this, "All data cleared from Cloud (Local is empty)", Toast.LENGTH_SHORT).show();
        }
    }

    private void syncExpensesCarefully(String projectCode, String rowId) {
        expensesRef.child(projectCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Map<String, Object> updates = new HashMap<>();
                
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        String key = child.getKey();
                        if (key != null && (key.matches("\\d+") || key.startsWith("admin_"))) {
                            updates.put(key, null);
                        }
                    }
                }

                android.database.Cursor expCursor = dbHelper.getExpensesCursorForProject(rowId);
                if (expCursor != null) {
                    int index = 0;
                    while (expCursor.moveToNext()) {
                        Map<String, Object> exp = new HashMap<>();
                        exp.put("amount", expCursor.getString(2));
                        exp.put("type", expCursor.getString(3));
                        exp.put("payment_method", expCursor.getString(4));
                        exp.put("requester", expCursor.getString(5));
                        exp.put("status", expCursor.getString(6));
                        exp.put("date", expCursor.getString(7));
                        exp.put("expense_id", expCursor.getString(8));
                        exp.put("currency", expCursor.getString(9));
                        exp.put("added_by", "Admin App");

                        updates.put("admin_" + index, exp);
                        index++;
                    }
                    expCursor.close();
                }

                if (!updates.isEmpty()) {
                    expensesRef.child(projectCode).updateChildren(updates);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }
}