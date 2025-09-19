package com.example.biubiuhealth.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.biubiuhealth.model.BMIData;
import com.example.biubiuhealth.model.User;

import java.util.ArrayList;

public class LocalStorage extends SQLiteOpenHelper {

    // 设置我们的数据应该保存在哪个数据库中
    private static final String DATABASE_NAME = "BiuBiuDatabase.db";

    // 设置数据库版本号
    private static final int DATABASE_VERSION = 2;

    // 构造方法，在创建的时候使用
    public LocalStorage(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // 创建表
    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d("LocalStorage", "Creating database tables...");

        // 创建用户表
        db.execSQL("CREATE TABLE UserData (" +
                "username TEXT PRIMARY KEY NOT NULL, " +
                "password TEXT NOT NULL, " +
                "height INTEGER NOT NULL)");
        Log.d("LocalStorage", "Created UserData table");

        // 创建BMI记录表
        db.execSQL("CREATE TABLE BMIData (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "weight DOUBLE, " +
                "time DATETIME DEFAULT CURRENT_TIMESTAMP)");
        Log.d("LocalStorage", "Created BMIData table");
    }

    // 升级表
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 在数据库升级的时候，先删除这两张表
        db.execSQL("DROP TABLE IF EXISTS BMIData");
        db.execSQL("DROP TABLE IF EXISTS UserData");
        // 重新创建新定义的表
        onCreate(db);
    }

    // 获取数据库中的用户信息
    public User getUserInfo() {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;

        try (Cursor cursor = db.rawQuery("SELECT * FROM UserData LIMIT 1", null)) {
            if (cursor.moveToFirst()) {
                user = new User();
                user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
                user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("password")));
                user.setHeight(cursor.getInt(cursor.getColumnIndexOrThrow("height")));
            }
        } catch (Exception e) {
            Log.e("LocalStorage", "Error retrieving user info", e);
        }

        return user;
    }

    // 获取用户在数据库中的BMI数据
    public ArrayList<BMIData> getBMIInfo() {
        ArrayList<BMIData> bmiData = new ArrayList<>();
        SQLiteDatabase readdb = this.getReadableDatabase();

        try {
            Cursor cursor = readdb.rawQuery("SELECT * FROM BMIData ORDER BY time DESC", null);

            if (cursor.moveToFirst()) {
                do {
                    BMIData data = new BMIData();
                    data.setWeight(cursor.getDouble(cursor.getColumnIndexOrThrow("weight")));
                    data.setTime(cursor.getString(cursor.getColumnIndexOrThrow("time")));
                    bmiData.add(data);
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception e) {
            Log.e("LocalStorage", "Error getting BMI history: " + e.getMessage());
        } finally {
            readdb.close();
        }

        return bmiData;
    }

    // 保存用户信息到数据库
    public void saveUserInfo(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("username", user.getUsername());
            values.put("password", user.getPassword());
            values.put("height", user.getHeight());

            int result = db.update("UserData", values, "username = ?", new String[]{user.getUsername()});

            if (result == 0) {
                db.insert("UserData", null, values);
            }
        } catch (Exception e) {
            Log.e("LocalStorage", "Error saving user info", e);
        }
    }

    // 保存BMI数据
    public void saveBMIData(BMIData bmiData) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("weight", bmiData.getWeight());
            // 使用 SQLite 的 datetime 函数获取当前时间
            db.execSQL("INSERT INTO BMIData (weight, time) VALUES (?, datetime('now', 'localtime'))", new Object[]{bmiData.getWeight()});

        } catch (Exception e) {
            Log.e("LocalStorage", "Error saving BMI data: " + e.getMessage());
        } finally {
            db.close();
        }
    }

    // 获取最新的BMI记录
    public BMIData getLatestBMI() {
        SQLiteDatabase db = this.getReadableDatabase();
        BMIData bmiData = null;

        try {
            Cursor cursor = db.rawQuery(
                    "SELECT * FROM BMIData ORDER BY time DESC LIMIT 1",
                    null
            );

            if (cursor.moveToFirst()) {
                bmiData = new BMIData();
                bmiData.setWeight(cursor.getDouble(cursor.getColumnIndexOrThrow("weight")));
                bmiData.setTime(cursor.getString(cursor.getColumnIndexOrThrow("time")));
            }
            cursor.close();
        } catch (Exception e) {
            Log.e("LocalStorage", "Error getting latest BMI: " + e.getMessage());
        } finally {
            db.close();
        }

        return bmiData;
    }

    // 获取BMI记录次数
    public int getBMICount() {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;

        try {
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM BMIData", null);
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        } catch (Exception e) {
            Log.e("LocalStorage", "Error getting BMI count: " + e.getMessage());
        } finally {
            db.close();
        }

        return count;
    }

    // 更新用户名
    public void updateUsername(String oldUsername, User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("username", user.getUsername());
            values.put("password", user.getPassword());
            values.put("height", user.getHeight());

            // 使用旧用户名作为条件更新数据
            db.update("UserData", values, "username = ?", new String[]{oldUsername});
        } catch (Exception e) {
            Log.e("LocalStorage", "Error updating username", e);
        } finally {
            db.close();
        }
    }
}