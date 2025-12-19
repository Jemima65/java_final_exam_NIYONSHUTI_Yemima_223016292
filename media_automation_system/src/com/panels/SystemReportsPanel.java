package com.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.forms.Login_form;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import util.db.Media_system_db;

public class SystemReportsPanel extends JPanel implements ActionListener {
    private JComboBox<String> cmbReportType = new JComboBox<>();
    private JComboBox<String> cmbTimeRange = new JComboBox<>();
    private JTextField txtStartDate = new JTextField();
    private JTextField txtEndDate = new JTextField();
    private JButton btnGenerate = new JButton("Generate Report");
    private JButton btnPrint = new JButton("Print Report");
    
    private JTable table;
    private DefaultTableModel model;
    private JTextArea txtSummary = new JTextArea();
    private JLabel lblStats = new JLabel();

    public SystemReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel controlPanel = ControlPanel();
        JPanel reportPanel = ReportPanel();

        add(controlPanel, BorderLayout.NORTH);
        add(reportPanel, BorderLayout.CENTER);

        setDefaultDates();
    }

    private JPanel ControlPanel() {
        JPanel controlPanel = new JPanel();
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setLayout(new GridBagLayout());
        controlPanel.setBorder(BorderFactory.createTitledBorder("Report Controls"));
        controlPanel.setPreferredSize(new Dimension(1200, 120));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Report Type
        gbc.gridx = 0; gbc.gridy = 0;
        controlPanel.add(new JLabel("Report Type:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        cmbReportType.addItem("Articles Report");
        cmbReportType.addItem("Users Report");
        cmbReportType.addItem("Comments Report");
        cmbReportType.addItem("Advertisement Report");
        cmbReportType.addItem("System Overview");
        controlPanel.add(cmbReportType, gbc);

        // Time Range
        gbc.gridx = 0; gbc.gridy = 1;
        controlPanel.add(new JLabel("Time Range:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        cmbTimeRange.addItem("Last 7 Days");
        cmbTimeRange.addItem("Last 30 Days");
        cmbTimeRange.addItem("Last 90 Days");
        cmbTimeRange.addItem("Custom Range");
        cmbTimeRange.addItem("All Time");
        controlPanel.add(cmbTimeRange, gbc);

        // Start Date
        gbc.gridx = 2; gbc.gridy = 0;
        controlPanel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
        
        gbc.gridx = 3; gbc.gridy = 0;
        txtStartDate.setPreferredSize(new Dimension(120, 25));
        controlPanel.add(txtStartDate, gbc);

        // End Date
        gbc.gridx = 2; gbc.gridy = 1;
        controlPanel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
        
        gbc.gridx = 3; gbc.gridy = 1;
        txtEndDate.setPreferredSize(new Dimension(120, 25));
        controlPanel.add(txtEndDate, gbc);

        // Buttons
        gbc.gridx = 4; gbc.gridy = 0;
        btnGenerate.setBackground(Color.BLUE);
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.addActionListener(this);
        controlPanel.add(btnGenerate, gbc);

        gbc.gridx = 5; gbc.gridy = 0;
        btnPrint.setBackground(Color.ORANGE);
        btnPrint.setForeground(Color.WHITE);
        btnPrint.addActionListener(this);
        controlPanel.add(btnPrint, gbc);

        // Status Label
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 6;
        lblStats.setForeground(Color.BLUE);
        lblStats.setFont(new Font("Arial", Font.BOLD, 12));
        controlPanel.add(lblStats, gbc);

        return controlPanel;
    }

    private JPanel ReportPanel() {
        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.setBorder(BorderFactory.createTitledBorder("Report Results"));

        // Create table
        String[] columns = {"Metric", "Value"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(25);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(800, 300));

        // Summary area
        txtSummary.setEditable(false);
        txtSummary.setBackground(Color.WHITE);
        txtSummary.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane summaryScroll = new JScrollPane(txtSummary);
        summaryScroll.setPreferredSize(new Dimension(800, 150));
        summaryScroll.setBorder(BorderFactory.createTitledBorder("Summary"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, summaryScroll);
        splitPane.setResizeWeight(0.7);

        reportPanel.add(splitPane, BorderLayout.CENTER);
        return reportPanel;
    }

    private void Access(String userRole) {
        boolean isAdmin = "Admin".equals(userRole);
        btnPrint.setEnabled(isAdmin);
        
        if (!isAdmin) {
            btnPrint.setToolTipText("Only administrators can print reports");
        }
    }

    private void setDefaultDates() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date today = new Date();
        txtEndDate.setText(sdf.format(today));
        
        // Set start date to 30 days ago
        Date startDate = new Date(today.getTime() - (30L * 24 * 60 * 60 * 1000));
        txtStartDate.setText(sdf.format(startDate));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnGenerate) {
            generateReport();
        } else if (e.getSource() == btnPrint) {
            printReport();
        }
    }

    private void generateReport() {
        String reportType = cmbReportType.getSelectedItem().toString();
        String timeRange = cmbTimeRange.getSelectedItem().toString();
        
        try {
            switch (reportType) {
                case "Articles Report":
                    generateArticlesReport(timeRange);
                    break;
                case "Users Report":
                    generateUsersReport(timeRange);
                    break;
                case "Comments Report":
                    generateCommentsReport(timeRange);
                    break;
                case "Advertisement Report":
                    generateAdsReport(timeRange);
                    break;
                case "System Overview":
                    SystemOverview(timeRange);
                    break;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void generateArticlesReport(String timeRange) {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            String whereClause = getWhereClause(timeRange, "CreatedAt");
            
            // Total Articles
            String totalSql = "SELECT COUNT(*) as total FROM article WHERE 1=1 " + whereClause;
            ResultSet rs = conn.createStatement().executeQuery(totalSql);
            rs.next();
            int totalArticles = rs.getInt("total");
            
            // Published Articles
            String publishedSql = "SELECT COUNT(*) as published FROM article WHERE Status='Published' " + whereClause;
            rs = conn.createStatement().executeQuery(publishedSql);
            rs.next();
            int publishedArticles = rs.getInt("published");
            
            // Draft Articles
            String draftSql = "SELECT COUNT(*) as draft FROM article WHERE Status='Draft' " + whereClause;
            rs = conn.createStatement().executeQuery(draftSql);
            rs.next();
            int draftArticles = rs.getInt("draft");
            
            // Recent Articles
            String recentSql = "SELECT Title FROM article WHERE Status='Published' " + 
                              whereClause + " ORDER BY CreatedAt DESC LIMIT 1";
            rs = conn.createStatement().executeQuery(recentSql);
            String recentArticle = "None";
            if (rs.next()) {
                recentArticle = rs.getString("Title");
            }
            
            // Add data to table
            model.addRow(new Object[]{"Total Articles", totalArticles});
            model.addRow(new Object[]{"Published Articles", publishedArticles});
            model.addRow(new Object[]{"Draft Articles", draftArticles});
            model.addRow(new Object[]{"Articles Published Rate", 
                totalArticles > 0 ? String.format("%.1f%%", (publishedArticles * 100.0 / totalArticles)) : "0%"});
            model.addRow(new Object[]{"Most Recent Article", recentArticle});
            
            // Update summary
            txtSummary.setText("ARTICLES REPORT SUMMARY\n\n" +
                "• Total articles in system: " + totalArticles + "\n" +
                "• Published articles: " + publishedArticles + " (" + 
                String.format("%.1f%%", totalArticles > 0 ? (publishedArticles * 100.0 / totalArticles) : 0) + ")\n" +
                "• Draft articles: " + draftArticles + "\n" +
                "• Most recent article: " + recentArticle + "\n\n" +
                "Report generated on: " + new Date());
                
            lblStats.setText("Articles Report Generated - " + totalArticles + " total articles");
            
        } catch (Exception ex) {
            throw new RuntimeException("Error generating articles report: " + ex.getMessage());
        }
    }

    private void generateUsersReport(String timeRange) {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            String whereClause = getWhereClause(timeRange, "date");
            
            // Total Users
            String totalSql = "SELECT COUNT(*) as total FROM user WHERE 1=1 " + whereClause;
            ResultSet rs = conn.createStatement().executeQuery(totalSql);
            rs.next();
            int totalUsers = rs.getInt("total");
            
            // Users by Role
            String roleSql = "SELECT Role, COUNT(*) as count FROM user WHERE 1=1 " + 
                           whereClause + " GROUP BY Role";
            rs = conn.createStatement().executeQuery(roleSql);
            
            StringBuilder roleSummary = new StringBuilder();
            while (rs.next()) {
                model.addRow(new Object[]{"Users with Role: " + rs.getString("Role"), rs.getInt("count")});
                roleSummary.append("• ").append(rs.getString("Role")).append(": ")
                          .append(rs.getInt("count")).append("\n");
            }
            
            // Active Users
            String activeSql = "SELECT COUNT(*) as active FROM user WHERE IsActive=TRUE " + whereClause;
            rs = conn.createStatement().executeQuery(activeSql);
            rs.next();
            int activeUsers = rs.getInt("active");
            
            model.addRow(new Object[]{"Total Users", totalUsers});
            model.addRow(new Object[]{"Active Users", activeUsers});
            model.addRow(new Object[]{"Inactive Users", totalUsers - activeUsers});
            model.addRow(new Object[]{"Activation Rate", 
                totalUsers > 0 ? String.format("%.1f%%", (activeUsers * 100.0 / totalUsers)) : "0%"});
            
            txtSummary.setText("USERS REPORT SUMMARY\n\n" +
                "• Total registered users: " + totalUsers + "\n" +
                "• Active users: " + activeUsers + " (" + 
                String.format("%.1f%%", totalUsers > 0 ? (activeUsers * 100.0 / totalUsers) : 0) + ")\n" +
                "• Inactive users: " + (totalUsers - activeUsers) + "\n\n" +
                "Users by Role:\n" + roleSummary.toString() + "\n" +
                "Report generated on: " + new Date());
                
            lblStats.setText("Users Report Generated - " + totalUsers + " total users");
            
        } catch (Exception ex) {
            throw new RuntimeException("Error generating users report: " + ex.getMessage());
        }
    }

    private void generateCommentsReport(String timeRange) {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            String whereClause = getWhereClause(timeRange, "created_at");
            
            // Total Comments
            String totalSql = "SELECT COUNT(*) as total FROM comments WHERE 1=1 " + whereClause;
            ResultSet rs = conn.createStatement().executeQuery(totalSql);
            rs.next();
            int totalComments = rs.getInt("total");
            
            // Comments by Status
            String statusSql = "SELECT status, COUNT(*) as count FROM comments WHERE 1=1 " + 
                             whereClause + " GROUP BY status";
            rs = conn.createStatement().executeQuery(statusSql);
            
            int approved = 0, pending = 0, rejected = 0;
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                model.addRow(new Object[]{"Comments with Status: " + status, count});
                
                switch (status) {
                    case "Approved": approved = count; break;
                    case "Pending": pending = count; break;
                    case "Rejected": rejected = count; break;
                }
            }
            
            model.addRow(new Object[]{"Total Comments", totalComments});
            model.addRow(new Object[]{"Approval Rate", 
                totalComments > 0 ? String.format("%.1f%%", (approved * 100.0 / totalComments)) : "0%"});
            model.addRow(new Object[]{"Pending Rate", 
                totalComments > 0 ? String.format("%.1f%%", (pending * 100.0 / totalComments)) : "0%"});
            
            txtSummary.setText("COMMENTS REPORT SUMMARY\n\n" +
                "• Total comments: " + totalComments + "\n" +
                "• Approved comments: " + approved + " (" + 
                String.format("%.1f%%", totalComments > 0 ? (approved * 100.0 / totalComments) : 0) + ")\n" +
                "• Pending comments: " + pending + " (" + 
                String.format("%.1f%%", totalComments > 0 ? (pending * 100.0 / totalComments) : 0) + ")\n" +
                "• Rejected comments: " + rejected + " (" + 
                String.format("%.1f%%", totalComments > 0 ? (rejected * 100.0 / totalComments) : 0) + ")\n\n" +
                "Report generated on: " + new Date());
                
            lblStats.setText("Comments Report Generated - " + totalComments + " total comments");
            
        } catch (Exception ex) {
            throw new RuntimeException("Error generating comments report: " + ex.getMessage());
        }
    }

    private void generateAdsReport(String timeRange) {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            String whereClause = getWhereClause(timeRange, "created_at");
            
            // Total Ads
            String totalSql = "SELECT COUNT(*) as total FROM advertisements WHERE 1=1 " + whereClause;
            ResultSet rs = conn.createStatement().executeQuery(totalSql);
            rs.next();
            int totalAds = rs.getInt("total");
            
            // Active Ads
            String activeSql = "SELECT COUNT(*) as active FROM advertisements WHERE status='Active' " + whereClause;
            rs = conn.createStatement().executeQuery(activeSql);
            rs.next();
            int activeAds = rs.getInt("active");
            
            // Total Clicks and Impressions
            String statsSql = "SELECT SUM(clicks) as total_clicks, SUM(impressions) as total_impressions, " +
                            "SUM(budget) as total_budget FROM advertisements WHERE 1=1 " + whereClause;
            rs = conn.createStatement().executeQuery(statsSql);
            rs.next();
            int totalClicks = rs.getInt("total_clicks");
            int totalImpressions = rs.getInt("total_impressions");
            double totalBudget = rs.getDouble("total_budget");
            
            double ctr = totalImpressions > 0 ? (totalClicks * 100.0 / totalImpressions) : 0;
            double cpc = totalClicks > 0 ? (totalBudget / totalClicks) : 0;
            
            model.addRow(new Object[]{"Total Advertisements", totalAds});
            model.addRow(new Object[]{"Active Advertisements", activeAds});
            model.addRow(new Object[]{"Total Clicks", totalClicks});
            model.addRow(new Object[]{"Total Impressions", totalImpressions});
            model.addRow(new Object[]{"Click-Through Rate", String.format("%.2f%%", ctr)});
            model.addRow(new Object[]{"Total Budget", String.format("$%.2f", totalBudget)});
            model.addRow(new Object[]{"Cost Per Click", String.format("$%.2f", cpc)});
            
            txtSummary.setText("ADVERTISEMENTS REPORT SUMMARY\n\n" +
                "• Total advertisements: " + totalAds + "\n" +
                "• Active advertisements: " + activeAds + "\n" +
                "• Total clicks: " + totalClicks + "\n" +
                "• Total impressions: " + totalImpressions + "\n" +
                "• Click-through rate: " + String.format("%.2f%%", ctr) + "\n" +
                "• Total budget spent: " + String.format("$%.2f", totalBudget) + "\n" +
                "• Average cost per click: " + String.format("$%.2f", cpc) + "\n\n" +
                "Report generated on: " + new Date());
                
            lblStats.setText("Ads Report Generated - " + totalAds + " total advertisements");
            
        } catch (Exception ex) {
            throw new RuntimeException("Error generating ads report: " + ex.getMessage());
        }
    }

    private void SystemOverview(String timeRange) {
        try (Connection conn = Media_system_db.getConnection()) {
            model.setRowCount(0);
            
            // Get all statistics
            String articlesSql = "SELECT COUNT(*) as count FROM article";
            ResultSet rs = conn.createStatement().executeQuery(articlesSql);
            rs.next();
            int totalArticles = rs.getInt("count");
            
            String usersSql = "SELECT COUNT(*) as count FROM user";
            rs = conn.createStatement().executeQuery(usersSql);
            rs.next();
            int totalUsers = rs.getInt("count");
            
            String commentsSql = "SELECT COUNT(*) as count FROM comments";
            rs = conn.createStatement().executeQuery(commentsSql);
            rs.next();
            int totalComments = rs.getInt("count");
            
            String adsSql = "SELECT COUNT(*) as count FROM advertisements";
            rs = conn.createStatement().executeQuery(adsSql);
            rs.next();
            int totalAds = rs.getInt("count");
            
            String categoriesSql = "SELECT COUNT(*) as count FROM category";
            rs = conn.createStatement().executeQuery(categoriesSql);
            rs.next();
            int totalCategories = rs.getInt("count");
            
            String tagsSql = "SELECT COUNT(*) as count FROM tags";
            rs = conn.createStatement().executeQuery(tagsSql);
            rs.next();
            int totalTags = rs.getInt("count");
            
            // Add to table
            model.addRow(new Object[]{"Total Articles", totalArticles});
            model.addRow(new Object[]{"Total Users", totalUsers});
            model.addRow(new Object[]{"Total Comments", totalComments});
            model.addRow(new Object[]{"Total Advertisements", totalAds});
            model.addRow(new Object[]{"Total Categories", totalCategories});
            model.addRow(new Object[]{"Total Tags", totalTags});
            model.addRow(new Object[]{"Database Size", "Active"});
            model.addRow(new Object[]{"System Status", "Operational"});
            
            txtSummary.setText("SYSTEM OVERVIEW REPORT\n\n" +
                "MEDIA AUTOMATION SYSTEM - COMPLETE OVERVIEW\n\n" +
                "Content Statistics:\n" +
                "• Articles: " + totalArticles + "\n" +
                "• Categories: " + totalCategories + "\n" +
                "• Tags: " + totalTags + "\n" +
                "• Comments: " + totalComments + "\n\n" +
                "User Statistics:\n" +
                "• Total Users: " + totalUsers + "\n\n" +
                "Business Statistics:\n" +
                "• Advertisements: " + totalAds + "\n\n" +
                "System Status: OPERATIONAL\n" +
                "Last Updated: " + new Date());
                
            lblStats.setText("System Overview Generated - All systems operational");
            
        } catch (Exception ex) {
            throw new RuntimeException("Error generating system overview: " + ex.getMessage());
        }
    }

    private String getWhereClause(String timeRange, String dateColumn) {
        switch (timeRange) {
            case "Last 7 Days":
                return " AND " + dateColumn + " >= DATE_SUB(NOW(), INTERVAL 7 DAY)";
            case "Last 30 Days":
                return " AND " + dateColumn + " >= DATE_SUB(NOW(), INTERVAL 30 DAY)";
            case "Last 90 Days":
                return " AND " + dateColumn + " >= DATE_SUB(NOW(), INTERVAL 90 DAY)";
            case "Custom Range":
                if (!txtStartDate.getText().isEmpty() && !txtEndDate.getText().isEmpty()) {
                    return " AND " + dateColumn + " BETWEEN '" + txtStartDate.getText() + 
                           "' AND '" + txtEndDate.getText() + " 23:59:59'";
                }
                return "";
            case "All Time":
            default:
                return "";
        }
    }

    private void exportToCSV() {
        JOptionPane.showMessageDialog(this, 
            "Export feature would save the current report as CSV file.\n" +
            "This functionality requires file system access.",
            "Export Feature", JOptionPane.INFORMATION_MESSAGE);
    }

    private void printReport() {
        JOptionPane.showMessageDialog(this, 
            "Print feature would send the current report to printer.\n" +
            "This functionality requires printing setup.",
            "Print Feature", JOptionPane.INFORMATION_MESSAGE);
    }

    // Test method
    public static void main(String[] args) {
        JFrame frame = new JFrame("System Reports Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.add(new SystemReportsPanel());
        frame.setLocationRelativeTo(null);
        new Login_form().setVisible(true);
    }
}