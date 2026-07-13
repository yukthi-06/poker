package com.vypeensoft.poker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.vypeensoft.poker.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnNewGame = findViewById(R.id.btnNewGame);
        Button btnSettings = findViewById(R.id.btnSettings);
        Button btnStatistics = findViewById(R.id.btnStatistics);
        Button btnExit = findViewById(R.id.btnExit);

        btnNewGame.setOnClickListener(v -> {
            if (checkPermissions()) {
                startActivity(new Intent(MainActivity.this, GameActivity.class));
            }
        });

        btnSettings.setOnClickListener(v -> {
            if (checkPermissions()) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });

        btnStatistics.setOnClickListener(v -> {
            if (checkPermissions()) {
                startActivity(new Intent(MainActivity.this, StatisticsActivity.class));
            }
        });

        btnExit.setOnClickListener(v -> finish());
    }

    private boolean checkPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Toast.makeText(this, "Please grant All Files Access in settings to save game data.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                startActivity(intent);
                return false;
            }
        }
        return true;
    }
}
