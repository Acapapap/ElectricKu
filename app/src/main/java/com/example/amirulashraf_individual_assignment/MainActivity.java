package com.example.amirulashraf_individual_assignment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI Components
    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebate;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;
    private LinearLayout layoutResults;
    private Button btnCalculate;

    // Calculation values (will be used for SQLite later)
    private String selectedMonth;
    private int electricityUnits;
    private int rebatePercentage;
    private double totalCharges;
    private double finalCost;
    private DatabaseHelper databaseHelper;
    private Button btnSave;
    private boolean isCalculated = false;
    private Button btnHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        layoutResults = findViewById(R.id.layoutResults);
        btnCalculate = findViewById(R.id.btnCalculate);
        databaseHelper = new DatabaseHelper(this);
        btnHistory = findViewById(R.id.btnHistory);

        // Setup month dropdown
        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Setup rebate slider
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        tvRebate.setText(progress + "%");
                        rebatePercentage = progress;

                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());
        btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> saveBill());
    }

    private void calculateBill() {

        // Validate electricity usage
        String unitsInput = etUnits.getText().toString().trim();

        if (unitsInput.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        // Get selected month
        selectedMonth = spinnerMonth.getSelectedItem().toString();

        electricityUnits = units;

        // Get rebate percentage
        rebatePercentage = seekBarRebate.getProgress();

        // Calculate total electricity charges
        totalCharges = calculateTotalCharges(units);

        // Calculate final cost after rebate
        finalCost = totalCharges -
                (totalCharges * rebatePercentage / 100.0);

        // Display results
        tvTotalCharges.setText(
                String.format(Locale.US, "RM %.2f", totalCharges)
        );

        tvFinalCost.setText(
                String.format(Locale.US, "RM %.2f", finalCost)
        );

        // Show result card
        layoutResults.setVisibility(View.VISIBLE);
        isCalculated = true;

        Toast.makeText(
                this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Electricity block tariff calculation
    private double calculateTotalCharges(int units) {

        double charges = 0;

        if (units <= 200) {

            charges = units * 0.218;

        } else if (units <= 300) {

            charges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return charges;
    }

    private void saveBill() {

        if (!isCalculated) {
            Toast.makeText(this,
                    "Please calculate your bill first!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean inserted = databaseHelper.insertBill(
                selectedMonth,
                electricityUnits,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (inserted) {

            Toast.makeText(this,
                    "Electricity bill saved successfully!",
                    Toast.LENGTH_SHORT).show();

        } else {

            Toast.makeText(this,
                    "Failed to save electricity bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }
}