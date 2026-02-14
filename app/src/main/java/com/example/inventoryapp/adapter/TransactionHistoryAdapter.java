package com.example.inventoryapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.inventoryapp.R;
import com.example.inventoryapp.model.Transaction;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TransactionHistoryAdapter extends ListAdapter<Transaction, TransactionHistoryAdapter.ViewHolder> {

    private final Context context;

    public TransactionHistoryAdapter(Context context) {
        super(new TransactionDiffCallback());
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = getItem(position);

        holder.tvProductName.setText(transaction.getProductName());

        // Set transaction type with color
        String type = transaction.getType().toUpperCase();
        holder.tvType.setText(type);

        if ("IN".equals(type)) {
            holder.tvType.setTextColor(ContextCompat.getColor(context, R.color.success));
            holder.tvQuantity.setText(context.getString(R.string.quantity_in, transaction.getQuantity()));
            holder.tvQuantity.setTextColor(ContextCompat.getColor(context, R.color.success));
        } else {
            holder.tvType.setTextColor(ContextCompat.getColor(context, R.color.warning));
            holder.tvQuantity.setText(context.getString(R.string.quantity_out, transaction.getQuantity()));
            holder.tvQuantity.setTextColor(ContextCompat.getColor(context, R.color.warning));
        }

        // Format date
        if (transaction.getDate() != null) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
                Date date = inputFormat.parse(transaction.getDate());
                if (date != null) {
                    holder.tvDate.setText(outputFormat.format(date));
                }
            } catch (Exception e) {
                holder.tvDate.setText(transaction.getDate());
            }
        } else {
            holder.tvDate.setText("");
        }

        // Set notes if available
        if (transaction.getNotes() != null && !transaction.getNotes().isEmpty()) {
            holder.tvNotes.setText(transaction.getNotes());
            holder.tvNotes.setVisibility(View.VISIBLE);
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvType, tvQuantity, tvDate, tvNotes;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvType = itemView.findViewById(R.id.tvType);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvNotes = itemView.findViewById(R.id.tvNotes);
        }
    }

    private static class TransactionDiffCallback extends DiffUtil.ItemCallback<Transaction> {
        @Override
        public boolean areItemsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
            return oldItem.equals(newItem);
        }
    }
}
