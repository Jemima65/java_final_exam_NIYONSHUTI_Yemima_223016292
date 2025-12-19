package com.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.db.Media_system_db;

public class CommentPanel extends JPanel implements ActionListener {
    private JTextField txtId = new JTextField();
    private JTextField txtArticleId = new JTextField();
    private JTextField txtUserName = new JTextField();
    private JTextField txtUserEmail = new JTextField();
    private JTextArea txtComment = new JTextArea();
    private JComboBox<String> cmbStatus = new JComboBox<>();
    
    private JButton btnApprove = new JButton("Approve");
    private JButton btnReject = new JButton("Reject");
    private JButton btnDelete = new JButton("Delete");
    private JButton btnClear = new JButton("Clear");
    
    private JTable table;
    private DefaultTableModel model;
    private String userRole;

    public CommentPanel(String userRole) {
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
        formPanel.setBorder(BorderFactory.createTitledBorder("Comment Details"));

        int y = 40;
        
        addFormField(formPanel, "Comment ID:", txtId, y, false); y += 40;
        addFormField(formPanel, "Article ID:", txtArticleId, y, false); y += 40;
        addFormField(formPanel, "User Name:", txtUserName, y, false); y += 40;
        addFormField(formPanel, "User Email:", txtUserEmail, y, false); y += 40;
        
        // Comment Text
        JLabel commentLabel = new JLabel("Comment:");
        commentLabel.setBounds(30, y, 100, 25);
        formPanel.add(commentLabel);
        txtComment.setBounds(140, y, 220, 80);
        txtComment.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollPane = new JScrollPane(txtComment);
        scrollPane.setBounds(140, y, 220, 80);
        formPanel.add(scrollPane);
        y += 100;
        
        // Status
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(30, y, 100, 25);
        formPanel.add(statusLabel);
        cmbStatus.setBounds(140, y, 220, 25);
        cmbStatus.addItem("Pending");
        cmbStatus.addItem("Approved");
        cmbStatus.addItem("Rejected");
        formPanel.add(cmbStatus);
        y += 50;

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
        btnApprove.setBounds(30, y, 80, 35);
        btnReject.setBounds(120, y, 80, 35);
        btnDelete.setBounds(210, y, 80, 35);
        btnClear.setBounds(300, y, 80, 35);

        styleButton(btnApprove, Color.GREEN);
        styleButton(btnReject, Color.ORANGE);
        styleButton(btnDelete, Color.RED);
        styleButton(btnClear, Color.GRAY);

        btnApprove.addActionListener(this);
        btnReject.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);

        panel.add(btnApprove);
        panel.add(btnReject);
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
        tablePanel.setBorder(BorderFactory.createTitledBorder("Comments List"));

        String[] columns = {"Comment ID", "Article ID", "User Name", "Comment Preview", "Status"};
        model = new DefaultTableModel(columns, 0);

        table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedComment();
                }
            }
        });

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        return tablePanel;
    }

    private void applyRoleBasedAccess() {
        if ("Reader".equals(userRole)) {
            btnApprove.setEnabled(false);
            btnReject.setEnabled(false);
            btnDelete.setEnabled(false);
            cmbStatus.setEnabled(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnApprove) {
            updateStatus("Approved");
        } else if (e.getSource() == btnReject) {
            updateStatus("Rejected");
        } else if (e.getSource() == btnDelete) {
            deleteComment();
        } else if (e.getSource() == btnClear) {
            clearForm();
        }
    }

    private void updateStatus(String status) {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a comment");
            return;
        }
        
        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "UPDATE comments SET status=? WHERE comment_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, Integer.parseInt(txtId.getText()));
            
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Comment " + status.toLowerCase() + "!");
            cmbStatus.setSelectedItem(status);
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteComment() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a comment to delete");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this comment?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Media_system_db.getConnection()) {
                String sql = "DELETE FROM comments WHERE comment_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(txtId.getText()));
                
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Comment deleted successfully!");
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
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM comments ORDER BY comment_id");
            
            while (rs.next()) {
                String commentPreview = rs.getString("comment_text");
                if (commentPreview.length() > 50) {
                    commentPreview = commentPreview.substring(0, 50) + "...";
                }
                
                model.addRow(new Object[]{
                    rs.getInt("comment_id"),
                    rs.getInt("article_id"),
                    rs.getString("user_name"),
                    commentPreview,
                    rs.getString("status")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading comments: " + ex.getMessage());
        }
    }

    private void loadSelectedComment() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtId.setText(model.getValueAt(row, 0).toString());
            txtArticleId.setText(model.getValueAt(row, 1).toString());
            txtUserName.setText(model.getValueAt(row, 2).toString());
            cmbStatus.setSelectedItem(model.getValueAt(row, 4).toString());
            
            loadCommentText(Integer.parseInt(txtId.getText()));
        }
    }

    private void loadCommentText(int commentId) {
        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "SELECT comment_text, user_email FROM comments WHERE comment_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, commentId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                txtComment.setText(rs.getString("comment_text"));
                txtUserEmail.setText(rs.getString("user_email"));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading comment details: " + ex.getMessage());
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtArticleId.setText("");
        txtUserName.setText("");
        txtUserEmail.setText("");
        txtComment.setText("");
        cmbStatus.setSelectedIndex(0);
    }
}