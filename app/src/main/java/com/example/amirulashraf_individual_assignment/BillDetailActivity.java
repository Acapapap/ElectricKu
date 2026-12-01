package com.example.amirulashraf_individual_assignment;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class BillDetailActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekRebate;
    private TextView tvRebate, tvTotal, tvFinal;

    private DatabaseHelper databaseHelper;
    private int billId;

    private final String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        databaseHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerMonth = findViewById(R.id.spinnerDetailMonth);
        etUnits = findViewById(R.id.etDetailUnits);
        seekRebate = findViewById(R.id.seekDetailRebate);
        tvRebate = findViewById(R.id.tvDetailRebate);
        tvTotal = findViewById(R.id.tvDetailTotal);
        tvFinal = findViewById(R.id.tvDetailFinal);

        Button btnUpdate = findViewById(R.id.btnUpdateBill);
        Button btnDelete = findViewById(R.id.btnDeleteBill);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        seekRebate.setMax(5);

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        tvRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                }
        );

        loadBill();

        btnUpdate.setOnClickListener(v -> updateBill());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBill() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month"));

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units"));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate"));

                double total = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("total_charges"));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost"));

                spinnerMonth.setSelection(
                        java.util.Arrays.asList(months).indexOf(month));

                etUnits.setText(String.valueOf(units));
                seekRebate.setProgress(rebate);

                tvRebate.setText(rebate + "%");
                tvTotal.setText(String.format("RM %.2f", total));
                tvFinal.setText(String.format("RM %.2f", finalCost));
            }

            cursor.close();
        }
    }

    private double calculateCharges(int units) {

        double total = 0;

        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = 200 * 0.218 + (units - 200) * 0.334;
        } else if (units <= 600) {
            total = 200 * 0.218 + 100 * 0.334
                    + (units - 300) * 0.516;
        } else {
            total = 200 * 0.218 + 100 * 0.334
                    + 300 * 0.516 + (units - 600) * 0.546;
        }

        return total;
    }

    private void updateBill() {

        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid electricity usage");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000");
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = seekRebate.getProgress();

        double total = calculateCharges(units);
        double finalCost = total - (total * rebate / 100.0);

        boolean updated = databaseHelper.updateBill(
                billId, month, units, total, rebate, finalCost
        );

        if (updated) {
            Toast.makeText(this, "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed!",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {

        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = databaseHelper.deleteBill(billId);

                    if (deleted) {
                        Toast.makeText(this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this,
                                "Delete failed!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}