package com.example.hikeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddObservationActivity extends AppCompatActivity {
    private TextView hikeInfoText;
    private EditText observationEditText;
    private EditText timeEditText;
    private EditText commentsEditText;
    private Button useCurrentTimeButton;
    private Button cancelButton;
    private Button saveButton;
    private int hikeId;
    private String hikeName;
    private boolean isEditMode = false;
    private int currentObservationId = -1;
    private Calendar calendar;
    private SimpleDateFormat dateTimeFormatter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_observation);

        initializeViews();
        getHikeDataFromIntent();
        setupDateTimePicker();
        setupButtons();
        setCurrentTime();
        checkEditMode();
    }

    private void initializeViews() {
        hikeInfoText = findViewById(R.id.hikeInfoText);
        observationEditText = findViewById(R.id.observationEditText);
        timeEditText = findViewById(R.id.timeEditText);
        commentsEditText = findViewById(R.id.commentsEditText);
        useCurrentTimeButton = findViewById(R.id.useCurrentTimeButton);
        cancelButton = findViewById(R.id.cancelButton);
        saveButton = findViewById(R.id.saveButton);
    }

    private void getHikeDataFromIntent() {
        Intent intent = getIntent();
        hikeId = intent.getIntExtra("HIKE_ID", -1);
        hikeName = intent.getStringExtra("HIKE_NAME");

        if (hikeId != -1 && hikeName != null) {
            hikeInfoText.setText("Hike: " + hikeName);
        } else {
            hikeInfoText.setText("Error: Hike not found");
            saveButton.setEnabled(false);
        }
    }

    private void setupButtons() {
        useCurrentTimeButton.setOnClickListener(v -> setCurrentTime());

        cancelButton.setOnClickListener(v -> finish());

        saveButton.setOnClickListener(v -> saveObservation());
    }

    private void setCurrentTime() {
        calendar = Calendar.getInstance();
        timeEditText.setText(dateTimeFormatter.format(calendar.getTime()));
    }

    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent.hasExtra("EDIT_MODE") && intent.getBooleanExtra("EDIT_MODE", false)) {
            isEditMode = true;
            currentObservationId = intent.getIntExtra("OBSERVATION_ID", -1);
            loadObservationData();
            saveButton.setText("UPDATE OBSERVATION");
            hikeInfoText.setText("Edit Observation for: " + hikeName);
        }
    }

    private void setupDateTimePicker() {
        calendar = Calendar.getInstance();
        dateTimeFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        // Set current time as default
        timeEditText.setText(dateTimeFormatter.format(calendar.getTime()));

        // Date and time picker dialog
        timeEditText.setOnClickListener(v -> showDateTimePicker());
    }

    private void showDateTimePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    showTimePicker();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    timeEditText.setText(dateTimeFormatter.format(calendar.getTime()));
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void loadObservationData() {
        Intent intent = getIntent();
        observationEditText.setText(intent.getStringExtra("OBSERVATION_TEXT"));
        timeEditText.setText(intent.getStringExtra("OBSERVATION_TIME"));
        commentsEditText.setText(intent.getStringExtra("OBSERVATION_COMMENTS"));
    }
    private void saveObservation() {
        String observation = observationEditText.getText().toString().trim();
        String time = timeEditText.getText().toString().trim();
        String comments = commentsEditText.getText().toString().trim();

        // Validation
        if (observation.isEmpty()) {
            observationEditText.setError("Observation is required");
            observationEditText.requestFocus();
            return;
        }

        if (time.isEmpty()) {
            timeEditText.setError("Time is required");
            timeEditText.requestFocus();
            return;
        }

        // Save to database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        boolean success;

        if (isEditMode) {
            // Update existing observation
            success = dbHelper.updateObservation(currentObservationId, observation, time, comments);
        } else {
            // Insert new observation
            long result = dbHelper.insertObservation(hikeId, observation, time, comments);
            success = (result != -1);
        }

        if (success) {
            String message = isEditMode ? "Observation updated successfully!" : "Observation saved successfully!";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            String message = isEditMode ? "Failed to update observation" : "Failed to save observation";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }
}