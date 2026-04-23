using Firebase.Database;
using Firebase.Database.Query;
using System.Net.Http;
using Newtonsoft.Json.Linq;
using System.Linq;
using System.Collections.Generic;
using System.Threading.Tasks;
using System;
using Microsoft.Maui.Controls;

namespace ExpenseTrackerUserApp
{
    public partial class ProjectDetailPage : ContentPage
    {
        FirebaseClient client = new FirebaseClient("https://projectexpensetracker-29f1e-default-rtdb.asia-southeast1.firebasedatabase.app/");
        Project _project;

        public ProjectDetailPage(Project project)
        {
            InitializeComponent();
            _project = project;
            lblName.Text = _project.name;
        }

        protected override async void OnAppearing()
        {
            base.OnAppearing();
            await LoadProjectAsync();
        }

        private async Task LoadProjectAsync()
        {
            try
            {
                // 1. Tải thông tin Project
                var projectData = await client
                    .Child("Projects")
                    .Child(_project.project_id)
                    .OnceSingleAsync<Project>();

                if (projectData != null)
                {
                    lblProjectId.Text = projectData.project_id;
                    lblName.Text = projectData.name;
                    lblManager.Text = projectData.manager;
                    lblDepartment.Text = projectData.department;
                    lblStatus.Text = projectData.status;

                    // Gán giá trị số vào Budget, dấu $ đã có ở XAML
                    lblBudget.Text = projectData.budget;

                    lblStart.Text = "Start: " + projectData.start_date;
                    lblEnd.Text = "End: " + projectData.end_date;
                    lblDescription.Text = projectData.description ?? "";

                    if (!string.IsNullOrEmpty(projectData.special_notes))
                    {
                        lblSpecialNotes.Text = projectData.special_notes;
                        lblSpecialNotes.IsVisible = true;
                    }
                    else
                    {
                        lblSpecialNotes.IsVisible = false;
                    }
                }

                // 2. Tải danh sách Expenses - Xử lý lỗi chuyển đổi dữ liệu
                var expenseList = new List<ExpenseItem>();
                var url = $"https://projectexpensetracker-29f1e-default-rtdb.asia-southeast1.firebasedatabase.app/Expenses/{_project.project_id}.json";

                using var http = new HttpClient();
                var resp = await http.GetStringAsync(url);

                if (!string.IsNullOrWhiteSpace(resp) && resp != "null")
                {
                    var token = JToken.Parse(resp);
                    if (token.Type == JTokenType.Object)
                    {
                        var projectNode = (JObject)token;
                        foreach (var property in projectNode.Properties())
                        {
                            try
                            {
                                // Lấy dữ liệu từ các nút con (admin_0, user_0...)
                                var item = property.Value.ToObject<ExpenseItem>();
                                if (item != null) expenseList.Add(item);
                            }
                            catch (Exception) { /* Bỏ qua các bản ghi lỗi định dạng */ }
                        }
                    }
                }

                // Đổ dữ liệu vào BindableLayout thông qua nguồn trung gian
                ExpensesList.ItemsSource = expenseList.OrderByDescending(x => x.date).ToList();
            }
            catch (Exception ex)
            {
                await DisplayAlert("Error", "Unable to update data: " + ex.Message, "OK");
            }
        }
    }
}