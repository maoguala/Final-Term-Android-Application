## Branch: `create-db-customer-staff-home`

### What's New & Changed
- **Database Setup (`DataBaseHelper.java`)**: Created a local SQLite database helper class to handle user account storage and role authentication.
- **Role-Based Home Screens**:
  - Added `CustomerHomeActivity.java` and its layout `activity_customer_home.xml` as the skeleton for the customer home screen.
  - Added `StaffHomeActivity.java` and its layout `activity_staff_home.xml` as the skeleton for the staff home screen.
- **Login & Navigation Integration (`MainActivity.java` & `activity_main.xml`)**: Connected SQLite authentication to route users to their respective home screens via `Intent` while passing username credentials.
- **Activity Registration (`AndroidManifest.xml`)**: Declared `CustomerHomeActivity` and `StaffHomeActivity` with `exported="false"` for internal navigation.

### Current Progress
- Completed the login UI, SQLite credential verification, and basic role-based screen routing for both customer and staff accounts.
