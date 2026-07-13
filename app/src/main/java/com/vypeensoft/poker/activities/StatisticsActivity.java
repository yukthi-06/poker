package com.vypeensoft.poker.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.vypeensoft.poker.R;
import com.vypeensoft.poker.storage.StatisticsManager;

public class StatisticsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        
        TextView tvStats = findViewById(R.id.tvStats);
        
        StatisticsManager.Statistics stats = StatisticsManager.getInstance().getStats();
        
        StringBuilder sb = new StringBuilder();
        sb.append("Games Played: ").append(stats.gamesPlayed).append("\n");
        sb.append("Games Won: ").append(stats.gamesWon).append("\n");
        sb.append("Games Lost: ").append(stats.gamesLost).append("\n");
        sb.append("Chips Won: ").append(stats.totalChipsWon).append("\n");
        sb.append("Chips Lost: ").append(stats.totalChipsLost).append("\n");
        sb.append("Biggest Pot Won: ").append(stats.biggestPot).append("\n");
        sb.append("Longest Win Streak: ").append(stats.longestWinningStreak).append("\n");
        
        tvStats.setText(sb.toString());
    }
}
