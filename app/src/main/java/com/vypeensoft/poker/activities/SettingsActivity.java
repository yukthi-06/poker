package com.vypeensoft.poker.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.vypeensoft.poker.R;
import com.vypeensoft.poker.storage.SettingsManager;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        Switch switchMusic = findViewById(R.id.switchMusic);
        Switch switchSound = findViewById(R.id.switchSound);
        Spinner spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        Button btnSave = findViewById(R.id.btnSaveSettings);
        
        String[] difficulties = {"EASY", "MEDIUM", "HARD"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);
        
        SettingsManager.Settings settings = SettingsManager.getInstance().getSettings();
        
        switchMusic.setChecked(settings.music);
        switchSound.setChecked(settings.sound);
        
        int diffIndex = java.util.Arrays.asList(difficulties).indexOf(settings.difficulty);
        if (diffIndex >= 0) spinnerDifficulty.setSelection(diffIndex);
        
        btnSave.setOnClickListener(v -> {
            settings.music = switchMusic.isChecked();
            settings.sound = switchSound.isChecked();
            settings.difficulty = spinnerDifficulty.getSelectedItem().toString();
            SettingsManager.getInstance().save();
            Toast.makeText(this, "Settings Saved", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
