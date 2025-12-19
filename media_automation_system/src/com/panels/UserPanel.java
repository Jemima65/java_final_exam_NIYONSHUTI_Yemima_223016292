package com.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.forms.Login_form;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.db.Media_system_db;

public class UserPanel extends JPanel implements ActionListener {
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
    private JButton btnUpdate = new JButton("Update");
    private JButton btnDelete = new JButton("Delete");
    private JButton btnResetPass = new JButton("Reset Password");
    private JButton btnClear = new JButton("Clear");
    private JButton btnRefresh = new JButton("Refresh");
    private JButton btnViewLogs = new JButton("View Activity Logs");
    
    // Table
    private JTable table;
    private DefaultTableModel model;

    public UserPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Create form panel
        JPanel formPanel = createFormPanel();
        
        // Create table panel
        JPanel tablePanel = createTablePanel();

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // Load initial data
        refreshTable();
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setPreferredSize(new Dimension(450, 650));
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
        // First row of buttons
        btnAdd.setBounds(30, y, 120, 35);
        btnUpdate.setBounds(160, y, 120, 35);
        btnDelete.setBounds(290, y, 120, 35);
        y += 45;
        
        // Second row of buttons
        btnResetPass.setBounds(30, y, 120, 35);
        btnClear.setBounds(160, y, 120, 35);
        btnRefresh.setBounds(290, y, 120, 35);
        y += 45;
        
        // Third row - Activity Logs button
        btnViewLogs.setBounds(30, y, 380, 35);

        // Style buttons
        styleButton(btnAdd, Color.BLUE);
        styleButton(btnUpdate, Color.ORANGE);
        styleButton(btnDelete, Color.RED);
        styleButton(btnResetPass, Color.MAGENTA);
        styleButton(btnClear, Color.GRAY);
        styleButton(btnRefresh, Color.GREEN);
        styleButton(btnViewLogs, new Color(75, 0, 130)); // Purple

        // Add action listeners
        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnResetPass.addActionListener(this);
        btnClear.addActionListener(this);
        btnRefresh.addActionListener(this);
        btnViewLogs.addActionListener(this);

        // Add to panel
        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnResetPass);
        panel.add(btnClear);
        panel.add(btnRefresh);
        panel.add(btnViewLogs);
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.BLUE), "Users List"
        ));

        // Table setup - updated to include both date fields
        String[] columns = {"User ID", "Username", "Full Name", "Email", "Role", "Status", "Created Date", "Last Login"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Add selection listener
        table.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedUser();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            addUser();
        } else if (e.getSource() == btnUpdate) {
            updateUser();
        } else if (e.getSource() == btnDelete) {
            deleteUser();
        } else if (e.getSource() == btnResetPass) {
            resetPassword();
        } else if (e.getSource() == btnClear) {
            clearForm();
        } else if (e.getSource() == btnRefresh) {
            refreshTable();
        } else if (e.getSource() == btnViewLogs) {
            viewActivityLogs();
        }
    }

    private void addUser() {
        if (validateUserInput()) {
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
                    logActivity("USER_CREATED", "Created user: " + txtUsername.getText());
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding user: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void updateUser() {
        if (txtUserId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a user to update");
            return;
        }
        
        if (validateUserInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "UPDATE user SET Username=?, Email=?, FullName=?, Role=?, IsActive=? WHERE UserID=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtUsername.getText());
                ps.setString(2, txtEmail.getText());
                ps.setString(3, txtFullName.getText());
                ps.setString(4, cmbRole.getSelectedItem().toString());
                ps.setBoolean(5, "Active".equals(cmbStatus.getSelectedItem().toString()));
                ps.setInt(6, Integer.parseInt(txtUserId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "User updated successfully!");
                    logActivity("USER_UPDATED", "Updated user: " + txtUsername.getText());
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating user: " + ex.getMessage());
            }
        }
    }

    private void deleteUser() {
        if (txtUserId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete user: " + txtUsername.getText() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "DELETE FROM user WHERE UserID=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(txtUserId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "User deleted successfully!");
                    logActivity("USER_DELETED", "Deleted user: " + txtUsername.getText());
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + ex.getMessage());
            }
        }
    }

    private void resetPassword() {
        if (txtUserId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a user to reset password");
            return;
        }
        
        String newPassword = JOptionPane.showInputDialog(this, "Enter new password:");
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "UPDATE user SET Password=? WHERE UserID=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, newPassword.trim());
                ps.setInt(2, Integer.parseInt(txtUserId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Password reset successfully!");
                    logActivity("PASSWORD_RESET", "Reset password for user: " + txtUsername.getText());
                    txtPassword.setText(newPassword);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error resetting password: " + ex.getMessage());
            }
        }
    }

    private void viewActivityLogs() {
        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "SELECT l.LogID, u.Username, l.ActivityType, l.Description, l.CreatedAt " +
                        "FROM activity_log l " +
                        "JOIN user u ON l.UserID = u.UserID " +
                        "ORDER BY l.CreatedAt DESC LIMIT 100";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            
            StringBuilder logs = new StringBuilder("Recent Activity Logs:\n\n");
            while (rs.next()) {
                logs.append(String.format("[%s] %s - %s: %s\n",
                    rs.getTimestamp("CreatedAt"),
                    rs.getString("Username"),
                    rs.getString("ActivityType"),
                    rs.getString("Description")
                ));
            }
            
            JTextArea textArea = new JTextArea(logs.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, "Activity Logs", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading activity logs: " + ex.getMessage());
        }
    }

    private void refreshTable() {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            // Updated query to include both date fields
            String sql = "SELECT UserID, Username, FullName, Email, Role, IsActive, date, lastLogin FROM user ORDER BY date DESC";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            
            while (rs.next()) {
                String status = rs.getBoolean("IsActive") ? "Active" : "Inactive";
                model.addRow(new Object[]{
                    rs.getInt("UserID"),
                    rs.getString("Username"),
                    rs.getString("FullName"),
                    rs.getString("Email"),
                    rs.getString("Role"),
                    status,
                    rs.getTimestamp("date"),
                    rs.getTimestamp("lastLogin")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + ex.getMessage());
        }
    }

    private void loadSelectedUser() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtUserId.setText(model.getValueAt(row, 0).toString());
            txtUsername.setText(model.getValueAt(row, 1).toString());
            txtFullName.setText(model.getValueAt(row, 2).toString());
            txtEmail.setText(model.getValueAt(row, 3).toString());
            cmbRole.setSelectedItem(model.getValueAt(row, 4).toString());
            cmbStatus.setSelectedItem(model.getValueAt(row, 5).toString());
            txtPassword.setText(""); // Clear password for security
        }
    }

    private void clearForm() {
        txtUserId.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtEmail.setText("");
        txtFullName.setText("");
        cmbRole.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
    }

    private boolean validateUserInput() {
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

    private void logActivity(String activityType, String description) {
        try (Connection conn = Media_system_db.getConnection()) {
            
            String sql = "INSERT INTO activity_log (UserID, ActivityType, Description) VALUES (1, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, activityType);
            ps.setString(2, description);
            ps.executeUpdate();
        } catch (Exception ex) {
            System.out.println("Error logging activity: " + ex.getMessage());
        }
    }

    // Test method
    public static void main(String[] args) {
        JFrame frame = new JFrame("User Management Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
         new Login_form().setVisible(true);
    }
}