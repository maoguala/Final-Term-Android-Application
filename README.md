# Yonho Soybean Menu

**Version:** `v3.0.1`  
**Platform:** Android (`com.example.yonho_soybean_menu`)  
**Stack:** Java, XML, Android SDK, SQLite

---

## Overview

Yonho Soybean Menu is an offline-first Android ordering and sales-reporting application built for a traditional breakfast shop. It separates customer ordering and staff reporting into dedicated flows so customers can browse items, customize specs, and submit orders while staff can review order histories and revenue totals across rolling time windows.

---

## Core Features

### 1. Role Entry (`MainActivity`)
- Provides navigation between the customer ordering flow and the staff management flow.

### 2. Customer Ordering & Checkout (`CustomerHomeActivity`, `CustomerBillingActivity`, `ThanksBillingActivity`)
- Renders menu items with `RecyclerView` and `MenuAdapter`.
- Supports per-item quantity adjustments and specification selection (`MenuSpecRow`).
- Calculates totals, persists orders and line items to SQLite, and navigates to the confirmation screen.

### 3. Staff Revenue & Order Lookup (`StaffHomeActivity`)
- **Rolling Range Filters:** Switches between 3-day, 7-day, and 30-day windows via chips.
- **Totals & Counts:** Aggregates revenue and order counts for valid orders in the active window.
- **Order Detail Dialog:** Opens an `AlertDialog` showing order ID (`#ID`), customer name, timestamp, itemized quantities/subtotals, and total amount.

### 4. Local Database (`DataBaseHelper`)
- Extends `SQLiteOpenHelper` to manage order headers, line items, and date-range queries.

---

## Changelog

### `v3.0.1` (Latest)
- **Strict Date Filtering (`StaffHomeActivity`):** Added `filterValidOrders()` to enforce both lower and upper date bounds (`startDate <= orderDate <= nowDate`), preventing future-dated records from skewing rolling totals after clock changes while preserving valid cross-month orders.
- **Safer Timestamp Parsing:** Updated `parseOrderDate()` to use `SimpleDateFormat` (`yyyy/MM/dd/HH:mm:ss`) with `setLenient(false)` and null/malformed input guards.
- **UI & Dialog Fixes:** Restored Traditional Chinese range labels, summary copy, currency suffixes, and order detail fields, and removed a duplicate `AlertDialog.setTitle()` override so order IDs stay visible.

### `v3.0.0`
- Normalized the date-range cutoff time to `00:00:00` to reduce boundary mismatches.

### `v2.0`
- Added order IDs to the staff order list and finalized the initial layout.

### `v1.0`
- Initialized the project structure and end-to-end SQLite ordering flow.

---

## Project Structure

```text
app/src/main/
├── java/com/example/yonho_soybean_menu/
│   ├── MainActivity.java
│   ├── CustomerHomeActivity.java
│   ├── CustomerBillingActivity.java
│   ├── ThanksBillingActivity.java
│   ├── StaffHomeActivity.java
│   ├── DataBaseHelper.java
│   ├── MenuAdapter.java
│   └── MenuSpecRow.java
└── res/
    ├── layout/
    ├── drawable/
    └── values/
