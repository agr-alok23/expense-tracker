package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.data.AppDatabase;
import com.example.myapplication.data.Transaction;
import com.example.myapplication.data.TransactionDao;
import com.example.myapplication.databinding.ActivityMainBinding;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private TransactionDao transactionDao;
    private TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Handle Status Bar Padding properly
        ViewCompat.setOnApplyWindowInsetsListener(binding.appBar, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        transactionDao = AppDatabase.Companion.getDatabase(this).transactionDao();
        
        setupRecyclerView();

        binding.fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
            startActivity(intent);
        });

        binding.btnSettings.setOnClickListener(v -> showThemeDialog());

        observeData();
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter();
        binding.rvRecentTransactions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecentTransactions.setAdapter(adapter);

        // Click to Edit
        adapter.setOnItemClickListener(transaction -> {
            // Future: Implement edit screen
            // For now, let's show a delete confirmation
            new AlertDialog.Builder(this)
                .setTitle("Transaction Options")
                .setMessage("Description: " + transaction.getDescription())
                .setPositiveButton("Delete", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        transactionDao.deleteSync(transaction);
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
        });

        // Swipe to Delete
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Transaction transaction = adapter.getTransactionAt(position);
                if (transaction != null) {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        transactionDao.deleteSync(transaction);
                    });
                }
            }
        }).attachToRecyclerView(binding.rvRecentTransactions);
    }

    private void observeData() {
        transactionDao.getAllTransactions().observe(this, transactions -> {
            adapter.setTransactions(transactions);
            updateBalance(transactions);
        });

        transactionDao.getIncomeByTimeRange(0).observe(this, income -> {
            String value = income != null ? String.format(Locale.getDefault(), "$%.2f", income) : "$0.00";
            binding.tvIncome.setText(value);
        });

        transactionDao.getExpenseByTimeRange(0).observe(this, expense -> {
            String value = expense != null ? String.format(Locale.getDefault(), "$%.2f", expense) : "$0.00";
            binding.tvExpense.setText(value);
        });
    }

    private void updateBalance(List<Transaction> transactions) {
        double income = 0;
        double expense = 0;
        for (Transaction t : transactions) {
            if ("INCOME".equals(t.getType())) {
                income += t.getAmount();
            } else {
                expense += t.getAmount();
            }
        }
        double balance = income - expense;
        binding.tvTotalBalance.setText(String.format(Locale.getDefault(), "$%.2f", balance));
    }

    private void showThemeDialog() {
        String[] options = {"Light Mode", "Dark Mode", "System Default", "Clear All Data"};
        int checkedItem = 2; // Default to System

        new AlertDialog.Builder(this)
                .setTitle("Spendly Preferences")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                            break;
                        case 1:
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                            break;
                        case 2:
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                            break;
                        case 3:
                            confirmClearAll();
                            break;
                    }
                })
                .show();
    }

    private void confirmClearAll() {
        new AlertDialog.Builder(this)
            .setTitle("Clear All Data")
            .setMessage("Are you sure? This will delete all your income and expenses.")
            .setPositiveButton("Yes, Clear", (dialog, which) -> {
                Executors.newSingleThreadExecutor().execute(() -> {
                    transactionDao.deleteAllSync();
                });
            })
            .setNegativeButton("No", null)
            .show();
    }
}
