package com.mycompany.fitnesstrackerapp.ui;

import com.mycompany.fitnesstrackerapp.auth.AuthService;
import com.mycompany.fitnesstrackerapp.model.User;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.*;

public class LoginFormUI extends JFrame implements ActionListener {

    JLabel lblUsername, lblpassword, lblTitle;
    JPasswordField pfpassword;
    JTextField tfusername;
    JButton btnLogin, btnRegister;

    public LoginFormUI() {
        setLayout(null);
        setSize(1000, 700);
        setTitle("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("FITNESS TRACKER", SwingConstants.CENTER);
        lblTitle.setBounds(242, 80, 500, 70);
        add(lblTitle);

        lblUsername = new JLabel("USERNAME:");
        lblUsername.setBounds(250, 250, 150, 50);
        add(lblUsername);

        tfusername = new JTextField();
        tfusername.setBounds(400, 250, 250, 50);
        add(tfusername);

        lblpassword = new JLabel("PASSWORD:");
        lblpassword.setBounds(250, 330, 150, 50);
        add(lblpassword);

        pfpassword = new JPasswordField();
        pfpassword.setBounds(400, 330, 250, 50);
        add(pfpassword);

        btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(300, 430, 150, 50);
        add(btnLogin);
        btnLogin.addActionListener(this);

        btnRegister = new JButton("REGISTER");
        btnRegister.setBounds(470, 430, 150, 50);
        add(btnRegister);
        btnRegister.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRegister) {
            RegisterForm app = new RegisterForm();  
            app.setVisible(true);
            this.dispose();
        }

        if (e.getSource() == btnLogin) {

            String username = tfusername.getText().trim();
            String password = new String(pfpassword.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your username and password.",
                        "Login", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                User user = AuthService.login(username, password);

                if (user == null) {
                    JOptionPane.showMessageDialog(this, "Invalid username or password.",
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                    pfpassword.setText("");
                } else {
                    MainDashboard app = new MainDashboard();
                    app.setVisible(true);
                    this.dispose();
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
