package com.stationery.service;

import com.stationery.dao.ProductDAO;
import com.stationery.dao.CategoryDAO;
import com.stationery.model.Product;
import com.stationery.model.Category;
import com.stationery.model.Supplier;

import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.logging.Logger;

public class ProductService {
    private static final Logger logger = Logger.getLogger(ProductService.class.getName());
    
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private ValidationService validationService;
    
    public ProductService() {
        this.productDAO = new ProductDAO();
        this.categoryDAO = new CategoryDAO();
        this.validationService = new ValidationService();
    }
    
    // Thêm sản phẩm mới
    public Map<String, Object> addProduct(Product product) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        try {
            logger.info("Starting addProduct for: " + product.getProductName());
            
            // Validate SKU
            Map<String, String> skuErrors = validationService.validateProductSKU(product.getSku(), true);
            if (!skuErrors.isEmpty()) {
                errors.addAll(skuErrors.values());
            } else if (productDAO.checkSKUExists(product.getSku())) {
                errors.add(validationService.getErrorDescription("P04"));
            }
            
            // Validate product name
            Map<String, String> nameErrors = validationService.validateProductName(product.getProductName());
            errors.addAll(nameErrors.values());
            
            // Validate price
            Map<String, String> priceErrors = validationService.validateProductPrice(
                product.getPrice(), product.getCostPrice());
            errors.addAll(priceErrors.values());
            
            // Check minimum profit margin (10%)
            if (product.getPrice() != null && product.getCostPrice() != null) {
                BigDecimal minPrice = product.getCostPrice().multiply(new BigDecimal("1.1"));
                if (product.getPrice().compareTo(minPrice) < 0) {
                    warnings.add("Cảnh báo: Giá bán thấp hơn giá vốn + 10%. Lợi nhuận thấp!");
                }
            }
            
            // Validate stock
            Map<String, String> stockErrors = validationService.validateStock(product.getInitialStock());
            errors.addAll(stockErrors.values());
            
            // Validate category exists
            if (!categoryDAO.categoryExists(product.getCategoryId())) {
                errors.add(validationService.getErrorDescription("P12"));
            }
            
            // Validate image URL
            Map<String, String> imageErrors = validationService.validateImageUrl(product.getImageUrl());
            errors.addAll(imageErrors.values());
            
            // Validate description
            Map<String, String> descErrors = validationService.validateDescription(product.getDescription());
            errors.addAll(descErrors.values());
            
            // Sanitize inputs
            product.setProductName(validationService.sanitizeInput(product.getProductName()));
            if (product.getImageUrl() != null && !product.getImageUrl().trim().isEmpty()) {
                product.setImageUrl(validationService.sanitizeInput(product.getImageUrl().trim()));
            } else {
                product.setImageUrl(null);
            }
            if (product.getDescription() != null && !product.getDescription().trim().isEmpty()) {
                product.setDescription(validationService.sanitizeInput(product.getDescription().trim()));
            } else {
                product.setDescription(null);
            }
            
            // Debug logging
            logger.info("Validation errors count: " + errors.size());
            logger.info("Image URL after sanitize: " + product.getImageUrl());
            logger.info("Description after sanitize: " + product.getDescription());
            
            if (errors.isEmpty()) {
                int productId = productDAO.addProduct(product);
                if (productId > 0) {
                    result.put("success", true);
                    result.put("productId", productId);
                    result.put("message", "Thêm sản phẩm thành công!");
                    
                    if (!warnings.isEmpty()) {
                        result.put("warnings", warnings);
                    }
                    
                    // Log history
                    productDAO.logProductHistory(productId, "CREATE", null, 
                        product.getProductName(), "SYSTEM");
                        
                    logger.info("Product added successfully with ID: " + productId);
                } else {
                    result.put("success", false);
                    result.put("errors", List.of("Lỗi khi thêm sản phẩm vào database"));
                    logger.severe("Failed to add product to database");
                }
            } else {
                result.put("success", false);
                result.put("errors", errors);
                if (!warnings.isEmpty()) {
                    result.put("warnings", warnings);
                }
                logger.warning("Product validation failed with errors: " + errors);
            }
            
        } catch (SQLException e) {
            logger.severe("Database error in addProduct: " + e.getMessage());
            result.put("success", false);
            result.put("errors", List.of("Lỗi database: " + e.getMessage()));
        } catch (Exception e) {
            logger.severe("Unexpected error in addProduct: " + e.getMessage());
            result.put("success", false);
            result.put("errors", List.of("Lỗi hệ thống: " + e.getMessage()));
        }
        
        return result;
    }
    
    // Cập nhật sản phẩm
    public Map<String, Object> updateProduct(Product product, String changedBy) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        try {
            Product existingProduct = productDAO.getProductById(product.getProductId());
            if (existingProduct == null) {
                errors.add("Không tìm thấy sản phẩm");
                result.put("success", false);
                result.put("errors", errors);
                return result;
            }
            
            // Validate product name
            Map<String, String> nameErrors = validationService.validateProductName(product.getProductName());
            errors.addAll(nameErrors.values());
            
            // Validate price with additional checks for existing stock
            Map<String, String> priceErrors = validationService.validateProductPrice(
                product.getPrice(), product.getCostPrice());
            errors.addAll(priceErrors.values());
            
            // Check if price changed and stock exists
            if (existingProduct.getCurrentStock() > 0 && 
                product.getPrice() != null && existingProduct.getPrice() != null &&
                !product.getPrice().equals(existingProduct.getPrice())) {
                warnings.add("Sản phẩm còn tồn kho. Việc thay đổi giá sẽ ảnh hưởng đến lợi nhuận của số hàng tồn này.");
            }
            
            // Check minimum profit margin
            if (product.getPrice() != null && product.getCostPrice() != null) {
                BigDecimal minPrice = product.getCostPrice().multiply(new BigDecimal("1.1"));
                if (product.getPrice().compareTo(minPrice) < 0) {
                    warnings.add("Cảnh báo: Giá bán thấp hơn giá vốn + 10%");
                }
            }
            
            // Validate category exists
            if (!categoryDAO.categoryExists(product.getCategoryId())) {
                errors.add(validationService.getErrorDescription("P12"));
            }
            
            // Validate image URL
            Map<String, String> imageErrors = validationService.validateImageUrl(product.getImageUrl());
            errors.addAll(imageErrors.values());
            
            // Validate description
            Map<String, String> descErrors = validationService.validateDescription(product.getDescription());
            errors.addAll(descErrors.values());
            
            // Sanitize inputs
            product.setProductName(validationService.sanitizeInput(product.getProductName()));
            if (product.getImageUrl() != null && !product.getImageUrl().trim().isEmpty()) {
                product.setImageUrl(validationService.sanitizeInput(product.getImageUrl().trim()));
            } else {
                product.setImageUrl(null);
            }
            if (product.getDescription() != null && !product.getDescription().trim().isEmpty()) {
                product.setDescription(validationService.sanitizeInput(product.getDescription().trim()));
            } else {
                product.setDescription(null);
            }
            
            if (errors.isEmpty()) {
                boolean success = productDAO.updateProduct(product);
                if (success) {
                    result.put("success", true);
                    result.put("message", "Cập nhật sản phẩm thành công!");
                    
                    if (!warnings.isEmpty()) {
                        result.put("warnings", warnings);
                    }
                    
                    // Log changes
                    logProductChanges(existingProduct, product, changedBy);
                    
                    logger.info("Product updated successfully: " + product.getProductId());
                } else {
                    result.put("success", false);
                    result.put("errors", List.of("Lỗi khi cập nhật sản phẩm"));
                }
            } else {
                result.put("success", false);
                result.put("errors", errors);
                if (!warnings.isEmpty()) {
                    result.put("warnings", warnings);
                }
            }
            
        } catch (SQLException e) {
            logger.severe("Database error in updateProduct: " + e.getMessage());
            result.put("success", false);
            result.put("errors", List.of("Lỗi database: " + e.getMessage()));
        }
        
        return result;
    }
    
    // Xóa mềm sản phẩm
    public Map<String, Object> deleteProduct(int productId, String deletedBy) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        try {
            Product product = productDAO.getProductById(productId);
            if (product == null) {
                errors.add("Không tìm thấy sản phẩm");
                result.put("success", false);
                result.put("errors", errors);
                return result;
            }
            
            // Check 1: Current stock must be 0 (P31)
            int currentStock = productDAO.getCurrentStock(productId);
            if (currentStock > 0) {
                errors.add("Không thể xóa sản phẩm \"" + product.getProductName() + 
                          "\" vì vẫn còn " + currentStock + " sản phẩm trong kho. " +
                          "Vui lòng xuất/thanh lý hết hàng tồn trước.");
            }
            
            // Check 2: Not in active orders (P32)
            if (productDAO.isInActiveOrders(productId)) {
                List<String> orderIds = productDAO.getActiveOrderIds(productId);
                errors.add("Không thể xóa sản phẩm vì có trong đơn hàng đang hoạt động: " + 
                          String.join(", ", orderIds));
            }
            
            // Check 3: Has sales history (warning/confirmation)
            if (productDAO.hasSalesHistory(productId)) {
                warnings.add("Sản phẩm này đã có lịch sử bán hàng. Việc xóa sẽ: " +
                            "1) Ẩn sản phẩm khỏi trang bán. " +
                            "2) VẪN GIỮ NGUYÊN trong các báo cáo lịch sử và đơn hàng cũ.");
            }
            
            if (errors.isEmpty()) {
                boolean success = productDAO.softDeleteProduct(productId);
                if (success) {
                    result.put("success", true);
                    result.put("message", "Đã xóa sản phẩm thành công!");
                    
                    // Log deletion
                    productDAO.logProductHistory(productId, "DELETE", product.getProductName(), 
                        "DELETED", deletedBy);
                        
                } else {
                    result.put("success", false);
                    result.put("errors", List.of("Lỗi khi xóa sản phẩm"));
                }
            } else {
                result.put("success", false);
                result.put("errors", errors);
            }
            
            if (!warnings.isEmpty()) {
                result.put("warnings", warnings);
            }
            
        } catch (SQLException e) {
            logger.severe("Database error in deleteProduct: " + e.getMessage());
            result.put("success", false);
            result.put("errors", List.of("Lỗi database: " + e.getMessage()));
        }
        
        return result;
    }
    
    // Lấy danh sách sản phẩm
    public List<Product> getAllProducts() {
        try {
            return productDAO.getAllProducts();
        } catch (SQLException e) {
            logger.severe("Error getting all products: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // Lấy danh sách sản phẩm active
    public List<Product> getActiveProducts() {
        try {
            return productDAO.getActiveProducts();
        } catch (SQLException e) {
            logger.severe("Error getting active products: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // Lấy sản phẩm theo ID
    public Product getProductById(int productId) {
        try {
            return productDAO.getProductById(productId);
        } catch (SQLException e) {
            logger.severe("Error getting product by ID: " + e.getMessage());
            return null;
        }
    }
    
    // Lấy sản phẩm theo SKU
    public Product getProductBySKU(String sku) {
        try {
            return productDAO.getProductBySKU(sku);
        } catch (SQLException e) {
            logger.severe("Error getting product by SKU: " + e.getMessage());
            return null;
        }
    }
    
    // Kiểm tra SKU tồn tại
    public boolean checkSKUExists(String sku) {
        try {
            return productDAO.checkSKUExists(sku);
        } catch (SQLException e) {
            logger.severe("Error checking SKU exists: " + e.getMessage());
            return false;
        }
    }
    
    // Lấy danh sách category
    public List<Category> getAllCategories() {
        try {
            return categoryDAO.getAllCategories();
        } catch (SQLException e) {
            logger.severe("Error getting categories: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // Ghi log thay đổi
    private void logProductChanges(Product oldProduct, Product newProduct, String changedBy) 
            throws SQLException {
        
        if (!oldProduct.getProductName().equals(newProduct.getProductName())) {
            productDAO.logProductHistory(newProduct.getProductId(), "ProductName",
                oldProduct.getProductName(), newProduct.getProductName(), changedBy);
        }
        
        if (oldProduct.getCategoryId() != newProduct.getCategoryId()) {
            productDAO.logProductHistory(newProduct.getProductId(), "Category",
                String.valueOf(oldProduct.getCategoryId()), 
                String.valueOf(newProduct.getCategoryId()), changedBy);
        }
        
        if (oldProduct.getPrice().compareTo(newProduct.getPrice()) != 0) {
            productDAO.logProductHistory(newProduct.getProductId(), "Price",
                oldProduct.getPrice().toString(), 
                newProduct.getPrice().toString(), changedBy);
        }
        
        // Log image URL changes
        String oldImageUrl = oldProduct.getImageUrl() != null ? oldProduct.getImageUrl() : "";
        String newImageUrl = newProduct.getImageUrl() != null ? newProduct.getImageUrl() : "";
        if (!oldImageUrl.equals(newImageUrl)) {
            productDAO.logProductHistory(newProduct.getProductId(), "ImageURL",
                oldImageUrl, newImageUrl, changedBy);
        }
        
        // Log description changes
        String oldDesc = oldProduct.getDescription() != null ? oldProduct.getDescription() : "";
        String newDesc = newProduct.getDescription() != null ? newProduct.getDescription() : "";
        if (!oldDesc.equals(newDesc)) {
            productDAO.logProductHistory(newProduct.getProductId(), "Description",
                oldDesc, newDesc, changedBy);
        }
    }
    
    // Validate toàn bộ sản phẩm
    public Map<String, List<String>> validateProduct(Product product, boolean isNew) {
        Map<String, List<String>> validationResults = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        // Validate SKU
        if (isNew) {
            Map<String, String> skuErrors = validationService.validateProductSKU(product.getSku(), true);
            errors.addAll(skuErrors.values());
            
            try {
                if (productDAO.checkSKUExists(product.getSku())) {
                    errors.add(validationService.getErrorDescription("P04"));
                }
            } catch (SQLException e) {
                errors.add("Lỗi kiểm tra SKU: " + e.getMessage());
            }
        }
        
        // Validate product name
        Map<String, String> nameErrors = validationService.validateProductName(product.getProductName());
        errors.addAll(nameErrors.values());
        
        // Validate price
        Map<String, String> priceErrors = validationService.validateProductPrice(
            product.getPrice(), product.getCostPrice());
        errors.addAll(priceErrors.values());
        
        // Check minimum profit
        if (product.getCostPrice() != null && product.getPrice() != null) {
            BigDecimal minPrice = product.getCostPrice().multiply(new BigDecimal("1.1"));
            if (product.getPrice().compareTo(minPrice) < 0) {
                warnings.add("Giá bán thấp hơn giá vốn + 10%");
            }
        }
        
        // Validate stock
        Map<String, String> stockErrors = validationService.validateStock(product.getInitialStock());
        errors.addAll(stockErrors.values());
        
        // Validate image URL
        Map<String, String> imageErrors = validationService.validateImageUrl(product.getImageUrl());
        errors.addAll(imageErrors.values());
        
        // Validate description
        Map<String, String> descErrors = validationService.validateDescription(product.getDescription());
        errors.addAll(descErrors.values());
        
        validationResults.put("errors", errors);
        validationResults.put("warnings", warnings);
        
        return validationResults;
    }
}