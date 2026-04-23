package com.example.projectexpensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class EditProjectActivity extends AppCompatActivity {

    EditText edtProjectId, edtProjectName, edtDescription, edtManager, edtBudget, edtStartDate, edtEndDate;
    EditText edtDepartment, edtSpecialNotes;
    Spinner spinnerStatus;
    Button btnUpdate;
    DatabaseHelper dbHelper;
    String id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_project);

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
        btnUpdate = findViewById(R.id.btnUpdate);
        dbHelper = new DatabaseHelper(this);

        String[] statusList = {"Active", "On Hold", "Completed"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusList);
        spinnerStatus.setAdapter(adapter);

        edtStartDate.setOnClickListener(v -> showDatePicker(edtStartDate));
        edtEndDate.setOnClickListener(v -> showDatePicker(edtEndDate));

        id = getIntent().getStringExtra("PROJECT_ID");
        String[] oldData = dbHelper.getProjectData(id);

        if (oldData != null) {
            edtProjectId.setText(oldData[0]);
            edtProjectName.setText(oldData[1]);
            edtDescription.setText(oldData[2]);
            edtManager.setText(oldData[3]);
            edtBudget.setText(oldData[4]);
            edtStartDate.setText(oldData[5]);
            edtEndDate.setText(oldData[6]);
            edtDepartment.setText(oldData[8]);
            edtSpecialNotes.setText(oldData[9]);
            
            for (int i = 0; i < statusList.length; i++) {
                if (statusList[i].equals(oldData[7])) {
                    spinnerStatus.setSelection(i);
                    break;
                }
            }
        }

        btnUpdate.setOnClickListener(v -> {
            if (validateFields()) {
                updateProject();
            }
        });
    }

    private boolean validateFields() {
        String pId = edtProjectId.getText().toString().trim();
        String name = edtProjectName.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String manager = edtManager.getText().toString().trim();
        String budget = edtBudget.getText().toString().trim();
        String startDate = edtStartDate.getText().toString().trim();
        String endDate = edtEndDate.getText().toString().trim();

        if (pId.isEmpty()) {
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

    private void updateProject() {
        String pId = edtProjectId.getText().toString().trim();
        String name = edtProjectName.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String manager = edtManager.getText().toString().trim();
        String budget = edtBudget.getText().toString().trim();
        String dept = edtDepartment.getText().toString().trim();
        String notes = edtSpecialNotes.getText().toString().trim();
        String start = edtStartDate.getText().toString().trim();
        String end = edtEndDate.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();

        boolean isUpdated = dbHelper.updateProject(id, pId, name, desc, manager, budget, start, end, status, dept, notes);
        if (isUpdated) {
            Toast.makeText(this, "Project Updated Successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update Failed!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, day) -> editText.setText(day + "/" + (month + 1) + "/" + year),
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }
}