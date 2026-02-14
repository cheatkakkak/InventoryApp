package com.example.inventoryapp.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.example.inventoryapp.R;
import com.example.inventoryapp.model.Transaction;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private static final String TAG = "TransactionAdapter";
    private final Context context;
    private final List<Transaction> transactionList;
    private OnTransactionDeleteListener deleteListener;
    private OnTransactionEditListener editListener;

    public interface OnTransactionDeleteListener {
        void onTransactionDeleted(Transaction transaction);
    }

    public interface OnTransactionEditListener {
        void onTransactionEdited(Transaction transaction);
    }

    public TransactionAdapter(Context context, List<Transaction> transactionList, OnTransactionDeleteListener deleteListener, OnTransactionEditListener editListener) {
        this.context = context;
        this.transactionList = new ArrayList<>(transactionList);
        this.deleteListener = deleteListener;
        this.editListener = editListener;
    }

    public void updateList(List<Transaction> newList) {
        TransactionDiffCallback diffCallback = new TransactionDiffCallback(this.transactionList, newList);
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(diffCallback);
        this.transactionList.clear();
        this.transactionList.addAll(newList);
        diffResult.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);

        holder.tvProductName.setText(transaction.getProductName());
        holder.tvType.setText(transaction.getType().toUpperCase());
        holder.tvQuantity.setText(String.valueOf(transaction.getQuantity()));

        if ("in".equalsIgnoreCase(transaction.getType())) {
            holder.tvType.setTextColor(ContextCompat.getColor(context, R.color.success));
        } else {
            holder.tvType.setTextColor(ContextCompat.getColor(context, R.color.warning));
        }

        String dateStr = transaction.getDate();
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                Date date = inputFormat.parse(dateStr);
                if (date != null) {
                    holder.tvDate.setText(outputFormat.format(date));
                } else {
                    holder.tvDate.setText(dateStr);
                }
            } catch (ParseException e) {
                Log.e(TAG, "Error parsing date: " + dateStr, e);
                holder.tvDate.setText(dateStr);
            }
        } else {
            holder.tvDate.setText("");
        }

        if (transaction.getNotes() != null && !transaction.getNotes().isEmpty()) {
            holder.tvNotes.setText(transaction.getNotes());
            holder.tvNotes.setVisibility(View.VISIBLE);
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        holder.ivDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onTransactionDeleted(transaction);
            }
        });

        holder.ivEdit.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onTransactionEdited(transaction);
            }
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvType, tvQuantity, tvDate, tvNotes;
        ImageView ivDelete, ivEdit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvType = itemView.findViewById(R.id.tvType);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            ivEdit = itemView.findViewById(R.id.ivEdit);
        }
    }

    private static class TransactionDiffCallback extends DiffUtil.Callback {
        private final List<Transaction> oldList;
        private final List<Transaction> newList;

        public TransactionDiffCallback(List<Transaction> oldList, List<Transaction> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() {
            return oldList.size();
        }

        @Override
        public int getNewListSize() {
            return newList.size();
        }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            return oldList.get(oldItemPosition).getId() == newList.get(newItemPosition).getId();
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            return oldList.get(oldItemPosition).equals(newList.get(newItemPosition));
        }
    }
}
