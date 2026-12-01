
package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.auth.AuthService;
import com.mycompany.fitnesstrackerapp.model.Workout;
import com.mycompany.fitnesstrackerapp.workout.WorkoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class WorkoutPanels extends JFrame implements ActionListener {
    
    private JLabel hdrworkout, lblname, lblcalories, lblDuration;
    private JTextField txtname, txtDuration, txtCalories; 
    private JButton btnadd, btndelete, btnback;
    private JTable tblWorkouts;
    private JScrollPane scrollWorkouts;
    private DefaultTableModel model;
    private static final String columns[] = {"ID", "Name", "Duration (min)", "Calories Burned", "Date Logged"};

    private WorkoutManager workoutManager = new WorkoutManager();
    private int currentUserId = AuthService.getCurrentUser().getId();
    
    public WorkoutPanels() {
        setSize(1000,700);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        hdrworkout = new JLabel("WORKOUT", SwingConstants.CENTER);
        hdrworkout.setBounds(292, 30, 400, 50);
        add(hdrworkout);

        lblname = new JLabel("Name: ");
        lblname.setBounds(80, 120, 80, 30);
        add(lblname);

        txtname = new JTextField();
        txtname.setBounds(160, 120, 180, 35);
        add(txtname);

        lblDuration = new JLabel("Minutes: ");
        lblDuration.setBounds(370, 120, 90, 30);
        add(lblDuration);

        txtDuration = new JTextField();
        txtDuration.setBounds(460, 120, 150, 35);
        add(txtDuration);

        lblcalories = new JLabel("Calories: ");
        lblcalories.setBounds(640, 120, 90, 30);
        add(lblcalories);

        txtCalories = new JTextField();
        txtCalories.setBounds(730, 120, 150, 35);
        add(txtCalories);

        btnadd = new JButton("Add");
        btnadd.setBounds(350, 190, 130, 40);
        add(btnadd);

        btndelete = new JButton("Delete");
        btndelete.setBounds(520, 190, 130, 40);
        add(btndelete);

        btnback = new JButton("Back");
        btnback.setBounds(40, 35, 110, 35);
        add(btnback);
        
        btnback.addActionListener(this);
        btnadd.addActionListener(this);
        btndelete.addActionListener(this);
        
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblWorkouts = new JTable(model);
        tblWorkouts.setRowHeight(30);
        tblWorkouts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        scrollWorkouts = new JScrollPane(tblWorkouts);
        scrollWorkouts.setBounds(40, 270, 920, 380);
        add(scrollWorkouts);

        setTitle("Workouts");
        refreshTable();
    }

 
    private void refreshTable() {
        workoutManager.loadWorkouts(currentUserId);
        model.setRowCount(0);

        for (int i = 0; i < workoutManager.getWorkoutCount(); i++) {
            Workout w = workoutManager.getWorkout(i);

            String date = (w.getLoggedAt() == null) ? "-" : w.getLoggedAt().toString().replace("T", " ");

            model.addRow(new Object[]{
                w.getWorkoutId(),
                w.getName(),
                w.getDuration(),
                w.getCaloriesBurned(),
                date
            });
        }
    }

    private void clearFields() {
        txtname.setText("");
        txtDuration.setText("");
        txtCalories.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnadd) {

            String name = txtname.getText().trim();

            if (name.isEmpty() || txtDuration.getText().trim().isEmpty()
                    || txtCalories.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                        "Add Workout", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int duration = Integer.parseInt(txtDuration.getText().trim());
                double calories = Double.parseDouble(txtCalories.getText().trim());

                if (duration <= 0 || calories < 0) {
                    JOptionPane.showMessageDialog(this, "Minutes must be more than 0 and calories cannot be negative.",
                            "Add Workout", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (workoutManager.saveWorkout(currentUserId, name, duration, calories)) {
                    clearFields();
                    refreshTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to save workout. Check the database connection.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Minutes and calories must be numbers.",
                        "Add Workout", JOptionPane.WARNING_MESSAGE);
            }

        } else if (e.getSource() == btndelete) {

            int row = tblWorkouts.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a workout to delete.",
                        "Delete Workout", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int workoutId = (Integer) model.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(this, "Delete this workout?",
                    "Confirm", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
              
                if (workoutManager.deleteWorkout(currentUserId, workoutId)) {
                    refreshTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Workout not found.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } else if (e.getSource() == btnback) {
            MainDashboard app = new MainDashboard();
            app.setVisible(true);
            this.dispose();
        }
        
    }
}
