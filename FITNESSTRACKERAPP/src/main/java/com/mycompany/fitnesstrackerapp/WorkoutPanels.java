/**
 * WorkoutPanel
 * Author: Alexa Olaes
 * Description: UI panel for logging and displaying workouts.
 *              Lets the user enter workout name, duration, and calories burned,
 *              and shows the list of saved workouts.
 */
package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.model.Workout;
import com.mycompany.fitnesstrackerapp.workout.WorkoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class WorkoutPanels extends JFrame implements ActionListener {

    private JLabel hdrworkout, lblname, lblcalories, lblDuration;
    private JTextField txtname, txtDuration, txtCalories;
    private JButton btnadd, btndelete;
    private JTable tblWorkouts;
    private JScrollPane scrollWorkouts;
    private DefaultTableModel model;
    private static final String columns[] = {"ID", "Name", "Duration (min)", "Calories Burned"};
    private WorkoutManager manager = new WorkoutManager();

    WorkoutPanels(){
        setSize(1000,700);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        hdrworkout = new JLabel("WORKOUT");
        hdrworkout.setBounds(450,20,200,30);
        add(hdrworkout);

        lblname = new JLabel("Name: ");
        lblname.setBounds(30, 70, 60, 20);
        add(lblname);

        txtname = new JTextField();
        txtname.setBounds(90, 70, 150,25);
        add(txtname);

        lblDuration = new JLabel("Minutes: ");
        lblDuration.setBounds(270, 70, 75, 20);
        add(lblDuration);

        txtDuration = new JTextField();
        txtDuration.setBounds(345,70,150,25);
        add(txtDuration);

        lblcalories = new JLabel("Calories: ");
        lblcalories.setBounds(525,70,75,20);
        add(lblcalories);

        txtCalories = new JTextField();
        txtCalories.setBounds(600,70,150,25);
        add(txtCalories);

        btnadd = new JButton("Add");
        btnadd.setBounds(390,110,100,30);
        add(btnadd);

        btndelete = new JButton("Delete");
        btndelete.setBounds(510,110,100,30);
        add(btndelete);

        btnadd.addActionListener(this);
        btndelete.addActionListener(this);

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblWorkouts = new JTable(model);
        tblWorkouts.setRowHeight(24);
        tblWorkouts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        scrollWorkouts = new JScrollPane(tblWorkouts);
        scrollWorkouts.setBounds(30, 160, 920, 450);
        add(scrollWorkouts);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnadd) {
            String name = txtname.getText().trim();

           
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a workout name.");
                return;
            }

            try {
                // Kunin ang laman ng fields
                int duration = Integer.parseInt(txtDuration.getText().trim());
                double calories = Double.parseDouble(txtCalories.getText().trim());

                if (duration <= 0 || calories < 0) {
                    JOptionPane.showMessageDialog(this, "Minutes must be more than 0 and Calories cannot be negative.");
                    return;
                }

                manager.addWorkout(name, duration, calories);   
                loadWorkouts();                                 

              
                txtname.setText("");
                txtDuration.setText("");
                txtCalories.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Minutes and Calories must be numbers.");
            }

        } else if (e.getSource() == btndelete) {
            int row = tblWorkouts.getSelectedRow();

          
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a workout in the table.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this, "Delete this workout?", "Confirm", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                int id = (int) model.getValueAt(row, 0);   
                manager.deleteWorkout(id);                 
                loadWorkouts();                             
            }
        }
    }

 
    private void loadWorkouts() {
        model.setRowCount(0);  
        for (Workout w : manager.getAllWorkouts()) {
            model.addRow(new Object[]{
                w.getWorkoutId(),
                w.getName(),
                w.getDuration(),
                w.getCaloriesBurned()
            });
        }
    }

    public static void main(String[] args) {
        WorkoutPanels app = new WorkoutPanels();
        app.setVisible(true);
    }
}

}


