package com.example.projectexpensetracker;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import java.util.ArrayList;

public class ProjectListActivity extends AppCompatActivity {

    ListView listViewProjects;
    DatabaseHelper dbHelper;
    SearchView searchView;
    ArrayList<String> projectList = new ArrayList<>(); // Khởi tạo danh sách trống
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_list);

        listViewProjects = findViewById(R.id.listViewProjects);
        searchView = findViewById(R.id.searchView);
        dbHelper = new DatabaseHelper(this);

        // 1. Chỉ thiết lập Adapter và OnItemClickListener MỘT LẦN DUY NHẤT
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, projectList);
        listViewProjects.setAdapter(adapter);

        listViewProjects.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = projectList.get(position);
            String projectId = selectedItem.split(" \\| ")[0];

            android.content.Intent intent = new android.content.Intent(this, ProjectDetailActivity.class);
            intent.putExtra("PROJECT_ID", projectId);
            startActivity(intent);
        });

        // 2. Xử lý Search
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                updateUI(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                updateUI(newText);
                return false;
            }
        });
    }

    private void updateUI(String keyword) {
        // Xóa danh sách hiện tại
        projectList.clear();
        
        if (keyword.isEmpty()) {
            projectList.addAll(dbHelper.getAllProjects());
        } else {
            projectList.addAll(dbHelper.searchProjects(keyword));
        }

        // Chỉ cần báo cho Adapter là dữ liệu đã thay đổi, không cần tạo mới Adapter
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        searchView.setQuery("", false);
        searchView.clearFocus();
        updateUI(""); 
    }
}