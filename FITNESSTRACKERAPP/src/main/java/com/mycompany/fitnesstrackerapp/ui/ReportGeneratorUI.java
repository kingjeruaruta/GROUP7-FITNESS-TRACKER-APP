
package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.auth.AuthService;
import com.mycompany.fitnesstrackerapp.model.User;
import com.mycompany.fitnesstrackerapp.model.Workout;
import com.mycompany.fitnesstrackerapp.model.Meal;
import com.mycompany.fitnesstrackerapp.profile.UserProfile;
import com.mycompany.fitnesstrackerapp.report.ReportGenerator;
import com.mycompany.fitnesstrackerapp.workout.WorkoutManager;
import com.mycompany.fitnesstrackerapp.meal.MealManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ReportGeneratorUI extends JFrame implements ActionListener {

    private JLabel lblTitle, lblDescription, lblStatus;
    private JTextArea txtReport;
    private JScrollPane scrollReport;
    private JButton btnGenerate, btnSave, btnBack;

    private WorkoutManager workoutManager = new WorkoutManager();
    private MealManager mealManager = new MealManager();

    private int currentUserId = AuthService.getCurrentUser().getId();

    private String generatedReport = "";

    public ReportGeneratorUI() {

        setSize(1000, 700);
        setLayout(null);
        setTitle("Report Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("REPORT GENERATOR",
                SwingConstants.CENTER);
        lblTitle.setBounds(292, 30, 400, 50);
        add(lblTitle);

        lblDescription = new JLabel(
                "Generate your fitness progress report",
                SwingConstants.CENTER);
        lblDescription.setBounds(250, 80, 500, 30);
        add(lblDescription);

        txtReport = new JTextArea();
        txtReport.setEditable(false);
        txtReport.setLineWrap(true);
        txtReport.setWrapStyleWord(true);

        scrollReport = new JScrollPane(txtReport);
        scrollReport.setBounds(60, 140, 880, 400);
        add(scrollReport);

        lblStatus = new JLabel("No report generated yet.");
        lblStatus.setBounds(60, 550, 880, 30);
        add(lblStatus);

        btnGenerate = new JButton("Generate Report");
        btnGenerate.setBounds(300, 600, 160, 40);
        add(btnGenerate);

        btnSave = new JButton("Save Report");
        btnSave.setBounds(480, 600, 140, 40);
        add(btnSave);

        btnBack = new JButton("Back");
        btnBack.setBounds(40, 35, 110, 35);
        add(btnBack);

        btnGenerate.addActionListener(this);
        btnSave.addActionListener(this);
        btnBack.addActionListener(this);

        btnSave.setEnabled(false);
    }

    // ---------- GENERATE REPORT ----------

    private void generateReport() {

        workoutManager.loadWorkouts(currentUserId);
        mealManager.loadMeals(currentUserId);

        User user = AuthService.getCurrentUser();

        // ---------- GET WORKOUT DATA ----------

        Workout[] workouts = new Workout[
                workoutManager.getWorkoutCount()
        ];

        for (int i = 0; i < workouts.length; i++) {

            workouts[i] = workoutManager.getWorkout(i);
        }

        // ---------- GET MEAL DATA ----------

        Meal[] meals = new Meal[
                mealManager.getMealCount()
        ];

        for (int i = 0; i < meals.length; i++) {

            meals[i] = mealManager.getMeal(i);
        }

        // ---------- UPDATE USER DATA ----------

        user.setWorkouts(workouts);
        user.setMeals(meals);

        // ---------- GET GOALS AND GENERATE REPORT ----------

        try {

            UserProfile.Goals goals =
                    UserProfile.getGoals(currentUserId);

            generatedReport =
                    ReportGenerator.generateReport(user, goals);

            txtReport.setText(generatedReport);
            txtReport.setCaretPosition(0);

            btnSave.setEnabled(true);

            lblStatus.setText("Report generated successfully!");

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Failed to generate report: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- SAVE REPORT ----------

    private void saveReport() {

        if (generatedReport.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please generate a report first.",
                    "Save Report",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle("Save Fitness Report");

        fileChooser.setSelectedFile(
                new File("Fitness_Progress_Report.txt"));

        fileChooser.setFileFilter(
                new FileNameExtensionFilter(
                        "Text Files (*.txt)", "txt"));

        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = fileChooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".txt")) {

                file = new File(
                        file.getAbsolutePath() + ".txt");
            }

            if (file.exists()) {

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "File already exists. Overwrite?",
                        "Confirm Save",
                        JOptionPane.YES_NO_OPTION);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {

                ReportGenerator.saveReport(
                        generatedReport,
                        file.getAbsolutePath());

                JOptionPane.showMessageDialog(this,
                        "Report saved successfully!",
                        "Save Report",
                        JOptionPane.INFORMATION_MESSAGE);

                lblStatus.setText(
                        "Report saved: " + file.getName());

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(this,
                        "Failed to save report: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ---------- ACTION PERFORMED ----------

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnGenerate) {

            generateReport();

        } else if (e.getSource() == btnSave) {

            saveReport();

        } else if (e.getSource() == btnBack) {

            MainDashboard app = new MainDashboard();
            app.setVisible(true);
            this.dispose();
        }
    }
}
