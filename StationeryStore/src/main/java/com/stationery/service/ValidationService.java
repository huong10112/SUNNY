package com.stationery.service;

import java.math.BigDecimal;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.HashMap;
import java.util.Map;

public class ValidationService {
    
    // SKU Pattern: ^[A-Z]{2,3}-[A-Z]{3,6}-[0-9]{5}-[A-Z]{1,3}$
    private static final Pattern SKU_PATTERN = 
        Pattern.compile("^[A-Z]{2,3}-[A-Z]{3,6}-\\d{5}-[A-Z]{1,3}$");
    
    // Product Name Pattern: ^[\p{L}0-9\s\.,]{2,255}$
    private static final Pattern PRODUCT_NAME_PATTERN = 
        Pattern.compile("^[\\p{L}0-9\\s\\.,]{2,255}$");
    
    // URL Pattern
    private static final Pattern URL_PATTERN = 
        Pattern.compile("^(https?://).*$", Pattern.CASE_INSENSITIVE);
    
    // Image URL Pattern
    private static final Pattern IMAGE_URL_PATTERN = 
        Pattern.compile(".*\\.(jpg|jpeg|png|gif|webp)$", Pattern.CASE_INSENSITIVE);
    
    // Category/Supplier Name Pattern
    private static final Pattern NAME_PATTERN = 
        Pattern.compile("^[\\p{L}0-9\\s\\.,]{2,255}$");
    
    // XSS Pattern
    private static final Pattern XSS_PATTERN = 
        Pattern.compile(".*(<script|</script>|javascript:|onclick=|onload=|onerror=|onmouse|iframe|alert\\(|eval\\().*", 
                       Pattern.CASE_INSENSITIVE);
    
    public Map<String, String> validateProductSKU(String sku, boolean checkExists) {
        Map<String, String> errors = new HashMap<>();
        
        // P01 – SKU trống
        if (sku == null || sku.trim().isEmpty()) {
            errors.put("P01", "SKU không được để trống");
            return errors;
        }
        
        sku = sku.trim();
        
        // P03 – Độ dài >20 ký tự
        if (sku.length() > 20) {
            errors.put("P03", "SKU không được vượt quá 20 ký tự");
        }
        
        // P20 – Cấu trúc SKU không đúng chuẩn
        if (!SKU_PATTERN.matcher(sku).matches()) {
            errors.put("P20", "Cấu trúc SKU không đúng định dạng: [CategoryCode]-[SupplierCode]-[ProductNumber]-[Variant]");
        } else {
            // Kiểm tra chi tiết các phần
            String[] parts = sku.split("-");
            if (parts.length == 4) {
                // P21 – ProductNumber không phải 5 số
                if (!parts[2].matches("\\d{5}")) {
                    errors.put("P21", "ProductNumber phải là 5 chữ số (00001-99999)");
                }
                
                // Kiểm tra CategoryCode
                if (!parts[0].matches("[A-Z]{2,3}")) {
                    errors.put("P20", "CategoryCode phải là 2-3 ký tự chữ hoa");
                }
                
                // Kiểm tra SupplierCode
                if (!parts[1].matches("[A-Z]{3,6}")) {
                    errors.put("P20", "SupplierCode phải là 3-6 ký tự chữ hoa");
                }
                
                // Kiểm tra Variant
                if (!parts[3].matches("[A-Z]{1,3}")) {
                    errors.put("P20", "Variant phải là 1-3 ký tự chữ hoa");
                }
            }
        }
        
        // P02 – Ký tự không hợp lệ
        if (!sku.matches("^[A-Z0-9-]+$")) {
            errors.put("P02", "SKU chỉ được chứa chữ hoa (A-Z), số (0-9) và dấu gạch ngang");
        }
        
        return errors;
    }
    
    public Map<String, String> validateProductName(String productName) {
        Map<String, String> errors = new HashMap<>();
        
        // P05 – Trống
        if (productName == null || productName.trim().isEmpty()) {
            errors.put("P05", "Tên sản phẩm không được để trống");
            return errors;
        }
        
        productName = productName.trim();
        
        // P06 – <2 ký tự
        if (productName.length() < 2) {
            errors.put("P06", "Tên sản phẩm phải có ít nhất 2 ký tự");
        }
        
        // P08 – >255 ký tự
        if (productName.length() > 255) {
            errors.put("P08", "Tên sản phẩm không được vượt quá 255 ký tự");
        }
        
        // P07 – Ký tự đặc biệt
        if (!PRODUCT_NAME_PATTERN.matcher(productName).matches()) {
            errors.put("P07", "Tên sản phẩm chỉ được chứa chữ cái, số, khoảng trắng, dấu chấm và dấu phẩy");
        }
        
        return errors;
    }
    
    public Map<String, String> validateProductPrice(BigDecimal price, BigDecimal costPrice) {
        Map<String, String> errors = new HashMap<>();
        
        // P09 – Trống
        if (price == null) {
            errors.put("P09", "Giá sản phẩm không được để trống");
            return errors;
        }
        
        // P10 – Giá < 0
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            errors.put("P10", "Giá sản phẩm không được âm");
        }
        
        // P22 – Giá < Giá vốn
        if (costPrice != null && price.compareTo(costPrice) < 0) {
            errors.put("P22", "Giá bán không được thấp hơn giá vốn");
        }
        
        // P23 – Lợi nhuận âm
        if (costPrice != null) {
            BigDecimal profit = price.subtract(costPrice);
            if (profit.compareTo(BigDecimal.ZERO) < 0) {
                errors.put("P23", "Lợi nhuận không được âm");
            }
        }
        
        return errors;
    }
    
    public Map<String, String> validateCategoryName(String categoryName) {
        Map<String, String> errors = new HashMap<>();
        
        if (categoryName == null || categoryName.trim().isEmpty()) {
            errors.put("P11", "Tên thể loại không được để trống");
            return errors;
        }
        
        categoryName = categoryName.trim();
        
        if (categoryName.length() < 2) {
            errors.put("P11", "Tên thể loại phải có ít nhất 2 ký tự");
        }
        
        if (categoryName.length() > 255) {
            errors.put("P11", "Tên thể loại không được vượt quá 255 ký tự");
        }
        
        if (!NAME_PATTERN.matcher(categoryName).matches()) {
            errors.put("P11", "Tên thể loại chứa ký tự không hợp lệ");
        }
        
        return errors;
    }
    
    public Map<String, String> validateSupplierName(String supplierName) {
        Map<String, String> errors = new HashMap<>();
        
        if (supplierName == null || supplierName.trim().isEmpty()) {
            errors.put("P13", "Tên nhà cung cấp không được để trống");
            return errors;
        }
        
        supplierName = supplierName.trim();
        
        if (supplierName.length() < 2) {
            errors.put("P13", "Tên nhà cung cấp phải có ít nhất 2 ký tự");
        }
        
        if (supplierName.length() > 255) {
            errors.put("P13", "Tên nhà cung cấp không được vượt quá 255 ký tự");
        }
        
        if (!NAME_PATTERN.matcher(supplierName).matches()) {
            errors.put("P13", "Tên nhà cung cấp chứa ký tự không hợp lệ");
        }
        
        return errors;
    }
    
    public Map<String, String> validateStock(Integer stock) {
        Map<String, String> errors = new HashMap<>();
        
        // P15 – Trống
        if (stock == null) {
            errors.put("P15", "Số lượng tồn kho không được để trống");
            return errors;
        }
        
        // P16 – <0
        if (stock < 0) {
            errors.put("P16", "Số lượng tồn kho không được âm");
        }
        
        return errors;
    }
    
    public Map<String, String> validateImageUrl(String imageUrl) {
        Map<String, String> errors = new HashMap<>();
        
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            imageUrl = imageUrl.trim();
            
            // P25 – URL quá dài
            if (imageUrl.length() > 500) {
                errors.put("P25", "URL ảnh không được vượt quá 500 ký tự");
            }
            
            // P26 – URL không hợp lệ (protocol)
            if (!URL_PATTERN.matcher(imageUrl).matches()) {
                errors.put("P26", "URL ảnh phải bắt đầu với http:// hoặc https://");
            }
            
            // P17 – Định dạng ảnh không hợp lệ
            if (!IMAGE_URL_PATTERN.matcher(imageUrl).matches()) {
                errors.put("P17", "Định dạng ảnh không hợp lệ (chỉ chấp nhận JPG, JPEG, PNG, GIF, WEBP)");
            }
            
            // P27 – XSS trong URL
            if (XSS_PATTERN.matcher(imageUrl).matches()) {
                errors.put("P27", "URL ảnh chứa nội dung không an toàn");
            }
        }
        
        return errors;
    }
    
    public Map<String, String> validateImageFile(String fileName, Long fileSize) {
        Map<String, String> errors = new HashMap<>();
        
        if (fileName != null && !fileName.trim().isEmpty()) {
            fileName = fileName.trim().toLowerCase();
            
            // P17 – Định dạng không hợp lệ
            if (!fileName.matches(".*\\.(jpg|jpeg|png|gif|webp)$")) {
                errors.put("P17", "Định dạng ảnh không hợp lệ (chỉ chấp nhận JPG, JPEG, PNG, GIF, WEBP)");
            }
            
            // P18 – Kích thước quá lớn
            if (fileSize != null && fileSize > 5 * 1024 * 1024) { // 5MB
                errors.put("P18", "Kích thước ảnh quá lớn (tối đa 5MB)");
            }
        }
        
        return errors;
    }
    
    public Map<String, String> validateDescription(String description) {
        Map<String, String> errors = new HashMap<>();
        
        if (description != null && !description.trim().isEmpty()) {
            description = description.trim();
            
            // P19 – Quá dài
            if (description.length() > 1000) {
                errors.put("P19", "Mô tả không được vượt quá 1000 ký tự");
            }
            
            // P28 – XSS trong mô tả
            if (XSS_PATTERN.matcher(description).matches()) {
                errors.put("P28", "Mô tả chứa nội dung không an toàn");
            }
        }
        
        return errors;
    }
    
    public String sanitizeInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return input;
        }
        
        input = input.trim();
        
        // Loại bỏ các thẻ HTML và script
        String sanitized = input
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll("\"", "&quot;")
            .replaceAll("'", "&#39;")
            .replaceAll("\n", "<br>")
            .replaceAll("\r", "");
        
        // Loại bỏ các ký tự đặc biệt nguy hiểm
        sanitized = sanitized.replaceAll("javascript:", "")
                           .replaceAll("vbscript:", "")
                           .replaceAll("onclick", "")
                           .replaceAll("onload", "")
                           .replaceAll("onerror", "");
        
        return sanitized;
    }
    
    public boolean isValidImageFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return true; // Không có file là hợp lệ
        }
        
        String lowerFileName = fileName.toLowerCase();
        return lowerFileName.matches(".*\\.(jpg|jpeg|png|gif|webp)$");
    }
    
    public boolean isValidImageSize(Long fileSize) {
        if (fileSize == null) {
            return true; // Không có file
        }
        return fileSize <= 5 * 1024 * 1024; // 5MB
    }
    
    public String generateSKU(String categoryCode, String supplierCode, 
                              String productNumber, String variant) {
        try {
            // Đảm bảo các tham số đúng định dạng
            String catCode = categoryCode.toUpperCase();
            String supCode = supplierCode.toUpperCase();
            String prodNum = String.format("%05d", Integer.parseInt(productNumber));
            String var = variant.toUpperCase();
            
            return String.format("%s-%s-%s-%s", catCode, supCode, prodNum, var);
        } catch (Exception e) {
            return null;
        }
    }
    
    public String getErrorDescription(String errorCode) {
        Map<String, String> errorMessages = new HashMap<>();
        
        errorMessages.put("P01", "SKU không được để trống");
        errorMessages.put("P02", "SKU chỉ được chứa chữ hoa (A-Z), số (0-9) và dấu gạch ngang");
        errorMessages.put("P03", "SKU không được vượt quá 20 ký tự");
        errorMessages.put("P04", "SKU đã tồn tại trong hệ thống");
        errorMessages.put("P05", "Tên sản phẩm không được để trống");
        errorMessages.put("P06", "Tên sản phẩm phải có ít nhất 2 ký tự");
        errorMessages.put("P07", "Tên sản phẩm chỉ được chứa chữ cái, số, khoảng trắng, dấu chấm và dấu phẩy");
        errorMessages.put("P08", "Tên sản phẩm không được vượt quá 255 ký tự");
        errorMessages.put("P09", "Giá sản phẩm không được để trống");
        errorMessages.put("P10", "Giá sản phẩm không được âm");
        errorMessages.put("P11", "Thể loại không được để trống");
        errorMessages.put("P12", "Thể loại không tồn tại");
        errorMessages.put("P13", "Nhà cung cấp không được để trống");
        errorMessages.put("P14", "Nhà cung cấp không tồn tại");
        errorMessages.put("P15", "Số lượng tồn kho không được để trống");
        errorMessages.put("P16", "Số lượng tồn kho không được âm");
        errorMessages.put("P17", "Định dạng ảnh không hợp lệ (chỉ chấp nhận JPG/PNG/GIF/WEBP)");
        errorMessages.put("P18", "Kích thước ảnh quá lớn (tối đa 5MB)");
        errorMessages.put("P19", "Mô tả không được vượt quá 1000 ký tự");
        errorMessages.put("P20", "Cấu trúc SKU không đúng định dạng");
        errorMessages.put("P21", "ProductNumber phải là 5 chữ số");
        errorMessages.put("P22", "Giá bán không được thấp hơn giá vốn");
        errorMessages.put("P23", "Lợi nhuận không được âm");
        errorMessages.put("P24", "Giá mới thấp hơn giá vốn khi có tồn kho");
        errorMessages.put("P25", "URL ảnh không được vượt quá 500 ký tự");
        errorMessages.put("P26", "URL ảnh phải bắt đầu với http:// hoặc https://");
        errorMessages.put("P27", "URL ảnh chứa nội dung không an toàn");
        errorMessages.put("P28", "Mô tả chứa nội dung không an toàn");
        errorMessages.put("P30", "Không được phép sửa SKU");
        errorMessages.put("P31", "Không thể xóa vì tồn kho > 0");
        errorMessages.put("P32", "Không thể xóa vì có trong đơn hàng đang hoạt động");
        
        return errorMessages.getOrDefault(errorCode, "Lỗi không xác định: " + errorCode);
    }
}