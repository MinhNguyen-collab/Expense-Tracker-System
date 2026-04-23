using System.Collections.Generic;
using Microsoft.Maui.Controls;

namespace ExpenseTrackerUserApp
{
    public partial class FavoritePage : ContentPage
    {
        // Constructor nhận danh sách từ trang trước truyền qua
        public FavoritePage(List<Project> favList)
        {
            InitializeComponent();

            // Đổ dữ liệu vào CollectionView để hiển thị
            FavoriteList.ItemsSource = favList;
        }
    }
}