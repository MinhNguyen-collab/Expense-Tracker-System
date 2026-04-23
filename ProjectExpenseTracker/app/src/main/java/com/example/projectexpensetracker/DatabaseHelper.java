package com.example.projectexpensetracker;
import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ExpenseTracker.db";
    private static final int DATABASE_VERSION = 8; // Tăng version từ 7 lên 8

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createProjectTable = "CREATE TABLE projects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "project_id TEXT, name TEXT, description TEXT, " +
                "manager TEXT, budget TEXT, " +
                "start_date TEXT, end_date TEXT, status TEXT, " +
                "department TEXT, special_notes TEXT)";
        db.execSQL(createProjectTable);
        
        String createExpenseTable = "CREATE TABLE expenses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "project_id TEXT, " +
                "amount TEXT, " +
                "type TEXT, " +
                "payment_method TEXT, " +
                "requester TEXT, " +
                "status TEXT, " +
                "date TEXT, " +
                "expense_id_ref TEXT, " + 
                "currency TEXT)";
        db.execSQL(createExpenseTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 8) {
            db.execSQL("ALTER TABLE expenses ADD COLUMN expense_id_ref TEXT");
            db.execSQL("ALTER TABLE expenses ADD COLUMN currency TEXT");
        }
    }

    public boolean addProject(String projectId, String name, String desc, String manager, String budget, String startDate, String endDate, String status, String department, String specialNotes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("project_id", projectId);
        values.put("name", name);
        values.put("description", desc);
        values.put("manager", manager);
        values.put("budget", budget);
        values.put("start_date", startDate);
        values.put("end_date", endDate);
        values.put("status", status);
        values.put("department", department);
        values.put("special_notes", specialNotes);
        return db.insert("projects", null, values) != -1;
    }

    public java.util.ArrayList<String> getAllProjects() {
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM projects", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0) + " | " + cursor.getString(2));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public android.database.Cursor getAllProjectsCursor() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM projects", null);
    }

    public int getProjectCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM projects", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public String getProjectDetails(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM projects WHERE id = ?", new String[]{id});
        String details = "Not found!";
        if (cursor.moveToFirst()) {
            details = "Project ID: " + cursor.getString(1) + "\n\n" +
                    "Project Name: " + cursor.getString(2) + "\n\n" +
                    "Description: " + cursor.getString(3) + "\n\n" +
                    "Manager: " + cursor.getString(4) + "\n\n" +
                    "Budget: $" + cursor.getString(5) + "\n\n" +
                    "Department: " + cursor.getString(9) + "\n\n" +
                    "Special Notes: " + cursor.getString(10) + "\n\n" +
                    "Start Date: " + cursor.getString(6) + "\n\n" +
                    "End Date: " + cursor.getString(7) + "\n\n" +
                    "Status: " + cursor.getString(8);
        }
        cursor.close();
        return details;
    }

    public String[] getProjectData(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM projects WHERE id = ?", new String[]{id});
        if (cursor.moveToFirst()) {
            String[] data = new String[10];
            data[0] = cursor.getString(1); // project_id
            data[1] = cursor.getString(2); // name
            data[2] = cursor.getString(3); // description
            data[3] = cursor.getString(4); // manager
            data[4] = cursor.getString(5); // budget
            data[5] = cursor.getString(6); // start_date
            data[6] = cursor.getString(7); // end_date
            data[7] = cursor.getString(8); // status
            data[8] = cursor.getString(9); // department
            data[9] = cursor.getString(10); // special_notes
            cursor.close();
            return data;
        }
        cursor.close();
        return null;
    }

    public boolean updateProject(String id, String projectId, String name, String desc, String manager, String budget, String startDate, String endDate, String status, String department, String specialNotes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("project_id", projectId);
        values.put("name", name);
        values.put("description", desc);
        values.put("manager", manager);
        values.put("budget", budget);
        values.put("start_date", startDate);
        values.put("end_date", endDate);
        values.put("status", status);
        values.put("department", department);
        values.put("special_notes", specialNotes);
        return db.update("projects", values, "id=?", new String[]{id}) > 0;
    }

    public boolean addExpense(String projectId, String amount, String type, String paymentMethod, String requester, String status, String date, String expenseIdRef, String currency) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("project_id", projectId);
        values.put("amount", amount);
        values.put("type", type);
        values.put("payment_method", paymentMethod);
        values.put("requester", requester);
        values.put("status", status);
        values.put("date", date);
        values.put("expense_id_ref", expenseIdRef);
        values.put("currency", currency);
        return db.insert("expenses", null, values) != -1;
    }

    public String[] getSingleExpenseData(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM expenses WHERE id = ?", new String[]{String.valueOf(id)});
        if (cursor.moveToFirst()) {
            String[] data = new String[9];
            data[0] = cursor.getString(2); // amount
            data[1] = cursor.getString(3); // type
            data[2] = cursor.getString(4); // method
            data[3] = cursor.getString(5); // requester
            data[4] = cursor.getString(6); // status
            data[5] = cursor.getString(7); // date
            data[6] = cursor.getString(1); // project_row_id
            data[7] = cursor.getString(8); // expense_id_ref
            data[8] = cursor.getString(9); // currency
            cursor.close();
            return data;
        }
        cursor.close();
        return null;
    }

    public boolean updateFullExpense(int id, String amount, String type, String method, String requester, String status, String date, String expenseIdRef, String currency) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("amount", amount);
        values.put("type", type);
        values.put("payment_method", method);
        values.put("requester", requester);
        values.put("status", status);
        values.put("date", date);
        values.put("expense_id_ref", expenseIdRef);
        values.put("currency", currency);
        return db.update("expenses", values, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public java.util.ArrayList<String> getExpensesForProject(String projectId) {
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM expenses WHERE project_id = ?", new String[]{projectId});
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getInt(0) + " | " + cursor.getString(3) + " - $" + cursor.getString(2) + " (" + cursor.getString(5) + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public android.database.Cursor getExpensesCursorForProject(String projectId) {
        return this.getReadableDatabase().rawQuery("SELECT * FROM expenses WHERE project_id = ?", new String[]{projectId});
    }

    public boolean deleteExpense(int id) {
        return this.getWritableDatabase().delete("expenses", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteProject(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("expenses", "project_id = ?", new String[]{id});
        return db.delete("projects", "id=?", new String[]{id}) > 0;
    }

    public java.util.ArrayList<String> searchProjects(String keyword) {
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String wildCard = "%" + keyword + "%";
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM projects WHERE name LIKE ? OR manager LIKE ?", new String[]{wildCard, wildCard});
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0) + " | " + cursor.getString(2));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}