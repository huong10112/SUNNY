package com.stationery.dao;

import com.stationery.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class CategoryDAO {
    private static final Logger logger = Logger.getLogger(CategoryDAO.class.getName());
    
    public List<Category> getAllCategories() throws SQLException {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT * FROM Categories WHERE IsActive = 1 ORDER BY CategoryName";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Category category = new Category();
                category.setCategoryId(rs.getInt("CategoryID"));
                category.setCategoryCode(rs.getString("CategoryCode"));
                category.setCategoryName(rs.getString("CategoryName"));
                category.setDescription(rs.getString("Description"));
                category.setCreatedDate(rs.getTimestamp("CreatedDate"));
                category.setActive(rs.getBoolean("IsActive"));
                
                categories.add(category);
            }
        }
        return categories;
    }
    
    public Category getCategoryById(int categoryId) throws SQLException {
        String sql = "SELECT * FROM Categories WHERE CategoryID = ? AND IsActive = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Category category = new Category();
                    category.setCategoryId(rs.getInt("CategoryID"));
                    category.setCategoryCode(rs.getString("CategoryCode"));
                    category.setCategoryName(rs.getString("CategoryName"));
                    category.setDescription(rs.getString("Description"));
                    category.setCreatedDate(rs.getTimestamp("CreatedDate"));
                    category.setActive(rs.getBoolean("IsActive"));
                    
                    return category;
                }
            }
        }
        return null;
    }
    
    public Category getCategoryByCode(String categoryCode) throws SQLException {
        String sql = "SELECT * FROM Categories WHERE CategoryCode = ? AND IsActive = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, categoryCode);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Category category = new Category();
                    category.setCategoryId(rs.getInt("CategoryID"));
                    category.setCategoryCode(rs.getString("CategoryCode"));
                    category.setCategoryName(rs.getString("CategoryName"));
                    category.setDescription(rs.getString("Description"));
                    category.setCreatedDate(rs.getTimestamp("CreatedDate"));
                    category.setActive(rs.getBoolean("IsActive"));
                    
                    return category;
                }
            }
        }
        return null;
    }
    
    public boolean categoryExists(int categoryId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Categories WHERE CategoryID = ? AND IsActive = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}