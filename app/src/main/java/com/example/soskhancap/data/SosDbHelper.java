package com.example.soskhancap.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.soskhancap.model.ContactItem;

import java.util.ArrayList;

public class SosDbHelper extends SQLiteOpenHelper {

    public static final int MAX_CONTACTS = 2;

    private static final String DB_NAME = "soskhancap.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_CONTACTS = "contacts";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_PHONE = "phone";
    private static final String COL_IS_PRIMARY = "is_primary";

    public SosDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createContactsSql = "CREATE TABLE " + TABLE_CONTACTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_PHONE + " TEXT NOT NULL, "
                + COL_IS_PRIMARY + " INTEGER NOT NULL DEFAULT 0"
                + ")";
        db.execSQL(createContactsSql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Sẽ bổ sung bảng sos_history bằng CREATE TABLE IF NOT EXISTS ở Giai đoạn 5 để không mất danh bạ cũ
    }

    public ArrayList<ContactItem> getAllContacts() {
        ArrayList<ContactItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        // Sắp xếp is_primary DESC để Người chính luôn đứng đầu danh sách
        try (Cursor c = db.query(
                TABLE_CONTACTS,
                null,
                null,
                null,
                null,
                null,
                COL_IS_PRIMARY + " DESC, " + COL_ID + " ASC"
        )) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow(COL_ID));
                String name = c.getString(c.getColumnIndexOrThrow(COL_NAME));
                String phone = c.getString(c.getColumnIndexOrThrow(COL_PHONE));
                boolean isPrimary = c.getInt(c.getColumnIndexOrThrow(COL_IS_PRIMARY)) == 1;
                list.add(new ContactItem(id, name, phone, isPrimary));
            }
        }
        return list;
    }

    public int getContactCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CONTACTS, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public boolean existsByPhone(String rawPhone) {
        String normalized = normalizePhone(rawPhone);
        if (normalized.isEmpty()) {
            return false;
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(
                TABLE_CONTACTS,
                new String[]{COL_ID},
                COL_PHONE + " = ?",
                new String[]{normalized},
                null,
                null,
                null
        )) {
            return c.moveToFirst();
        }
    }

    // Trả về id mới (> 0), -1 nếu đã đủ 2 người, hoặc -2 nếu trùng số điện thoại
    public long addContact(String name, String rawPhone) {
        String cleanPhone = normalizePhone(rawPhone);
        if (cleanPhone.isEmpty()) {
            return -3;
        }
        int currentCount = getContactCount();
        // Khóa giới hạn tối đa 2 người ngay tại tầng dữ liệu để đảm bảo đúng quy tắc nghiệp vụ
        if (currentCount >= MAX_CONTACTS) {
            return -1;
        }
        if (existsByPhone(cleanPhone)) {
            return -2;
        }

        String safeName = (name == null || name.trim().isEmpty()) ? cleanPhone : name.trim();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, safeName);
        values.put(COL_PHONE, cleanPhone);
        // Người đầu tiên thêm vào mặc định là Người chính để luôn có người nhận cuộc gọi SOS
        values.put(COL_IS_PRIMARY, currentCount == 0 ? 1 : 0);

        return getWritableDatabase().insert(TABLE_CONTACTS, null, values);
    }

    public void setPrimaryContact(int contactId) {
        SQLiteDatabase db = getWritableDatabase();
        // Dùng transaction để đảm bảo luôn có duy nhất 1 người chính, không bị trạng thái nửa chừng
        db.beginTransaction();
        try {
            ContentValues reset = new ContentValues();
            reset.put(COL_IS_PRIMARY, 0);
            db.update(TABLE_CONTACTS, reset, null, null);

            ContentValues promote = new ContentValues();
            promote.put(COL_IS_PRIMARY, 1);
            db.update(TABLE_CONTACTS, promote, COL_ID + " = ?", new String[]{String.valueOf(contactId)});

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void deleteContact(int contactId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_CONTACTS, COL_ID + " = ?", new String[]{String.valueOf(contactId)});

            // Nếu vừa xóa Người chính mà vẫn còn Người phụ thì tự đôn người còn lại lên làm Người chính
            ArrayList<ContactItem> remaining = getAllContacts();
            boolean hasPrimary = false;
            for (ContactItem item : remaining) {
                if (item.isPrimary()) {
                    hasPrimary = true;
                    break;
                }
            }
            if (!hasPrimary && !remaining.isEmpty()) {
                ContentValues promote = new ContentValues();
                promote.put(COL_IS_PRIMARY, 1);
                db.update(
                        TABLE_CONTACTS,
                        promote,
                        COL_ID + " = ?",
                        new String[]{String.valueOf(remaining.get(0).getId())}
                );
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // Chuẩn hóa số điện thoại (chỉ giữ dấu + đầu và chữ số) để tránh lưu trùng và gọi/gửi SMS chính xác
    public static String normalizePhone(String rawPhone) {
        if (rawPhone == null) {
            return "";
        }
        String trimmed = rawPhone.trim();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch == '+' && sb.length() == 0) {
                sb.append(ch);
            } else if (Character.isDigit(ch)) {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}
