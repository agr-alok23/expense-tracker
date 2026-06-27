package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.data.Transaction;
import com.example.myapplication.databinding.ItemTransactionBinding;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<Transaction> transactions = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Transaction transaction);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    public Transaction getTransactionAt(int position) {
        if (position >= 0 && position < transactions.size()) {
            return transactions.get(position);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding binding = ItemTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);
        holder.binding.tvDescription.setText(transaction.getDescription());
        holder.binding.tvDate.setText(dateFormat.format(new Date(transaction.getTimestamp())));
        holder.binding.tvCategory.setText(transaction.getCategory());
        
        String amountStr = String.format(Locale.getDefault(), "$%.2f", transaction.getAmount());
        if ("INCOME".equals(transaction.getType())) {
            holder.binding.tvAmount.setText("+" + amountStr);
            holder.binding.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.income));
            holder.binding.iconContainer.getBackground().setTint(ContextCompat.getColor(holder.itemView.getContext(), R.color.income_light));
            holder.binding.ivCategoryIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.income));
        } else {
            holder.binding.tvAmount.setText("-" + amountStr);
            holder.binding.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.expense));
            holder.binding.iconContainer.getBackground().setTint(ContextCompat.getColor(holder.itemView.getContext(), R.color.expense_light));
            holder.binding.ivCategoryIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.expense));
        }

        int iconRes = android.R.drawable.ic_menu_help;
        switch (transaction.getCategory()) {
            case "Food": iconRes = android.R.drawable.ic_menu_today; break;
            case "Travel": iconRes = android.R.drawable.ic_menu_directions; break;
            case "Merchant": iconRes = android.R.drawable.ic_menu_myplaces; break;
            case "Bills": iconRes = android.R.drawable.ic_menu_agenda; break;
        }
        holder.binding.ivCategoryIcon.setImageResource(iconRes);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(transaction);
            }
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemTransactionBinding binding;

        public ViewHolder(ItemTransactionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
