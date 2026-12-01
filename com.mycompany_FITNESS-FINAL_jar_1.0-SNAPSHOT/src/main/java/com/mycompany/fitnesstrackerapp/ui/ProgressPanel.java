package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.auth.AuthService;
import com.mycompany.fitnesstrackerapp.workout.WorkoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import javax.swing.*;

public class ProgressPanel extends JFrame implements ActionListener{
    
    JLabel lblTitle, lblTotalWorkouts;
    JLabel lblCalories, lblAverage;
    JLabel lblHistory;

    JComboBox<String> cbTimeRange;

    JTextArea txtHistory;

    JButton btnBack;

    WorkoutManager workoutManager = new WorkoutManager();
    int currentUserId = AuthService.getCurrentUser().getId();

    public ProgressPanel() {

        setLayout(null);
        setSize(1000, 700);
        setTitle("Progress Panel");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("YOUR FITNESS PROGRESS", SwingConstants.CENTER);
        lblTitle.setBounds(242, 40, 500, 50);
        add(lblTitle);

        cbTimeRange = new JComboBox<String>(
            new String[]{"Select Time Range",
                         "Last 1 Week",
                         "Last 1 Month",
                         "Last 3 Months",
                         "Last 1 Year"}
        );

        cbTimeRange.setBounds(100, 130, 200, 40);
        add(cbTimeRange);

        lblTotalWorkouts = new JLabel("Total Workouts:");
        lblTotalWorkouts.setBounds(100, 210, 250, 40);
        add(lblTotalWorkouts);

        lblCalories = new JLabel("Total Calories:");
        lblCalories.setBounds(100, 270, 250, 40);
        add(lblCalories);

        lblAverage = new JLabel("Average per Week:");
        lblAverage.setBounds(100, 330, 250, 40);
        add(lblAverage);

        lblHistory = new JLabel("WORKOUT HISTORY");
        lblHistory.setBounds(450, 150, 250, 40);
        add(lblHistory);

        txtHistory = new JTextArea();
        txtHistory.setEditable(false);

        JScrollPane scrollHistory = new JScrollPane(txtHistory);
        scrollHistory.setBounds(400, 200, 450, 200);
        add(scrollHistory);

        btnBack = new JButton("BACK");
        btnBack.setBounds(100, 500, 150, 50);
        add(btnBack);

        btnBack.addActionListener(this);
        cbTimeRange.addActionListener(this);

        workoutManager.loadWorkouts(currentUserId);
    }

    private LocalDateTime getStartOfRange() {
        int choice = cbTimeRange.getSelectedIndex();
        LocalDateTime now = LocalDateTime.now();

        if (choice == 1) {
            return now.minusWeeks(1);
        } else if (choice == 2) {
            return now.minusMonths(1);
        } else if (choice == 3) {
            return now.minusMonths(3);
        } else if (choice == 4) {
            return now.minusYears(1);
        }
        return null;
    }

    private void showProgress() {

        LocalDateTime since = getStartOfRange();

        if (since == null) {
            lblTotalWorkouts.setText("Total Workouts:");
            lblCalories.setText("Total Calories:");
            lblAverage.setText("Average per Week:");
            txtHistory.setText("");
            return;
        }

        workoutManager.loadWorkouts(currentUserId);

        int count = workoutManager.getCountSince(since);
        double calories = workoutManager.getCaloriesBurnedSince(since);

        double weeks = ChronoUnit.DAYS.between(since, LocalDateTime.now()) / 7.0;
        if (weeks < 1) {
            weeks = 1;
        }

        lblTotalWorkouts.setText("Total Workouts: " + count);
        lblCalories.setText("Total Calories: " + calories + " kcal");
        lblAverage.setText("Average per Week: " + String.format("%.1f", count / weeks) + " workouts");

        String history = workoutManager.getHistoryText(since);

        if (history.isEmpty()) {
            txtHistory.setText("No workouts in this time range.");
        } else {
            txtHistory.setText(history);
        }
    }
    

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cbTimeRange) {
            showProgress();
        }

        if (e.getSource() == btnBack) {
            MainDashboard app = new MainDashboard();
            app.setVisible(true);
            this.dispose();
        }
    }
    
}
