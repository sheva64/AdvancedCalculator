package com.example.advancedcalculator;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<HistoryItem> historyList = new ArrayList<>();

    // Оновлення списку даних
    public void setHistoryList(List<HistoryItem> list) {
        this.historyList = list;
        notifyDataSetChanged(); // Кажемо списку перемалюватися
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryItem currentItem = historyList.get(position);
        holder.tvExpression.setText(currentItem.expression);
        holder.tvResult.setText("= " + currentItem.result);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    // Клас, який тримає посилання на текстові поля одного елемента
    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvExpression;
        TextView tvResult;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExpression = itemView.findViewById(R.id.tvItemExpression);
            tvResult = itemView.findViewById(R.id.tvItemResult);
        }
    }
}