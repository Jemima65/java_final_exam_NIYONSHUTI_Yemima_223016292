package com.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.db.Media_system_db;

public class ArticleViewPanel extends JPanel {
    private JTable articleTable;
    private DefaultTableModel tableModel;
    private int currentUserId;
    private String currentUserRole;
    
    public ArticleViewPanel(int userId, String userRole) {
        this.currentUserId = userId;
        this.currentUserRole = userRole;
        
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Title
        JLabel titleLabel = new JLabel("Browse Articles", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);
        
        // Article table
        String[] columns = {"ID", "Title", "Category", "Price", "Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        articleTable = new JTable(tableModel);
        articleTable.setRowHeight(30);
        articleTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Add double-click listener
        articleTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = articleTable.getSelectedRow();
                    if (row >= 0) {
                        int articleId = (int) tableModel.getValueAt(row, 0);
                        String articleTitle = (String) tableModel.getValueAt(row, 1);
                        showSingleArticle(articleId, articleTitle);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(articleTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Load articles
        loadPublishedArticles();
    }
    
    private void loadPublishedArticles() {
        try (Connection conn = Media_system_db.getConnection()) {
            tableModel.setRowCount(0);
            
            // SIMPLE QUERY - No AuthorID needed
            String sql =  "SELECT ArticleID, Title, Category, Price, Status, CreatedAt FROM article ORDER BY CreatedAt DESC";
            
            System.out.println("SQL Query: " + sql); // Debug
            
            ResultSet rs = conn.createStatement().executeQuery(sql);
            
            int count = 0;
            while (rs.next()) {
                count++;
                tableModel.addRow(new Object[]{
                    rs.getInt("articleID"),
                    rs.getString("Title"),
                    rs.getString("category"),
                    String.format("$%.2f", rs.getDouble("Price")),
                    rs.getTimestamp("CreatedAt"),
                    rs.getString("status")
                });
            }
            
            System.out.println("Found " + count + " published articles");
            
            // If no articles, show message
            if (count == 0) {
                JLabel noArticlesLabel = new JLabel("No published articles found. Create articles first!", SwingConstants.CENTER);
                noArticlesLabel.setFont(new Font("Arial", Font.BOLD, 14));
                noArticlesLabel.setForeground(Color.RED);
                noArticlesLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
                add(noArticlesLabel, BorderLayout.SOUTH);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading articles: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void showSingleArticle(int articleId, String articleTitle) {
        final JFrame articleFrame = new JFrame("Reading: " + articleTitle);
        articleFrame.setSize(900, 700);
        articleFrame.setLocationRelativeTo(null);
        
        // Create a panel for single article view
        JPanel singleArticlePanel = new JPanel(new BorderLayout());
        singleArticlePanel.setBackground(Color.WHITE);
        singleArticlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Back button
        JButton backButton = new JButton("← Back to Articles List");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                articleFrame.dispose();
            }
        });
        
        // Load full article content
        try (Connection conn = Media_system_db.getConnection()) {
            String sql =  "SELECT ArticleID, Title, Category, Price, Status, CreatedAt FROM article ORDER BY CreatedAt DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, articleId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                // Create content panel
                JPanel contentPanel = new JPanel();
                contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
                contentPanel.setBackground(Color.WHITE);
                
                // Title
                JLabel titleLabel = new JLabel(rs.getString("Title"));
                titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
                titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                // Article info
                JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                infoPanel.setBackground(Color.WHITE);
                
                JLabel categoryLabel = new JLabel("Category: " + rs.getString("category"));
                categoryLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                
                JLabel priceLabel = new JLabel(" | Price: $" + String.format("%.2f", rs.getDouble("Price")));
                priceLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                
                JLabel dateLabel = new JLabel(" | Date: " + rs.getTimestamp("CreatedAt"));
                dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                
                infoPanel.add(categoryLabel);
                infoPanel.add(priceLabel);
                infoPanel.add(dateLabel);
                infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                // Separator
                JSeparator separator = new JSeparator();
                separator.setMaximumSize(new Dimension(800, 1));
                separator.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                // Content
                JTextArea contentArea = new JTextArea(rs.getString("Content"));
                contentArea.setFont(new Font("Arial", Font.PLAIN, 14));
                contentArea.setLineWrap(true);
                contentArea.setWrapStyleWord(true);
                contentArea.setEditable(false);
                contentArea.setBackground(Color.WHITE);
                
                JScrollPane contentScroll = new JScrollPane(contentArea);
                contentScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
                contentScroll.setPreferredSize(new Dimension(850, 500));
                
                // Add all components
                contentPanel.add(titleLabel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                contentPanel.add(infoPanel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                contentPanel.add(separator);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                contentPanel.add(contentScroll);
                
                singleArticlePanel.add(backButton, BorderLayout.NORTH);
                singleArticlePanel.add(contentPanel, BorderLayout.CENTER);
                
            } else {
                JLabel errorLabel = new JLabel("Article not found!", SwingConstants.CENTER);
                errorLabel.setFont(new Font("Arial", Font.BOLD, 16));
                singleArticlePanel.add(errorLabel, BorderLayout.CENTER);
            }
            
        } catch (Exception e) {
            JTextArea errorArea = new JTextArea("Error loading article: " + e.getMessage());
            errorArea.setEditable(false);
            singleArticlePanel.add(new JScrollPane(errorArea), BorderLayout.CENTER);
        }
        
        articleFrame.add(singleArticlePanel);
        articleFrame.setVisible(true);
    }}
