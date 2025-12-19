package com.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.db.Media_system_db;

public class AdvertisementPanel extends JPanel implements ActionListener {
    private JTextField txtId = new JTextField();
    private JTextField txtTitle = new JTextField();
    private JTextArea txtDescription = new JTextArea();
    private JTextField txtImageURL = new JTextField();
    private JTextField txtTargetURL = new JTextField();
    private JComboBox<String> cmbPosition = new JComboBox<>();
    private JComboBox<String> cmbStatus = new JComboBox<>();
    private JTextField txtStartDate = new JTextField();
    private JTextField txtEndDate = new JTextField();
    private JTextField txtBudget = new JTextField();
    
    private JButton btnAdd = new JButton("Add Ad");
    private JButton btnUpdate = new JButton("Update");
    private JButton btnDelete = new JButton("Delete");
    private JButton btnClear = new JButton("Clear");
    
    private JTable table;
    private DefaultTableModel model;
    private String userRole;

    public AdvertisementPanel(String userRole) {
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
        formPanel.setPreferredSize(new Dimension(400, 500));
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(null);
        formPanel.setBorder(BorderFactory.createTitledBorder("Advertisement Details"));

        int y = 40;
        
        addFormField(formPanel, "Ad ID:", txtId, y, false); y += 40;
        addFormField(formPanel, "Title:", txtTitle, y, true); y += 40;
        
        // Description
        JLabel descLabel = new JLabel("Description:");
        y += 10;
        descLabel.setBounds(30, y, 200, 25);
        formPanel.add(descLabel);
        txtDescription.setBounds(140, y, 220, 80);
        txtDescription.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollPane = new JScrollPane(txtDescription);
        scrollPane.setBounds(140, y, 220, 80);
        formPanel.add(scrollPane);
        y += 100;
        
        addFormField(formPanel, "Image URL:", txtImageURL, y, true); y += 40;
        addFormField(formPanel, "Target URL:", txtTargetURL, y, true); y += 40;
        
        // Position
        JLabel posLabel = new JLabel("Position:");
        posLabel.setBounds(30, y, 100, 25);
        formPanel.add(posLabel);
        cmbPosition.setBounds(140, y, 220, 25);
        cmbPosition.addItem("Header");
        cmbPosition.addItem("Sidebar");
        cmbPosition.addItem("Footer");
        formPanel.add(cmbPosition);
        y += 40;
        
        // Status
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(30, y, 100, 25);
        formPanel.add(statusLabel);
        cmbStatus.setBounds(140, y, 220, 25);
        cmbStatus.addItem("Active");
        cmbStatus.addItem("Paused");
        formPanel.add(cmbStatus);
        y += 40;
        
        addFormField(formPanel, "Start Date:", txtStartDate, y, true); y += 40;
        addFormField(formPanel, "End Date:", txtEndDate, y, true); y += 40;
        addFormField(formPanel, "Budget ($):", txtBudget, y, true); y += 50;

        createButtons(formPanel, y);
        return formPanel;
    }

    private void addFormField(JPanel panel, String label, JTextField field, int y, boolean enabled) {
        JLabel lbl = new JLabel(label);
        lbl.setBounds(30, y, 100, 25);
        panel.add(lbl);

        field.setBounds(140, y, 220, 25);
        field.setEnabled(enabled);
        field.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panel.add(field);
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

        panel.add(btnAdd);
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
        tablePanel.setBorder(BorderFactory.createTitledBorder("Advertisements List"));

        String[] columns = {"Ad ID", "Title", "Position", "Status", "Budget", "Start Date", "End Date"};
        model = new DefaultTableModel(columns, 0);

        table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedAd();
                }
            }
        });
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        return tablePanel;
    }

    private void applyRoleBasedAccess() {
        if ("Reader".equals(userRole)) {
            btnAdd.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
            // Disable form fields
            Component[] components = getComponents();
            for (Component comp : components) {
                if (comp instanceof JTextField) {
                    ((JTextField) comp).setEnabled(false);
                }
            }
            txtDescription.setEnabled(false);
            cmbPosition.setEnabled(false);
            cmbStatus.setEnabled(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            addAdvertisement();
        } else if (e.getSource() == btnUpdate) {
            updateAdvertisement();
        } else if (e.getSource() == btnDelete) {
            deleteAdvertisement();
        } else if (e.getSource() == btnClear) {
            clearForm();
        }
    }

    private void addAdvertisement() {
        if (validateInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "INSERT INTO advertisements (title, description, image_url, target_url, position, status, start_date, end_date, budget) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                setAdParameters(ps);
                
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Advertisement added successfully!");
                refreshTable();
                clearForm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void updateAdvertisement() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an ad to update");
            return;
        }
        
        if (validateInput()) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "UPDATE advertisements SET title=?, description=?, image_url=?, target_url=?, position=?, status=?, start_date=?, end_date=?, budget=? WHERE ad_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                setAdParameters(ps);
                ps.setInt(10, Integer.parseInt(txtId.getText()));
                
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Advertisement updated successfully!");
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void setAdParameters(PreparedStatement ps) throws SQLException {
        ps.setString(1, txtTitle.getText());
        ps.setString(2, txtDescription.getText());
        ps.setString(3, txtImageURL.getText());
        ps.setString(4, txtTargetURL.getText());
        ps.setString(5, cmbPosition.getSelectedItem().toString());
        ps.setString(6, cmbStatus.getSelectedItem().toString());
        ps.setString(7, txtStartDate.getText());
        ps.setString(8, txtEndDate.getText());
        ps.setDouble(9, Double.parseDouble(txtBudget.getText()));
    }

    private void deleteAdvertisement() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an ad to delete");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this advertisement?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "DELETE FROM advertisements WHERE ad_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(txtId.getText()));
                
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Advertisement deleted successfully!");
                refreshTable();
                clearForm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void refreshTable() {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM advertisements ORDER BY ad_id");
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("ad_id"),
                    rs.getString("title"),
                    rs.getString("position"),
                    rs.getString("status"),
                    String.format("$%.2f", rs.getDouble("budget")),
                    rs.getString("start_date"),
                    rs.getString("end_date")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading ads: " + ex.getMessage());
        }
    }

    private void loadSelectedAd() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtId.setText(model.getValueAt(row, 0).toString());
            txtTitle.setText(model.getValueAt(row, 1).toString());
            cmbPosition.setSelectedItem(model.getValueAt(row, 2).toString());
            cmbStatus.setSelectedItem(model.getValueAt(row, 3).toString());
            
            String budget = model.getValueAt(row, 4).toString().replace("$", "");
            txtBudget.setText(budget);
            
            txtStartDate.setText(model.getValueAt(row, 5).toString());
            txtEndDate.setText(model.getValueAt(row, 6).toString());
            
            loadAdDetails(Integer.parseInt(txtId.getText()));
        }
    }

    private void loadAdDetails(int adId) {
        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "SELECT description, image_url, target_url FROM advertisements WHERE ad_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, adId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                txtDescription.setText(rs.getString("description"));
                txtImageURL.setText(rs.getString("image_url"));
                txtTargetURL.setText(rs.getString("target_url"));
            }
        } catch (Exception ex) {
            // Silently handle error
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTitle.setText("");
        txtDescription.setText("");
        txtImageURL.setText("");
        txtTargetURL.setText("");
        cmbPosition.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        txtStartDate.setText("");
        txtEndDate.setText("");
        txtBudget.setText("");
    }

    private boolean validateInput() {
        if (txtTitle.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter title");
            return false;
        }
        if (txtTargetURL.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter target URL");
            return false;
        }
        try {
            Double.parseDouble(txtBudget.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid budget");
            return false;
        }
        return true;
    }
}