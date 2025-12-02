package com.example.hikeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
public class ObservationDetailsActivity extends AppCompatActivity {

    private TextView observationText;
    private TextView timeText;
    private TextView commentsText;
    private Button backButton;
    private Button editButton;
    private Button deleteButton;

    private Observation currentObservation;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation_details);

        initializeViews();
        dbHelper = new DatabaseHelper(this);
        displayObservationDetails();
        setupButtons();
    }

    private void initializeViews() {
        observationText = findViewById(R.id.observationText);
        timeText = findViewById(R.id.timeText);
        commentsText = findViewById(R.id.commentsText);
        backButton = findViewById(R.id.backButton);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);
    }

    private void displayObservationDetails() {
        Intent intent = getIntent();

        // Get individual fields from intent (NOT the serialized object)
        int observationId = intent.getIntExtra("OBSERVATION_ID", -1);
        String observationTextValue = intent.getStringExtra("OBSERVATION_TEXT");
        String timeValue = intent.getStringExtra("OBSERVATION_TIME");
        String commentsValue = intent.getStringExtra("OBSERVATION_COMMENTS");
        int hikeId = intent.getIntExtra("HIKE_ID", -1);
        String hikeName = intent.getStringExtra("HIKE_NAME");

        // Create a temporary Observation object with the data
        currentObservation = new Observation(observationId, hikeId, observationTextValue,
                timeValue, commentsValue, null);

        if (currentObservation != null && observationId != -1) {
            observationText.setText(currentObservation.getObservation());
            timeText.setText("Time: " + currentObservation.getTime());

            String comments = currentObservation.getComments();
            if (comments != null && !comments.isEmpty()) {
                commentsText.setText("Comments: " + comments);
            } else {
                commentsText.setText("No additional comments");
            }
        } else {
            Toast.makeText(this, "Error loading observation details", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupButtons() {
        backButton.setOnClickListener(v -> finish());

        editButton.setOnClickListener(v -> editObservation());

        deleteButton.setOnClickListener(v -> deleteObservation());
    }

    private void editObservation() {
        // Launch AddObservationActivity in edit mode
        Intent intent = new Intent(this, AddObservationActivity.class);
        intent.putExtra("EDIT_MODE", true);
        intent.putExtra("OBSERVATION_ID", currentObservation.getId());
        intent.putExtra("OBSERVATION_TEXT", currentObservation.getObservation());
        intent.putExtra("OBSERVATION_TIME", currentObservation.getTime());
        intent.putExtra("OBSERVATION_COMMENTS", currentObservation.getComments());
        intent.putExtra("HIKE_ID", currentObservation.getHikeId());
        intent.putExtra("HIKE_NAME", getIntent().getStringExtra("HIKE_NAME"));
        startActivityForResult(intent, 1);
    }

    private void deleteObservation() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Observation")
                .setMessage("Are you sure you want to delete this observation? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteObservation(currentObservation.getId());
                    if (success) {
                        Toast.makeText(this, "Observation deleted successfully", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete observation", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            // Observation was updated, refresh details from database
            if (currentObservation != null) {
                // Get the updated observation from database
                Observation updatedObservation = dbHelper.getObservationById(currentObservation.getId());
                if (updatedObservation != null) {
                    currentObservation = updatedObservation;
                    // Refresh the display with updated data
                    observationText.setText(currentObservation.getObservation());
                    timeText.setText("Time: " + currentObservation.getTime());

                    String comments = currentObservation.getComments();
                    if (comments != null && !comments.isEmpty()) {
                        commentsText.setText(comments);
                    } else {
                        commentsText.setText("No additional comments");
                    }

                    // Show a success message
                    Toast.makeText(this, "Observation updated successfully!", Toast.LENGTH_SHORT).show();
                }
            }
            setResult(RESULT_OK); // Propagate the result to ObservationsListActivity
        }
    }
}

