package com.example.hikeapplication;

import android.os.Bundle;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Spinner;
import android.widget.RadioGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import android.app.DatePickerDialog;

public class MainActivity extends AppCompatActivity {

    private boolean isEditMode = false;
    private int currentHikeId = -1;
    private EditText hikeNameEditText;
    private EditText locationEditText;
    private EditText dateEditText;
    private RadioGroup parkingRadioGroup;
    private EditText lengthEditText;
    private Spinner difficultySpinner;
    private EditText descriptionEditText;
    private Spinner weatherSpinner;
    private EditText hikersEditText;
    private Button saveButton;
    private Button viewHikesButton;
    private Calendar calendar;
    private SimpleDateFormat dateFormatter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize date formatter and calendar
        dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        calendar = Calendar.getInstance();

        // Initialize views
        hikeNameEditText = findViewById(R.id.hikeNameEditText);
        locationEditText = findViewById(R.id.locationEditText);
        dateEditText = findViewById(R.id.dateEditText);
        parkingRadioGroup = findViewById(R.id.parkingRadioGroup);
        lengthEditText = findViewById(R.id.lengthEditText);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        weatherSpinner = findViewById(R.id.weatherSpinner);
        hikersEditText = findViewById(R.id.hikersEditText);
        saveButton = findViewById(R.id.saveButton);
        viewHikesButton = findViewById(R.id.viewHikesButton);

        setupDifficultySpinner();
        setupWeatherSpinner();
        setupDatePicker();

        checkEditMode();

        saveButton.setOnClickListener(v -> validateAndSaveHike());
        viewHikesButton.setOnClickListener(v -> viewHikes());
    }

    private void setupDatePicker() {
        // Set today's date as default
        dateEditText.setText(dateFormatter.format(calendar.getTime()));

        // Date picker dialog
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateEditText();
        };

        dateEditText.setOnClickListener(v -> {
            new DatePickerDialog(MainActivity.this, dateSetListener,
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        dateEditText.setFocusable(true);
    }

    private void updateDateEditText() {
        dateEditText.setText(dateFormatter.format(calendar.getTime()));
    }
    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent.hasExtra("EDIT_MODE") && intent.getBooleanExtra("EDIT_MODE", false)) {
            isEditMode = true;
            currentHikeId = intent.getIntExtra("HIKE_ID", -1);
            loadHikeData(currentHikeId);
            saveButton.setText("UPDATE HIKE");
        }
    }

    private void loadHikeData(int hikeId) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        //method to get a single hike by ID
        Hike hike = dbHelper.getHikeById(hikeId);

        if (hike != null) {
            hikeNameEditText.setText(hike.getName());
            locationEditText.setText(hike.getLocation());
            dateEditText.setText(hike.getDate());

            // Try to parse the existing date and set the calendar
            try {
                String[] dateParts = hike.getDate().split("/");
                if (dateParts.length == 3) {
                    int day = Integer.parseInt(dateParts[0]);
                    int month = Integer.parseInt(dateParts[1]) - 1; // Calendar months are 0-based
                    int year = Integer.parseInt(dateParts[2]);
                    calendar.set(year, month, day);
                }
            } catch (Exception e) {
                // If parsing fails, keep current date
                e.printStackTrace();
            }

            // Set parking radio button
            if (hike.getParking().equals("Yes")) {
                parkingRadioGroup.check(R.id.parkingYesRadio);
            } else {
                parkingRadioGroup.check(R.id.parkingNoRadio);
            }

            lengthEditText.setText(String.valueOf(hike.getLength()));

            // Set difficulty spinner
            String[] difficultyLevels = {"Easy", "Moderate", "Hard", "Very Hard"};
            for (int i = 0; i < difficultyLevels.length; i++) {
                if (difficultyLevels[i].equals(hike.getDifficulty())) {
                    difficultySpinner.setSelection(i);
                    break;
                }
            }

            descriptionEditText.setText(hike.getDescription());

            // Set weather spinner
            String[] weatherConditions = {"Sunny", "Cloudy", "Rainy", "Windy", "Snow", "Foggy"};
            for (int i = 0; i < weatherConditions.length; i++) {
                if (weatherConditions[i].equals(hike.getWeather())) {
                    weatherSpinner.setSelection(i);
                    break;
                }
            }

            if (hike.getHikers() != null) {
                hikersEditText.setText(String.valueOf(hike.getHikers()));
            }
        }
    }


    private void setupDifficultySpinner() {
        String[] difficultyLevels = {"Easy", "Moderate", "Hard", "Very Hard"};

        // Create adapter for spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                difficultyLevels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Set the adapter to spinner
        difficultySpinner.setAdapter(adapter);
    }

    private void setupWeatherSpinner() {
        String[] weatherConditions = {"Sunny", "Cloudy", "Rainy", "Windy", "Snow", "Foggy"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                weatherConditions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        weatherSpinner.setAdapter(adapter);
    }

    private void validateAndSaveHike() {
        // Reset any previous error highlights
        clearErrorHighlights();

        boolean isValid = true;

        // 1. Name
        if (hikeNameEditText.getText().toString().trim().isEmpty()) {
            showFieldError(hikeNameEditText, "Hike name is required");
            isValid = false;
        }

        // 2. Location
        if (locationEditText.getText().toString().trim().isEmpty()) {
            showFieldError(locationEditText, "Location is required");
            isValid = false;
        }

        // 3. Date
        if (dateEditText.getText().toString().trim().isEmpty()) {
            showFieldError(dateEditText, "Date is required");
            isValid = false;
        }

        // 4. Parking
        if (parkingRadioGroup.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select parking availability", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        // 5. Length
        String lengthText = lengthEditText.getText().toString().trim();
        if (lengthText.isEmpty()) {
            showFieldError(lengthEditText, "Hike length is required");
            isValid = false;
        } else {
            try {
                double length = Double.parseDouble(lengthText);
                if (length <= 0) {
                    showFieldError(lengthEditText, "Length must be greater than 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                showFieldError(lengthEditText, "Please enter a valid number");
                isValid = false;
            }
        }

        // If all validation is correct, show confirmation
        if (isValid) {
            if (isEditMode) {
                updateHike();
            } else {
                showConfirmation();
            }
        }
    }

    private void updateHike() {
        // Get all the entered values
        String name = hikeNameEditText.getText().toString().trim();
        String location = locationEditText.getText().toString().trim();
        String date = dateEditText.getText().toString().trim();

        String parking = "No";
        int selectedParkingId = parkingRadioGroup.getCheckedRadioButtonId();
        if (selectedParkingId == R.id.parkingYesRadio) {
            parking = "Yes";
        }

        String lengthStr = lengthEditText.getText().toString().trim();
        String difficulty = difficultySpinner.getSelectedItem().toString();
        String description = descriptionEditText.getText().toString().trim();
        String weather = weatherSpinner.getSelectedItem().toString();
        String hikers = hikersEditText.getText().toString().trim();

        // Update in database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        double length = Double.parseDouble(lengthStr);

        boolean success = dbHelper.updateHike(currentHikeId, name, location, date, parking,
                length, difficulty, description, weather, hikers);

        if (success) {
            Toast.makeText(this, "Hike updated successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Close this activity and return to previous
        } else {
            Toast.makeText(this, "Failed to update hike", Toast.LENGTH_SHORT).show();
        }
    }
    private void showFieldError(EditText editText, String errorMessage) {
        editText.setError(errorMessage);
        editText.requestFocus();
    }

    private void clearErrorHighlights() {
        hikeNameEditText.setError(null);
        locationEditText.setError(null);
        dateEditText.setError(null);
        lengthEditText.setError(null);
    }

    private void showConfirmation() {
        // Get all the entered values
        String name = hikeNameEditText.getText().toString().trim();
        String location = locationEditText.getText().toString().trim();
        String date = dateEditText.getText().toString().trim();

        // Get parking selection
        String parking = "No";
        int selectedParkingId = parkingRadioGroup.getCheckedRadioButtonId();
        if (selectedParkingId == R.id.parkingYesRadio) {
            parking = "Yes";
        }

        String length = lengthEditText.getText().toString().trim();
        String difficulty = difficultySpinner.getSelectedItem().toString();
        String description = descriptionEditText.getText().toString().trim();
        String weather = weatherSpinner.getSelectedItem().toString();
        String hikers = hikersEditText.getText().toString().trim();

        Intent intent = new Intent(MainActivity.this, ConfirmationActivity.class);

        intent.putExtra(ConfirmationActivity.EXTRA_HIKE_NAME, name);
        intent.putExtra(ConfirmationActivity.EXTRA_LOCATION, location);
        intent.putExtra(ConfirmationActivity.EXTRA_DATE, date);
        intent.putExtra(ConfirmationActivity.EXTRA_PARKING, parking);
        intent.putExtra(ConfirmationActivity.EXTRA_LENGTH, length);
        intent.putExtra(ConfirmationActivity.EXTRA_DIFFICULTY, difficulty);
        intent.putExtra(ConfirmationActivity.EXTRA_DESCRIPTION, description);
        intent.putExtra(ConfirmationActivity.EXTRA_WEATHER, weather);
        intent.putExtra(ConfirmationActivity.EXTRA_HIKERS, hikers);

        // Start confirmation activity
        startActivityForResult(intent, 1);

    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            Toast.makeText(this, "Hike saved successfully!", Toast.LENGTH_SHORT).show();
            clearForm();
        }
    }

    private void clearForm() {
        // Clear all fields after successful save
        hikeNameEditText.setText("");
        locationEditText.setText("");
        calendar = Calendar.getInstance();
        dateEditText.setText(dateFormatter.format(calendar.getTime()));
        parkingRadioGroup.clearCheck();
        lengthEditText.setText("");
        difficultySpinner.setSelection(0);
        descriptionEditText.setText("");
        weatherSpinner.setSelection(0);
        hikersEditText.setText("");

        // Set focus to first field
        hikeNameEditText.requestFocus();
    }

    private void viewHikes() {
        Intent intent = new Intent(MainActivity.this, HikeListActivity.class);
        startActivity(intent);
    }

}
