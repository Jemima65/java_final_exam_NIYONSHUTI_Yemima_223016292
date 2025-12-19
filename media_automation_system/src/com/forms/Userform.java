package com.forms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.panels.UserPanel;

import util.db.Media_system_db;

public class Userform extends JPanel implements ActionListener {
	// Form fields
    private JTextField txtUserId = new JTextField();
    private JTextField txtUsername = new JTextField();
    private JPasswordField txtPassword = new JPasswordField();
    private JTextField txtEmail = new JTextField();
    private JTextField txtFullName = new JTextField();
    private JComboBox<String> cmbRole = new JComboBox<>();
    private JComboBox<String> cmbStatus = new JComboBox<>();
    
 // Buttons
    private JButton btnAdd = new JButton("Add User");
    private JButton exitbtn = new JButton("Exit");
 
    public Userform() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Create form panel
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(50, 300, 350, 40);
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setLayout(new GridLayout(1, 3, 10, 0));
        
        exitbtn.setBackground(Color.RED);
        exitbtn.setForeground(Color.WHITE);
        exitbtn.setFont(new Font("Arial", Font.BOLD, 12));
        exitbtn.setFocusPainted(false);
        exitbtn.addActionListener(this);
        buttonPanel.add(exitbtn);
        add(buttonPanel,BorderLayout.SOUTH);

     
    }
    

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setPreferredSize(new Dimension(650,450));
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.BLUE), "User Management"
        ));

        int y = 40;
        
        // User ID
        addFormField(formPanel, "User ID:", txtUserId, y, false); 
        y += 50;
        
        // Username
        addFormField(formPanel, "Username:", txtUsername, y, true);
        y += 50;
        
        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, y, 100, 25);
        passLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(passLabel);
        
        txtPassword.setBounds(140, y, 250, 25);
        txtPassword.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(txtPassword);
        y += 50;
        
        // Email
        addFormField(formPanel, "Email:", txtEmail, y, true);
        y += 50;
        
        // Full Name
        addFormField(formPanel, "Full Name:", txtFullName, y, true);
        y += 50;
        
        // Role
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setBounds(30, y, 100, 25);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(roleLabel);
        
        cmbRole.setBounds(140, y, 250, 25);
        cmbRole.addItem("Admin");
        cmbRole.addItem("Editor");
        cmbRole.addItem("Author");
        cmbRole.addItem("Reader");
        formPanel.add(cmbRole);
        y += 50;
        
        // Status
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(30, y, 100, 25);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(statusLabel);
        
        cmbStatus.setBounds(140, y, 250, 25);
        cmbStatus.addItem("Active");
        cmbStatus.addItem("Inactive");
        formPanel.add(cmbStatus);
        y += 60;

        // Create buttons
        createFormButtons(formPanel, y);

        return formPanel;
    }

    private void addFormField(JPanel formPanel, String label, JTextField field, int y, boolean enabled) {
        JLabel lbl = new JLabel(label);
        lbl.setBounds(30, y, 100, 25);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(lbl);

        field.setBounds(140, y, 250, 25);
        field.setEnabled(enabled);
        field.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(field);
    }

    private void createFormButtons(JPanel panel, int y) {
    	 y += 45;
        btnAdd.setBounds(30, y, 120, 35);
     // Add action listeners
        btnAdd.addActionListener(this);
        
     // Add to panel
        panel.add(btnAdd);
        exitbtn.setBounds(160, y, 120, 35);
        panel.add(exitbtn);
        }
    

	@Override
	public void actionPerformed(ActionEvent e){
			if (e.getSource() == exitbtn) {
	            System.exit(0);
	        } 
		
	else if (e.getSource() == btnAdd) {
            addUser();
        }}
        private void addUser() {
            if (UserInput()) {
                try (Connection conn = Media_system_db.getConnection()) {
                	String sql = "INSERT INTO user (Username, Password, Email, FullName, Role, IsActive, date, lastLogin) VALUES (?, ?, ?, ?, ?, ?, NOW(), DEFAULT)";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, txtUsername.getText());
                    ps.setString(2, new String(txtPassword.getPassword()));
                    ps.setString(3, txtEmail.getText());
                    ps.setString(4, txtFullName.getText());
                    ps.setString(5, cmbRole.getSelectedItem().toString());
                    ps.setBoolean(6, "Active".equals(cmbStatus.getSelectedItem().toString()));
                    
                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this, "User added successfully!");
                        
                        
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error adding user: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        }
        private boolean UserInput() {
            if (txtUsername.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter username");
                return false;
            }
            if (btnAdd.getBackground() == Color.BLUE && new String(txtPassword.getPassword()).isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter password for new user");
                return false;
            }
            if (txtFullName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter full name");
                return false;
            }
            return true;
        }
        public static void main(String[] args) {
            JFrame frame = new JFrame("User Management Panel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 700);
            new Login_form().setVisible(true);
        }

}
