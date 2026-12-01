package com.example.amirulashraf_individual_assignment;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private Button btnCalculate;
    private Button btnAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnCalculate = findViewById(R.id.btnHomeCalculate);
        btnAbout = findViewById(R.id.btnHomeAbout);

        // Open Calculator
        btnCalculate.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    MainActivity.class
            );

            startActivity(intent);
        });

        // Open About Me
        btnAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }
}
