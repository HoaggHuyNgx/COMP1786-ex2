package com.huy.expensetracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class ExpenseAdapter(
    private var expenses: MutableList<Expense>,
    private val onItemClick: (Expense) -> Unit,
    private val onDeleteClick: (Expense) -> Unit
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textName: TextView = itemView.findViewById(R.id.textExpenseName)
        val textAmount: TextView = itemView.findViewById(R.id.textExpenseAmount)
        val textDate: TextView = itemView.findViewById(R.id.textExpenseDate)
        val textCategory: TextView = itemView.findViewById(R.id.textExpenseCategory)
        val buttonDelete: Button = itemView.findViewById(R.id.buttonDeleteExpense)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenses[position]
        holder.textName.text = expense.name
        holder.textAmount.text = String.format(Locale.getDefault(), "%.2f", expense.amount)
        holder.textDate.text = expense.date
        holder.textCategory.text = expense.category

        holder.itemView.setOnClickListener { onItemClick(expense) }
        holder.buttonDelete.setOnClickListener { onDeleteClick(expense) }
    }

    override fun getItemCount(): Int = expenses.size

    fun updateExpenses(newExpenses: MutableList<Expense>) {
        expenses = newExpenses
        notifyDataSetChanged()
    }
}
