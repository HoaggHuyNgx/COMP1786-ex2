package com.huy.expensetracker

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var adapter: ExpenseAdapter
    private var selectedExpenseId: Long = -1L

    private lateinit var editTextName: EditText
    private lateinit var editTextAmount: EditText
    private lateinit var editTextDate: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var buttonAddUpdate: Button
    private lateinit var buttonClear: Button

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        isLenient = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        databaseHelper = DatabaseHelper(this)

        editTextName = findViewById(R.id.editTextExpenseName)
        editTextAmount = findViewById(R.id.editTextAmount)
        editTextDate = findViewById(R.id.editTextDate)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        buttonAddUpdate = findViewById(R.id.buttonAddUpdateExpense)
        buttonClear = findViewById(R.id.buttonClearForm)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewExpenses)

        val categoryAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.expense_categories,
            android.R.layout.simple_spinner_item
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinnerCategory.adapter = categoryAdapter

        adapter = ExpenseAdapter(
            mutableListOf(),
            onItemClick = { expense ->
                selectedExpenseId = expense.id
                editTextName.setText(expense.name)
                editTextAmount.setText(expense.amount.toString())
                editTextDate.setText(expense.date)
                spinnerCategory.setSelection(getCategoryPosition(expense.category))
                buttonAddUpdate.setText(R.string.update_expense)
                Toast.makeText(this, R.string.edit_mode_enabled, Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { expense ->
                deleteExpense(expense.id)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        buttonAddUpdate.setOnClickListener { addOrUpdateExpense() }
        buttonClear.setOnClickListener { clearForm() }

        loadExpenses()
    }

    override fun onDestroy() {
        databaseHelper.close()
        super.onDestroy()
    }

    private fun loadExpenses() {
        val expenses = databaseHelper.getAllExpenses()
        adapter.updateExpenses(expenses)
    }

    private fun addOrUpdateExpense() {
        if (!validateInput()) return

        val name = editTextName.text.toString().trim()
        val amount = editTextAmount.text.toString().trim().toDouble()
        val date = editTextDate.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()
        val expense = Expense(
            id = if (selectedExpenseId == -1L) 0 else selectedExpenseId,
            name = name,
            amount = amount,
            date = date,
            category = category
        )

        if (selectedExpenseId == -1L) {
            val result = databaseHelper.insertExpense(expense)
            if (result != -1L) {
                Toast.makeText(this, R.string.expense_added, Toast.LENGTH_SHORT).show()
            }
        } else {
            databaseHelper.updateExpense(expense)
            Toast.makeText(this, R.string.expense_updated, Toast.LENGTH_SHORT).show()
        }

        loadExpenses()
        clearForm()
    }

    private fun deleteExpense(id: Long) {
        databaseHelper.deleteExpense(id)
        if (selectedExpenseId == id) {
            clearForm()
        }
        loadExpenses()
        Toast.makeText(this, R.string.expense_deleted, Toast.LENGTH_SHORT).show()
    }

    private fun clearForm() {
        editTextName.text?.clear()
        editTextAmount.text?.clear()
        editTextDate.text?.clear()
        spinnerCategory.setSelection(0)
        editTextName.error = null
        editTextAmount.error = null
        editTextDate.error = null
        selectedExpenseId = -1L
        buttonAddUpdate.setText(R.string.add_expense)
    }

    private fun validateInput(): Boolean {
        var isValid = true
        val name = editTextName.text.toString().trim()
        val amountText = editTextAmount.text.toString().trim()
        val dateText = editTextDate.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()

        if (name.isEmpty()) {
            editTextName.error = getString(R.string.error_name_required)
            isValid = false
        } else {
            editTextName.error = null
        }

        if (amountText.isEmpty()) {
            editTextAmount.error = getString(R.string.error_amount_required)
            isValid = false
        } else {
            val amount = amountText.toDoubleOrNull()
            if (amount == null) {
                editTextAmount.error = getString(R.string.error_amount_numeric)
                isValid = false
            } else if (amount <= 0) {
                editTextAmount.error = getString(R.string.error_amount_positive)
                isValid = false
            } else {
                editTextAmount.error = null
            }
        }

        if (dateText.isEmpty()) {
            editTextDate.error = getString(R.string.error_date_required)
            isValid = false
        } else if (!isValidDate(dateText)) {
            editTextDate.error = getString(R.string.error_date_format)
            isValid = false
        } else {
            editTextDate.error = null
        }

        if (spinnerCategory.selectedItemPosition == 0 || category == getString(R.string.select_category)) {
            Toast.makeText(this, R.string.error_category_required, Toast.LENGTH_SHORT).show()
            isValid = false
        }

        return isValid
    }

    private fun isValidDate(date: String): Boolean {
        return try {
            dateFormat.parse(date)
            true
        } catch (e: ParseException) {
            false
        }
    }

    private fun getCategoryPosition(category: String): Int {
        val categories = resources.getStringArray(R.array.expense_categories)
        return categories.indexOf(category).takeIf { it >= 0 } ?: 0
    }
}
