package com.example.hikeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ObservationsListActivity extends AppCompatActivity {
    private TextView headerText;
    private TextView observationsCountText;
    private TextView emptyStateText;
    private RecyclerView observationsRecyclerView;
    private Button backButton;
    private Button addNewObservationButton;
    private int hikeId;
    private String hikeName;
    private List<Observation> observationList;
    private ObservationAdapter observationAdapter;
    private DatabaseHelper dbHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observations_list);

        initializeViews();
        getHikeDataFromIntent();
        setupRecyclerView();
        loadObservations();
        setupButtons();
    }

    private void initializeViews() {
        headerText = findViewById(R.id.headerText);
        observationsCountText = findViewById(R.id.observationsCountText);
        emptyStateText = findViewById(R.id.emptyStateText);
        observationsRecyclerView = findViewById(R.id.observationsRecyclerView);
        backButton = findViewById(R.id.backButton);
        addNewObservationButton = findViewById(R.id.addNewObservationButton);

        dbHelper = new DatabaseHelper(this);
    }

    private void getHikeDataFromIntent() {
        Intent intent = getIntent();
        hikeId = intent.getIntExtra("HIKE_ID", -1);
        hikeName = intent.getStringExtra("HIKE_NAME");

        if (hikeId != -1 && hikeName != null) {
            headerText.setText("Observations: " + hikeName);
        }
    }

    private void setupRecyclerView() {
        observationList = new ArrayList<>();
        observationAdapter = new ObservationAdapter(observationList, new ObservationAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                viewObservationDetails(observationList.get(position));
            }
        });

        observationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        observationsRecyclerView.setAdapter(observationAdapter);
    }

    private void loadObservations() {
        observationList.clear();
        observationList.addAll(dbHelper.getObservationsForHike(hikeId));
        observationAdapter.updateData(observationList);

        // Update count and empty state
        int count = observationList.size();
        observationsCountText.setText(count + " observation" + (count != 1 ? "s" : ""));

        if (observationList.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            observationsRecyclerView.setVisibility(View.GONE);
        } else {
            emptyStateText.setVisibility(View.GONE);
            observationsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void setupButtons() {
        backButton.setOnClickListener(v -> finish());
        addNewObservationButton.setOnClickListener(v -> addNewObservation());
    }

    private void addNewObservation() {
        Intent intent = new Intent(ObservationsListActivity.this, AddObservationActivity.class);
        intent.putExtra("HIKE_ID", hikeId);
        intent.putExtra("HIKE_NAME", hikeName);
        startActivityForResult(intent, 1);
    }

    private void viewObservationDetails(Observation observation) {

        Intent intent = new Intent(ObservationsListActivity.this, ObservationDetailsActivity.class);
        intent.putExtra("OBSERVATION_ID", observation.getId());
        intent.putExtra("OBSERVATION_TEXT", observation.getObservation());
        intent.putExtra("OBSERVATION_TIME", observation.getTime());
        intent.putExtra("OBSERVATION_COMMENTS", observation.getComments());
        intent.putExtra("HIKE_ID", observation.getHikeId());
        intent.putExtra("HIKE_NAME", hikeName);

        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            // Refresh the list if any changes were made
            loadObservations();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload observations when returning to this activity
        loadObservations();
    }
}