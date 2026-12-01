package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.auth.AuthService;
import com.mycompany.fitnesstrackerapp.model.User;
import com.mycompany.fitnesstrackerapp.profile.UserProfile;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.*;

public class SettingsPanel extends JFrame implements ActionListener {

    private JLabel hdrSettings, lblProfile, lblName, lblUsername;
    private JLabel lblPassword, lblCurrent, lblNew, lblConfirm;
    private JTextField txtName, txtUsername;
    private JPasswordField txtCurrent, txtNew, txtConfirm;
    private JButton btnSaveProfile, btnChangePassword, btnLogout, btnBack;

    private User currentUser = AuthService.getCurrentUser();

    public SettingsPanel() {
        setTitle("Settings");
        setSize(1000, 700);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        hdrSettings = new JLabel("SETTINGS", SwingConstants.CENTER);
        hdrSettings.setBounds(292, 30, 400, 50);
        add(hdrSettings);

        // ---------- Profile ----------
        lblProfile = new JLabel("Profile");
        lblProfile.setBounds(150, 90, 400, 35);
        add(lblProfile);

        lblName = new JLabel("Name: ");
        lblName.setBounds(150, 145, 200, 30);
        add(lblName);

        txtName = new JTextField();
        txtName.setBounds(350, 145, 400, 35);
        add(txtName);

        lblUsername = new JLabel("Username: ");
        lblUsername.setBounds(150, 200, 200, 30);
        add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(350, 200, 400, 35);
        add(txtUsername);

        btnSaveProfile = new JButton("Save Profile");
        btnSaveProfile.setBounds(350, 255, 180, 40);
        add(btnSaveProfile);

        // ---------- Change Password ----------
        lblPassword = new JLabel("Change Password");
        lblPassword.setBounds(150, 330, 400, 35);
        add(lblPassword);

        lblCurrent = new JLabel("Current Password: ");
        lblCurrent.setBounds(150, 385, 200, 30);
        add(lblCurrent);

        txtCurrent = new JPasswordField();
        txtCurrent.setBounds(350, 385, 400, 35);
        add(txtCurrent);

        lblNew = new JLabel("New Password: ");
        lblNew.setBounds(150, 440, 200, 30);
        add(lblNew);

        txtNew = new JPasswordField();
        txtNew.setBounds(350, 440, 400, 35);
        add(txtNew);

        lblConfirm = new JLabel("Confirm Password: ");
        lblConfirm.setBounds(150, 495, 200, 30);
        add(lblConfirm);

        txtConfirm = new JPasswordField();
        txtConfirm.setBounds(350, 495, 400, 35);
        add(txtConfirm);

        btnChangePassword = new JButton("Change Password");
        btnChangePassword.setBounds(350, 545, 220, 40);
        add(btnChangePassword);

        // ---------- Back ----------
        btnBack = new JButton("BACK");
        btnBack.setBounds(50, 595, 150, 40);
        add(btnBack);
        btnBack.addActionListener(this);
        
        // ---------- Logout ----------
        btnLogout = new JButton("Logout");
        btnLogout.setBounds(800, 595, 150, 40);
        add(btnLogout);

        btnSaveProfile.addActionListener(this);
        btnChangePassword.addActionListener(this);
        btnLogout.addActionListener(this);

        txtName.setText(currentUser.getName());
        txtUsername.setText(currentUser.getUsername());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSaveProfile) {

            try {
                UserProfile.updateProfile(currentUser, txtName.getText(), txtUsername.getText());

                JOptionPane.showMessageDialog(this, "Profile updated!",
                        "Settings", JOptionPane.INFORMATION_MESSAGE);

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Settings", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == btnChangePassword) {

            String current = new String(txtCurrent.getPassword());
            String newPass = new String(txtNew.getPassword());
            String confirm = new String(txtConfirm.getPassword());

            if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all password fields.",
                        "Settings", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!newPass.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "New password and confirm password do not match.",
                        "Settings", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                UserProfile.changePassword(currentUser, current, newPass);

                txtCurrent.setText("");
                txtNew.setText("");
                txtConfirm.setText("");

                JOptionPane.showMessageDialog(this, "Password changed!",
                        "Settings", JOptionPane.INFORMATION_MESSAGE);

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Settings", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == btnLogout) {
            AuthService.logout();
            LoginFormUI app = new LoginFormUI();
            app.setVisible(true);
            this.dispose();
        } else if (e.getSource() == btnBack) {
            MainDashboard app = new MainDashboard();
            app.setVisible(true);
            this.dispose();
        }
    }
}
