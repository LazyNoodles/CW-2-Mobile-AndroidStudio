package com.example.hikeapplication;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class ConfirmationActivity extends AppCompatActivity {

    private TextView confirmationDetailsText;
    private Button editButton;
    private Button confirmButton;

    // Keys for passing data between activities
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
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_confirmation);

        confirmationDetailsText = findViewById(R.id.confirmationDetailsText);
        editButton = findViewById(R.id.editButton);
        confirmButton = findViewById(R.id.confirmButton);

        // Get data from intent
        Intent intent = getIntent();
        displayHikeDetails(intent);

        // Set up button listeners
        editButton.setOnClickListener(v -> goBackToEdit());
        confirmButton.setOnClickListener(v -> saveHikeAndFinish());
    }
    private void displayHikeDetails(Intent intent) {
        String name = intent.getStringExtra(EXTRA_HIKE_NAME);
        String location = intent.getStringExtra(EXTRA_LOCATION);
        String date = intent.getStringExtra(EXTRA_DATE);
        String parking = intent.getStringExtra(EXTRA_PARKING);
        String length = intent.getStringExtra(EXTRA_LENGTH);
        String difficulty = intent.getStringExtra(EXTRA_DIFFICULTY);
        String description = intent.getStringExtra(EXTRA_DESCRIPTION);
        String weather = intent.getStringExtra(EXTRA_WEATHER);
        String hikers = intent.getStringExtra(EXTRA_HIKERS);

        String details =
                "Name: " + name + "\n\n" +
                        "Location: " + location + "\n\n" +
                        "Date: " + date + "\n\n" +
                        "Parking Available: " + parking + "\n\n" +
                        "Length: " + length + " km\n\n" +
                        "Difficulty: " + difficulty + "\n\n" +
                        "Weather Conditions: " + weather + "\n\n" +
                        "Number of Hikers: " + (hikers.isEmpty() ? "Not specified" : hikers) + "\n\n" +
                        "Description: " + (description.isEmpty() ? "No description provided" : description);

        confirmationDetailsText.setText(details);
    }

    private void goBackToEdit() {
        // Just finish this activity to go back to MainActivity
        finish();
    }

    private void saveHikeAndFinish() {
        // Get data from intent
        Intent intent = getIntent();
        String name = intent.getStringExtra(EXTRA_HIKE_NAME);
        String location = intent.getStringExtra(EXTRA_LOCATION);
        String date = intent.getStringExtra(EXTRA_DATE);
        String parking = intent.getStringExtra(EXTRA_PARKING);
        String lengthStr = intent.getStringExtra(EXTRA_LENGTH);
        String difficulty = intent.getStringExtra(EXTRA_DIFFICULTY);
        String description = intent.getStringExtra(EXTRA_DESCRIPTION);
        String weather = intent.getStringExtra(EXTRA_WEATHER);
        String hikers = intent.getStringExtra(EXTRA_HIKERS);

        // Save to database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        double length = Double.parseDouble(lengthStr);

        long result = dbHelper.insertHike(name, location, date, parking, length,
                difficulty, description, weather, hikers);

        if (result != -1) {
            // Success
            setResult(RESULT_OK);
            finish();
        } else {
            // Error
            Toast.makeText(this, "Failed to save hike. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}

