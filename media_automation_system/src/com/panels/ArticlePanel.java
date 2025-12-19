package com.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.forms.Login_form;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.db.Media_system_db;

public class ArticlePanel extends JPanel implements ActionListener {
    // Form components
    private JTextField txtId = new JTextField();
    private JTextField txtTitle = new JTextField();
    private JTextArea txtContent = new JTextArea();
    private JComboBox<String> cmbCategory = new JComboBox<>();
    private JTextField txtPrice = new JTextField();
    private JComboBox<String> cmbStatus = new JComboBox<>();
    private JTextField txtCreatedAt = new JTextField();

    // Buttons
    private JButton btnAdd = new JButton("Add Article");
    private JButton btnUpdate = new JButton("Update");
    private JButton btnDelete = new JButton("Delete");
    private JButton btnClear = new JButton("Clear");
    private JButton btnRefresh = new JButton("Refresh");

    // Table
    private JTable table;
    private DefaultTableModel model;
    private String userRole;

    public ArticlePanel(String userRole) {
        this.userRole = userRole;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Create form panel
        JPanel formPanel = FormPanel();
        
        // Create table panel
        JPanel tablePanel = TablePanel();

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // Load categories and initial data
        loadCategories();
        refreshTable();
        
        // Apply role-based access control
        RoleBasedAccess();
    }

    private JPanel FormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setPreferredSize(new Dimension(400, 600));
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.BLUE), "Article Details"
        ));

        int y = 40;
        
        // Article ID
        addFormField("Article ID:", txtId, y, false); 
        y += 50;
        
        // Title
        addFormField("Title:", txtTitle, y, true);
        y += 50;
        
        // Content
        addTextAreaField("Content:", txtContent, y);
        y += 100;
        
        // Category
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setBounds(30, y, 100, 25);
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(categoryLabel);
        
        cmbCategory.setBounds(140, y, 200, 25);
        formPanel.add(cmbCategory);
        y += 50;
        
        // Price
        addFormField("Price:", txtPrice, y, true);
        y += 50;
        
        // Status
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(30, y, 100, 25);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(statusLabel);
        
        cmbStatus.setBounds(140, y, 200, 25);
        cmbStatus.addItem("Draft");
        cmbStatus.addItem("Published");
        cmbStatus.addItem("Archived");
        formPanel.add(cmbStatus);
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
        lbl.setBounds(30, y, 100, 25);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        add(lbl);

        field.setBounds(140, y, 200, 25);
        field.setEnabled(enabled);
        field.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(field);
    }

    private void addTextAreaField(String label, JTextArea area, int y) {
        JLabel lbl = new JLabel(label);
        lbl.setBounds(30, y, 100, 25);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        add(lbl);

        area.setBounds(140, y, 200, 80);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBounds(140, y, 200, 80);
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
            BorderFactory.createLineBorder(Color.BLUE), "Articles List"
        ));

        // Table setup
        String[] columns = {"ID", "Title", "Category", "Price", "Status", "Created Date"};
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
                    loadSelectedArticle();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private void loadCategories() {
        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "SELECT category FROM category";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            cmbCategory.removeAllItems();
            cmbCategory.addItem(""); // Empty option
            while (rs.next()) {
                cmbCategory.addItem(rs.getString("category"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading categories: " + e.getMessage());
        }
    }

    private void RoleBasedAccess() {
        if ("Reader".equals(userRole)) {
            // Readers can only view, not modify
            btnAdd.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
            btnAdd.setToolTipText("Readers cannot add articles");
            btnUpdate.setToolTipText("Readers cannot update articles");
            btnDelete.setToolTipText("Readers cannot delete articles");
            
            // Make form fields read-only
            txtTitle.setEnabled(false);
            txtContent.setEnabled(false);
            txtPrice.setEnabled(false);
            cmbCategory.setEnabled(false);
            cmbStatus.setEnabled(false);
        }
        
        // Add more role-based restrictions as needed
        if ("Author".equals(userRole)) {
            // Authors might have some restrictions
            // For now, they have full access to their own articles
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            addArticle();
        } else if (e.getSource() == btnUpdate) {
            updateArticle();
        } else if (e.getSource() == btnDelete) {
            deleteArticle();
        } else if (e.getSource() == btnClear) {
            clearForm();
        } else if (e.getSource() == btnRefresh) {
            refreshTable();
        }
    }

    private void addArticle() {
        if (validateArticleInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "INSERT INTO article (Title, Content, Category, Price, Status) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtTitle.getText());
                ps.setString(2, txtContent.getText());
                ps.setString(3, cmbCategory.getSelectedItem().toString());
                ps.setDouble(4, Double.parseDouble(txtPrice.getText()));
                ps.setString(5, cmbStatus.getSelectedItem().toString());
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Article added successfully!");
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding article: " + ex.getMessage());
            }
        }
    }

    private void updateArticle() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an article to update");
            return;
        }
        
        if (validateArticleInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "UPDATE article SET Title=?, Content=?, Category=?, Price=?, Status=? WHERE ArticleID=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtTitle.getText());
                ps.setString(2, txtContent.getText());
                ps.setString(3, cmbCategory.getSelectedItem().toString());
                ps.setDouble(4, Double.parseDouble(txtPrice.getText()));
                ps.setString(5, cmbStatus.getSelectedItem().toString());
                ps.setInt(6, Integer.parseInt(txtId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Article updated successfully!");
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating article: " + ex.getMessage());
            }
        }
    }

    private void deleteArticle() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an article to delete");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this article?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "DELETE FROM article WHERE ArticleID=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(txtId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Article deleted successfully!");
                    clearForm();
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting article: " + ex.getMessage());
            }
        }
    }

    private void refreshTable() {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT ArticleID, Title, Category, Price, Status, CreatedAt FROM article ORDER BY CreatedAt DESC";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("ArticleID"),
                    rs.getString("Title"),
                    rs.getString("Category"),
                    String.format("$%.2f", rs.getDouble("Price")),
                    rs.getString("Status"),
                    rs.getTimestamp("CreatedAt")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading articles: " + ex.getMessage());
        }
    }

    private void loadSelectedArticle() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtId.setText(model.getValueAt(row, 0).toString());
            txtTitle.setText(model.getValueAt(row, 1).toString());
            cmbCategory.setSelectedItem(model.getValueAt(row, 2).toString());
            
            // Remove dollar sign from price
            String price = model.getValueAt(row, 3).toString().replace("$", "");
            txtPrice.setText(price);
            
            cmbStatus.setSelectedItem(model.getValueAt(row, 4).toString());
            
            // For demo, we don't load content. In real system, you'd query the full article
            txtContent.setText("Content loaded for article: " + model.getValueAt(row, 1).toString());
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTitle.setText("");
        txtContent.setText("");
        txtPrice.setText("");
        cmbCategory.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        txtCreatedAt.setText("");
    }

    private boolean validateArticleInput() {
        if (txtTitle.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter article title");
            return false;
        }
        if (txtContent.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter article content");
            return false;
        }
        if (cmbCategory.getSelectedItem() == null || cmbCategory.getSelectedItem().toString().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a category");
            return false;
        }
        try {
            Double.parseDouble(txtPrice.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid price");
            return false;
        }
        return true;
    }

    // Test method
    public static void main(String[] args) {
        JFrame frame = new JFrame("Article Management Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        //frame.add(new ArticlePanel("Admin")); // Test with different roles
        new Login_form().setVisible(true);;
    }
}