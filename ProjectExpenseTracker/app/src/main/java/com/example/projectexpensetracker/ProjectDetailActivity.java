package com.example.projectexpensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ListView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProjectDetailActivity extends AppCompatActivity {

    private static class ExpenseItem {
        String id; 
        String displayText;
        boolean isFirebase;

        public ExpenseItem(String id, String displayText, boolean isFirebase) {
            this.id = id;
            this.displayText = displayText;
            this.isFirebase = isFirebase;
        }

        @Override
        public String toString() {
            return displayText;
        }
    }

    TextView txtDetails;
    Button btnDelete, btnEdit, btnAddExpense;
    DatabaseHelper dbHelper;
    String projectRowId;
    String projectCode;
    ListView listViewExpenses;
    ArrayList<ExpenseItem> displayList = new ArrayList<>();
    ArrayAdapter<ExpenseItem> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        txtDetails = findViewById(R.id.txtDetails);
        btnDelete = findViewById(R.id.btnDelete);
        btnEdit = findViewById(R.id.btnEdit);
        dbHelper = new DatabaseHelper(this);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        listViewExpenses = findViewById(R.id.listViewExpenses);

        projectRowId = getIntent().getStringExtra("PROJECT_ID");

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewExpenses.setAdapter(adapter);

        refreshProjectInfo();

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete this project? (Changes will be updated on Cloud after Sync)")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (dbHelper.deleteProject(projectRowId)) {
                            Toast.makeText(this, "Project deleted from Local!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnEdit.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, EditProjectActivity.class);
            intent.putExtra("PROJECT_ID", projectRowId);
            startActivity(intent);
        });

        btnAddExpense.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, AddExpenseActivity.class);
            intent.putExtra("PROJECT_ID", projectRowId);
            startActivity(intent);
        });

        listViewExpenses.setOnItemClickListener((parent, view, position, id) -> {
            ExpenseItem selected = displayList.get(position);
            if (selected.isFirebase) {
                showEditFirebaseExpenseDialog(selected.id);
            } else {
                showEditDeleteExpenseDialog(Integer.parseInt(selected.id));
            }
        });
    }

    private void showEditDeleteExpenseDialog(int expenseId) {
        String[] expenseData = dbHelper.getSingleExpenseData(expenseId);
        if (expenseData == null) return;

        String[] options = {"Edit Expense", "Delete Expense"};
        new AlertDialog.Builder(this)
                .setTitle("Options (Admin Expense)")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showEditExpenseForm(expenseId, expenseData);
                    } else {
                        dbHelper.deleteExpense(expenseId);
                        loadAllExpenses();
                        Toast.makeText(this, "Expense deleted from Local!", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private void showEditExpenseForm(int id, String[] old) {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText edtExpenseIdRef = new EditText(this); edtExpenseIdRef.setText(old[7]); edtExpenseIdRef.setHint("Expense ID");
        final EditText edtAmount = new EditText(this); edtAmount.setText(old[0]); edtAmount.setHint("Amount");
        
        final TextView txtCurrency = new TextView(this); txtCurrency.setText("Currency:");
        final Spinner spinnerCurrency = new Spinner(this);
        String[] currencies = {"VND", "USD", "EUR"};
        spinnerCurrency.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, currencies));
        for(int i=0; i<currencies.length; i++) if(currencies[i].equals(old[8])) spinnerCurrency.setSelection(i);

        final TextView txtType = new TextView(this); txtType.setText("Expense Type:");
        final Spinner spinnerType = new Spinner(this);
        String[] types = {"Material", "Labor", "Machine Rental", "Other"};
        spinnerType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
        for(int i=0; i<types.length; i++) if(types[i].equals(old[1])) spinnerType.setSelection(i);

        final TextView txtMethod = new TextView(this); txtMethod.setText("Payment Method:");
        final Spinner spinnerMethod = new Spinner(this);
        String[] methods = {"Cash", "Bank Transfer", "Credit Card"};
        ArrayAdapter<String> adapterMethod = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, methods);
        spinnerMethod.setAdapter(adapterMethod);
        for(int i=0; i<methods.length; i++) if(methods[i].equals(old[2])) spinnerMethod.setSelection(i);

        final EditText edtRequester = new EditText(this); edtRequester.setText(old[3]); edtRequester.setHint("Requester Name");

        final TextView txtStatus = new TextView(this); txtStatus.setText("Status:");
        final Spinner spinnerStatus = new Spinner(this);
        String[] statusList = {"Paid", "Pending", "Approved"};
        ArrayAdapter<String> adapterStatus = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusList);
        spinnerStatus.setAdapter(adapterStatus);
        for(int i=0; i<statusList.length; i++) if(statusList[i].equals(old[4])) spinnerStatus.setSelection(i);

        final EditText edtDate = new EditText(this); edtDate.setText(old[5]); edtDate.setHint("Date (dd/mm/yyyy)");
        edtDate.setFocusable(false);
        edtDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> 
                edtDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });
        
        layout.addView(edtExpenseIdRef);
        layout.addView(edtAmount);
        layout.addView(txtCurrency);
        layout.addView(spinnerCurrency);
        layout.addView(txtType);
        layout.addView(spinnerType);
        layout.addView(txtMethod);
        layout.addView(spinnerMethod);
        layout.addView(edtRequester);
        layout.addView(txtStatus);
        layout.addView(spinnerStatus);
        layout.addView(edtDate);

        new AlertDialog.Builder(this)
                .setTitle("Edit Admin Expense")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {
                    dbHelper.updateFullExpense(id, 
                        edtAmount.getText().toString(), 
                        spinnerType.getSelectedItem().toString(), 
                        spinnerMethod.getSelectedItem().toString(), 
                        edtRequester.getText().toString(), 
                        spinnerStatus.getSelectedItem().toString(), 
                        edtDate.getText().toString(),
                        edtExpenseIdRef.getText().toString(),
                        spinnerCurrency.getSelectedItem().toString());
                    loadAllExpenses();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditFirebaseExpenseDialog(String fbKey) {
        String firebaseUrl = "https://projectexpensetracker-29f1e-default-rtdb.asia-southeast1.firebasedatabase.app/";
        DatabaseReference expRef = FirebaseDatabase.getInstance(firebaseUrl).getReference("Expenses").child(projectCode).child(fbKey);

        expRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) return;
                
                String amount = snapshot.child("amount").getValue(String.class);
                String requester = snapshot.child("requester").getValue(String.class);
                String date = snapshot.child("date").getValue(String.class);
                String type = snapshot.child("type").getValue(String.class);
                String expenseId = snapshot.child("expense_id").getValue(String.class);
                String currency = snapshot.child("currency").getValue(String.class);

                android.widget.LinearLayout layout = new android.widget.LinearLayout(ProjectDetailActivity.this);
                layout.setOrientation(android.widget.LinearLayout.VERTICAL);
                layout.setPadding(50, 40, 50, 10);

                final EditText edtExpenseId = new EditText(ProjectDetailActivity.this); edtExpenseId.setText(expenseId); edtExpenseId.setHint("Expense ID");
                final EditText edtAmount = new EditText(ProjectDetailActivity.this); edtAmount.setText(amount); edtAmount.setHint("Amount");
                
                final TextView txtCurrency = new TextView(ProjectDetailActivity.this); txtCurrency.setText("Currency:");
                final Spinner spinnerCurrency = new Spinner(ProjectDetailActivity.this);
                String[] currencies = {"VND", "USD", "EUR"};
                spinnerCurrency.setAdapter(new ArrayAdapter<>(ProjectDetailActivity.this, android.R.layout.simple_spinner_dropdown_item, currencies));
                for(int i=0; i<currencies.length; i++) if(currencies[i].equals(currency)) spinnerCurrency.setSelection(i);

                final TextView txtType = new TextView(ProjectDetailActivity.this); txtType.setText("Expense Type:");
                final Spinner spinnerType = new Spinner(ProjectDetailActivity.this);
                String[] types = {"Material", "Labor", "Machine Rental", "Other"};
                spinnerType.setAdapter(new ArrayAdapter<>(ProjectDetailActivity.this, android.R.layout.simple_spinner_dropdown_item, types));
                for(int i=0; i<types.length; i++) if(types[i].equals(type)) spinnerType.setSelection(i);

                final EditText edtRequester = new EditText(ProjectDetailActivity.this); edtRequester.setText(requester); edtRequester.setHint("Requester");
                final EditText edtDate = new EditText(ProjectDetailActivity.this); edtDate.setText(date); edtDate.setHint("Date (dd/mm/yyyy)");
                edtDate.setFocusable(false);
                edtDate.setOnClickListener(v -> {
                    Calendar c = Calendar.getInstance();
                    new DatePickerDialog(ProjectDetailActivity.this, (view, year, month, dayOfMonth) -> 
                        edtDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year),
                        c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
                });

                layout.addView(edtExpenseId);
                layout.addView(edtAmount);
                layout.addView(txtCurrency);
                layout.addView(spinnerCurrency);
                layout.addView(txtType);
                layout.addView(spinnerType);
                layout.addView(edtRequester);
                layout.addView(edtDate);

                String[] options = {"Edit Cloud Expense", "Delete Cloud Expense"};
                new AlertDialog.Builder(ProjectDetailActivity.this)
                        .setTitle("Cloud Expense Options")
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) {
                                new AlertDialog.Builder(ProjectDetailActivity.this)
                                        .setTitle("Edit Cloud Expense")
                                        .setView(layout)
                                        .setPositiveButton("Update", (d, w) -> {
                                            Map<String, Object> update = new HashMap<>();
                                            update.put("amount", edtAmount.getText().toString());
                                            update.put("type", spinnerType.getSelectedItem().toString());
                                            update.put("requester", edtRequester.getText().toString());
                                            update.put("date", edtDate.getText().toString());
                                            update.put("expense_id", edtExpenseId.getText().toString());
                                            update.put("currency", spinnerCurrency.getSelectedItem().toString());
                                            expRef.updateChildren(update);
                                            Toast.makeText(ProjectDetailActivity.this, "Cloud Expense Updated!", Toast.LENGTH_SHORT).show();
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .show();
                            } else {
                                expRef.removeValue();
                                Toast.makeText(ProjectDetailActivity.this, "Cloud Expense Deleted!", Toast.LENGTH_SHORT).show();
                            }
                        }).show();
            }
            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    private void refreshProjectInfo() {
        String details = dbHelper.getProjectDetails(projectRowId);
        txtDetails.setText(details);
        
        String[] data = dbHelper.getProjectData(projectRowId);
        if (data != null) {
            projectCode = data[0];
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProjectInfo();
        loadAllExpenses();
    }

    private void loadAllExpenses() {
        displayList.clear();
        // 1. Lấy Expense của Admin (Local)
        android.database.Cursor cursor = dbHelper.getExpensesCursorForProject(projectRowId);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(0);
                String type = cursor.getString(3);
                String amount = cursor.getString(2);
                String requester = cursor.getString(5);
                String date = cursor.getString(7);
                String expId = cursor.getString(8);
                String curr = cursor.getString(9);
                
                String displayId = (expId != null && !expId.isEmpty()) ? expId : "N/A";
                String displayCurr = (curr != null && !curr.isEmpty()) ? curr : "$";

                // ĐỊNH DẠNG: [ID] Type by Requester - Curr Amount (Date)
                String text = "[" + displayId + "] " + type + " by " + requester + " - " + displayCurr + " " + amount + " (" + date + ")";
                displayList.add(new ExpenseItem(id, text, false));
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();

        // 2. Lấy TOÀN BỘ Expense từ Firebase (để thấy dữ liệu từ User App)
        if (projectCode != null) {
            String firebaseUrl = "https://projectexpensetracker-29f1e-default-rtdb.asia-southeast1.firebasedatabase.app/";
            DatabaseReference root = FirebaseDatabase.getInstance(firebaseUrl).getReference("Expenses").child(projectCode);
            
            root.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    displayList.removeIf(item -> item.isFirebase);
                    if (snapshot.exists()) {
                        for (DataSnapshot child : snapshot.getChildren()) {
                            String key = child.getKey();
                            
                            String addedBy = child.child("added_by").getValue(String.class);
                            if ("User App".equals(addedBy) || key.startsWith("-")) {
                                String type = child.child("type").getValue(String.class);
                                String amount = child.child("amount").getValue(String.class);
                                String date = child.child("date").getValue(String.class);
                                String requester = child.child("requester").getValue(String.class);
                                String expId = child.child("expense_id").getValue(String.class);
                                String currency = child.child("currency").getValue(String.class);
                                
                                String displayId = (expId != null && !expId.isEmpty()) ? expId : "N/A";
                                String displayCurr = (currency != null && !currency.isEmpty()) ? currency : "$";
                                
                                // ĐỊNH DẠNG: [ID] Type by Requester - Curr Amount (Date)
                                String text = "[" + displayId + "] " + (type!=null?type:"User Expense") + " by " + (requester!=null?requester:"User") + " - " + displayCurr + " " + amount + " (" + date + ")";
                                displayList.add(new ExpenseItem(key, text, true));
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                }
                @Override
                public void onCancelled(DatabaseError error) {}
            });
        }
    }
}