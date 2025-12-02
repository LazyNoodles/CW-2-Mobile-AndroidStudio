package com.example.hikeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Toast;

public class HikeDetailsActivity extends AppCompatActivity {

    private TextView hikeNameHeader;
    private TextView nameText;
    private TextView locationText;
    private TextView dateText;
    private TextView lengthText;
    private TextView difficultyText;
    private TextView parkingText;
    private TextView weatherText;
    private TextView hikersText;
    private TextView descriptionText;
    private Button backButton;
    private Button editButton;
    private Button deleteButton;
    private Button addObservationButton;
    private int currentHikeId;

    // Keys for passing data
    public static final String EXTRA_HIKE_ID = "hike_id";
    public static final String EXTRA_HIKE_NAME = "hike_name";
    public static final String EXTRA_LOCATION = "location";
    public static final String EXTRA_DATE = "date";
    public static final String EXTRA_PARKING = "parking";
    public static final String EXTRA_LENGTH = "length";
    public static final String EXTRA_DIFFICULTY = "difficulty";
    public static final String EXTRA_DESCRIPTION = "description";
    public static final String EXTRA_WEATHER = "weather";
    public static final String EXTRA_HIKERS = "hikers";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_details);

        initializeViews();
        displayHikeDetails();
        setupBackButton();
        setupButtons();
    }

    private void initializeViews() {
        hikeNameHeader = findViewById(R.id.hikeNameHeader);
        nameText = findViewById(R.id.nameText);
        locationText = findViewById(R.id.locationText);
        dateText = findViewById(R.id.dateText);
        lengthText = findViewById(R.id.lengthText);
        difficultyText = findViewById(R.id.difficultyText);
        parkingText = findViewById(R.id.parkingText);
        weatherText = findViewById(R.id.weatherText);
        hikersText = findViewById(R.id.hikersText);
        descriptionText = findViewById(R.id.descriptionText);
        backButton = findViewById(R.id.backButton);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);
        addObservationButton = findViewById(R.id.addObservationButton);
    }

    private void displayHikeDetails() {
        Intent intent = getIntent();

        currentHikeId = intent.getIntExtra(EXTRA_HIKE_ID, -1);
        String name = intent.getStringExtra(EXTRA_HIKE_NAME);
        String location = intent.getStringExtra(EXTRA_LOCATION);
        String date = intent.getStringExtra(EXTRA_DATE);
        String parking = intent.getStringExtra(EXTRA_PARKING);
        String length = intent.getStringExtra(EXTRA_LENGTH);
        String difficulty = intent.getStringExtra(EXTRA_DIFFICULTY);
        String description = intent.getStringExtra(EXTRA_DESCRIPTION);
        String weather = intent.getStringExtra(EXTRA_WEATHER);
        String hikers = intent.getStringExtra(EXTRA_HIKERS);

        // Set the data to views
        hikeNameHeader.setText(name);
        nameText.setText(name);
        locationText.setText(location);
        dateText.setText(date);
        lengthText.setText(length + " km");
        difficultyText.setText(difficulty);
        parkingText.setText(parking);
        weatherText.setText(weather);

        // Handle optional fields
        if (hikers != null && !hikers.isEmpty()) {
            hikersText.setText(hikers + " hikers");
        } else {
            hikersText.setText("Not specified");
        }

        if (description != null && !description.isEmpty()) {
            descriptionText.setText(description);
        } else {
            descriptionText.setText("No description provided");
        }
    }

    private void setupBackButton() {
        backButton.setOnClickListener(v -> finish());
    }

    private void setupButtons() {
        editButton.setOnClickListener(v -> editHike());
        deleteButton.setOnClickListener(v -> deleteHike());
        addObservationButton.setOnClickListener(v -> addObservation());
    }

    private void editHike() {
        Intent intent = new Intent(HikeDetailsActivity.this, MainActivity.class);
        intent.putExtra("EDIT_MODE", true);
        intent.putExtra("HIKE_ID", currentHikeId);
        startActivity(intent);
        finish(); // Close details screen
    }

    private void deleteHike() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Hike")
                .setMessage("Are you sure you want to delete this hike? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    DatabaseHelper dbHelper = new DatabaseHelper(this);
                    boolean success = dbHelper.deleteHike(currentHikeId);

                    if (success) {
                        Toast.makeText(this, "Hike deleted successfully", Toast.LENGTH_SHORT).show();
                        finish(); // Close details screen
                    } else {
                        Toast.makeText(this, "Failed to delete hike", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addObservation() {
        Intent intent = new Intent(HikeDetailsActivity.this, ObservationsListActivity.class);
        intent.putExtra("HIKE_ID", currentHikeId);
        intent.putExtra("HIKE_NAME", nameText.getText().toString());
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Optional: Add nice transition
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }
}
