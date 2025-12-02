package com.example.hikeapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class StatisticsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView totalHikesText;
    private TextView totalDistanceText;
    private TextView averageLengthText;
    private TextView mostCommonDifficultyText;
    private TextView hikesBySeasonText;
    private TextView emptyStateText;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        initializeViews();
        loadStatistics();
        setupBackButton();
    }

    private void initializeViews() {
        totalHikesText = findViewById(R.id.totalHikesText);
        totalDistanceText = findViewById(R.id.totalDistanceText);
        averageLengthText = findViewById(R.id.averageLengthText);
        mostCommonDifficultyText = findViewById(R.id.mostCommonDifficultyText);
        hikesBySeasonText = findViewById(R.id.hikesBySeasonText);
        emptyStateText = findViewById(R.id.emptyStateText);
        backButton = findViewById(R.id.backButton);

        dbHelper = new DatabaseHelper(this);
    }

    private void loadStatistics() {
        List<Hike> allHikes = dbHelper.getAllHikesAsList();

        if (allHikes.isEmpty()) {
            showEmptyState();
            return;
        }

        // Hide empty state and show statistics
        emptyStateText.setVisibility(View.GONE);
        findViewById(R.id.statisticsContainer).setVisibility(View.VISIBLE);

        calculateAndDisplayStatistics(allHikes);
    }

    private void calculateAndDisplayStatistics(List<Hike> hikes) {
        // 1. Total Hikes
        int totalHikes = hikes.size();
        totalHikesText.setText(String.valueOf(totalHikes));

        // 2. Total Distance
        double totalDistance = 0;
        for (Hike hike : hikes) {
            totalDistance += hike.getLength();
        }
        totalDistanceText.setText(String.format("%.1f km", totalDistance));

        // 3. Average Length
        double averageLength = totalDistance / totalHikes;
        averageLengthText.setText(String.format("%.1f km", averageLength));

        // 4. Most Common Difficulty
        String mostCommonDifficulty = calculateMostCommonDifficulty(hikes);
        mostCommonDifficultyText.setText(mostCommonDifficulty);

        // 5. Hikes by Season
        Map<String, Integer> seasonCounts = calculateHikesBySeason(hikes);
        String seasonText = formatSeasonCounts(seasonCounts);
        hikesBySeasonText.setText(seasonText);
    }

    private String calculateMostCommonDifficulty(List<Hike> hikes) {
        Map<String, Integer> difficultyCounts = new HashMap<>();

        for (Hike hike : hikes) {
            String difficulty = hike.getDifficulty();
            difficultyCounts.put(difficulty, difficultyCounts.getOrDefault(difficulty, 0) + 1);
        }

        String mostCommon = "No data";
        int maxCount = 0;

        for (Map.Entry<String, Integer> entry : difficultyCounts.entrySet()) {
            if (entry.getValue() > maxCount) {
                mostCommon = entry.getKey();
                maxCount = entry.getValue();
            }
        }

        return mostCommon + " (" + maxCount + " hikes)";
    }

    private Map<String, Integer> calculateHikesBySeason(List<Hike> hikes) {
        Map<String, Integer> seasonCounts = new HashMap<>();
        seasonCounts.put("Spring", 0);
        seasonCounts.put("Summer", 0);
        seasonCounts.put("Fall", 0);
        seasonCounts.put("Winter", 0);

        for (Hike hike : hikes) {
            String season = getSeasonFromDate(hike.getDate());
            seasonCounts.put(season, seasonCounts.get(season) + 1);
        }

        return seasonCounts;
    }

    private String getSeasonFromDate(String date) {
        try {
            // Assuming date format is "DD/MM/YYYY"
            String[] parts = date.split("/");
            if (parts.length == 3) {
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);

                if (month >= 3 && month <= 5) return "Spring";
                else if (month >= 6 && month <= 8) return "Summer";
                else if (month >= 9 && month <= 11) return "Fall";
                else return "Winter";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Unknown";
    }

    private String formatSeasonCounts(Map<String, Integer> seasonCounts) {
        return String.format("Spring: %d   Summer: %d\nFall: %d   Winter: %d",
                seasonCounts.get("Spring"),
                seasonCounts.get("Summer"),
                seasonCounts.get("Fall"),
                seasonCounts.get("Winter"));
    }

    private void showEmptyState() {
        emptyStateText.setVisibility(View.VISIBLE);
        findViewById(R.id.statisticsContainer).setVisibility(View.GONE);
    }

    private void setupBackButton() {
        backButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh statistics when returning to this activity
        loadStatistics();
    }
}