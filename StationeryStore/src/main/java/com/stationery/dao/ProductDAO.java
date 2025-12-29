package com.stationery.dao;

import com.stationery.model.Product;
import com.stationery.model.Category;
import com.stationery.model.Supplier;
import com.stationery.model.ProductHistory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.util.logging.Logger;

public class ProductDAO {
    private static final Logger logger = Logger.getLogger(ProductDAO.class.getName());
    
    // CRUD Operations
    public int addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO Products (SKU, ProductName, CategoryID, SupplierID, " +
                     "Price, CostPrice, CurrentStock, InitialStock, ImageURL, Description, " +
                     "CreatedDate, IsActive) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE(), 1)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, product.getSku());
            pstmt.setString(2, product.getProductName());
            pstmt.setInt(3, product.getCategoryId());
            pstmt.setInt(4, product.getSupplierId());
            pstmt.setBigDecimal(5, product.getPrice());
            pstmt.setBigDecimal(6, product.getCostPrice());
            pstmt.setInt(7, product.getInitialStock());
            pstmt.setInt(8, product.getInitialStock());
            
            // Xử lý imageUrl (có thể null)
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                pstmt.setString(9, product.getImageUrl());
            } else {
                pstmt.setNull(9, Types.VARCHAR);
            }
            
            // Xử lý description (có thể null)
            if (product.getDescription() != null && !product.getDescription().isEmpty()) {
                pstmt.setString(10, product.getDescription());
            } else {
                pstmt.setNull(10, Types.NVARCHAR);
            }
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int productId = rs.getInt(1);
                        logger.info("Product added with ID: " + productId);
                        return productId;
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            logger.severe("Error in addProduct: " + e.getMessage());
            throw e;
        }
    }
    
    public boolean updateProduct(Product product) throws SQLException {
        String sql = "UPDATE Products SET " +
                     "ProductName = ?, CategoryID = ?, SupplierID = ?, " +
                     "Price = ?, CostPrice = ?, ImageURL = ?, Description = ?, " +
                     "ModifiedDate = GETDATE() " +
                     "WHERE ProductID = ? AND IsDeleted = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getProductName());
            pstmt.setInt(2, product.getCategoryId());
            pstmt.setInt(3, product.getSupplierId());
            pstmt.setBigDecimal(4, product.getPrice());
            pstmt.setBigDecimal(5, product.getCostPrice());
            
            // Xử lý imageUrl
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                pstmt.setString(6, product.getImageUrl());
            } else {
                pstmt.setNull(6, Types.VARCHAR);
            }
            
            // Xử lý description
            if (product.getDescription() != null && !product.getDescription().isEmpty()) {
                pstmt.setString(7, product.getDescription());
            } else {
                pstmt.setNull(7, Types.NVARCHAR);
            }
            
            pstmt.setInt(8, product.getProductId());
            
            int affectedRows = pstmt.executeUpdate();
            logger.info("Update product " + product.getProductId() + " affected rows: " + affectedRows);
            return affectedRows > 0;
        }
    }
    
    public boolean softDeleteProduct(int productId) throws SQLException {
        String sql = "UPDATE Products SET " +
                     "IsDeleted = 1, DeletedDate = GETDATE(), ModifiedDate = GETDATE() " +
                     "WHERE ProductID = ? AND IsDeleted = 0";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    public Product getProductById(int productId) throws SQLException {
        String sql = "SELECT p.*, c.CategoryName, s.SupplierName " +
                     "FROM Products p " +
                     "LEFT JOIN Categories c ON p.CategoryID = c.CategoryID " +
                     "LEFT JOIN Suppliers s ON p.SupplierID = s.SupplierID " +
                     "WHERE p.ProductID = ? AND p.IsDeleted = 0";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        }
        return null;
    }
    
    public Product getProductBySKU(String sku) throws SQLException {
        String sql = "SELECT p.*, c.CategoryName, s.SupplierName " +
                     "FROM Products p " +
                     "LEFT JOIN Categories c ON p.CategoryID = c.CategoryID " +
                     "LEFT JOIN Suppliers s ON p.SupplierID = s.SupplierID " +
                     "WHERE p.SKU = ? AND p.IsDeleted = 0";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, sku);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        }
        return null;
    }
    
    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.CategoryName, s.SupplierName " +
                     "FROM Products p " +
                     "LEFT JOIN Categories c ON p.CategoryID = c.CategoryID " +
                     "LEFT JOIN Suppliers s ON p.SupplierID = s.SupplierID " +
                     "WHERE p.IsDeleted = 0 " +
                     "ORDER BY p.CreatedDate DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }
    
    public List<Product> getActiveProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.CategoryName, s.SupplierName " +
                     "FROM Products p " +
                     "LEFT JOIN Categories c ON p.CategoryID = c.CategoryID " +
                     "LEFT JOIN Suppliers s ON p.SupplierID = s.SupplierID " +
                     "WHERE p.IsDeleted = 0 AND p.IsActive = 1 " +
                     "ORDER BY p.ProductName";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }
    
    public boolean checkSKUExists(String sku) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Products WHERE SKU = ? AND IsDeleted = 0";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, sku);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public int getCurrentStock(int productId) throws SQLException {
        String sql = "SELECT CurrentStock FROM Products WHERE ProductID = ? AND IsDeleted = 0";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("CurrentStock");
                }
            }
        }
        return 0;
    }
    
    public boolean hasSalesHistory(int productId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM OrderDetails od " +
                     "JOIN Orders o ON od.OrderID = o.OrderID " +
                     "WHERE od.ProductID = ? AND o.Status = 'Completed'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public boolean isInActiveOrders(int productId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM OrderDetails od " +
                     "JOIN Orders o ON od.OrderID = o.OrderID " +
                     "WHERE od.ProductID = ? AND o.Status IN ('Pending', 'Processing', 'Shipping')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public List<String> getActiveOrderIds(int productId) throws SQLException {
        List<String> orderIds = new ArrayList<>();
        String sql = "SELECT DISTINCT o.OrderID FROM OrderDetails od " +
                     "JOIN Orders o ON od.OrderID = o.OrderID " +
                     "WHERE od.ProductID = ? AND o.Status IN ('Pending', 'Processing', 'Shipping')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    orderIds.add(String.valueOf(rs.getInt("OrderID")));
                }
            }
        }
        return orderIds;
    }
    
    public void logProductHistory(int productId, String changedField, 
                                  String oldValue, String newValue, String changedBy) 
                                  throws SQLException {
        String sql = "INSERT INTO ProductHistory (ProductID, ChangedField, OldValue, " +
                     "NewValue, ChangedBy, ChangeDate) " +
                     "VALUES (?, ?, ?, ?, ?, GETDATE())";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            pstmt.setString(2, changedField);
            pstmt.setString(3, oldValue != null ? oldValue : "");
            pstmt.setString(4, newValue != null ? newValue : "");
            pstmt.setString(5, changedBy);
            
            pstmt.executeUpdate();
        }
    }
    
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        
        product.setProductId(rs.getInt("ProductID"));
        product.setSku(rs.getString("SKU"));
        product.setProductName(rs.getString("ProductName"));
        product.setCategoryId(rs.getInt("CategoryID"));
        product.setSupplierId(rs.getInt("SupplierID"));
        product.setPrice(rs.getBigDecimal("Price"));
        product.setCostPrice(rs.getBigDecimal("CostPrice"));
        product.setCurrentStock(rs.getInt("CurrentStock"));
        product.setInitialStock(rs.getInt("InitialStock"));
        
        // Xử lý imageUrl có thể null
        String imageUrl = rs.getString("ImageURL");
        product.setImageUrl(rs.wasNull() ? null : imageUrl);
        
        // Xử lý description có thể null
        String description = rs.getString("Description");
        product.setDescription(rs.wasNull() ? null : description);
        
        product.setCreatedDate(rs.getTimestamp("CreatedDate"));
        product.setModifiedDate(rs.getTimestamp("ModifiedDate"));
        product.setActive(rs.getBoolean("IsActive"));
        product.setDeleted(rs.getBoolean("IsDeleted"));
        
        // Additional fields for display
        product.setCategoryName(rs.getString("CategoryName"));
        product.setSupplierName(rs.getString("SupplierName"));
        
        return product;
    }
}