package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.auth.AuthService;
import com.mycompany.fitnesstrackerapp.meal.MealManager;
import com.mycompany.fitnesstrackerapp.profile.UserProfile;
import com.mycompany.fitnesstrackerapp.workout.WorkoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import javax.swing.*;

public class GoalsPanel extends JFrame implements ActionListener {

    private JLabel hdrGoals, lblIntake, lblBurn, lblMinutes, lblProgress;
    private JLabel lblBarIntake, lblBarBurn, lblBarMinutes;
    private JTextField txtIntake, txtBurn, txtMinutes;
    private JButton btnSave, btnBack;
    private JProgressBar barIntake, barBurn, barMinutes;

    private MealManager mealManager = new MealManager();
    private WorkoutManager workoutManager = new WorkoutManager();
    private int currentUserId = AuthService.getCurrentUser().getId();

    public GoalsPanel() {
        setSize(1000, 700);
        setTitle("Goals");
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        hdrGoals = new JLabel("GOALS", SwingConstants.CENTER);
        hdrGoals.setBounds(292, 30, 400, 50);
        add(hdrGoals);

        // ---------- Set Goals ----------
        lblIntake = new JLabel("Daily Calorie Intake (kcal): ");
        lblIntake.setBounds(100, 110, 250, 30);
        add(lblIntake);

        txtIntake = new JTextField();
        txtIntake.setBounds(350, 110, 220, 35);
        add(txtIntake);

        lblBurn = new JLabel("Daily Calories Burned (kcal): ");
        lblBurn.setBounds(100, 165, 250, 30);
        add(lblBurn);

        txtBurn = new JTextField();
        txtBurn.setBounds(350, 165, 220, 35);
        add(txtBurn);

        lblMinutes = new JLabel("Weekly Workout Minutes: ");
        lblMinutes.setBounds(100, 220, 250, 30);
        add(lblMinutes);

        txtMinutes = new JTextField();
        txtMinutes.setBounds(350, 220, 220, 35);
        add(txtMinutes);

        btnSave = new JButton("Save Goals");
        btnSave.setBounds(350, 280, 150, 40);
        add(btnSave);

        btnBack = new JButton("Back");
        btnBack.setBounds(40, 35, 110, 35);
        add(btnBack);

        btnSave.addActionListener(this);
        btnBack.addActionListener(this);

        // ---------- Progress ----------
        lblProgress = new JLabel("Progress");
        lblProgress.setBounds(100, 365, 250, 30);
        add(lblProgress);

        lblBarIntake = new JLabel("Calories Consumed (Today)");
        lblBarIntake.setBounds(100, 410, 350, 25);
        add(lblBarIntake);

        barIntake = new JProgressBar(0, 100);
        barIntake.setStringPainted(true);
        barIntake.setBounds(100, 440, 800, 30);
        add(barIntake);

        lblBarBurn = new JLabel("Calories Burned (Today)");
        lblBarBurn.setBounds(100, 490, 350, 25);
        add(lblBarBurn);

        barBurn = new JProgressBar(0, 100);
        barBurn.setStringPainted(true);
        barBurn.setBounds(100, 520, 800, 30);
        add(barBurn);

        lblBarMinutes = new JLabel("Workout Minutes (This Week)");
        lblBarMinutes.setBounds(100, 570, 350, 25);
        add(lblBarMinutes);

        barMinutes = new JProgressBar(0, 100);
        barMinutes.setStringPainted(true);
        barMinutes.setBounds(100, 600, 800, 30);
        add(barMinutes);

        loadGoals();
        refreshBars();
    }

    private void loadGoals() {
        try {
            UserProfile.Goals goals = UserProfile.getGoals(currentUserId);

            if (goals.getDailyCalorieIntake() > 0 || goals.getDailyCalorieBurn() > 0
                    || goals.getWeeklyWorkoutMinutes() > 0) {
                txtIntake.setText(String.valueOf(goals.getDailyCalorieIntake()));
                txtBurn.setText(String.valueOf(goals.getDailyCalorieBurn()));
                txtMinutes.setText(String.valueOf(goals.getWeeklyWorkoutMinutes()));
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setBar(JProgressBar bar, double current, double goal, String unit) {
        int percent = 0;

        if (goal > 0) {
            percent = (int) Math.round(current / goal * 100);
        }
        if (percent > 100) {
            percent = 100;
        }

        bar.setValue(percent);
        bar.setString(String.format("%.0f / %.0f %s (%d%%)", current, goal, unit, percent));
    }

    private void refreshBars() {
        mealManager.loadMeals(currentUserId);
        workoutManager.loadWorkouts(currentUserId);

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime startOfWeek = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();

        double consumed = mealManager.getCaloriesSince(startOfToday);
        double burned = workoutManager.getCaloriesBurnedSince(startOfToday);
        int minutes = workoutManager.getMinutesSince(startOfWeek);

        double intakeGoal = 0;
        double burnGoal = 0;
        double minutesGoal = 0;

        try {
            UserProfile.Goals goals = UserProfile.getGoals(currentUserId);
            intakeGoal = goals.getDailyCalorieIntake();
            burnGoal = goals.getDailyCalorieBurn();
            minutesGoal = goals.getWeeklyWorkoutMinutes();
        } catch (SQLException ex) {
            System.out.println("Load goals failed: " + ex.getMessage());
        }

        setBar(barIntake, consumed, intakeGoal, "kcal");
        setBar(barBurn, burned, burnGoal, "kcal");
        setBar(barMinutes, minutes, minutesGoal, "min");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSave) {

            try {
                double intake = Double.parseDouble(txtIntake.getText().trim());
                double burn = Double.parseDouble(txtBurn.getText().trim());
                int minutes = Integer.parseInt(txtMinutes.getText().trim());

                if (intake < 0 || burn < 0 || minutes < 0) {
                    JOptionPane.showMessageDialog(this, "Goals cannot be negative.",
                            "Goals", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                UserProfile.saveGoals(currentUserId, new UserProfile.Goals(intake, burn, minutes));

                JOptionPane.showMessageDialog(this, "Goals saved!",
                        "Goals", JOptionPane.INFORMATION_MESSAGE);
                refreshBars();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers (weekly minutes must be a whole number).",
                        "Goals", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == btnBack) {
            MainDashboard app = new MainDashboard();
            app.setVisible(true);
            this.dispose();
        }
    }
}
