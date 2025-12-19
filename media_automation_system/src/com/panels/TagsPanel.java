package com.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.db.Media_system_db;

public class TagsPanel extends JPanel implements ActionListener {
    private JTextField txtId = new JTextField();
    private JTextField txtTagName = new JTextField();
    private JTextField txtSlug = new JTextField();
    private JTextArea txtDescription = new JTextArea();
    
    private JButton btnAdd = new JButton("Add Tag");
    private JButton btnUpdate = new JButton("Update");
    private JButton btnDelete = new JButton("Delete");
    private JButton btnClear = new JButton("Clear");
    
    private JTable table;
    private DefaultTableModel model;
    private String userRole;

    public TagsPanel(String userRole) {
        this.userRole = userRole;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel formPanel = createFormPanel();
        JPanel tablePanel = createTablePanel();

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        refreshTable();
        applyRoleBasedAccess();
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setPreferredSize(new Dimension(400, 400));
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createTitledBorder("Tag Details"));

        int y = 40;
        
        // Tag ID
        addFormField(formPanel, "Tag ID:", txtId, y, false); 
        y += 50;
        
        // Tag Name
        addFormField(formPanel, "Tag Name:", txtTagName, y, true);
        y += 50;
        
        // Slug
        addFormField(formPanel, "Slug:", txtSlug, y, true);
        y += 50;
        
        // Description
        JLabel descLabel = new JLabel("Description:");
        descLabel.setBounds(30, y, 100, 25);
        formPanel.add(descLabel);
        
        txtDescription.setBounds(140, y, 220, 80);
        txtDescription.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollPane = new JScrollPane(txtDescription);
        scrollPane.setBounds(140, y, 220, 80);
        formPanel.add(scrollPane);
        y += 100;

        // Buttons
        createButtons(formPanel, y);

        return formPanel;
    }

    private void addFormField(JPanel panel, String label, JTextField field, int y, boolean enabled) {
        JLabel lbl = new JLabel(label);
        lbl.setBounds(30, y, 100, 25);
        panel.add(lbl);  // Add to the specific panel

        field.setBounds(140, y, 220, 25);
        field.setEnabled(enabled);
        field.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panel.add(field);  // Add to the specific panel
    }

    private void createButtons(JPanel panel, int y) {
        btnAdd.setBounds(30, y, 80, 35);
        btnUpdate.setBounds(120, y, 80, 35);
        btnDelete.setBounds(210, y, 80, 35);
        btnClear.setBounds(300, y, 80, 35);

        styleButton(btnAdd, Color.BLUE);
        styleButton(btnUpdate, Color.ORANGE);
        styleButton(btnDelete, Color.RED);
        styleButton(btnClear, Color.GRAY);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);

        panel.add(btnAdd);  // Add to the specific panel
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Tags List"));

        String[] columns = {"Tag ID", "Tag Name", "Slug", "Description"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        
        // Add selection listener
        table.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedTag();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }

    private void applyRoleBasedAccess() {
        if ("Reader".equals(userRole)) {
            btnAdd.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
            txtTagName.setEnabled(false);
            txtSlug.setEnabled(false);
            txtDescription.setEnabled(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            addTag();
        } else if (e.getSource() == btnUpdate) {
            updateTag();
        } else if (e.getSource() == btnDelete) {
            deleteTag();
        } else if (e.getSource() == btnClear) {
            clearForm();
        }
    }

    private void addTag() {
        if (validateInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "INSERT INTO tags (tag_name, slug, description) VALUES (?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtTagName.getText());
                ps.setString(2, txtSlug.getText());
                ps.setString(3, txtDescription.getText());
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Tag added successfully!");
                    refreshTable();
                    clearForm();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void updateTag() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a tag to update");
            return;
        }
        
        if (validateInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "UPDATE tags SET tag_name=?, slug=?, description=? WHERE tag_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtTagName.getText());
                ps.setString(2, txtSlug.getText());
                ps.setString(3, txtDescription.getText());
                ps.setInt(4, Integer.parseInt(txtId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Tag updated successfully!");
                    refreshTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void deleteTag() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a tag to delete");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this tag?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "DELETE FROM tags WHERE tag_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(txtId.getText()));
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Tag deleted successfully!");
                    refreshTable();
                    clearForm();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void refreshTable() {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM tags ORDER BY tag_id");
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("tag_id"),
                    rs.getString("tag_name"),
                    rs.getString("slug"),
                    rs.getString("description")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading tags: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void loadSelectedTag() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtId.setText(model.getValueAt(row, 0).toString());
            txtTagName.setText(model.getValueAt(row, 1).toString());
            txtSlug.setText(model.getValueAt(row, 2).toString());
            txtDescription.setText(model.getValueAt(row, 3).toString());
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTagName.setText("");
        txtSlug.setText("");
        txtDescription.setText("");
    }

    private boolean validateInput() {
        if (txtTagName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter tag name");
            return false;
        }
        if (txtSlug.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter slug");
            return false;
        }
        return true;
    }
}