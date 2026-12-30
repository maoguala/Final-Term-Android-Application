package com.example.yonho_soybean_menu;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DataBaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "yonho_soybean_user.db";
    private static final int DB_VERSION = 3;

    public static final String TABLE_NAME_01 = "usr_info";
    public static final String USER_ID = "id";
    public static final String USER_NAME = "usr_name";
    public static final String USER_PASSWORD = "usr_passwd";
    public static final String USER_ROLE = "usr_role";

    public static final String TABLE_ORDERS = "orders";
    public static final String ORDER_ID = "id";
    public static final String ORDER_TOTAL = "total_price";
    public static final String ORDER_TIME = "created_at";

    public static final String ORDER_CUSTOMER_NAME = "customer_name";
    public static final String TABLE_ORDER_ITEMS = "order_items";
    public static final String ITEM_ID = "id";
    public static final String ITEM_ORDER_ID = "order_id";
    public static final String ITEM_NAME = "item_name";
    public static final String ITEM_PRICE = "unit_price";
    public static final String ITEM_QTY = "quantity";
    public static final String ITEM_SUBTOTAL = "subtotal";

    private static final String CREATE_SQL = "CREATE TABLE " + TABLE_NAME_01 +
            " (" + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            USER_NAME + " TEXT NOT NULL UNIQUE, " + USER_PASSWORD + " TEXT NOT NULL, "
            + USER_ROLE + " TEXT NOT NULL" + ")";

    private static final String CREATE_ORDERS_SQL = "CREATE TABLE " + TABLE_ORDERS +
            " (" + ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            ORDER_CUSTOMER_NAME + " TEXT NOT NULL DEFAULT 'customer', " +
            ORDER_TOTAL + " INTEGER NOT NULL, " +
            ORDER_TIME + " TEXT NOT NULL)";

    private static final String CREATE_ORDER_ITEMS_SQL = "CREATE TABLE " + TABLE_ORDER_ITEMS +
            " (" + ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            ITEM_ORDER_ID + " INTEGER NOT NULL, " +
            ITEM_NAME + " TEXT NOT NULL, " +
            ITEM_PRICE + " INTEGER NOT NULL, " +
            ITEM_QTY + " INTEGER NOT NULL, " +
            ITEM_SUBTOTAL + " INTEGER NOT NULL, " +
            "FOREIGN KEY(" + ITEM_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + ORDER_ID + "))";

    public DataBaseHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_SQL);
        db.execSQL(CREATE_ORDERS_SQL);
        db.execSQL(CREATE_ORDER_ITEMS_SQL);
        crt_usr(db);
    }

    private void crt_usr(SQLiteDatabase db) {
        insert_usr(db, "staff", "STAFF", "staff");
        insert_usr(db, "customer", "123", "customer");
    }

    private void insert_usr(SQLiteDatabase db, String usr_name, String usr_passwd, String usr_role) {
        ContentValues cv = new ContentValues();
        cv.put(USER_NAME, usr_name);
        cv.put(USER_PASSWORD, usr_passwd);
        cv.put(USER_ROLE, usr_role);
        db.insertWithOnConflict(TABLE_NAME_01, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // if (oldVersion < 3) {
        //     db.execSQL("ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN " + ORDER_CUSTOMER_NAME + " TEXT NOT NULL DEFAULT 'customer'");
        // }
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME_01);
        onCreate(db);

    }

    public String input_authenticate(String usr_name, String usr_passwd) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] col = {USER_ROLE};
        String ask = USER_NAME + " = ? AND " + USER_PASSWORD + " = ? ";
        String[] sel_arg = {usr_name, usr_passwd};

        try (Cursor crs = db.query(TABLE_NAME_01, col, ask, sel_arg, null, null, null)) {
            if (crs.moveToFirst()) {
                return crs.getString(crs.getColumnIndexOrThrow(USER_ROLE));
            }
            return null;
        }
    }


    public static class OrderRecord {
        public final long id;
        public final String customerName;
        public final int totalPrice;
        public final String createdAt;

        public OrderRecord(long id, String customerName, int totalPrice, String createdAt) {
            this.id = id;
            this.customerName = customerName;
            this.totalPrice = totalPrice;
            this.createdAt = createdAt;
        }
    }

    public static class OrderItemRecord {
        public final String name;
        public final int unitPrice;
        public final int quantity;
        public final int subtotal;

        public OrderItemRecord(String name, int unitPrice, int quantity, int subtotal) {
            this.name = name;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
            this.subtotal = subtotal;
        }
    }

    public long insertOrder(String customerName, int totalPrice, List<MenuSpecRow> selectedItems) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            String now = new SimpleDateFormat("yyyy/MM/dd/HH:mm:ss", Locale.getDefault())
                    .format(new Date());
            String safeName = (customerName == null || customerName.trim().isEmpty())
                    ? "customer" : customerName.trim();

            ContentValues orderCv = new ContentValues();
            orderCv.put(ORDER_CUSTOMER_NAME, safeName);
            orderCv.put(ORDER_TOTAL, totalPrice);
            orderCv.put(ORDER_TIME, now);

            long orderId = db.insert(TABLE_ORDERS, null, orderCv);
            if (orderId == -1) {
                return -1;
            }

            for (MenuSpecRow item : selectedItems) {
                if (item.getType() == MenuSpecRow.TYPE_ITEM && item.getQuantity() > 0) {
                    int qty = item.getQuantity();
                    int price = item.getPrice();
                    ContentValues itemCv = new ContentValues();
                    itemCv.put(ITEM_ORDER_ID, orderId);
                    itemCv.put(ITEM_NAME, item.getName());
                    itemCv.put(ITEM_PRICE, price);
                    itemCv.put(ITEM_QTY, qty);
                    itemCv.put(ITEM_SUBTOTAL, price * qty);
                    if (db.insert(TABLE_ORDER_ITEMS, null, itemCv) == -1) {
                        return -1;
                    }
                }
            }

            db.setTransactionSuccessful();
            return orderId;
        } finally {
            db.endTransaction();
        }
    }

    public List<OrderItemRecord> getOrderItems(long orderId) {
        List<OrderItemRecord> result = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor c = db.query(
                TABLE_ORDER_ITEMS,
                new String[]{ITEM_NAME, ITEM_PRICE, ITEM_QTY, ITEM_SUBTOTAL},
                ITEM_ORDER_ID + " = ?",
                new String[]{String.valueOf(orderId)},
                null,
                null,
                ITEM_ID + " ASC"
        )) {
            while (c.moveToNext()) {
                result.add(new OrderItemRecord(
                        c.getString(c.getColumnIndexOrThrow(ITEM_NAME)),
                        c.getInt(c.getColumnIndexOrThrow(ITEM_PRICE)),
                        c.getInt(c.getColumnIndexOrThrow(ITEM_QTY)),
                        c.getInt(c.getColumnIndexOrThrow(ITEM_SUBTOTAL))
                ));
            }
        }
        return result;
    }

    public List<OrderRecord> getOrdersWithinDays(int days) {
        List<OrderRecord> result = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_YEAR, -days);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);

        String cutoffStr = new SimpleDateFormat("yyyy/MM/dd/HH:mm:ss", Locale.getDefault())
                .format(cal.getTime());

        String selection = ORDER_TIME + " >= ?";
        String[] selectionArgs = {cutoffStr};

        try (Cursor c = db.query(
                TABLE_ORDERS,
                new String[]{ORDER_ID, ORDER_CUSTOMER_NAME, ORDER_TOTAL, ORDER_TIME},
                selection,
                selectionArgs,
                null,
                null,
                ORDER_TIME + " DESC, " + ORDER_ID + " DESC"
        )) {
            while (c.moveToNext()) {
                result.add(new OrderRecord(
                        c.getLong(c.getColumnIndexOrThrow(ORDER_ID)),
                        c.getString(c.getColumnIndexOrThrow(ORDER_CUSTOMER_NAME)),
                        c.getInt(c.getColumnIndexOrThrow(ORDER_TOTAL)),
                        c.getString(c.getColumnIndexOrThrow(ORDER_TIME))
                ));
            }
        }
        return result;
    }

    public int renameOrderItem(String oldName, String newName, Integer unitPriceFilter) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ITEM_NAME, newName);

        String whereClause = ITEM_NAME + " = ?";
        String[] whereArgs;
        if (unitPriceFilter != null) {
            whereClause += " AND " + ITEM_PRICE + " = ?";
            whereArgs = new String[]{oldName, String.valueOf(unitPriceFilter)};
        } else {
            whereArgs = new String[]{oldName};
        }

        return db.update(TABLE_ORDER_ITEMS, cv, whereClause, whereArgs);
    }
}