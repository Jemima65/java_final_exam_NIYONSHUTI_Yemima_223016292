package com.forms;

import javax.swing.*;

import com.panels.AdvertisementPanel;
import com.panels.ArticlePanel;
import com.panels.ArticleViewPanel;
import com.panels.CategoryPanel;
import com.panels.CommentPanel;
import com.panels.SystemReportsPanel;
import com.panels.TagsPanel;
import com.panels.UserPanel;
import java.awt.*;
import java.awt.event.*;

public class Media_system extends JFrame implements ActionListener {
    private JTabbedPane tabs = new JTabbedPane();
    private String userRole;
    private String userName;
    private int userId;
    private JButton logoutBtn = new JButton("Logout");

    public Media_system(String role, String userName, int userId) {
        this.userRole = role;
        this.userName = userName;
        this.userId = userId;
        
        setTitle("Media Automation System  Welcome " + userName);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Header();
       MainTabs();
        setVisible(true);
    }

    private void Header() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.BLACK);
        headerPanel.setPreferredSize(new Dimension(1200, 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // System title
        JLabel titleLabel = new JLabel("MEDIA AUTOMATION SYSTEM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        // User info
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(Color.BLACK);
        
        JLabel userInfo = new JLabel("Welcome: " + userName + " (" + userRole + ")");
        userInfo.setFont(new Font("Arial", Font.PLAIN, 14));
        userInfo.setForeground(Color.WHITE);
        
        logoutBtn.setBackground(Color.RED);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        logoutBtn.addActionListener(this);

        userPanel.add(userInfo);
        userPanel.add(logoutBtn);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void MainTabs() {
        tabs.setBackground(Color.WHITE);
        tabs.setFont(new Font("Arial", Font.BOLD, 12));
        
        // admin-only tabs
        if ("admin".equals(userRole)) {
            tabs.add("User Management", new UserPanel());
            tabs.add("Categories Management", new CategoryPanel(userRole));
            tabs.add("Articles Management", new ArticlePanel(userRole));
            tabs.add("Tags Management", new TagsPanel(userRole));
            tabs.add("Advertisement", new AdvertisementPanel(userRole));
            tabs.add("Comments Management", new CommentPanel(userRole));
            tabs.add("System Reports",new SystemReportsPanel());
            }
        else if("author".equals(userRole)) {
            tabs.add("Articles Management", new ArticlePanel(userRole));
            tabs.add("Browse Articles", new ArticleViewPanel(userId, userRole));
            tabs.add("Advertisement", new AdvertisementPanel(userRole));
            tabs.add("Comments Management", new CommentPanel(userRole));
        }
        else if("editor".equals(userRole)) {
            tabs.add("Articles Management", new ArticlePanel(userRole));
            tabs.add("Browse Articles", new ArticleViewPanel(userId, userRole));
            tabs.add("Advertisement", new AdvertisementPanel(userRole));
            tabs.add("Comments Management", new CommentPanel(userRole));
        }
        else if("reader".equals(userRole)) {
            tabs.add("Browse Articles", new ArticleViewPanel(userId, userRole));
            tabs.add("Advertisement", new AdvertisementPanel(userRole));
        }
    
        
        
        add(tabs, BorderLayout.CENTER);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutBtn) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", "Logout Confirmation", 
                JOptionPane.YES_NO_OPTION);
                
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new Login_form();
            }
        }
    }

    // Main method for testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // Test the system directly
                new Login_form();
            }
        });
    }
}