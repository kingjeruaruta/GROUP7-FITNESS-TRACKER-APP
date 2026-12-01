package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.auth.AuthService;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.*;

public class RegisterForm extends JFrame implements ActionListener {

    JLabel lblTitle, lblName, lblUsername;
    JLabel lblEmail, lblPassword, lblConfirmPassword;

    JTextField tfName, tfUsername, tfEmail;

    JPasswordField pfPassword, pfConfirmPassword;

    JButton btnRegister, btnCancel;

    public RegisterForm() {

        setLayout(null);
        setSize(1000, 700);
        setTitle("Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("CREATE ACCOUNT", SwingConstants.CENTER);
        lblTitle.setBounds(242, 60, 500, 50);
        add(lblTitle);

        lblName = new JLabel("FULL NAME:");
        lblName.setBounds(200, 160, 150, 40);
        add(lblName);

        tfName = new JTextField();
        tfName.setBounds(400, 160, 250, 40);
        add(tfName);

        lblUsername = new JLabel("USERNAME:");
        lblUsername.setBounds(200, 220, 150, 40);
        add(lblUsername);

        tfUsername = new JTextField();
        tfUsername.setBounds(400, 220, 250, 40);
        add(tfUsername);

        lblEmail = new JLabel("EMAIL:");
        lblEmail.setBounds(200, 280, 150, 40);
        add(lblEmail);

        tfEmail = new JTextField();
        tfEmail.setBounds(400, 280, 250, 40);
        add(tfEmail);

        lblPassword = new JLabel("PASSWORD:");
        lblPassword.setBounds(200, 340, 150, 40);
        add(lblPassword);

        pfPassword = new JPasswordField();
        pfPassword.setBounds(400, 340, 250, 40);
        add(pfPassword);

        lblConfirmPassword = new JLabel("CONFIRM PASSWORD:");
        lblConfirmPassword.setBounds(200, 400, 180, 40);
        add(lblConfirmPassword);

        pfConfirmPassword = new JPasswordField();
        pfConfirmPassword.setBounds(400, 400, 250, 40);
        add(pfConfirmPassword);

        btnRegister = new JButton("SIGN UP");
        btnRegister.setBounds(300, 490, 150, 50);
        add(btnRegister);

        btnCancel = new JButton("CANCEL");
        btnCancel.setBounds(470, 490, 150, 50);
        add(btnCancel);

        btnRegister.addActionListener(this);
        btnCancel.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnCancel) {
            LoginFormUI app = new LoginFormUI();
            app.setVisible(true);
            this.dispose();
        }

        if (e.getSource() == btnRegister) {

            String name = tfName.getText().trim();
            String username = tfUsername.getText().trim();
            String email = tfEmail.getText().trim();
            String password = new String(pfPassword.getPassword());
            String confirm = new String(pfConfirmPassword.getPassword());

            if (name.isEmpty() || username.isEmpty() || email.isEmpty()
                    || password.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                        "Register", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!password.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.",
                        "Register", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                AuthService.register(username, name, email, password);

                JOptionPane.showMessageDialog(this, "Account created! You can now log in.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                LoginFormUI app = new LoginFormUI();
                app.setVisible(true);
                this.dispose();

            } catch (IllegalArgumentException ex) {
               
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Register", JOptionPane.WARNING_MESSAGE);

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
