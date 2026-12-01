package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.auth.AuthService;
import com.mycompany.fitnesstrackerapp.profile.UserProfile;
import com.mycompany.fitnesstrackerapp.workout.WorkoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.*;

public class MainDashboard extends JFrame implements ActionListener {

    JLabel lblTitle;
    JButton btnHome, btnWorkout, btnMeals;
    JButton btnProgress, btnGoals, btnSettings, btnLogout, btnReport;
    JPanel pnlWorkouts, pnlCalories;
    JPanel pnlGoal, pnlRecentActivity;
    JLabel lblWorkouts, lblCalories;
    JLabel lblGoal, lblRecentActivity;

    WorkoutManager workoutManager = new WorkoutManager();
    int currentUserId = AuthService.getCurrentUser().getId();

    public MainDashboard() {

        setLayout(null);
        setSize(1000, 700);
        setTitle("Main Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        lblTitle = new JLabel("FITNESS TRACKER DASHBOARD", SwingConstants.CENTER);
        lblTitle.setBounds(192, 30, 600, 50);
        add(lblTitle);

        btnHome = new JButton("HOME");
        btnHome.setBounds(50, 130, 150, 50);
        add(btnHome);

        btnWorkout = new JButton("WORKOUTS");
        btnWorkout.setBounds(50, 200, 150, 50);
        add(btnWorkout);

        btnMeals = new JButton("MEALS");
        btnMeals.setBounds(50, 270, 150, 50);
        add(btnMeals);

        btnProgress = new JButton("PROGRESS");
        btnProgress.setBounds(50, 340, 150, 50);
        add(btnProgress);

        btnGoals = new JButton("GOALS");
        btnGoals.setBounds(50, 410, 150, 50);
        add(btnGoals);
        
        btnReport = new JButton("REPORT");
        btnReport.setBounds(50, 480, 150, 50);
        add(btnReport);

        btnSettings = new JButton("SETTINGS");
        btnSettings.setBounds(50, 550, 150, 50);
        add(btnSettings);

        btnLogout = new JButton("LOGOUT");
        btnLogout.setBounds(820, 590, 130, 40);
        add(btnLogout);

        pnlWorkouts = new JPanel();
        pnlWorkouts.setLayout(null);
        pnlWorkouts.setBorder(BorderFactory.createTitledBorder("Total Workouts"));
        pnlWorkouts.setBounds(250, 130, 200, 130);
        add(pnlWorkouts);

        lblWorkouts = new JLabel("");
        lblWorkouts.setBounds(20, 40, 150, 50);
        pnlWorkouts.add(lblWorkouts);

        pnlCalories = new JPanel();
        pnlCalories.setLayout(null);
        pnlCalories.setBorder(BorderFactory.createTitledBorder("Total Calories"));
        pnlCalories.setBounds(480, 130, 200, 130);
        add(pnlCalories);

        lblCalories = new JLabel("");
        lblCalories.setBounds(10, 40, 180, 50);
        pnlCalories.add(lblCalories);

        pnlGoal = new JPanel();
        pnlGoal.setLayout(null);
        pnlGoal.setBorder(BorderFactory.createTitledBorder("Fitness Goal"));
        pnlGoal.setBounds(710, 130, 200, 130);
        add(pnlGoal);

        lblGoal = new JLabel("");
        lblGoal.setBounds(20, 40, 150, 50);
        pnlGoal.add(lblGoal);

        pnlRecentActivity = new JPanel();
        pnlRecentActivity.setLayout(null);
        pnlRecentActivity.setBorder(BorderFactory.createTitledBorder("Recent Activity"));
        pnlRecentActivity.setBounds(250, 300, 660, 250);
        add(pnlRecentActivity);

        lblRecentActivity = new JLabel("");
        lblRecentActivity.setBounds(20, 40, 620, 180);
        lblRecentActivity.setVerticalAlignment(SwingConstants.TOP);
        pnlRecentActivity.add(lblRecentActivity);

        btnHome.addActionListener(this);
        btnWorkout.addActionListener(this);
        btnMeals.addActionListener(this);
        btnProgress.addActionListener(this);
        btnGoals.addActionListener(this);
        btnReport.addActionListener(this);
        btnSettings.addActionListener(this);
        btnLogout.addActionListener(this);

        loadDashboardData();
    }

    private void loadDashboardData() {

        workoutManager.loadWorkouts(currentUserId);

        lblWorkouts.setText(String.valueOf(workoutManager.getWorkoutCount()));
        lblCalories.setText(workoutManager.getTotalCaloriesBurned() + " kcal burned");

        try {
            UserProfile.Goals goals = UserProfile.getGoals(currentUserId);

            if (goals.getWeeklyWorkoutMinutes() == 0) {
                lblGoal.setText("No goal set yet");
            } else {
                lblGoal.setText(goals.getWeeklyWorkoutMinutes() + " min / week");
            }

        } catch (SQLException ex) {
            lblGoal.setText("Unavailable");
        }

        String recent = workoutManager.getRecentActivityText(5);

        if (recent.isEmpty()) {
            lblRecentActivity.setText("No workouts logged yet.");
        } else {
            lblRecentActivity.setText("<html>" + recent.replace("\n", "<br>") + "</html>");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnHome) {
            loadDashboardData();
        }

        if (e.getSource() == btnWorkout) {
            WorkoutPanels app = new WorkoutPanels();
            app.setVisible(true);
            this.dispose();
        }

        if (e.getSource() == btnMeals) {
            MealPanel app = new MealPanel();
            app.setVisible(true);
            this.dispose();
        }

        if (e.getSource() == btnProgress) {
            ProgressPanel app = new ProgressPanel();
            app.setVisible(true);
            this.dispose();
        }

        if (e.getSource() == btnGoals) {
            GoalsPanel app = new GoalsPanel();
            app.setVisible(true);
            this.dispose();
        } 
        
        if (e.getSource() == btnReport) {
            ReportGeneratorUI app = new ReportGeneratorUI();
            app.setVisible(true);
            this.dispose();
        }

        if (e.getSource() == btnSettings) {
            SettingsPanel app = new SettingsPanel();
            app.setVisible(true);
            this.dispose();
        }

        if (e.getSource() == btnLogout) {
            AuthService.logout();
            LoginFormUI app = new LoginFormUI();
            app.setVisible(true);
            this.dispose();
        }
    }

   
}
