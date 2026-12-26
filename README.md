# Yonho Soybean Menu

A dual-role Android breakfast ordering application built with Java and local SQLite, supporting **customer self-service ordering & checkout** and **staff dashboard revenue tracking & order inspection**.

---

## Features

### 1. Authentication & Role Routing (`MainActivity`)
* Routes users to the corresponding dashboard based on login credentials (`EXTRA_USERNAME`, `EXTRA_ROLE`):
  * **Customer (`customer`)**: Navigates to `CustomerHomeActivity` for menu browsing and ordering.
  * **Staff (`staff`)**: Navigates to `StaffHomeActivity` for order history and revenue overview.

### 2. Customer Menu & Cart Management (`CustomerHomeActivity`)
* **Categorized Grid Menu**: Uses `RecyclerView` with a 3-column `GridLayoutManager` (category headers span all 3 columns) across five categories: Hot Drinks, Iced Drinks, Steamed Buns, Egg Pancakes, and Snacks.
* **Real-Time Quantity & Cart Feedback**:
  * Supports per-item `+1` / `-1` quantity adjustments.
  * Dynamic cart button tint: blue (`#1E88E5`) when empty, switching to green (`#2E7D32`) once items are added.
* **Automatic Post-Checkout Reset**: Clears all item quantities and resets the cart button back to blue via `EXTRA_RESET_CART` when returning from the confirmation screen.

### 3. Checkout & Confirmation (`CustomerBillingActivity` & `ThanksBillingActivity`)
* Aggregates selected items, unit prices, quantities, and total amount.
* Supports returning to the menu (preserving current cart state) or confirming submission (persisting `orders` and `order_items` inside an atomic SQLite transaction).
* Displays the generated order ID and total price upon completion, with a one-tap return to the customer home screen.

### 4. Staff Dashboard (`StaffHomeActivity`)
* **Time-Range Filtering**: Single-selection `ChipGroup` to filter orders within **3 Days**, **7 Days**, or **30 Days**.
* **Revenue Aggregation**: Automatically sums and displays total revenue and order count for the selected period.
* **Reverse-Chronological List**: Displays orders from newest to oldest in the format `YYYY/MM/DD/HH:mm:ss  username  total元`.
* **Order Detail Modal**: Tapping any order row opens an `AlertDialog` showing the customer username, timestamp, itemized breakdown (name, quantity, subtotal), and total amount.

---

## Database Schema (SQLite `DB_VERSION = 3`)

### `orders`
| Column | Type | Description |
| :--- | :--- | :--- |
| `id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique order ID |
| `customer_name` | `TEXT NOT NULL` | Customer account username (defaults to `'customer'`) |
| `total_price` | `INTEGER NOT NULL` | Total order amount |
| `created_at` | `TEXT NOT NULL` | Order timestamp (`yyyy/MM/dd/HH:mm:ss`) |

### `order_items`
| Column | Type | Description |
| :--- | :--- | :--- |
| `id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Line-item ID |
| `order_id` | `INTEGER NOT NULL` | Foreign key referencing `orders.id` |
| `item_name` | `TEXT NOT NULL` | Menu item name |
| `unit_price` | `INTEGER NOT NULL` | Price per unit |
| `quantity` | `INTEGER NOT NULL` | Ordered quantity |
| `subtotal` | `INTEGER NOT NULL` | Line subtotal (`unit_price * quantity`) |

---

## Project Structure

```text
app/src/main/
├── java/com/example/yonho_soybean_menu/
│   ├── MainActivity.java              # Login & role-based navigation
│   ├── CustomerHomeActivity.java      # Customer menu grid & cart state
│   ├── MenuAdapter.java               # RecyclerView adapter for menu items/headers
│   ├── MenuSpecRow.java               # Data model for categories and dishes
│   ├── CustomerBillingActivity.java   # Order summary & database insertion
│   ├── ThanksBillingActivity.java     # Post-checkout confirmation screen
│   ├── StaffHomeActivity.java         # Staff filtering, revenue sum & detail dialog
│   └── DataBaseHelper.java            # SQLite schema, transactions & queries
└── res/layout/
    ├── activity_main.xml
    ├── activity_customer_home.xml
    ├── item_menu_header.xml
    ├── item_menu_dish.xml
    ├── customer_billing_page.xml
    ├── thanks_billing_page.xml
    └── activity_staff_home.xml
```
