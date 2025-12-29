package com.stationery;

import com.stationery.dao.DatabaseConnection;
import com.stationery.model.Product;
import com.stationery.model.Category;
import com.stationery.model.Supplier;
import com.stationery.service.ProductService;
import com.stationery.service.ValidationService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Logger;

public class MainApp {
    private static final Logger logger = Logger.getLogger(MainApp.class.getName());
    private static final Scanner scanner = new Scanner(System.in);
    private static ProductService productService = new ProductService();
    private static ValidationService validationService = new ValidationService();
    
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  HỆ THỐNG QUẢN LÝ VĂN PHÒNG PHẨM");
        System.out.println("==========================================");
        
        // Test kết nối database
        testDatabaseConnection();
        
        // Hiển thị menu chính
        showMainMenu();
        
        scanner.close();
    }
    
    private static void testDatabaseConnection() {
        System.out.println("\n🔍 Đang kiểm tra kết nối Database...");
        try {
            DatabaseConnection.testConnection();
            System.out.println("✅ Kết nối Database thành công!");
        } catch (Exception e) {
            System.out.println("❌ Lỗi kết nối Database: " + e.getMessage());
            System.out.println("Vui lòng kiểm tra:");
            System.out.println("1. SQL Server có đang chạy không");
            System.out.println("2. Database StationeryStoreDB đã tạo chưa");
            System.out.println("3. Username/password trong DatabaseConnection.java");
            System.exit(1);
        }
    }
    
    private static void showMainMenu() {
        while (true) {
            System.out.println("\n══════════════════════════════════════");
            System.out.println("           MENU CHÍNH");
            System.out.println("══════════════════════════════════════");
            System.out.println("1. 📋 Quản lý sản phẩm");
            System.out.println("2. 🧪 Kiểm tra validation");
            System.out.println("3. 🌐 Test API REST");
            System.out.println("4. 📊 Xem dữ liệu mẫu");
            System.out.println("5. ❌ Thoát");
            System.out.println("══════════════════════════════════════");
            System.out.print("Chọn chức năng (1-5): ");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    showProductManagementMenu();
                    break;
                case "2":
                    showValidationTestMenu();
                    break;
                case "3":
                    showAPITestMenu();
                    break;
                case "4":
                    showSampleData();
                    break;
                case "5":
                    System.out.println("\n👋 Cảm ơn đã sử dụng hệ thống!");
                    return;
                default:
                    System.out.println("⚠️ Lựa chọn không hợp lệ!");
            }
        }
    }
    
    private static void showProductManagementMenu() {
        while (true) {
            System.out.println("\n══════════════════════════════════════");
            System.out.println("       QUẢN LÝ SẢN PHẨM");
            System.out.println("══════════════════════════════════════");
            System.out.println("1. 📄 Danh sách sản phẩm");
            System.out.println("2. ➕ Thêm sản phẩm mới (full)");
            System.out.println("3. ✏️  Tìm sản phẩm theo SKU");
            System.out.println("4. 🖼️  Test Image & Description");
            System.out.println("5. 🗑️  Xóa sản phẩm (soft delete)");
            System.out.println("6. ↩️  Quay lại menu chính");
            System.out.println("══════════════════════════════════════");
            System.out.print("Chọn chức năng (1-6): ");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    listAllProducts();
                    break;
                case "2":
                    addNewProductFull();
                    break;
                case "3":
                    findProductBySKU();
                    break;
                case "4":
                    testImageAndDescription();
                    break;
                case "5":
                    deleteProduct();
                    break;
                case "6":
                    return;
                default:
                    System.out.println("⚠️ Lựa chọn không hợp lệ!");
            }
        }
    }
    
    private static void listAllProducts() {
        System.out.println("\n📋 DANH SÁCH SẢN PHẨM");
        System.out.println("════════════════════════════════════════════════════════════════════════════");
        
        List<Product> products = productService.getAllProducts();
        
        if (products.isEmpty()) {
            System.out.println("📭 Không có sản phẩm nào trong hệ thống!");
            return;
        }
        
        System.out.printf("%-5s %-25s %-15s %-10s %-12s %-8s %-15s %-10s%n",
            "STT", "Tên sản phẩm", "SKU", "Giá", "Giá vốn", "Tồn kho", "Ảnh", "Mô tả");
        System.out.println("════════════════════════════════════════════════════════════════════════════");
        
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            String imageStatus = (p.getImageUrl() != null && !p.getImageUrl().isEmpty()) ? "✅" : "❌";
            String descStatus = (p.getDescription() != null && !p.getDescription().isEmpty()) ? "✅" : "❌";
            
            System.out.printf("%-5d %-25s %-15s %-,10.0f %-,12.0f %-8d %-15s %-10s%n",
                i + 1,
                truncate(p.getProductName(), 25),
                p.getSku(),
                p.getPrice(),
                p.getCostPrice(),
                p.getCurrentStock(),
                imageStatus,
                descStatus);
        }
        
        System.out.println("════════════════════════════════════════════════════════════════════════════");
        System.out.println("Tổng số sản phẩm: " + products.size());
        System.out.println("Legend: ✅ = Có, ❌ = Không có");
    }
    
    private static void addNewProductFull() {
        System.out.println("\n➕ THÊM SẢN PHẨM MỚI (ĐẦY ĐỦ)");
        System.out.println("══════════════════════════════════════");
        
        try {
            // Nhập thông tin cơ bản
            System.out.print("Nhập SKU (hoặc ENTER để tạo tự động): ");
            String skuInput = scanner.nextLine().trim();
            String sku;
            
            if (skuInput.isEmpty()) {
                // Tạo SKU tự động
                System.out.print("Nhập CategoryCode (PEN/BOOK/NOT): ");
                String categoryCode = scanner.nextLine().trim().toUpperCase();
                
                System.out.print("Nhập SupplierCode (3-6 ký tự, VD: TLONG, HP): ");
                String supplierCode = scanner.nextLine().trim().toUpperCase();
                
                System.out.print("Nhập ProductNumber (1-99999): ");
                String productNumber = scanner.nextLine().trim();
                
                System.out.print("Nhập Variant (1-3 ký tự, VD: BL, L, XL): ");
                String variant = scanner.nextLine().trim().toUpperCase();
                
                sku = validationService.generateSKU(categoryCode, supplierCode, productNumber, variant);
                if (sku == null) {
                    System.out.println("❌ Không thể tạo SKU tự động!");
                    return;
                }
                System.out.println("✅ SKU được tạo: " + sku);
            } else {
                sku = skuInput;
            }
            
            // Kiểm tra SKU đã tồn tại chưa
            if (productService.checkSKUExists(sku)) {
                System.out.println("❌ SKU đã tồn tại trong hệ thống!");
                return;
            }
            
            // Nhập thông tin còn lại
            System.out.print("Nhập tên sản phẩm: ");
            String productName = scanner.nextLine().trim();
            
            System.out.print("Nhập giá bán: ");
            BigDecimal price = new BigDecimal(scanner.nextLine().trim());
            
            System.out.print("Nhập giá vốn: ");
            BigDecimal costPrice = new BigDecimal(scanner.nextLine().trim());
            
            System.out.print("Nhập số lượng tồn kho ban đầu: ");
            int initialStock = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Nhập Category ID (1-3): ");
            int categoryId = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Nhập Supplier ID (1-3): ");
            int supplierId = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Nhập URL ảnh sản phẩm (không bắt buộc): ");
            String imageUrl = scanner.nextLine().trim();
            
            System.out.print("Nhập mô tả sản phẩm (không bắt buộc): ");
            String description = scanner.nextLine().trim();
            
            // Tạo đối tượng Product
            Product product = new Product(sku, productName, categoryId, supplierId, 
                                        price, costPrice, initialStock);
            product.setImageUrl(imageUrl.isEmpty() ? null : imageUrl);
            product.setDescription(description.isEmpty() ? null : description);
            
            // Validate sản phẩm
            System.out.println("\n🔍 Đang validate sản phẩm...");
            Map<String, List<String>> validationResults = productService.validateProduct(product, true);
            
            if (!validationResults.get("errors").isEmpty()) {
                System.out.println("\n❌ LỖI VALIDATION:");
                for (String error : validationResults.get("errors")) {
                    System.out.println("  - " + error);
                }
                
                if (!validationResults.get("warnings").isEmpty()) {
                    System.out.println("\n⚠️ CẢNH BÁO:");
                    for (String warning : validationResults.get("warnings")) {
                        System.out.println("  - " + warning);
                    }
                }
                
                System.out.print("\nBạn có muốn tiếp tục bất chấp lỗi? (y/n): ");
                String force = scanner.nextLine().trim().toLowerCase();
                if (!force.equals("y")) {
                    System.out.println("❌ Đã hủy thêm sản phẩm!");
                    return;
                }
            } else if (!validationResults.get("warnings").isEmpty()) {
                System.out.println("\n⚠️ CẢNH BÁO:");
                for (String warning : validationResults.get("warnings")) {
                    System.out.println("  - " + warning);
                }
                
                System.out.print("\nBạn có muốn tiếp tục? (y/n): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                if (!confirm.equals("y")) {
                    System.out.println("❌ Đã hủy thêm sản phẩm!");
                    return;
                }
            } else {
                System.out.println("✅ Tất cả validation đều hợp lệ!");
            }
            
            // Thêm sản phẩm
            System.out.print("\nXác nhận thêm sản phẩm? (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if (confirm.equals("y")) {
                Map<String, Object> result = productService.addProduct(product);
                
                if ((Boolean) result.get("success")) {
                    System.out.println("✅ Thêm sản phẩm thành công! ID: " + result.get("productId"));
                    
                    if (result.containsKey("warnings")) {
                        List<String> warnings = (List<String>) result.get("warnings");
                        System.out.println("\n⚠️ CẢNH BÁO:");
                        for (String warning : warnings) {
                            System.out.println("  - " + warning);
                        }
                    }
                } else {
                    System.out.println("❌ Lỗi khi thêm sản phẩm:");
                    List<String> errors = (List<String>) result.get("errors");
                    for (String error : errors) {
                        System.out.println("  - " + error);
                    }
                }
            } else {
                System.out.println("❌ Đã hủy thêm sản phẩm!");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Lỗi định dạng số: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Lỗi: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void findProductBySKU() {
        System.out.println("\n🔍 TÌM SẢN PHẨM THEO SKU");
        System.out.println("══════════════════════════════════════");
        
        System.out.print("Nhập SKU cần tìm: ");
        String sku = scanner.nextLine().trim();
        
        // Validate SKU
        Map<String, String> skuErrors = validationService.validateProductSKU(sku, false);
        if (!skuErrors.isEmpty()) {
            System.out.println("\n❌ SKU không hợp lệ:");
            for (String error : skuErrors.values()) {
                System.out.println("  - " + error);
            }
            return;
        }
        
        // Tìm sản phẩm
        Product product = productService.getProductBySKU(sku);
        
        if (product == null) {
            System.out.println("❌ Không tìm thấy sản phẩm với SKU: " + sku);
            return;
        }
        
        // Hiển thị thông tin chi tiết
        System.out.println("\n✅ TÌM THẤY SẢN PHẨM:");
        System.out.println("══════════════════════════════════════");
        System.out.println("ID: " + product.getProductId());
        System.out.println("SKU: " + product.getSku());
        System.out.println("Tên sản phẩm: " + product.getProductName());
        System.out.println("Giá bán: " + String.format("%,.0f VND", product.getPrice()));
        System.out.println("Giá vốn: " + String.format("%,.0f VND", product.getCostPrice()));
        System.out.println("Lợi nhuận: " + String.format("%,.0f VND (%.1f%%)", 
            product.getProfit(), product.getProfitMargin()));
        System.out.println("Số lượng tồn: " + product.getCurrentStock());
        
        // Hiển thị ảnh
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            System.out.println("URL ảnh: " + truncate(product.getImageUrl(), 50));
            System.out.println("  (Độ dài: " + product.getImageUrl().length() + " ký tự)");
        } else {
            System.out.println("URL ảnh: ❌ Không có");
        }
        
        // Hiển thị mô tả
        if (product.getDescription() != null && !product.getDescription().isEmpty()) {
            System.out.println("Mô tả: " + truncate(product.getDescription(), 100));
            System.out.println("  (Độ dài: " + product.getDescription().length() + " ký tự)");
        } else {
            System.out.println("Mô tả: ❌ Không có");
        }
        
        System.out.println("Ngày tạo: " + product.getCreatedDate());
        System.out.println("Trạng thái: " + (product.isActive() ? "🟢 Đang hoạt động" : "🔴 Ngừng hoạt động"));
    }
    
    private static void testImageAndDescription() {
        System.out.println("\n🖼️  KIỂM TRA VALIDATION ẢNH & MÔ TẢ");
        System.out.println("══════════════════════════════════════");
        
        System.out.println("1. Test URL ảnh");
        System.out.println("2. Test nội dung mô tả");
        System.out.println("3. Test file ảnh");
        System.out.print("Chọn: ");
        
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                testImageUrlValidation();
                break;
            case "2":
                testDescriptionValidation();
                break;
            case "3":
                testImageFileValidation();
                break;
            default:
                System.out.println("Lựa chọn không hợp lệ!");
        }
    }
    
    private static void testImageUrlValidation() {
        System.out.println("\n🔗 TEST VALIDATION URL ẢNH");
        System.out.println("══════════════════════════════════════");
        
        String[][] testCases = {
            {"https://example.com/image.jpg", "✅ URL hợp lệ"},
            {"https://example.com/image.png", "✅ URL hợp lệ"},
            {"https://example.com/image.jpeg", "✅ URL hợp lệ"},
            {"https://example.com/image.gif", "✅ URL hợp lệ"},
            {"https://example.com/image.webp", "✅ URL hợp lệ"},
            {"http://example.com/image.jpg", "✅ URL hợp lệ (HTTP)"},
            {"ftp://example.com/image.jpg", "❌ Sai protocol - P26"},
            {"example.com/image.jpg", "❌ Thiếu protocol - P26"},
            {"https://example.com/image.pdf", "❌ Sai định dạng - P17"},
            {"https://example.com/image", "❌ Thiếu phần mở rộng - P17"},
            {"javascript:alert('xss')", "❌ XSS trong URL - P27"},
            {"https://example.com/" + "a".repeat(501), "❌ URL quá dài - P25"},
            {"", "✅ Không có URL (hợp lệ)"},
        };
        
        for (String[] testCase : testCases) {
            String url = testCase[0];
            String expected = testCase[1];
            
            Map<String, String> errors = validationService.validateImageUrl(url);
            
            System.out.println("\n📝 Test: '" + truncate(url, 40) + "'");
            System.out.println("Mong đợi: " + expected);
            
            if (errors.isEmpty()) {
                System.out.println("Kết quả: ✅ Hợp lệ");
            } else {
                System.out.println("Kết quả: ❌ Không hợp lệ");
                for (String error : errors.values()) {
                    System.out.println("  - " + error);
                }
            }
        }
        
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static void testDescriptionValidation() {
        System.out.println("\n📝 TEST VALIDATION MÔ TẢ");
        System.out.println("══════════════════════════════════════");
        
        String[][] testCases = {
            {"Đây là mô tả hợp lệ", "✅ Mô tả hợp lệ"},
            {"Mô tả với <b>HTML</b>", "⚠️  HTML được sanitize"},
            {"<script>alert('xss')</script>", "❌ XSS - P28"},
            {"Nội dung với javascript:code", "❌ XSS - P28"},
            {"Nội dung với onclick=alert()", "❌ XSS - P28"},
            {"Nội dung " + "A".repeat(1001), "❌ Quá dài - P19"},
            {"", "✅ Không có mô tả (hợp lệ)"},
        };
        
        for (String[] testCase : testCases) {
            String desc = testCase[0];
            String expected = testCase[1];
            
            Map<String, String> errors = validationService.validateDescription(desc);
            
            System.out.println("\n📝 Test: '" + truncate(desc, 40) + "'");
            System.out.println("Mong đợi: " + expected);
            
            if (errors.isEmpty()) {
                System.out.println("Kết quả: ✅ Hợp lệ");
                System.out.println("Sanitized: " + validationService.sanitizeInput(desc));
            } else {
                System.out.println("Kết quả: ❌ Không hợp lệ");
                for (String error : errors.values()) {
                    System.out.println("  - " + error);
                }
            }
        }
        
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static void testImageFileValidation() {
        System.out.println("\n📁 TEST VALIDATION FILE ẢNH");
        System.out.println("══════════════════════════════════════");
        
        Object[][] testCases = {
            {"image.jpg", 1024L, "✅ File hợp lệ"},
            {"image.png", 2 * 1024 * 1024L, "✅ File hợp lệ (2MB)"},
            {"image.jpeg", 6 * 1024 * 1024L, "❌ Quá lớn - P18"},
            {"image.pdf", 1024L, "❌ Sai định dạng - P17"},
            {"image", 1024L, "❌ Thiếu phần mở rộng - P17"},
            {"image.jpg", null, "✅ Không có kích thước"},
            {"", 1024L, "✅ Không có file"},
        };
        
        for (Object[] testCase : testCases) {
            String fileName = (String) testCase[0];
            Long fileSize = (Long) testCase[1];
            String expected = (String) testCase[2];
            
            Map<String, String> errors = validationService.validateImageFile(fileName, fileSize);
            
            System.out.println("\n📝 Test: File='" + fileName + "', Size=" + 
                (fileSize != null ? fileSize/1024 + "KB" : "null"));
            System.out.println("Mong đợi: " + expected);
            
            if (errors.isEmpty()) {
                System.out.println("Kết quả: ✅ Hợp lệ");
            } else {
                System.out.println("Kết quả: ❌ Không hợp lệ");
                for (String error : errors.values()) {
                    System.out.println("  - " + error);
                }
            }
        }
        
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static void deleteProduct() {
        System.out.println("\n🗑️  XÓA SẢN PHẨM (SOFT DELETE)");
        System.out.println("══════════════════════════════════════");
        
        System.out.print("Nhập SKU sản phẩm cần xóa: ");
        String sku = scanner.nextLine().trim();
        
        // Tìm sản phẩm
        Product product = productService.getProductBySKU(sku);
        
        if (product == null) {
            System.out.println("❌ Không tìm thấy sản phẩm với SKU: " + sku);
            return;
        }
        
        // Hiển thị thông tin sản phẩm
        System.out.println("\n📋 THÔNG TIN SẢN PHẨM:");
        System.out.println("Tên: " + product.getProductName());
        System.out.println("SKU: " + product.getSku());
        System.out.println("Số lượng tồn: " + product.getCurrentStock());
        System.out.println("Giá bán: " + String.format("%,.0f VND", product.getPrice()));
        
        // Kiểm tra điều kiện xóa
        if (product.getCurrentStock() > 0) {
            System.out.println("\n❌ KHÔNG THỂ XÓA: Sản phẩm còn tồn kho (" + 
                product.getCurrentStock() + " sản phẩm)");
            return;
        }
        
        // Xác nhận xóa
        System.out.print("\n⚠️  Bạn có chắc chắn muốn xóa sản phẩm này? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (!confirm.equals("y")) {
            System.out.println("❌ Đã hủy xóa sản phẩm!");
            return;
        }
        
        // Thực hiện xóa
        Map<String, Object> result = productService.deleteProduct(product.getProductId(), "Admin");
        
        if ((Boolean) result.get("success")) {
            System.out.println("✅ Đã xóa sản phẩm thành công!");
            
            // Hiển thị cảnh báo nếu có
            if (result.containsKey("warnings")) {
                List<String> warnings = (List<String>) result.get("warnings");
                for (String warning : warnings) {
                    System.out.println("⚠️  " + warning);
                }
            }
        } else {
            System.out.println("❌ Lỗi khi xóa sản phẩm:");
            List<String> errors = (List<String>) result.get("errors");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
    }
    
    private static void showValidationTestMenu() {
        System.out.println("\n🧪 KIỂM TRA VALIDATION");
        System.out.println("══════════════════════════════════════");
        System.out.println("1. 🔤 Kiểm tra validation SKU");
        System.out.println("2. 📛 Kiểm tra validation tên sản phẩm");
        System.out.println("3. 💰 Kiểm tra validation giá");
        System.out.println("4. 📦 Kiểm tra validation số lượng");
        System.out.println("5. 🖼️  Kiểm tra validation ảnh & mô tả");
        System.out.println("6. ↩️  Quay lại menu chính");
        System.out.println("══════════════════════════════════════");
        System.out.print("Chọn chức năng (1-6): ");
        
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                testSKUValidation();
                break;
            case "2":
                testProductNameValidation();
                break;
            case "3":
                testPriceValidation();
                break;
            case "4":
                testStockValidation();
                break;
            case "5":
                testImageAndDescription();
                break;
            case "6":
                return;
            default:
                System.out.println("⚠️ Lựa chọn không hợp lệ!");
        }
    }
    
    private static void testSKUValidation() {
        System.out.println("\n🔤 KIỂM TRA VALIDATION SKU");
        System.out.println("══════════════════════════════════════");
        
        String[][] testCases = {
            {"PEN-TLONG-00001-BL", "✅ SKU hợp lệ đầy đủ"},
            {"BOOK-STAPLE-12345-L", "✅ SKU hợp lệ với BOOK"},
            {"NOT-BIC-99999-RD", "✅ SKU hợp lệ với Variant 2 ký tự"},
            {"", "❌ SKU trống - P01"},
            {"PEN-THIENLONG-00001-BL", "❌ SupplierCode 9 ký tự > 6 - P20"},
            {"PEN-HP-00001-BL", "❌ SupplierCode 2 ký tự < 3 - P20"},
            {"PENCIL-TLONG-00001-BL", "❌ CategoryCode 5 ký tự > 3 - P20"},
            {"PEN-TLONG-123-BL", "❌ ProductNumber 3 số < 5 - P21"},
            {"pen-tlong-12345-bl", "❌ Chữ thường - P20"},
            {"PEN-TLONG-12345-BL@", "❌ Ký tự đặc biệt - P02"},
            {"A".repeat(21), "❌ Quá dài - P03"},
        };
        
        for (String[] testCase : testCases) {
            String sku = testCase[0];
            String expected = testCase[1];
            
            Map<String, String> errors = validationService.validateProductSKU(sku, false);
            
            System.out.println("\n📝 Test: " + sku);
            System.out.println("Mong đợi: " + expected);
            
            if (errors.isEmpty()) {
                System.out.println("Kết quả: ✅ Hợp lệ");
            } else {
                System.out.println("Kết quả: ❌ Không hợp lệ");
                for (String error : errors.values()) {
                    System.out.println("  - " + error);
                }
            }
        }
        
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static void testProductNameValidation() {
        System.out.println("\n📛 KIỂM TRA VALIDATION TÊN SẢN PHẨM");
        System.out.println("══════════════════════════════════════");
        
        String[][] testCases = {
            {"Bút bi Thiên Long", "✅ Tên hợp lệ"},
            {"A", "❌ Tên quá ngắn (<2 ký tự) - P06"},
            {"", "❌ Tên trống - P05"},
            {"Sản phẩm @#$%", "❌ Ký tự đặc biệt - P07"},
            {"Sản phẩm với dấu . và ,", "✅ Dấu . và , hợp lệ"},
            {"A".repeat(256), "❌ Quá dài - P08"},
        };
        
        for (String[] testCase : testCases) {
            String name = testCase[0];
            String expected = testCase[1];
            
            Map<String, String> errors = validationService.validateProductName(name);
            
            System.out.println("\n📝 Test: '" + name + "'");
            System.out.println("Mong đợi: " + expected);
            
            if (errors.isEmpty()) {
                System.out.println("Kết quả: ✅ Hợp lệ");
            } else {
                System.out.println("Kết quả: ❌ Không hợp lệ");
                for (String error : errors.values()) {
                    System.out.println("  - " + error);
                }
            }
        }
        
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static void testPriceValidation() {
        System.out.println("\n💰 KIỂM TRA VALIDATION GIÁ");
        System.out.println("══════════════════════════════════════");
        
        Object[][] testCases = {
            {"15000", "10000", "✅ Giá hợp lệ (lợi nhuận 5,000)"},
            {"-1000", "10000", "❌ Giá âm - P10"},
            {"9000", "10000", "❌ Giá < Giá vốn - P22"},
            {"10500", "10000", "⚠️  Lợi nhuận thấp (chỉ 5%)"},
        };
        
        for (Object[] testCase : testCases) {
            String priceStr = (String) testCase[0];
            String costStr = (String) testCase[1];
            String expected = (String) testCase[2];
            
            BigDecimal price = new BigDecimal(priceStr);
            BigDecimal costPrice = new BigDecimal(costStr);
            
            Map<String, String> errors = validationService.validateProductPrice(price, costPrice);
            
            System.out.println("\n📝 Test: Giá bán = " + priceStr + ", Giá vốn = " + costStr);
            System.out.println("Mong đợi: " + expected);
            
            if (errors.isEmpty()) {
                System.out.println("Kết quả: ✅ Hợp lệ");
                
                // Kiểm tra cảnh báo lợi nhuận thấp
                BigDecimal minPrice = costPrice.multiply(new BigDecimal("1.1"));
                if (price.compareTo(minPrice) < 0) {
                    System.out.println("⚠️  Cảnh báo: Lợi nhuận thấp (<10%)");
                }
            } else {
                System.out.println("Kết quả: ❌ Không hợp lệ");
                for (String error : errors.values()) {
                    System.out.println("  - " + error);
                }
            }
        }
        
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static void testStockValidation() {
        System.out.println("\n📦 KIỂM TRA VALIDATION SỐ LƯỢNG");
        System.out.println("══════════════════════════════════════");
        
        Object[][] testCases = {
            {100, "✅ Số lượng hợp lệ"},
            {0, "✅ Số lượng = 0 hợp lệ"},
            {-10, "❌ Số lượng âm - P16"},
            {null, "❌ Số lượng null - P15"},
        };
        
        for (Object[] testCase : testCases) {
            Integer stock = (Integer) testCase[0];
            String expected = (String) testCase[1];
            
            Map<String, String> errors = validationService.validateStock(stock);
            
            System.out.println("\n📝 Test: Số lượng = " + (stock != null ? stock : "null"));
            System.out.println("Mong đợi: " + expected);
            
            if (errors.isEmpty()) {
                System.out.println("Kết quả: ✅ Hợp lệ");
            } else {
                System.out.println("Kết quả: ❌ Không hợp lệ");
                for (String error : errors.values()) {
                    System.out.println("  - " + error);
                }
            }
        }
        
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static void showAPITestMenu() {
        System.out.println("\n🌐 TEST API REST");
        System.out.println("══════════════════════════════════════");
        System.out.println("Các endpoint API có sẵn:");
        System.out.println("1. GET  /api/products          - Lấy tất cả sản phẩm");
        System.out.println("2. GET  /api/products/{id}     - Lấy sản phẩm theo ID");
        System.out.println("3. GET  /api/products/sku/{sku}- Lấy sản phẩm theo SKU");
        System.out.println("4. GET  /api/products/active   - Lấy sản phẩm active");
        System.out.println("5. GET  /api/products/categories - Lấy danh mục");
        System.out.println("6. POST /api/products          - Thêm sản phẩm mới");
        System.out.println("7. PUT  /api/products/{id}     - Cập nhật sản phẩm");
        System.out.println("8. DELETE /api/products/{id}   - Xóa sản phẩm");
        System.out.println("\n📋 JSON mẫu cho POST:");
        System.out.println("{");
        System.out.println("  \"sku\": \"PEN-TLONG-00001-BL\",");
        System.out.println("  \"productName\": \"Bút bi Thiên Long\",");
        System.out.println("  \"categoryId\": 1,");
        System.out.println("  \"supplierId\": 1,");
        System.out.println("  \"price\": 15000,");
        System.out.println("  \"costPrice\": 10000,");
        System.out.println("  \"initialStock\": 100,");
        System.out.println("  \"imageUrl\": \"https://example.com/pen.jpg\",");
        System.out.println("  \"description\": \"Bút bi Thiên Long màu xanh\"");
        System.out.println("}");
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static void showSampleData() {
        System.out.println("\n📊 DỮ LIỆU MẪU TRONG HỆ THỐNG");
        System.out.println("══════════════════════════════════════");
        
        System.out.println("\n📋 DANH SÁCH CATEGORY:");
        List<Category> categories = productService.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("  📭 Không có danh mục nào");
        } else {
            for (Category cat : categories) {
                System.out.println("  - " + cat.getCategoryCode() + " (" + cat.getCategoryId() + 
                    "): " + cat.getCategoryName());
            }
        }
        
        System.out.println("\n📋 DANH SÁCH SẢN PHẨM:");
        List<Product> products = productService.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("  📭 Không có sản phẩm nào");
        } else {
            for (Product p : products) {
                System.out.printf("  - %s: %s (%,.0f VND, Tồn: %d)%n",
                    p.getSku(), p.getProductName(), p.getPrice(), p.getCurrentStock());
                if (p.getImageUrl() != null) {
                    System.out.println("    📷 Image: " + truncate(p.getImageUrl(), 50));
                }
                if (p.getDescription() != null) {
                    System.out.println("    📝 Desc: " + truncate(p.getDescription(), 50));
                }
            }
        }
        
        System.out.println("\n🎯 VÍ DỤ SKU HỢP LỆ:");
        System.out.println("  - PEN-TLONG-00001-BL");
        System.out.println("  - BOOK-STAPLE-12345-L");
        System.out.println("  - NOT-BIC-99999-RD");
        
        System.out.println("\n🚫 VÍ DỤ SKU KHÔNG HỢP LỆ:");
        System.out.println("  - PEN-THIENLONG-00001-BL (SupplierCode > 6 ký tự)");
        System.out.println("  - PENCIL-TLONG-00001-BL (CategoryCode > 3 ký tự)");
        System.out.println("  - PEN-TLONG-123-BL (ProductNumber < 5 số)");
        
        System.out.println("\n🖼️  VÍ DỤ URL ẢNH HỢP LỆ:");
        System.out.println("  - https://example.com/image.jpg");
        System.out.println("  - http://example.com/image.png");
        System.out.println("  - https://example.com/photo.jpeg");
        
        System.out.println("\n🚫 VÍ DỤ URL ẢNH KHÔNG HỢP LỆ:");
        System.out.println("  - ftp://example.com/image.jpg (sai protocol)");
        System.out.println("  - https://example.com/image.pdf (sai định dạng)");
        System.out.println("  - javascript:alert('xss') (XSS)");
        
        System.out.println("\n⏎ Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
    
    private static String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }
}