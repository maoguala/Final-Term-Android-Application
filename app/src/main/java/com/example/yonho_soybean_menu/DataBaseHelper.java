package com.example.yonho_soybean_menu;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DataBaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "yonho_soybean_user.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_NAME_01 = "usr_info";
    public static final String USER_ID = "id";
    public static final String USER_NAME = "usr_name";
    public static final String USER_PASSWORD = "usr_passwd";
    public static final String USER_ROLE = "usr_role";

    private static final String CREATE_SQL = "CREATE TABLE " + TABLE_NAME_01 +
            " (" + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            USER_NAME + " TEXT NOT NULL UNIQUE, " + USER_PASSWORD + " TEXT NOT NULL, "
            + USER_ROLE + " TEXT NOT NULL" + ")";

    public DataBaseHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
            db.execSQL(CREATE_SQL);
            crt_usr(db);
    }

    private void crt_usr(SQLiteDatabase db){
        insert_usr(db, "staff", "STAFF", "staff");
        insert_usr(db, "customer", "123", "customer");
    }

    private void insert_usr(SQLiteDatabase db, String usr_name, String usr_passwd, String usr_role){
        ContentValues cv = new ContentValues();
        cv.put(USER_NAME, usr_name);
        cv.put(USER_PASSWORD, usr_passwd);
        cv.put(USER_ROLE, usr_role);
        db.insertWithOnConflict(TABLE_NAME_01, null, cv, SQLiteDatabase.CONFLICT_IGNORE);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME_01);
        onCreate(db);
    }

    public String input_authenticate(String usr_name, String usr_passwd){
        SQLiteDatabase db = this.getReadableDatabase();
        String[] col = {USER_ROLE};
        String ask = USER_NAME + " = ? AND " + USER_PASSWORD + " = ? ";
        String[] sel_arg = { usr_name, usr_passwd };

        try(Cursor crs = db.query(TABLE_NAME_01, col, ask, sel_arg, null, null, null)){
            if(crs.moveToFirst()){
                return crs.getString(crs.getColumnIndexOrThrow(USER_ROLE));
            }
            return null;
        }
    }


}
