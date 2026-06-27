package com.example.myapplication

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Transaction
import com.example.myapplication.databinding.ActivityAddTransactionBinding
import kotlinx.coroutines.launch

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTransactionBinding
    private val categories = arrayOf("Food", "Travel", "Merchant", "Bills", "Other")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.getRoot())

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupCategorySpinner()

        val transactionDao = AppDatabase.getDatabase(this).transactionDao()

        binding.btnSave.setOnClickListener {
            val description = binding.etDescription.text.toString()
            val amountStr = binding.etAmount.text.toString()
            val category = binding.spinnerCategory.selectedItem.toString()
            
            // In MaterialButtonToggleGroup, the checked button is determined by ID
            val type = if (binding.toggleGroup.checkedButtonId == R.id.btn_income_toggle) "INCOME" else "EXPENSE"

            if (description.isNotEmpty() && amountStr.isNotEmpty()) {
                val amount = amountStr.toDouble()
                lifecycleScope.launch {
                    transactionDao.insert(
                        Transaction(
                            description = description,
                            amount = amount,
                            type = type,
                            category = category
                        )
                    )
                    finish()
                }
            }
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }
}
