package com.example.projectexpensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class AddProjectActivity extends AppCompatActivity {

    EditText edtProjectId, edtProjectName, edtDescription, edtManager, edtBudget;
    EditText edtDepartment, edtSpecialNotes;
    EditText edtStartDate, edtEndDate;
    Spinner spinnerStatus;
    DatabaseHelper dbHelper;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_project);

        edtProjectId = findViewById(R.id.edtProjectId);
        edtProjectName = findViewById(R.id.edtProjectName);
        edtDescription = findViewById(R.id.edtDescription);
        edtManager = findViewById(R.id.edtManager);
        edtBudget = findViewById(R.id.edtBudget);
        edtDepartment = findViewById(R.id.edtDepartment);
        edtSpecialNotes = findViewById(R.id.edtSpecialNotes);
        edtStartDate = findViewById(R.id.edtStartDate);
        edtEndDate = findViewById(R.id.edtEndDate);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnSave = findViewById(R.id.btnSave);

        dbHelper = new DatabaseHelper(this);

        String[] statusList = {"Active", "On Hold", "Completed"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusList);
        spinnerStatus.setAdapter(adapter);

        edtStartDate.setOnClickListener(v -> showDatePicker(edtStartDate));
        edtEndDate.setOnClickListener(v -> showDatePicker(edtEndDate));

        btnSave.setOnClickListener(v -> {
            if (validateFields()) {
                showConfirmationDialog();
            }
        });
    }

    private boolean validateFields() {
        String id = edtProjectId.getText().toString().trim();
        String name = edtProjectName.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String manager = edtManager.getText().toString().trim();
        String budget = edtBudget.getText().toString().trim();
        String startDate = edtStartDate.getText().toString().trim();
        String endDate = edtEndDate.getText().toString().trim();

        if (id.isEmpty()) {
            edtProjectId.setError("Project ID is required");
            return false;
        }
        if (name.isEmpty()) {
            edtProjectName.setError("Project Name is required");
            return false;
        }
        if (desc.isEmpty()) {
            edtDescription.setError("Description is required");
            return false;
        }
        if (manager.isEmpty()) {
            edtManager.setError("Manager is required");
            return false;
        }
        if (budget.isEmpty()) {
            edtBudget.setError("Budget is required");
            return false;
        }
        if (startDate.isEmpty()) {
            edtStartDate.setError("Start Date is required");
            Toast.makeText(this, "Start Date is required", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (endDate.isEmpty()) {
            edtEndDate.setError("End Date is required");
            Toast.makeText(this, "End Date is required", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }

    private void showConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Creation")
                .setMessage("Are you sure you want to create this project?")
                .setPositiveButton("Create", (dialog, which) -> saveProject())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveProject() {
        String id = edtProjectId.getText().toString().trim();
        String name = edtProjectName.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String manager = edtManager.getText().toString().trim();
        String budget = edtBudget.getText().toString().trim();
        String dept = edtDepartment.getText().toString().trim();
        String notes = edtSpecialNotes.getText().toString().trim();
        String startDate = edtStartDate.getText().toString().trim();
        String endDate = edtEndDate.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();

        boolean isInserted = dbHelper.addProject(id, name, desc, manager, budget, startDate, endDate, status, dept, notes);
        if (isInserted) {
            Toast.makeText(this, "Project Created Successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving project!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> editText.setText(day + "/" + (month + 1) + "/" + year),
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }
}