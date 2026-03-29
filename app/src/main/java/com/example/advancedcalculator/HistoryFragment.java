package com.example.advancedcalculator;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private Button btnClear;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewHistory);
        btnClear = view.findViewById(R.id.btnClearHistory);

        // Налаштування RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HistoryAdapter();
        recyclerView.setAdapter(adapter);

        // Обробник кнопки "Очистити"
        btnClear.setOnClickListener(v -> clearHistory());

        return view;
    }

    // Завантажуємо дані кожного разу, коли екран стає видимим
    @Override
    public void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {
        // Робота з базою даних має бути у фоновому потоці
        new Thread(() -> {
            List<HistoryItem> history = AppDatabase.getInstance(getContext()).historyDao().getAllHistory();

            // Оновлення інтерфейсу (Адаптера) має бути в головному потоці (UI Thread)
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> adapter.setHistoryList(history));
            }
        }).start();
    }

    private void clearHistory() {
        new Thread(() -> {
            AppDatabase.getInstance(getContext()).historyDao().deleteAll();
            // Після видалення завантажуємо вже порожній список
            loadHistory();
        }).start();
    }
}