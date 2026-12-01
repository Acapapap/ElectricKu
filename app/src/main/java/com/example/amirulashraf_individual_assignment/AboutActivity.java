package com.example.amirulashraf_individual_assignment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    TextView tvGithub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about);

        tvGithub = findViewById(R.id.tvGithub);

        tvGithub.setOnClickListener(v -> {
            String githuburl = "https://github.com/Acapapap/ElectricKu";

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(githuburl));
            startActivity(intent);
        });
    }
}