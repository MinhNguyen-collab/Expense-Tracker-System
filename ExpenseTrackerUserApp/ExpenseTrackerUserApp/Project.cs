namespace ExpenseTrackerUserApp
{
    public class Project
    {
        public string project_id { get; set; } = "";
        public string name { get; set; } = "";
        public string manager { get; set; } = "";
        public string status { get; set; } = "";
        public string budget { get; set; } = "";
        // Phải có dấu gạch dưới để khớp với ảnh Firebase bạn gửi
        public string start_date { get; set; } = "";
        public string end_date { get; set; } = "";
        public string description { get; set; } = "";
        public string department { get; set; } = "";
        public string special_notes { get; set; } = "";

        public Color FavoriteColor => Preferences.Get("Fav_" + project_id, false) ? Colors.Red : Colors.Orange;
    }

    public class ExpenseItem
    {
        public string expense_id { get; set; } // Required
        public string amount { get; set; }
        public string currency { get; set; }  // Required
        public string date { get; set; }
        public string type { get; set; }
        public string payment_method { get; set; }
        public string status { get; set; }
        public string requester { get; set; }
        public string added_by { get; set; }
    }
}