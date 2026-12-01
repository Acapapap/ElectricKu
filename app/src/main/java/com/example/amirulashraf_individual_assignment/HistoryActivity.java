package com.example.amirulashraf_individual_assignment;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView tvEmpty;
    private Button btnBack;

    private DatabaseHelper databaseHelper;
    private BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);

        databaseHelper = new DatabaseHelper(this);

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Load saved bills
        loadBills();

        // Click a bill to open its details
        listViewBills.setOnItemClickListener((parent, view,
                                              position, id) -> {

            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailActivity.class);

            intent.putExtra("BILL_ID", (int) id);

            startActivity(intent);
        });
    }

    private void loadBills() {

        Cursor cursor = databaseHelper.getAllBills();

        adapter = new BillAdapter(this, cursor);

        listViewBills.setAdapter(adapter);

        if (cursor.getCount() == 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadBills();
        }
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) {
            adapter.changeCursor(null);
        }

        super.onDestroy();
    }
}
