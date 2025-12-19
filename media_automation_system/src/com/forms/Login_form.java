package com.forms;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import util.db.Media_system_db;

public class Login_form extends JFrame implements ActionListener {
    
    private JTextField userText = new JTextField();
    private JPasswordField passText = new JPasswordField();
    private JButton loginbtn = new JButton("Login");
    private JButton resetbtn = new JButton("Reset");
    private JButton exitbtn = new JButton("Exit");
    private JButton signupbtn=new JButton("sign up");

    public Login_form() {
        setTitle("Media Automation System - Login");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setLayout(null);
        setResizable(false);

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBounds(0, 0, 450, 100);
        headerPanel.setBackground(Color.BLACK);
        headerPanel.setLayout(null);
        
        JLabel title = new JLabel("MEDIA AUTOMATION SYSTEM", JLabel.CENTER);
        title.setBounds(0, 20, 450, 30);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);
        
        JLabel subtitle = new JLabel("Login to Your Account", JLabel.CENTER);
        subtitle.setBounds(0, 55, 450, 20);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setForeground(Color.WHITE);
        headerPanel.add(subtitle);
        
        add(headerPanel);

        // Login Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setBounds(50, 130, 350, 150);
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Username
        JLabel userl = new JLabel("Username:");
        userl.setFont(new Font("Arial", Font.BOLD, 12));
        userl.setForeground(Color.BLACK);
        userl.setBounds(30, 20, 100, 25);
        formPanel.add(userl);

        userText.setBounds(30, 45, 290, 30);
        userText.setFont(new Font("Arial", Font.PLAIN, 14));
        userText.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(userText);

        // Password
        JLabel passl = new JLabel("Password:");
        passl.setFont(new Font("Arial", Font.BOLD, 12));
        passl.setForeground(Color.BLACK);
        passl.setBounds(30, 85, 100, 25);
        formPanel.add(passl);

        passText.setBounds(30, 110, 290, 30);
        passText.setFont(new Font("Arial", Font.PLAIN, 14));
        passText.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(passText);

        add(formPanel);

        // Buttons Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(50, 300, 350, 40);
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setLayout(new GridLayout(1, 3, 10, 0));

        // Style Buttons
        loginbtn.setBackground(Color.BLUE);
        loginbtn.setForeground(Color.WHITE);
        loginbtn.setFont(new Font("Arial", Font.BOLD, 12));
        loginbtn.setFocusPainted(false);

        resetbtn.setBackground(Color.YELLOW);
        resetbtn.setForeground(Color.BLACK);
        resetbtn.setFont(new Font("Arial", Font.BOLD, 12));
        resetbtn.setFocusPainted(false);

        exitbtn.setBackground(Color.PINK);
        exitbtn.setForeground(Color.WHITE);
        exitbtn.setFont(new Font("Arial", Font.BOLD, 12));
        exitbtn.setFocusPainted(false);
        
        signupbtn.setBackground(Color.MAGENTA);
        signupbtn.setForeground(Color.WHITE);
        signupbtn.setFont(new Font("Arial", Font.BOLD, 12));
        signupbtn.setFocusPainted(false);

        buttonPanel.add(loginbtn);
        buttonPanel.add(resetbtn);
        buttonPanel.add(exitbtn);
        buttonPanel.add(signupbtn);

        add(buttonPanel);

        // Event Listeners - Using ActionListener as you prefer
        loginbtn.addActionListener(this);
        resetbtn.addActionListener(this);
        exitbtn.addActionListener(this);
        signupbtn.addActionListener(this);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == exitbtn) {
            System.exit(0);
        } 
        else if(e.getSource()==signupbtn){
        	openSignUpForm();
        	}
        
        else if (e.getSource() == resetbtn) {
            userText.setText("");
            passText.setText("");
        } 
        else if (e.getSource() == loginbtn) {
            authenticateUser();
        }
    }

   

	private void openSignUpForm(){
	
		    JFrame signupFrame = new JFrame("User Registration");
		    signupFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		    signupFrame.setSize(700, 600);
		    signupFrame.setLocationRelativeTo(this);
		    signupFrame.add(new Userform());
		    signupFrame.setVisible(true);
		    
		    // Optional: minimize the login window instead of closing it
		    // this.setVisible(false);
		}
		
	private void authenticateUser() {
        String username = userText.getText().trim();
        String password = new String(passText.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password");
            return;
        }

        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "SELECT UserID, FullName, Role FROM user WHERE username=? AND password=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                final String role = rs.getString("Role");
                final String fullName = rs.getString("FullName");
                final int userId = rs.getInt("UserID");
                
                JOptionPane.showMessageDialog(this, "Welcome " + fullName + "!");
                
                
                // Open main system
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        dispose();
                        new HomePage(fullName, role, userId);
                    }
                });
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error!");
        }
	}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Login_form();
            }
        });
    }
}