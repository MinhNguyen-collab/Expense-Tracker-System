using Microsoft.Extensions.DependencyInjection;

namespace ExpenseTrackerUserApp
{
    public partial class App : Application
    {
        public App()
        {
            InitializeComponent();
        }

        protected override Window CreateWindow(IActivationState? activationState)
        {
            // Cách này là chuẩn nhất khi bạn muốn dùng điều hướng đơn giản
            // Nó tự tạo thanh tiêu đề và nút Back cho bạn
            var mainPage = new NavigationPage(new MainPage());
            return new Window(mainPage);
        }
    }
}