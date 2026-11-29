package com.hirusha.solemate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.hirusha.solemate.model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "solemate.db";
    private static final int DB_VERSION = 1;

    // ── Table: cart_items ────────────────────────────────────────────────────
    public static final String TABLE_CART = "cart_items";
    public static final String COL_ID = "id";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_PRODUCT_ID = "product_id";
    public static final String COL_PRODUCT_NAME = "product_name";
    public static final String COL_BRAND = "brand";
    public static final String COL_THUMBNAIL_URL = "thumbnail_url";
    public static final String COL_UNIT_PRICE = "unit_price";
    public static final String COL_QUANTITY = "quantity";
    public static final String COL_SELECTED_SIZE = "selected_size";
    public static final String COL_SELECTED_COLOR = "selected_color";
    public static final String COL_SELLER_ID = "seller_id";
    public static final String COL_STORE_NAME = "store_name";

    private static final String CREATE_CART_TABLE =
            "CREATE TABLE " + TABLE_CART + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_USER_ID + " TEXT NOT NULL, " +
                    COL_PRODUCT_ID + " TEXT NOT NULL, " +
                    COL_PRODUCT_NAME + " TEXT NOT NULL, " +
                    COL_BRAND + " TEXT, " +
                    COL_THUMBNAIL_URL + " TEXT, " +
                    COL_UNIT_PRICE + " REAL NOT NULL, " +
                    COL_QUANTITY + " INTEGER NOT NULL DEFAULT 1, " +
                    COL_SELECTED_SIZE + " TEXT, " +
                    COL_SELECTED_COLOR + " TEXT, " +
                    COL_SELLER_ID + " TEXT, " +
                    COL_STORE_NAME + " TEXT" +
                    ");";

    // ── Singleton ────────────────────────────────────────────────────────────
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_CART_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        onCreate(db);
    }

    // ── Cart Operations ──────────────────────────────────────────────────────

    /**
     * Insert a new cart item. Returns row id, or -1 on failure.
     */
    public long addCartItem(CartItem item) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = toContentValues(item);
        return db.insert(TABLE_CART, null, cv);
    }

    /**
     * Update quantity of an existing cart item by its SQLite id.
     */
    public int updateCartItemQuantity(long id, int newQuantity) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_QUANTITY, newQuantity);
        return db.update(TABLE_CART, cv, COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    /**
     * Delete a single cart item by its SQLite id.
     */
    public int deleteCartItem(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_CART, COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    /**
     * Clear all cart items for a specific user.
     */
    public void clearCart(String userId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CART, COL_USER_ID + "=?", new String[]{userId});
    }

    /**
     * Retrieve all cart items for a user.
     */
    public List<CartItem> getCartItems(String userId) {
        List<CartItem> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_CART, null,
                COL_USER_ID + "=?", new String[]{userId},
                null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                items.add(cursorToCartItem(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return items;
    }

    /**
     * Check if product + size + color combo already exists in cart for user.
     */
    public CartItem getCartItemByProductAndVariant(String userId, String productId,
                                                   String size, String color) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_CART, null,
                COL_USER_ID + "=? AND " + COL_PRODUCT_ID + "=? AND " +
                        COL_SELECTED_SIZE + "=? AND " + COL_SELECTED_COLOR + "=?",
                new String[]{userId, productId, size, color},
                null, null, null);
        CartItem item = null;
        if (cursor != null && cursor.moveToFirst()) {
            item = cursorToCartItem(cursor);
            cursor.close();
        }
        return item;
    }

    /**
     * Total item count in cart for a user.
     */
    public int getCartItemCount(String userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COL_QUANTITY + ") FROM " + TABLE_CART +
                        " WHERE " + COL_USER_ID + "=?",
                new String[]{userId});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    /**
     * Total price of all cart items for a user.
     */
    public double getCartTotal(String userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COL_UNIT_PRICE + " * " + COL_QUANTITY + ") FROM " +
                        TABLE_CART + " WHERE " + COL_USER_ID + "=?",
                new String[]{userId});
        double total = 0.0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getDouble(0);
            cursor.close();
        }
        return total;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private ContentValues toContentValues(CartItem item) {
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_ID, item.getUserId());
        cv.put(COL_PRODUCT_ID, item.getProductId());
        cv.put(COL_PRODUCT_NAME, item.getProductName());
        cv.put(COL_BRAND, item.getBrand());
        cv.put(COL_THUMBNAIL_URL, item.getThumbnailUrl());
        cv.put(COL_UNIT_PRICE, item.getUnitPrice());
        cv.put(COL_QUANTITY, item.getQuantity());
        cv.put(COL_SELECTED_SIZE, item.getSelectedSize());
        cv.put(COL_SELECTED_COLOR, item.getSelectedColor());
        cv.put(COL_SELLER_ID, item.getSellerId());
        cv.put(COL_STORE_NAME, item.getStoreName());
        return cv;
    }

    private CartItem cursorToCartItem(Cursor cursor) {
        CartItem item = new CartItem();
        item.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
        item.setUserId(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ID)));
        item.setProductId(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_ID)));
        item.setProductName(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME)));
        item.setBrand(cursor.getString(cursor.getColumnIndexOrThrow(COL_BRAND)));
        item.setThumbnailUrl(cursor.getString(cursor.getColumnIndexOrThrow(COL_THUMBNAIL_URL)));
        item.setUnitPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_UNIT_PRICE)));
        item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_QUANTITY)));
        item.setSelectedSize(cursor.getString(cursor.getColumnIndexOrThrow(COL_SELECTED_SIZE)));
        item.setSelectedColor(cursor.getString(cursor.getColumnIndexOrThrow(COL_SELECTED_COLOR)));
        item.setSellerId(cursor.getString(cursor.getColumnIndexOrThrow(COL_SELLER_ID)));
        item.setStoreName(cursor.getString(cursor.getColumnIndexOrThrow(COL_STORE_NAME)));
        return item;
    }
}