package com.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.forms.Login_form;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.db.Media_system_db;

public class CategoryPanel extends JPanel implements ActionListener {
    // Form fields
    private JTextField txtId = new JTextField();
    private JTextField txtCategory = new JTextField();
    private JTextArea txtDescription = new JTextArea();
    private JTextField txtURL = new JTextField(); 
    private JTextField txtCreatedAt = new JTextField();

    // Buttons
    private JButton btnAdd = new JButton("Add Category");
    private JButton btnUpdate = new JButton("Update");
    private JButton btnDelete = new JButton("Delete");
    private JButton btnClear = new JButton("Clear");
    private JButton btnRefresh = new JButton("Refresh");

    // Table
    private JTable table;
    private DefaultTableModel model;
    private String userRole;

    public CategoryPanel(String userRole) {
        this.userRole = userRole;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Create form panel
        JPanel formPanel = FormPanel();
        
        // Create table panel
        JPanel tablePanel = TablePanel();

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // Load initial data
        refreshTable();
        
        // Apply role-based access control
        Access();
    }

    private JPanel FormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setPreferredSize(new Dimension(400, 550));
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.BLUE), "Category Details"
        ));

        int y = 40;
        
        // Category ID
        addFormField("Category ID:", txtId, y, false); 
        y += 50;
        
        // Category Name
        addFormField("Category Name:", txtCategory, y, true);
        y += 50;
        
        // Description
        addTextAreaField("Description:", txtDescription, y);
        y += 100;
        
        // URL
        addFormField("URL:", txtURL, y, true);
        y += 50;
        
        // Created At
        addFormField("Created At:", txtCreatedAt, y, false);
        y += 60;

        // Create buttons
        FormButtons(formPanel, y);

        return formPanel;
    }

    private void addFormField(String label, JTextField field, int y, boolean enabled) {
        JLabel lbl = new JLabel(label);
        lbl.setBounds(30, y, 120, 25);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        add(lbl);

        field.setBounds(160, y, 200, 25);
        field.setEnabled(enabled);
        field.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(field);
    }

    private void addTextAreaField(String label, JTextArea area, int y) {
        JLabel lbl = new JLabel(label);
        lbl.setBounds(30, y, 120, 25);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        add(lbl);

        area.setBounds(160, y, 200, 80);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBounds(160, y, 200, 80);
        add(scrollPane);
    }

    private void FormButtons(JPanel panel, int y) {
        btnAdd.setBounds(30, y, 120, 35);
        btnUpdate.setBounds(160, y, 120, 35);
        btnDelete.setBounds(290, y, 120, 35);
        y += 45;
        
        btnClear.setBounds(30, y, 180, 35);
        btnRefresh.setBounds(220, y, 180, 35);

        // Style buttons
        styleButton(btnAdd, Color.BLUE);
        styleButton(btnUpdate, Color.ORANGE);
        styleButton(btnDelete, Color.RED);
        styleButton(btnClear, Color.GRAY);
        styleButton(btnRefresh, Color.GREEN);

        // Add action listeners
        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);
        btnRefresh.addActionListener(this);

        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        panel.add(btnRefresh);
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
    }

    private JPanel TablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.BLUE), "Categories List"
        ));

        // Table setup
        String[] columns = {"Category ID", "Category Name", "Description", "URL", "Created Date"};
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
                    loadSelectedCategory();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private void Access() {
        if ("Reader".equals(userRole)) {
            // Readers can only view, not modify categories
            btnAdd.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
            btnAdd.setToolTipText("Readers cannot add categories");
            btnUpdate.setToolTipText("Readers cannot update categories");
            btnDelete.setToolTipText("Readers cannot delete categories");
            
            // Make form fields read-only
            txtCategory.setEnabled(false);
            txtDescription.setEnabled(false);
            txtURL.setEnabled(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            addCategory();
        } else if (e.getSource() == btnUpdate) {
            updateCategory();
        } else if (e.getSource() == btnDelete) {
            deleteCategory();
        } else if (e.getSource() == btnClear) {
            clearForm();
        } else if (e.getSource() == btnRefresh) {
            refreshTable();
        }
    }

    private void addCategory() {
        if (validateCategoryInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "INSERT INTO category (category, descriptions, URL) VALUES (?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtCategory.getText());
                ps.setString(2, txtDescription.getText());
                ps.setString(3, txtURL.getText());
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Category added successfully!");
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding category: " + ex.getMessage());
            }
        }
    }

    private void updateCategory() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a category to update");
            return;
        }
        
        if (validateCategoryInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "UPDATE category SET category=?, descriptions=?, URL=? WHERE ID=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtCategory.getText());
                ps.setString(2, txtDescription.getText());
                ps.setString(3, txtURL.getText());
                ps.setInt(4, Integer.parseInt(txtId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Category updated successfully!");
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating category: " + ex.getMessage());
            }
        }
    }

    private void deleteCategory() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a category to delete");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this category?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "DELETE FROM category WHERE ID=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(txtId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Category deleted successfully!");
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting category: " + ex.getMessage());
            }
        }
    }

    private void refreshTable() {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT ID, category, descriptions, URL, createdAt FROM category ORDER BY createdAt DESC";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("ID"),
                    rs.getString("category"),
                    rs.getString("descriptions"),
                    rs.getString("URL"),
                    rs.getTimestamp("createdAt")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading categories: " + ex.getMessage());
        }
    }

    private void loadSelectedCategory() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtId.setText(model.getValueAt(row, 0).toString());
            txtCategory.setText(model.getValueAt(row, 1).toString());
            txtDescription.setText(model.getValueAt(row, 2).toString());
            txtURL.setText(model.getValueAt(row, 3).toString());
            txtCreatedAt.setText(model.getValueAt(row, 4).toString());
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtCategory.setText("");
        txtDescription.setText("");
        txtURL.setText("");
        txtCreatedAt.setText("");
    }

    private boolean validateCategoryInput() {
        if (txtCategory.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter category name");
            return false;
        }
        return true;
    }

    // Test method
    public static void main(String[] args) {
        JFrame frame = new JFrame("Category Management Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.add(new Login_form()); // Test with different roles
        frame.setVisible(true);
    }
}