package com.panels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.db.Media_system_db;

public class ArticleReaderPanel extends JPanel implements ActionListener {
    private int articleId;
    private int currentUserId;
    
    private JTextArea articleContentArea;
    private JTextArea commentInputArea;
    private JPanel commentsPanel;
    private JButton btnSubmitComment;
    private JButton btnRefreshComments;
    
    public ArticleReaderPanel(int articleId, int userId) {
        this.articleId = articleId;
        this.currentUserId = userId;
        
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        createUI();
        loadArticleContent();
        loadComments();
    }
    
    private void createUI() {
        // TOP: Article content
        JPanel articlePanel = new JPanel(new BorderLayout());
        articlePanel.setBackground(Color.WHITE);
        articlePanel.setBorder(BorderFactory.createTitledBorder("Article"));
        
        articleContentArea = new JTextArea();
        articleContentArea.setEditable(false);
        articleContentArea.setLineWrap(true);
        articleContentArea.setWrapStyleWord(true);
        articleContentArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane contentScroll = new JScrollPane(articleContentArea);
        contentScroll.setPreferredSize(new Dimension(800, 300));
        articlePanel.add(contentScroll, BorderLayout.CENTER);
        
        add(articlePanel, BorderLayout.NORTH);
        
        // CENTER: Comments section
        JPanel commentsSection = new JPanel(new BorderLayout());
        commentsSection.setBackground(Color.WHITE);
        
        // Comments header
        JPanel commentsHeader = new JPanel(new BorderLayout());
        JLabel commentsLabel = new JLabel("Comments");
        commentsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        btnRefreshComments = new JButton("Refresh Comments");
        btnRefreshComments.addActionListener(this);
        
        commentsHeader.add(commentsLabel, BorderLayout.WEST);
        commentsHeader.add(btnRefreshComments, BorderLayout.EAST);
        commentsHeader.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Comments display area
        commentsPanel = new JPanel();
        commentsPanel.setLayout(new BoxLayout(commentsPanel, BoxLayout.Y_AXIS));
        commentsPanel.setBackground(Color.WHITE);
        JScrollPane commentsScroll = new JScrollPane(commentsPanel);
        
        commentsSection.add(commentsHeader, BorderLayout.NORTH);
        commentsSection.add(commentsScroll, BorderLayout.CENTER);
        
        add(commentsSection, BorderLayout.CENTER);
        
        // BOTTOM: Add comment
        JPanel addCommentPanel = new JPanel(new BorderLayout());
        addCommentPanel.setBackground(new Color(240, 240, 240));
        addCommentPanel.setBorder(BorderFactory.createTitledBorder("Add Comment"));
        
        commentInputArea = new JTextArea(3, 50);
        commentInputArea.setLineWrap(true);
        commentInputArea.setWrapStyleWord(true);
        JScrollPane inputScroll = new JScrollPane(commentInputArea);
        
        btnSubmitComment = new JButton("Submit Comment");
        btnSubmitComment.addActionListener(this);
        btnSubmitComment.setBackground(new Color(0, 120, 215));
        btnSubmitComment.setForeground(Color.WHITE);
        
        addCommentPanel.add(inputScroll, BorderLayout.CENTER);
        addCommentPanel.add(btnSubmitComment, BorderLayout.SOUTH);
        
        add(addCommentPanel, BorderLayout.SOUTH);
    }
    
    private void loadArticleContent() {
        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "SELECT Title, Content FROM article WHERE articleID = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, articleId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String title = rs.getString("Title");
                String content = rs.getString("Content");
                
                articleContentArea.setText("Title: " + title + "\n\n" + content);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading article: " + ex.getMessage());
        }
    }
    
    private void loadComments() {
        commentsPanel.removeAll();
        
        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "SELECT c.comment_text, c.created_at, u.username " +
                         "FROM comments c " +
                         "LEFT JOIN user u ON c.user_id = u.userID " +
                         "WHERE c.article_id = ? AND c.status = 'Approved' " +
                         "ORDER BY c.created_at DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, articleId);
            ResultSet rs = ps.executeQuery();
            
            boolean hasComments = false;
            
            while (rs.next()) {
                hasComments = true;
                String username = rs.getString("username");
                if (username == null) username = "Guest";
                String commentText = rs.getString("comment_text");
                String timestamp = rs.getTimestamp("created_at").toString();
                
                // Create comment box
                JPanel commentBox = new JPanel(new BorderLayout());
                commentBox.setBackground(Color.WHITE);
                commentBox.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                commentBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
                
                // Comment info
                JLabel infoLabel = new JLabel(username + " - " + timestamp);
                infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));
                
                // Comment text
                JTextArea textArea = new JTextArea(commentText);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setBackground(new Color(250, 250, 250));
                
                commentBox.add(infoLabel, BorderLayout.NORTH);
                commentBox.add(textArea, BorderLayout.CENTER);
                
                commentsPanel.add(commentBox);
                commentsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            }
            
            if (!hasComments) {
                JLabel noComments = new JLabel("No comments yet");
                noComments.setHorizontalAlignment(SwingConstants.CENTER);
                commentsPanel.add(noComments);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading comments: " + ex.getMessage());
        }
        
        commentsPanel.revalidate();
        commentsPanel.repaint();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSubmitComment) {
            submitComment();
        } else if (e.getSource() == btnRefreshComments) {
            loadComments();
        }
    }
    
    private void submitComment() {
        String commentText = commentInputArea.getText().trim();
        
        if (commentText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please write a comment");
            return;
        }
        
        try (Connection conn = Media_system_db.getConnection()) {
            String sql = "INSERT INTO comments (article_id, user_id, comment_text, status) VALUES (?, ?, ?, 'Pending')";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, articleId);
            ps.setInt(2, currentUserId);
            ps.setString(3, commentText);
            
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Comment submitted for approval");
                commentInputArea.setText("");
                loadComments();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}