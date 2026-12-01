package com.mycompany.fitnesstrackerapp.meal;

import com.mycompany.fitnesstrackerapp.db.DatabaseConnection;
import com.mycompany.fitnesstrackerapp.model.Meal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class MealManager {

    private Meal[] meals = new Meal[1000];
    private int mealCount = 0;

    // ---------- DATABASE ----------

    public boolean saveMeal(int userId, String name, double calories, String nutritionalInfo) {

        String sql = "INSERT INTO meals (user_id, name, calories, nutritional_info) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setDouble(3, calories);
            ps.setString(4, nutritionalInfo);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Save failed: " + e.getMessage());
            return false;
        }
    }

    public void loadMeals(int userId) {
        mealCount = 0;

        String sql = "SELECT meal_id, name, calories, nutritional_info, logged_at "
                   + "FROM meals WHERE user_id = ? ORDER BY meal_id ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next() && mealCount < meals.length) {

                    Meal m = new Meal(
                            rs.getInt("meal_id"),
                            rs.getString("name"),
                            rs.getDouble("calories"),
                            rs.getString("nutritional_info")
                    );

                    Timestamp ts = rs.getTimestamp("logged_at");
                    if (ts != null) {
                        m.setLoggedAt(ts.toLocalDateTime());
                    }

                    meals[mealCount] = m;
                    mealCount++;
                }
            }

        } catch (SQLException e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }

    // ---------- ARRAY ACCESS ----------

    public int getMealCount() {
        return mealCount;
    }

    public Meal getMeal(int index) {
        if (index >= 0 && index < mealCount) {
            return meals[index];
        }
        return null;
    }

    // ---------- TOTALS ----------

    public double getCaloriesSince(LocalDateTime since) {
        double total = 0;

        for (int i = 0; i < mealCount; i++) {
            LocalDateTime logged = meals[i].getLoggedAt();

            if (since == null || (logged != null && !logged.isBefore(since))) {
                total = total + meals[i].getCalories();
            }
        }

        return total;
    }

    // ---------- TEXT OUTPUT ----------

    public String getMealAsText(Meal m) {
        return "ID: " + m.getMealId()
                + " | " + m.getName()
                + " | " + m.getCalories() + " cal"
                + " | " + m.getNutritionalInfo()
                + "\n";
    }

    public String getMealsAsText() {

        StringBuilder text = new StringBuilder();

        for (int i = 0; i < mealCount; i++) {
            text.append(getMealAsText(meals[i]));
        }

        return text.toString();
    }

    // ---------- SELECTION SORT ----------

    public void sortByCalories() {

        for (int i = 0; i < mealCount - 1; i++) {
            int min = i;

            for (int j = i + 1; j < mealCount; j++) {

                if (meals[j].getCalories() < meals[min].getCalories()) {
                    min = j;
                }
            }

            swap(i, min);
        }
    }

    public void sortByName() {

        for (int i = 0; i < mealCount - 1; i++) {
            int min = i;

            for (int j = i + 1; j < mealCount; j++) {

                if (meals[j].getName()
                        .compareToIgnoreCase(meals[min].getName()) < 0) {

                    min = j;
                }
            }

            swap(i, min);
        }
    }

    public void sortByNutritionalInfo() {

        for (int i = 0; i < mealCount - 1; i++) {
            int min = i;

            for (int j = i + 1; j < mealCount; j++) {

                if (meals[j].getNutritionalInfo()
                        .compareToIgnoreCase(meals[min].getNutritionalInfo()) < 0) {

                    min = j;
                }
            }

            swap(i, min);
        }
    }

    // ---------- BINARY SEARCH (by name) ----------

    public Meal searchByName(String name) {

        sortByName();

        int low = 0;
        int high = mealCount - 1;

        while (low <= high) {

            int mid = (low + high) / 2;

            int result = meals[mid].getName()
                    .compareToIgnoreCase(name);

            if (result == 0) {
                return meals[mid];
            } else if (result < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return null;
    }

    private void swap(int a, int b) {

        Meal temp = meals[a];
        meals[a] = meals[b];
        meals[b] = temp;
    }
}
