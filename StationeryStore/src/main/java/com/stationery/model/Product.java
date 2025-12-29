package com.stationery.model;

import java.math.BigDecimal;
import java.util.Date;

public class Product {
    private int productId;
    private String sku;
    private String productName;
    private int categoryId;
    private int supplierId;
    private BigDecimal price;
    private BigDecimal costPrice;
    private int currentStock;
    private int initialStock;
    private String imageUrl;
    private String description;
    private Date createdDate;
    private Date modifiedDate;
    private boolean isActive;
    private boolean isDeleted;
    private Date deletedDate;
    
    // Additional fields for display
    private String categoryName;
    private String supplierName;
    
    public Product() {
        this.isActive = true;
        this.isDeleted = false;
        this.createdDate = new Date();
    }
    
    public Product(String sku, String productName, int categoryId, int supplierId, 
                   BigDecimal price, BigDecimal costPrice, int initialStock) {
        this.sku = sku;
        this.productName = productName;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.price = price;
        this.costPrice = costPrice;
        this.initialStock = initialStock;
        this.currentStock = initialStock;
        this.isActive = true;
        this.isDeleted = false;
        this.createdDate = new Date();
    }
    
    // Getters and Setters
    public int getProductId() {
        return productId;
    }
    
    public void setProductId(int productId) {
        this.productId = productId;
    }
    
    public String getSku() {
        return sku;
    }
    
    public void setSku(String sku) {
        this.sku = sku;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
    
    public int getSupplierId() {
        return supplierId;
    }
    
    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public BigDecimal getCostPrice() {
        return costPrice;
    }
    
    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }
    
    public int getCurrentStock() {
        return currentStock;
    }
    
    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }
    
    public int getInitialStock() {
        return initialStock;
    }
    
    public void setInitialStock(int initialStock) {
        this.initialStock = initialStock;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Date getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }
    
    public Date getModifiedDate() {
        return modifiedDate;
    }
    
    public void setModifiedDate(Date modifiedDate) {
        this.modifiedDate = modifiedDate;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }
    
    public boolean isDeleted() {
        return isDeleted;
    }
    
    public void setDeleted(boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
    
    public Date getDeletedDate() {
        return deletedDate;
    }
    
    public void setDeletedDate(Date deletedDate) {
        this.deletedDate = deletedDate;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getSupplierName() {
        return supplierName;
    }
    
    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }
    
    public BigDecimal getProfit() {
        if (price != null && costPrice != null) {
            return price.subtract(costPrice);
        }
        return BigDecimal.ZERO;
    }
    
    public BigDecimal getProfitMargin() {
        if (price != null && costPrice != null && price.compareTo(BigDecimal.ZERO) > 0) {
            return getProfit().divide(price, 4, BigDecimal.ROUND_HALF_UP)
                              .multiply(new BigDecimal(100));
        }
        return BigDecimal.ZERO;
    }
    
    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", sku='" + sku + '\'' +
                ", productName='" + productName + '\'' +
                ", price=" + price +
                ", costPrice=" + costPrice +
                ", imageUrl=" + (imageUrl != null ? "[" + imageUrl.length() + " chars]" : "null") +
                ", description=" + (description != null ? "[" + description.length() + " chars]" : "null") +
                '}';
    }
}