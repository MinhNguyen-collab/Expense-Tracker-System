using Firebase.Database;
using Firebase.Database.Query;
using System;
using Microsoft.Maui.Controls;

namespace ExpenseTrackerUserApp
{
    public partial class AddExpensePage : ContentPage
    {
        FirebaseClient client = new FirebaseClient("https://projectexpensetracker-29f1e-default-rtdb.asia-southeast1.firebasedatabase.app/");
        string _projectId;

        public AddExpensePage(Project project)
        {
            InitializeComponent();
            _projectId = project.project_id;
            lblProjectName.Text = "Project: " + project.name;
        }

        private async void OnSaveClicked(object sender, EventArgs e)
        {
            if (string.IsNullOrWhiteSpace(entExpenseId.Text))
            {
                await DisplayAlert("Error", "Please enter Expense ID", "OK");
                entExpenseId.Focus();
                return;
            }

            if (string.IsNullOrWhiteSpace(entAmount.Text))
            {
                await DisplayAlert("Error", "Please enter Amount", "OK");
                entAmount.Focus();
                return;
            }

            if (pckCurrency.SelectedItem == null)
            {
                await DisplayAlert("Error", "Please select Currency", "OK");
                pckCurrency.Focus();
                return;
            }

            if (pckType.SelectedItem == null)
            {
                await DisplayAlert("Error", "Please select Expense Type", "OK");
                pckType.Focus();
                return;
            }

            if (pckPayment.SelectedItem == null)
            {
                await DisplayAlert("Error", "Please select Payment Method", "OK");
                pckPayment.Focus();
                return;
            }

            if (string.IsNullOrWhiteSpace(entClaimant.Text))
            {
                await DisplayAlert("Error", "Please enter Requester Name", "OK");
                entClaimant.Focus();
                return;
            }

            if (pckStatus.SelectedItem == null)
            {
                await DisplayAlert("Error", "Please select Status", "OK");
                pckStatus.Focus();
                return;
            }

            try
            {
                var dateObj = dtpDate.GetValue(DatePicker.DateProperty);
                DateTime finalDate = (DateTime)dateObj;
                string formattedDate = finalDate.ToString("dd/MM/yyyy");

                var newExpense = new
                {
                    expense_id = entExpenseId.Text.Trim(),
                    amount = entAmount.Text.Trim(),
                    currency = pckCurrency.SelectedItem.ToString(),
                    type = pckType.SelectedItem.ToString(),
                    payment_method = pckPayment.SelectedItem.ToString(),
                    status = pckStatus.SelectedItem.ToString(),
                    requester = entClaimant.Text.Trim(),
                    date = formattedDate,
                    added_by = "User App"
                };

                await client.Child("Expenses").Child(_projectId).PostAsync(newExpense);
                await DisplayAlert("Success", "All fields validated and expense saved!", "OK");
                await Navigation.PopAsync();
            }
            catch (Exception ex)
            {
                await DisplayAlert("Error", "Failed to save: " + ex.Message, "OK");
            }
        }
    }
}