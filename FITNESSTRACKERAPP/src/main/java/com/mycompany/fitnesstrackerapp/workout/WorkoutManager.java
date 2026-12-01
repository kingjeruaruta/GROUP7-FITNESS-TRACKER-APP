package com.mycompany.fitnesstrackerapp.workout;

import com.mycompany.fitnesstrackerapp.db.DatabaseConnection;
import com.mycompany.fitnesstrackerapp.model.Workout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WorkoutManager {

    private Workout[] workouts = new Workout[1000];
    private int workoutCount = 0;

    // ---------- DATABASE ----------

    public boolean saveWorkout(int userId, String name, int duration, double caloriesBurned) {

        String sql = "INSERT INTO workouts (user_id, name, duration, calories_burned) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setInt(3, duration);
            ps.setDouble(4, caloriesBurned);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Save failed: " + e.getMessage());
            return false;
        }
    }

    public void loadWorkouts(int userId) {
        workoutCount = 0;

        String sql = "SELECT workout_id, name, duration, calories_burned, logged_at "
                   + "FROM workouts WHERE user_id = ? ORDER BY workout_id ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next() && workoutCount < workouts.length) {

                    Workout w = new Workout(
                            rs.getInt("workout_id"),
                            rs.getString("name"),
                            rs.getInt("duration"),
                            rs.getDouble("calories_burned")
                    );

                    Timestamp ts = rs.getTimestamp("logged_at");
                    if (ts != null) {
                        w.setLoggedAt(ts.toLocalDateTime());
                    }

                    workouts[workoutCount] = w;
                    workoutCount++;
                }
            }

        } catch (SQLException e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }

    public boolean deleteWorkout(int userId, int workoutId) {

   
        if (findIndexById(workoutId) == -1) {
            return false;
        }

        String sql = "DELETE FROM workouts WHERE workout_id = ? AND user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, workoutId);
            ps.setInt(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Delete failed: " + e.getMessage());
            return false;
        }

        loadWorkouts(userId);
        return true;
    }

    // ---------- ARRAY ACCESS ----------

    public int getWorkoutCount() {
        return workoutCount;
    }

    public Workout getWorkout(int index) {
        if (index >= 0 && index < workoutCount) {
            return workouts[index];
        }
        return null;
    }

    // ---------- BINARY SEARCH (by workout ID) ----------

    public int findIndexById(int workoutId) {

        int low = 0;
        int high = workoutCount - 1;

        while (low <= high) {

            int mid = (low + high) / 2;
            int midId = workouts[mid].getWorkoutId();

            if (midId == workoutId) {
                return mid;
            } else if (midId < workoutId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return -1;
    }

    public Workout searchById(int workoutId) {
        int index = findIndexById(workoutId);
        if (index == -1) {
            return null;
        }
        return workouts[index];
    }

    // ---------- TOTALS ----------

    private boolean isInRange(Workout w, LocalDateTime since) {
        if (since == null) {
            return true;
        }
        return w.getLoggedAt() != null && !w.getLoggedAt().isBefore(since);
    }

    public int getCountSince(LocalDateTime since) {
        int count = 0;
        for (int i = 0; i < workoutCount; i++) {
            if (isInRange(workouts[i], since)) {
                count++;
            }
        }
        return count;
    }

    public double getCaloriesBurnedSince(LocalDateTime since) {
        double total = 0;
        for (int i = 0; i < workoutCount; i++) {
            if (isInRange(workouts[i], since)) {
                total = total + workouts[i].getCaloriesBurned();
            }
        }
        return total;
    }

    public int getMinutesSince(LocalDateTime since) {
        int total = 0;
        for (int i = 0; i < workoutCount; i++) {
            if (isInRange(workouts[i], since)) {
                total = total + workouts[i].getDuration();
            }
        }
        return total;
    }

    public double getTotalCaloriesBurned() {
        return getCaloriesBurnedSince(null);
    }

    // ---------- TEXT OUTPUT ----------

    private String formatWorkout(Workout w) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");
        String date = (w.getLoggedAt() == null) ? "-" : w.getLoggedAt().format(fmt);

        return date + " | " + w.getName() + " | "
                + w.getDuration() + " min | "
                + w.getCaloriesBurned() + " kcal";
    }


    public String getHistoryText(LocalDateTime since) {

        StringBuilder text = new StringBuilder();

        for (int i = workoutCount - 1; i >= 0; i--) {
            if (isInRange(workouts[i], since)) {
                text.append(formatWorkout(workouts[i])).append("\n");
            }
        }

        return text.toString();
    }

    public String getRecentActivityText(int max) {

        StringBuilder text = new StringBuilder();
        int shown = 0;

        for (int i = workoutCount - 1; i >= 0 && shown < max; i--) {
            text.append(formatWorkout(workouts[i])).append("\n");
            shown++;
        }

        return text.toString();
    }
}
