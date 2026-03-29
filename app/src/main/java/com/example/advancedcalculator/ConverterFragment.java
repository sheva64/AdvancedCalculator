package com.example.advancedcalculator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ConverterFragment extends Fragment {

    private Spinner spinnerCategory, spinnerFromUnit, spinnerToUnit;
    private EditText etInputValue;
    private TextView tvResultValue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_converter, container, false);

        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        spinnerFromUnit = view.findViewById(R.id.spinnerFromUnit);
        spinnerToUnit = view.findViewById(R.id.spinnerToUnit);
        etInputValue = view.findViewById(R.id.etInputValue);
        tvResultValue = view.findViewById(R.id.tvResultValue);

        setupListeners();
        return view;
    }

    private void setupListeners() {
        // Коли змінюється категорія (Довжина <-> Вага)
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUnitSpinners(position);
                calculateResult();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Слухачі для спінерів одиниць (щоб перераховувати при зміні)
        AdapterView.OnItemSelectedListener unitChangeListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                calculateResult();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        spinnerFromUnit.setOnItemSelectedListener(unitChangeListener);
        spinnerToUnit.setOnItemSelectedListener(unitChangeListener);

        // Слухач вводу тексту (автоматичний підрахунок)
        etInputValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateResult();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // Оновлює списки одиниць залежно від обраної категорії
    private void updateUnitSpinners(int categoryPosition) {
        int arrayId = (categoryPosition == 0) ? R.array.length_units : R.array.weight_units;

        // Замінили requireContext() на getContext() для надійності
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                arrayId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerFromUnit.setAdapter(adapter);
        spinnerToUnit.setAdapter(adapter);
    }

    // Головна логіка підрахунку
    private void calculateResult() {
        String inputStr = etInputValue.getText().toString();
        if (inputStr.isEmpty() || inputStr.equals(".")) {
            tvResultValue.setText("0");
            return;
        }

        double inputValue;
        try {
            inputValue = Double.parseDouble(inputStr);
        } catch (NumberFormatException e) {
            tvResultValue.setText("0");
            return;
        }

        int category = spinnerCategory.getSelectedItemPosition();
        int fromUnit = spinnerFromUnit.getSelectedItemPosition();
        int toUnit = spinnerToUnit.getSelectedItemPosition();

        // Захист від того, якщо спінери ще не встигли завантажити дані
        if (fromUnit == AdapterView.INVALID_POSITION || toUnit == AdapterView.INVALID_POSITION) {
            return;
        }

        double result = 0.0;

        if (category == 0) {
            // ДОВЖИНА (Базова одиниця - Метр)
            double[] toMeters = {0.001, 0.01, 1.0, 1000.0};
            double valueInMeters = inputValue * toMeters[fromUnit];
            result = valueInMeters / toMeters[toUnit];
        } else {
            // ВАГА (Базова одиниця - Кілограм)
            double[] toKilograms = {0.001, 1.0, 1000.0};
            double valueInKilos = inputValue * toKilograms[fromUnit];
            result = valueInKilos / toKilograms[toUnit];
        }

        if (result == (long) result) {
            tvResultValue.setText(String.format("%d", (long) result));
        } else {
            tvResultValue.setText(String.format("%s", result).replaceAll("0*$", "").replaceAll("\\.$", ""));
        }
    }
}