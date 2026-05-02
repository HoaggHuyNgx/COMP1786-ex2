package com.huy.expensetracker

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "expense_tracker.db"
        private const val DATABASE_VERSION = 6
        private const val TABLE_EXPENSES = "expenses"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_AMOUNT = "amount"
        private const val COLUMN_DATE = "date"
        private const val COLUMN_CATEGORY = "category"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_EXPENSES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_AMOUNT REAL NOT NULL,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Development-friendly upgrade strategy: reset the local test database so the
        // app can recover cleanly when the schema changes during coursework development.
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXPENSES")
        onCreate(db)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Development/testing safeguard: prevent startup crashes if an older build is
        // installed over a newer database version. This resets local test data.
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXPENSES")
        onCreate(db)
    }

    fun insertExpense(expense: Expense): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, expense.name)
            put(COLUMN_AMOUNT, expense.amount)
            put(COLUMN_DATE, expense.date)
            put(COLUMN_CATEGORY, expense.category)
        }
        return db.insert(TABLE_EXPENSES, null, values)
    }

    fun getAllExpenses(): MutableList<Expense> {
        val expenses = mutableListOf<Expense>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT $COLUMN_ID, $COLUMN_NAME, $COLUMN_AMOUNT, $COLUMN_DATE, $COLUMN_CATEGORY FROM $TABLE_EXPENSES ORDER BY $COLUMN_ID DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                expenses.add(
                    Expense(
                        id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COLUMN_NAME)),
                        amount = it.getDouble(it.getColumnIndexOrThrow(COLUMN_AMOUNT)),
                        date = it.getString(it.getColumnIndexOrThrow(COLUMN_DATE)),
                        category = it.getString(it.getColumnIndexOrThrow(COLUMN_CATEGORY))
                    )
                )
            }
        }
        return expenses
    }

    fun updateExpense(expense: Expense): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, expense.name)
            put(COLUMN_AMOUNT, expense.amount)
            put(COLUMN_DATE, expense.date)
            put(COLUMN_CATEGORY, expense.category)
        }
        return db.update(TABLE_EXPENSES, values, "$COLUMN_ID = ?", arrayOf(expense.id.toString()))
    }

    fun deleteExpense(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_EXPENSES, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun clearAllExpenses(): Int {
        val db = writableDatabase
        return db.delete(TABLE_EXPENSES, null, null)
    }
}
