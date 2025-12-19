package com.forms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class HomePage extends JFrame implements ActionListener {
    private String userName;
    private String userRole;
    private int userId;
    
    private JButton continueBtn = new JButton("Continue to Main System");
    private JButton logoutBtn = new JButton("Logout");

    public HomePage(String userName, String userRole, int userId) {
        this.userName = userName;
        this.userRole = userRole;
        this.userId = userId;
        
        setTitle("Media Automation System - Welcome");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        initComponents();
        setVisible(true);
    }
    
    private void initComponents() {
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.BLACK);
        headerPanel.setPreferredSize(new Dimension(700, 60));
        
        JLabel title = new JLabel("MEDIA AUTOMATION SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Main Content
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        mainPanel.setBackground(Color.WHITE);
        
        // Welcome Message
        JLabel welcomeLabel = new JLabel("Welcome, " + userName + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(Color.BLUE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Role Information
        JLabel roleLabel = new JLabel("Your Role: " + userRole.toUpperCase());
        roleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        roleLabel.setForeground(Color.DARK_GRAY);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Description
        JTextArea descriptionArea = new JTextArea(getRoleDescription(userRole));
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        descriptionArea.setForeground(Color.BLACK);
        descriptionArea.setBackground(Color.WHITE);
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Features List
        JLabel featuresTitle = new JLabel("Available Features:");
        featuresTitle.setFont(new Font("Arial", Font.BOLD, 16));
        featuresTitle.setForeground(Color.BLUE);
        featuresTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextArea featuresArea = new JTextArea(getAvailableFeatures(userRole));
        featuresArea.setFont(new Font("Arial", Font.PLAIN, 14));
        featuresArea.setForeground(Color.BLACK);
        featuresArea.setBackground(Color.WHITE);
        featuresArea.setEditable(false);
        featuresArea.setLineWrap(true);
        featuresArea.setWrapStyleWord(true);
        featuresArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        featuresArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        
        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        continueBtn.setBackground(Color.BLUE);
        continueBtn.setForeground(Color.WHITE);
        continueBtn.setFont(new Font("Arial", Font.BOLD, 12));
        continueBtn.addActionListener(this);
        
        logoutBtn.setBackground(Color.RED);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
        logoutBtn.addActionListener(this);
        
        buttonPanel.add(continueBtn);
        buttonPanel.add(logoutBtn);
        
        // Add components
        mainPanel.add(welcomeLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(roleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        mainPanel.add(descriptionArea);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(featuresTitle);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(featuresArea);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        mainPanel.add(buttonPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(Color.LIGHT_GRAY);
        footerPanel.setPreferredSize(new Dimension(700, 30));
        
        JLabel footerLabel = new JLabel("System Dashboard - Entry Point", JLabel.CENTER);
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        footerPanel.add(footerLabel);
        
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private String getRoleDescription(String role) {
        switch (role.toLowerCase()) {
            case "admin":
                return "You have full administrative access to the system. You can manage users, content, categories, tags, advertisements, and view all system reports.";
            case "editor":
                return "As an editor, you can create, edit, approve, and publish articles. You can also manage categories, tags, and moderate comments.";
            case "author":
                return "As an author, you can write and submit articles for review. You can manage your own articles and view comments on your published work.";
            case "reader":
                return "As a reader, you can browse articles, read content, and view advertisements. You have read-only access to most features.";
            default:
                return "General user access to the media system.";
        }
    }
    
    private String getAvailableFeatures(String role) {
        switch (role.toLowerCase()) {
            case "admin":
                return "- User Management\n- Categories Management\n- Articles Management\n- Tags Management\n- Advertisement Management\n- Comments Management\n- System Reports\n- All System Features";
            case "editor":
                return "- Articles Management (Create/Edit/Approve)\n- Browse Articles\n- Advertisement Viewing\n- Comments Management\n- Category Management\n- Tag Management";
            case "author":
                return "- Articles Management (Create/Edit own articles)\n- Browse Articles\n- Advertisement Viewing\n- Comments Management (View own article comments)";
            case "reader":
                return "- Browse Articles\n- Advertisement Viewing\n- Read-only access to all content";
            default:
                return "- Basic browsing features";
        }
    }
    
    private void openMainSystem() {
        // Close the dashboard
        dispose();
        
        // Open the main Media_system window
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Media_system(userRole, userName, userId);
            }
        });
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == continueBtn) {
            openMainSystem();
        } 
        else if (e.getSource() == logoutBtn) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout Confirmation",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new Login_form();
            }
        }
    }
}