using Firebase.Database;
using System.Linq;
using System.Collections.Generic;

namespace ExpenseTrackerUserApp
{
    public partial class MainPage : ContentPage
    {
        FirebaseClient client = new FirebaseClient("https://projectexpensetracker-29f1e-default-rtdb.asia-southeast1.firebasedatabase.app/");

        // Danh sách gốc để lưu trữ dữ liệu tải về từ Firebase
        private List<Project> _allProjects = new List<Project>();

        public MainPage()
        {
            InitializeComponent();
        }

        // Dùng OnAppearing để tự động cập nhật dữ liệu khi quay lại trang này
        protected override async void OnAppearing()
        {
            base.OnAppearing();
            await LoadData();
        }

        private async Task LoadData()
        {
            try
            {
                var projects = await client.Child("Projects").OnceAsync<Project>();

                _allProjects = projects.Select(x => {
                    var p = x.Object;
                    p.project_id = x.Key; 
                    return p;
                }).ToList();

                ProjectList.ItemsSource = _allProjects;
            }
            catch (Exception ex)
            {
                await DisplayAlert("Error", "Connect failed: " + ex.Message, "OK");
            }
        }

        // LOGIC TÌM KIẾM THEO TÊN
        private void OnSearchTextChanged(object sender, TextChangedEventArgs e)
        {
            string searchText = e.NewTextValue;

            if (string.IsNullOrWhiteSpace(searchText))
            {
                // Nếu thanh search trống, hiện lại toàn bộ danh sách
                ProjectList.ItemsSource = _allProjects;
            }
            else
            {
                // Lọc theo tên (không phân biệt hoa thường)
                var filteredList = _allProjects
                    .Where(p => p.name.ToLower().Contains(searchText.ToLower()))
                    .ToList();

                ProjectList.ItemsSource = filteredList;
            }
        }

        private async void OnAddExpenseClicked(object sender, EventArgs e)
        {
            var btn = (Button)sender;
            if (btn.CommandParameter is Project project)
            {
                await Navigation.PushAsync(new AddExpensePage(project));
            }
        }

        private async void OnFavoriteClicked(object sender, EventArgs e)
        {
            var btn = (Button)sender;
            if (btn.CommandParameter is Project project)
            {
                bool isFav = Preferences.Get("Fav_" + project.project_id, false);
                Preferences.Set("Fav_" + project.project_id, !isFav);

                await DisplayAlert("Favorites", !isFav ? "Added to your list!" : "Removed!", "OK");
                await LoadData(); // Cập nhật lại UI
            }
        }

        private async void OnViewFavoritesClicked(object sender, EventArgs e)
        {
            if (_allProjects != null && _allProjects.Count > 0)
            {
                var favList = _allProjects.Where(p => Preferences.Get("Fav_" + p.project_id, false)).ToList();
                await Navigation.PushAsync(new FavoritePage(favList));
            }
            else
            {
                await DisplayAlert("Info", "No projects found.", "OK");
            }
        }

        private async void OnViewProjectClicked(object sender, EventArgs e)
        {
            var btn = (Button)sender;
            if (btn.CommandParameter is Project project)
            {
                await Navigation.PushAsync(new ProjectDetailPage(project));
            }
        }
    }
}