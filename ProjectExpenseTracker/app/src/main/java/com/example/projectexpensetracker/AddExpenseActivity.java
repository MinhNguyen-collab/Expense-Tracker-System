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

public class AddExpenseActivity extends AppCompatActivity {

    EditText edtExpenseAmount, edtRequester, edtExpenseDate, edtExpenseIdRef;
    Spinner spinnerExpenseType, spinnerPaymentMethod, spinnerExpenseStatus, spinnerCurrency;
    Button btnSaveExpense;
    DatabaseHelper dbHelper;
    String projectRowId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        edtExpenseIdRef = findViewById(R.id.edtExpenseIdRef);
        edtExpenseAmount = findViewById(R.id.edtExpenseAmount);
        spinnerCurrency = findViewById(R.id.spinnerCurrency);
        edtRequester = findViewById(R.id.edtRequester);
        edtExpenseDate = findViewById(R.id.edtExpenseDate);
        spinnerExpenseType = findViewById(R.id.spinnerExpenseType);
        spinnerPaymentMethod = findViewById(R.id.spinnerPaymentMethod);
        spinnerExpenseStatus = findViewById(R.id.spinnerExpenseStatus);
        btnSaveExpense = findViewById(R.id.btnSaveExpense);

        dbHelper = new DatabaseHelper(this);
        projectRowId = getIntent().getStringExtra("PROJECT_ID");

        setupSpinners();
        edtExpenseDate.setOnClickListener(v -> showDatePicker());
        btnSaveExpense.setOnClickListener(v -> saveExpense());
    }

    private void setupSpinners() {
        String[] currencies = {"VND", "USD", "EUR"};
        spinnerCurrency.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, currencies));

        String[] types = {"Material", "Labor", "Machine Rental", "Other"};
        spinnerExpenseType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));

        String[] methods = {"Cash", "Bank Transfer", "Credit Card"};
        spinnerPaymentMethod.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, methods));

        String[] statusList = {"Paid", "Pending", "Approved"};
        spinnerExpenseStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusList));
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> 
            edtExpenseDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year),
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveExpense() {
        String expenseIdRef = edtExpenseIdRef.getText().toString().trim();
        String amount = edtExpenseAmount.getText().toString().trim();
        String currency = spinnerCurrency.getSelectedItem().toString();
        String type = spinnerExpenseType.getSelectedItem().toString();
        String method = spinnerPaymentMethod.getSelectedItem().toString();
        String requester = edtRequester.getText().toString().trim();
        String status = spinnerExpenseStatus.getSelectedItem().toString();
        String date = edtExpenseDate.getText().toString().trim();

        if (expenseIdRef.isEmpty()) {
            edtExpenseIdRef.setError("Expense ID is required");
            return;
        }
        if (amount.isEmpty()) {
            edtExpenseAmount.setError("Amount is required");
            return;
        }
        if (requester.isEmpty()) {
            edtRequester.setError("Requester Name is required");
            return;
        }
        if (date.isEmpty()) {
            edtExpenseDate.setError("Date is required");
            return;
        }

        // CHỈ LƯU VÀO SQL LOCAL
        boolean isSaved = dbHelper.addExpense(projectRowId, amount, type, method, requester, status, date, expenseIdRef, currency);
        if (isSaved) {
            Toast.makeText(this, "Expense Saved Locally! (Sync to Cloud from Home)", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Database Error!", Toast.LENGTH_SHORT).show();
        }
    }
}