package com.example.hikeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import android.widget.Button;
import android.widget.Toast;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.content.res.ColorStateList;
import android.graphics.Color;

public class HikeListActivity extends AppCompatActivity {

    private Button resetDatabaseButton;
    private RecyclerView hikesRecyclerView;
    private TextView emptyStateText;
    private HikeAdapter hikeAdapter;
    private List<Hike> hikeList;
    private DatabaseHelper dbHelper;
    private Button searchButton;
    private Button statisticsButton;
    private boolean isSearchMode = false;
    private List<Hike> originalHikeList;
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_list);

        initializeViews();
        setupRecyclerView();
        loadHikes();
        setupButtons();
    }

    private void initializeViews() {
        hikesRecyclerView = findViewById(R.id.hikesRecyclerView);
        emptyStateText = findViewById(R.id.emptyStateText);
        resetDatabaseButton = findViewById(R.id.resetDatabaseButton);
        searchButton = findViewById(R.id.searchButton);
        statisticsButton = findViewById(R.id.statisticsButton);

        dbHelper = new DatabaseHelper(this);

        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        hikeList = new ArrayList<>();
        hikeAdapter = new HikeAdapter(hikeList, new HikeAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                showHikeDetails(hikeList.get(position));
            }
            @Override
            public void onEditClick(int position) {
                editHike(hikeList.get(position));
            }
        });

        hikesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        hikesRecyclerView.setAdapter(hikeAdapter);
    }

    private void setupButtons() {
        resetDatabaseButton.setOnClickListener(v -> showResetConfirmation());
        searchButton.setOnClickListener(v -> showSearchDialog());
        statisticsButton.setOnClickListener(v -> viewStatistics());
    }

    private void showSearchDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Search Hikes");

        // Create layout for dialog
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 30);

        // Name search
        TextView nameLabel = new TextView(this);
        nameLabel.setText("Name (optional):");
        nameLabel.setPadding(0, 0, 0, 5);
        layout.addView(nameLabel);

        final EditText nameInput = new EditText(this);
        nameInput.setHint("Hike name...");
        nameInput.setMinEms(12);
        layout.addView(nameInput);

        // Location search
        TextView locationLabel = new TextView(this);
        locationLabel.setText("Location (optional):");
        locationLabel.setPadding(0, 15, 0, 5);
        layout.addView(locationLabel);

        final EditText locationInput = new EditText(this);
        locationInput.setHint("Location...");
        locationInput.setMinEms(12);
        layout.addView(locationInput);

        // Length range
        TextView lengthLabel = new TextView(this);
        lengthLabel.setText("Length range in km (optional):");
        lengthLabel.setPadding(0, 15, 0, 5);
        layout.addView(lengthLabel);

        LinearLayout lengthLayout = new LinearLayout(this);
        lengthLayout.setOrientation(LinearLayout.HORIZONTAL);

        final EditText minLengthInput = new EditText(this);
        minLengthInput.setHint("Min length");
        minLengthInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        minLengthInput.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        minLengthInput.setPadding(0, 0, 8, 0);

        final EditText maxLengthInput = new EditText(this);
        maxLengthInput.setHint("Max length");
        maxLengthInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        maxLengthInput.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        maxLengthInput.setPadding(8, 0, 0, 0);

        lengthLayout.addView(minLengthInput);
        lengthLayout.addView(maxLengthInput);
        layout.addView(lengthLayout);

        // Date search
        TextView dateLabel = new TextView(this);
        dateLabel.setText("Date (optional, DD/MM/YYYY):");
        dateLabel.setPadding(0, 15, 0, 5);
        layout.addView(dateLabel);

        final EditText dateInput = new EditText(this);
        dateInput.setHint("Date...");
        dateInput.setMinEms(12);
        layout.addView(dateInput);

        builder.setView(layout);

        builder.setPositiveButton("SEARCH", (dialog, which) -> {
            String name = nameInput.getText().toString().trim();
            String location = locationInput.getText().toString().trim();
            String minLengthStr = minLengthInput.getText().toString().trim();
            String maxLengthStr = maxLengthInput.getText().toString().trim();
            String date = dateInput.getText().toString().trim();

            performAdvancedSearch(name, location, minLengthStr, maxLengthStr, date);
        });

        builder.setNegativeButton("CANCEL", null);

        if (isSearchMode) {
            builder.setNeutralButton("CLEAR SEARCH", (dialog, which) -> clearSearch());
        }

        builder.show();
    }

    private void performAdvancedSearch(String name, String location, String minLengthStr, String maxLengthStr, String date) {
        // Validate that at least one field is filled
        if (name.isEmpty() && location.isEmpty() && minLengthStr.isEmpty() &&
                maxLengthStr.isEmpty() && date.isEmpty()) {
            Toast.makeText(this, "Please fill at least one search criteria", Toast.LENGTH_SHORT).show();
            return;
        }

        Double minLength = null;
        Double maxLength = null;

        try {
            if (!minLengthStr.isEmpty()) {
                minLength = Double.parseDouble(minLengthStr);
                if (minLength < 0) {
                    Toast.makeText(this, "Minimum length must be positive", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            if (!maxLengthStr.isEmpty()) {
                maxLength = Double.parseDouble(maxLengthStr);
                if (maxLength < 0) {
                    Toast.makeText(this, "Maximum length must be positive", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Validate that min is not greater than max
            if (minLength != null && maxLength != null && minLength > maxLength) {
                Toast.makeText(this, "Minimum length cannot be greater than maximum length", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for length", Toast.LENGTH_SHORT).show();
            return;
        }

        if (originalHikeList == null) {
            originalHikeList = new ArrayList<>(hikeList);
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Hike> searchResults = dbHelper.searchHikesAdvanced(
                name.isEmpty() ? null : name,
                location.isEmpty() ? null : location,
                minLength,
                maxLength,
                date.isEmpty() ? null : date
        );

        hikeList.clear();
        hikeList.addAll(searchResults);
        hikeAdapter.updateData(hikeList);

        isSearchMode = true;

        // Build search description for UI
        StringBuilder searchDesc = new StringBuilder();
        if (!name.isEmpty()) searchDesc.append("Name=").append(name).append(" ");
        if (!location.isEmpty()) searchDesc.append("Location=").append(location).append(" ");
        if (minLength != null) searchDesc.append("MinLength=").append(minLength).append("km ");
        if (maxLength != null) searchDesc.append("MaxLength=").append(maxLength).append("km ");
        if (!date.isEmpty()) searchDesc.append("Date=").append(date).append(" ");

        currentSearchQuery = searchDesc.toString().trim();
        updateSearchUI();

        // Show search result count
        Toast.makeText(this, "Found " + searchResults.size() + " hike(s)", Toast.LENGTH_SHORT).show();
    }

    private void clearSearch() {
        if (originalHikeList != null) {
            hikeList.clear();
            hikeList.addAll(originalHikeList);
            hikeAdapter.updateData(hikeList);
            originalHikeList = null;
        }

        isSearchMode = false;
        currentSearchQuery = "";
        updateSearchUI();

        Toast.makeText(this, "Search cleared", Toast.LENGTH_SHORT).show();
    }

    private void updateSearchUI() {
        if (isSearchMode) {
            searchButton.setText("SEARCHING: " + currentSearchQuery);
            searchButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));

            // Update empty state text for search
            if (hikeList.isEmpty()) {
                emptyStateText.setText("No hikes found for: \"" + currentSearchQuery + "\"\n\nTap the search button to try a different search.");
            }
        } else {
            searchButton.setText("SEARCH HIKES");
            searchButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2196F3")));

            // Reset empty state text
            if (hikeList.isEmpty()) {
                emptyStateText.setText("No hikes yet!\n\nTap the 'ADD HIKE' button to record your first hike.");
            }
        }
    }

    private void showResetConfirmation() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Reset Database")
                .setMessage("Are you sure you want to delete ALL hikes? This action cannot be undone and will permanently remove all hike records.")
                .setPositiveButton("DELETE ALL", (dialog, which) -> resetDatabase())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void resetDatabase() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        boolean success = dbHelper.resetDatabase();

        if (success) {
            Toast.makeText(this, "All hikes deleted successfully", Toast.LENGTH_SHORT).show();
            clearSearch();
            loadHikes(); // Refresh the list (will show empty state)
        } else {
            Toast.makeText(this, "Failed to reset database", Toast.LENGTH_SHORT).show();
        }
    }


    private void loadHikes() {
        hikeList.clear();
        hikeList.addAll(dbHelper.getAllHikesAsList());
        hikeAdapter.updateData(hikeList);

        // Show empty state if no hikes
        if (hikeList.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            hikesRecyclerView.setVisibility(View.GONE);
            resetDatabaseButton.setVisibility(View.GONE);
        } else {
            emptyStateText.setVisibility(View.GONE);
            hikesRecyclerView.setVisibility(View.VISIBLE);
            resetDatabaseButton.setVisibility(View.VISIBLE);
        }
        updateSearchUI();
    }

    private void showHikeDetails(Hike hike) {
        Intent intent = new Intent(HikeListActivity.this, HikeDetailsActivity.class);

        // Pass all hike data to details activity
        intent.putExtra(HikeDetailsActivity.EXTRA_HIKE_ID, hike.getId());
        intent.putExtra(HikeDetailsActivity.EXTRA_HIKE_NAME, hike.getName());
        intent.putExtra(HikeDetailsActivity.EXTRA_LOCATION, hike.getLocation());
        intent.putExtra(HikeDetailsActivity.EXTRA_DATE, hike.getDate());
        intent.putExtra(HikeDetailsActivity.EXTRA_PARKING, hike.getParking());
        intent.putExtra(HikeDetailsActivity.EXTRA_LENGTH, String.valueOf(hike.getLength()));
        intent.putExtra(HikeDetailsActivity.EXTRA_DIFFICULTY, hike.getDifficulty());
        intent.putExtra(HikeDetailsActivity.EXTRA_DESCRIPTION, hike.getDescription());
        intent.putExtra(HikeDetailsActivity.EXTRA_WEATHER, hike.getWeather());
        intent.putExtra(HikeDetailsActivity.EXTRA_HIKERS,
                hike.getHikers() != null ? String.valueOf(hike.getHikers()) : "");

        startActivity(intent);

        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void editHike(Hike hike) {
        Intent intent = new Intent(HikeListActivity.this, MainActivity.class);
        intent.putExtra("EDIT_MODE", true);
        intent.putExtra("HIKE_ID", hike.getId());
        startActivity(intent);
        finish(); // Close list screen
    }

    private void viewStatistics() {
        Intent intent = new Intent(HikeListActivity.this, StatisticsActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload hikes when returning to this activity (in case hikes were edited/deleted)
        if (!isSearchMode) {
            loadHikes();
        }
    }
}
