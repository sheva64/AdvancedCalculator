package com.example.advancedcalculator;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import androidx.gridlayout.widget.GridLayout;

public class CalculatorFragment extends Fragment implements View.OnClickListener {

    private TextView tvExpression;
    private TextView tvResult;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calculator, container, false);

        tvExpression = view.findViewById(R.id.tvExpression);
        tvResult = view.findViewById(R.id.tvResult);

        // Масив усіх ID кнопок для швидкого призначення слухача (щоб не писати 20 разів setOnClickListener)
        int[] buttonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide, R.id.btnOpenBracket, R.id.btnCloseBracket,
                R.id.btnDot, R.id.btnAC, R.id.btnBackspace, R.id.btnEquals
        };

        for (int id : buttonIds) {
            view.findViewById(id).setOnClickListener(this);
        }

        return view;
    }

    @Override
    public void onClick(View v) {
        Button button = (Button) v;
        String buttonText = button.getText().toString();
        String currentExpression = tvExpression.getText().toString();

        if (buttonText.equals("AC")) {
            // Очистити все
            tvExpression.setText("");
            tvResult.setText("0");
        } else if (buttonText.equals("⌫")) {
            // Видалити останній символ
            if (!currentExpression.isEmpty()) {
                tvExpression.setText(currentExpression.substring(0, currentExpression.length() - 1));
            }
        } else if (buttonText.equals("=")) {
            // Обчислити результат
            try {
                Expression expression = new ExpressionBuilder(currentExpression).build();
                double result = expression.evaluate();

                String finalResultStr;
                // Якщо результат ціле число, прибираємо .0 (наприклад 4.0 -> 4)
                if (result == (long) result) {
                    finalResultStr = String.valueOf((long) result);
                } else {
                    finalResultStr = String.valueOf(result);
                }

                tvResult.setText(finalResultStr);

                // --- ЗБЕРЕЖЕННЯ В БАЗУ ---
                saveToHistory(currentExpression, finalResultStr);

            } catch (Exception e) {
                tvResult.setText("Помилка");
            }
        } else {
            // Додати цифру або знак до виразу
            tvExpression.append(buttonText);
        }
    }
    // Метод для збереження історії у фоновому потоці
    private void saveToHistory(String expression, String result) {
        HistoryItem item = new HistoryItem();
        item.expression = expression;
        item.result = result;
        item.timestamp = System.currentTimeMillis();

        // Запускаємо збереження в окремому потоці
        new Thread(new Runnable() {
            @Override
            public void run() {
                AppDatabase.getInstance(getContext()).historyDao().insert(item);
            }
        }).start();
    }
}