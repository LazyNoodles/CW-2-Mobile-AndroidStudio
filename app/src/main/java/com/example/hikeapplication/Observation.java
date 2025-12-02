package com.example.hikeapplication;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
public class Observation {
    private int id;
    private int hikeId;
    private String observation;
    private String time;
    private String comments;
    private String createdAt;

    public Observation(int id, int hikeId, String observation, String time,
                       String comments, String createdAt) {
        this.id = id;
        this.hikeId = hikeId;
        this.observation = observation;
        this.time = time;
        this.comments = comments;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() { return id; }
    public int getHikeId() { return hikeId; }
    public String getObservation() { return observation; }
    public String getTime() { return time; }
    public String getComments() { return comments; }
    public String getCreatedAt() { return createdAt; }

    public static String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        return sdf.format(new Date());
    }

    public String getFormattedTime() {
        return time; // Already formatted when stored
    }
}
