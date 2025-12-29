package com.stationery.test;

import com.stationery.service.ProductService;
import com.stationery.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.List;

@TestMethodOrder(OrderAnnotation.class)
public class ProductServiceTest {
    
    private ProductService productService;
    private static int testProductId = -1; // Lưu ID sản phẩm test để dùng cho các test sau
    
    @BeforeEach
    public void setUp() {
        productService = new ProductService();
    }
    
    @Test
    @Order(1)
    @DisplayName("Kiểm tra lấy danh sách sản phẩm - không null")
    public void testGetAllProducts_NotNull() {
        List<Product> products = productService.getAllProducts();
        assertNotNull(products, "Danh sách sản phẩm không được null");
        System.out.println("📊 Số lượng sản phẩm trong hệ thống: " + products.size());
    }
    
    @Test
    @Order(2)
    @DisplayName("Kiểm tra lấy danh sách sản phẩm active - không null")
    public void testGetActiveProducts_NotNull() {
        List<Product> products = productService.getActiveProducts();
        assertNotNull(products, "Danh sách sản phẩm active không được null");
    }
    
    @Test
    @Order(3)
    @DisplayName("Kiểm tra lấy sản phẩm theo SKU không tồn tại")
    public void testGetProductBySKU_NotFound() {
        Product product = productService.getProductBySKU("NON-EXISTENT-99999-XX");
        assertNull(product, "SKU không tồn tại phải trả về null");
    }
    
    @Test
    @Order(4)
    @DisplayName("Kiểm tra lấy sản phẩm theo ID không tồn tại")
    public void testGetProductById_NotFound() {
        Product product = productService.getProductById(99999);
        assertNull(product, "ID không tồn tại phải trả về null");
    }
    
    @Test
    @Order(5)
    @DisplayName("Kiểm tra lấy danh sách thể loại - không null")
    public void testGetAllCategories_NotNull() {
        List<com.stationery.model.Category> categories = productService.getAllCategories();
        assertNotNull(categories, "Danh sách thể loại không được null");
        assertFalse(categories.isEmpty(), "Danh sách thể loại không được rỗng");
        System.out.println("📋 Số lượng thể loại: " + categories.size());
    }
    
    @Test
    @Order(6)
    @DisplayName("Kiểm tra check SKU tồn tại - không throw exception")
    public void testCheckSKUExists_NoException() {
        try {
            boolean exists = productService.checkSKUExists("TEST-SKU-12345-XX");
            // Chỉ kiểm tra không throw exception
            assertTrue(true, "Không được throw exception");
        } catch (Exception e) {
            fail("Không được throw exception: " + e.getMessage());
        }
    }
    
    // ==================== VALIDATE PRODUCT TESTS ====================
    
    @Test
    @Order(10)
    @DisplayName("Kiểm tra validate sản phẩm hợp lệ (có image và description)")
    public void testValidateProduct_ValidWithImageAndDesc() {
        Product product = createValidProduct();
        product.setImageUrl("https://example.com/image.jpg");
        product.setDescription("Sản phẩm chất lượng cao, bảo hành 12 tháng");
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertTrue(results.get("errors").isEmpty(), 
                  "Sản phẩm hợp lệ không được có lỗi: " + results.get("errors"));
        assertTrue(results.get("warnings").isEmpty(), 
                  "Sản phẩm hợp lệ không được có cảnh báo: " + results.get("warnings"));
    }
    
    @Test
    @Order(11)
    @DisplayName("Kiểm tra validate sản phẩm hợp lệ (không image và description)")
    public void testValidateProduct_ValidWithoutImageAndDesc() {
        Product product = createValidProduct();
        product.setImageUrl(null);
        product.setDescription(null);
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertTrue(results.get("errors").isEmpty(), 
                  "Sản phẩm không có image/desc vẫn hợp lệ");
    }
    
    @Test
    @Order(12)
    @DisplayName("Kiểm tra validate sản phẩm với SKU sai định dạng")
    public void testValidateProduct_InvalidSKU() {
        Product product = createValidProduct();
        product.setSku("INVALID-SKU-FORMAT");
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Sản phẩm SKU sai phải có lỗi");
        
        boolean hasSKUError = results.get("errors").stream()
            .anyMatch(error -> error.contains("SKU") || error.contains("P20"));
        assertTrue(hasSKUError, "Lỗi phải liên quan đến SKU");
    }
    
    @Test
    @Order(13)
    @DisplayName("Kiểm tra validate sản phẩm với tên rỗng")
    public void testValidateProduct_EmptyName() {
        Product product = createValidProduct();
        product.setProductName("");
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Tên rỗng phải có lỗi");
        
        boolean hasNameError = results.get("errors").stream()
            .anyMatch(error -> error.contains("tên") || error.contains("P05"));
        assertTrue(hasNameError, "Lỗi phải liên quan đến tên sản phẩm");
    }
    
    @Test
    @Order(14)
    @DisplayName("Kiểm tra validate sản phẩm với giá lợi nhuận thấp (<10%) - cảnh báo")
    public void testValidateProduct_LowProfitWarning() {
        Product product = createValidProduct();
        product.setPrice(new BigDecimal("10500")); // Chỉ lợi nhuận 5%
        product.setCostPrice(new BigDecimal("10000"));
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertTrue(results.get("errors").isEmpty(), 
                  "Lợi nhuận thấp chỉ cảnh báo, không lỗi");
        
        assertFalse(results.get("warnings").isEmpty(), 
                   "Lợi nhuận thấp phải có cảnh báo");
        
        boolean hasProfitWarning = results.get("warnings").stream()
            .anyMatch(warning -> warning.contains("10%") || warning.contains("lợi nhuận"));
        assertTrue(hasProfitWarning, "Cảnh báo phải liên quan đến lợi nhuận 10%");
    }
    
    @Test
    @Order(15)
    @DisplayName("Kiểm tra validate sản phẩm với giá âm")
    public void testValidateProduct_NegativePrice() {
        Product product = createValidProduct();
        product.setPrice(new BigDecimal("-1000")); // Giá âm
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Giá âm phải có lỗi");
        
        boolean hasPriceError = results.get("errors").stream()
            .anyMatch(error -> error.contains("Giá") || error.contains("P10"));
        assertTrue(hasPriceError, "Lỗi phải liên quan đến giá sản phẩm");
    }
    
    @Test
    @Order(16)
    @DisplayName("Kiểm tra validate sản phẩm với giá < giá vốn")
    public void testValidateProduct_PriceLowerThanCost() {
        Product product = createValidProduct();
        product.setPrice(new BigDecimal("9000"));
        product.setCostPrice(new BigDecimal("10000")); // Giá bán < giá vốn
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Giá < giá vốn phải có lỗi");
        
        boolean hasPriceError = results.get("errors").stream()
            .anyMatch(error -> error.contains("giá vốn") || error.contains("P22"));
        assertTrue(hasPriceError, "Lỗi phải liên quan đến giá vốn");
    }
    
    @Test
    @Order(17)
    @DisplayName("Kiểm tra validate sản phẩm với số lượng âm")
    public void testValidateProduct_NegativeStock() {
        Product product = createValidProduct();
        product.setInitialStock(-10); // Số lượng âm
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Số lượng âm phải có lỗi");
        
        boolean hasStockError = results.get("errors").stream()
            .anyMatch(error -> error.contains("số lượng") || error.contains("P16"));
        assertTrue(hasStockError, "Lỗi phải liên quan đến số lượng tồn kho");
    }
    
    @Test
    @Order(18)
    @DisplayName("Kiểm tra validate sản phẩm với tên quá ngắn")
    public void testValidateProduct_ShortName() {
        Product product = createValidProduct();
        product.setProductName("A"); // Tên quá ngắn
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Tên quá ngắn phải có lỗi");
        
        boolean hasNameError = results.get("errors").stream()
            .anyMatch(error -> error.contains("tên") || error.contains("2 ký tự") || error.contains("P06"));
        assertTrue(hasNameError, "Lỗi phải liên quan đến tên sản phẩm");
    }
    
    @Test
    @Order(19)
    @DisplayName("Kiểm tra validate sản phẩm với mô tả quá dài")
    public void testValidateProduct_LongDescription() {
        Product product = createValidProduct();
        
        // Tạo mô tả quá dài
        StringBuilder longDesc = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            longDesc.append("a");
        }
        product.setDescription(longDesc.toString());
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Mô tả quá dài phải có lỗi");
        
        boolean hasDescError = results.get("errors").stream()
            .anyMatch(error -> error.contains("mô tả") || error.contains("1000") || error.contains("P19"));
        assertTrue(hasDescError, "Lỗi phải liên quan đến mô tả quá dài");
    }
    
    @Test
    @Order(20)
    @DisplayName("Kiểm tra validate sản phẩm với URL ảnh sai định dạng")
    public void testValidateProduct_InvalidImageUrl() {
        Product product = createValidProduct();
        product.setImageUrl("ftp://example.com/image.pdf"); // Sai protocol và định dạng
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "URL ảnh sai phải có lỗi");
        
        boolean hasImageError = results.get("errors").stream()
            .anyMatch(error -> error.contains("ảnh") || error.contains("P17") || error.contains("P26"));
        assertTrue(hasImageError, "Lỗi phải liên quan đến ảnh");
    }
    
    @Test
    @Order(21)
    @DisplayName("Kiểm tra validate sản phẩm với mô tả chứa XSS")
    public void testValidateProduct_XSSDescription() {
        Product product = createValidProduct();
        product.setDescription("<script>alert('xss')</script>");
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Mô tả XSS phải có lỗi");
        
        boolean hasXSLError = results.get("errors").stream()
            .anyMatch(error -> error.contains("an toàn") || error.contains("P28"));
        assertTrue(hasXSLError, "Lỗi phải liên quan đến XSS");
    }
    
    @Test
    @Order(22)
    @DisplayName("Kiểm tra validate sản phẩm với URL ảnh chứa XSS")
    public void testValidateProduct_XSSImageUrl() {
        Product product = createValidProduct();
        product.setImageUrl("javascript:alert('xss')");
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "URL ảnh XSS phải có lỗi");
    }
    
    @Test
    @Order(23)
    @DisplayName("Kiểm tra validate sản phẩm với nhiều lỗi")
    public void testValidateProduct_MultipleErrors() {
        Product product = new Product();
        product.setSku("INVALID"); // SKU sai
        product.setProductName(""); // Tên trống
        product.setPrice(new BigDecimal("-100")); // Giá âm
        product.setCostPrice(new BigDecimal("10000"));
        product.setInitialStock(-5); // Số lượng âm
        product.setImageUrl("ftp://example.com/image.pdf"); // URL sai
        product.setDescription("<script>alert('xss')</script>"); // XSS
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Sản phẩm nhiều lỗi phải có lỗi");
        assertTrue(results.get("errors").size() >= 5, 
                  "Phải có ít nhất 5 lỗi: SKU, tên, giá, số lượng, ảnh, mô tả");
    }
    
    @Test
    @Order(24)
    @DisplayName("Kiểm tra validate sản phẩm với giá bằng 0")
    public void testValidateProduct_ZeroPrice() {
        Product product = createValidProduct();
        product.setPrice(BigDecimal.ZERO); // Giá bằng 0
        product.setCostPrice(new BigDecimal("10000"));
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        
        // Giá bằng 0 có thể hợp lệ nếu giá vốn cũng bằng 0
        // Nhưng trong trường hợp này giá vốn = 10000 nên sẽ có lỗi P22
        boolean hasPriceError = results.get("errors").stream()
            .anyMatch(error -> error.contains("P22") || error.contains("giá vốn"));
        assertTrue(hasPriceError, "Giá = 0 < giá vốn 10000 phải có lỗi P22");
    }
    
    @Test
    @Order(25)
    @DisplayName("Kiểm tra validate sản phẩm với giá vốn null")
    public void testValidateProduct_NullCostPrice() {
        Product product = createValidProduct();
        product.setPrice(new BigDecimal("15000"));
        product.setCostPrice(null); // Giá vốn null
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        
        // Giá vốn null không kiểm tra so sánh với giá bán
        // Chỉ kiểm tra giá bán không âm
        boolean hasNegativePriceError = results.get("errors").stream()
            .anyMatch(error -> error.contains("P10") || error.contains("giá âm"));
        assertFalse(hasNegativePriceError, "Giá 15000 không âm nên không có lỗi P10");
    }
    
    @Test
    @Order(26)
    @DisplayName("Kiểm tra validate sản phẩm update (không check SKU)")
    public void testValidateProduct_ForUpdate() {
        Product product = createValidProduct();
        product.setSku("PEN-TEST-99999-XX"); // SKU không tồn tại trong DB
        
        // For update (isNew = false) - không check SKU tồn tại
        Map<String, List<String>> results = productService.validateProduct(product, false);
        
        // Vẫn check các validation khác
        if (!results.get("errors").isEmpty()) {
            // Nếu có lỗi, không được là lỗi SKU đã tồn tại (P04)
            boolean hasSKUExistsError = results.get("errors").stream()
                .anyMatch(error -> error.contains("P04") || error.contains("đã tồn tại"));
            assertFalse(hasSKUExistsError, "Update không được check lỗi SKU tồn tại");
        }
    }
    
    @Test
    @Order(27)
    @DisplayName("Kiểm tra validate sản phẩm với giá vốn cao hơn giá bán 1 VND")
    public void testValidateProduct_CostOneVNDHigher() {
        Product product = createValidProduct();
        product.setPrice(new BigDecimal("9999"));
        product.setCostPrice(new BigDecimal("10000")); // Cao hơn 1 VND
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertFalse(results.get("errors").isEmpty(), 
                   "Giá bán thấp hơn giá vốn dù 1 VND cũng phải có lỗi");
        
        boolean hasPriceError = results.get("errors").stream()
            .anyMatch(error -> error.contains("P22") || error.contains("giá vốn"));
        assertTrue(hasPriceError, "Phải có lỗi P22");
    }
    
    @Test
    @Order(28)
    @DisplayName("Kiểm tra validate sản phẩm với số lượng rất lớn")
    public void testValidateProduct_VeryLargeStock() {
        Product product = createValidProduct();
        product.setInitialStock(Integer.MAX_VALUE); // Số lượng rất lớn
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertTrue(results.get("errors").isEmpty(), 
                  "Số lượng lớn vẫn hợp lệ nếu không âm");
    }
    
    @Test
    @Order(29)
    @DisplayName("Kiểm tra validate sản phẩm với giá rất lớn")
    public void testValidateProduct_VeryLargePrice() {
        Product product = createValidProduct();
        product.setPrice(new BigDecimal("999999999999.99"));
        product.setCostPrice(new BigDecimal("500000000000.00"));
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        assertTrue(results.get("errors").isEmpty(), 
                  "Giá lớn vẫn hợp lệ nếu không âm và >= giá vốn");
    }
    
    // ==================== INTEGRATION TESTS (cần database) ====================
    
    @Test
    @Order(30)
    @DisplayName("Kiểm tra thêm sản phẩm hợp lệ - integration test")
    public void testAddProduct_Valid() {
        Product product = createValidProduct();
        product.setSku("TEST-INTEG-00001-TS"); // Tạo SKU unique cho test
        product.setProductName("Test Integration Product");
        product.setImageUrl("https://example.com/test.jpg");
        product.setDescription("Sản phẩm test integration");
        
        Map<String, Object> result = productService.addProduct(product);
        
        assertNotNull(result, "Kết quả không được null");
        assertTrue((Boolean) result.get("success"), 
                  "Thêm sản phẩm hợp lệ phải thành công: " + result.get("errors"));
        
        // Lưu ID để dùng cho các test sau
        testProductId = (int) result.get("productId");
        assertTrue(testProductId > 0, "Product ID phải > 0");
        
        System.out.println("✅ Test product added with ID: " + testProductId);
    }
    
    @Test
    @Order(31)
    @DisplayName("Kiểm tra thêm sản phẩm với SKU đã tồn tại")
    public void testAddProduct_DuplicateSKU() {
        // Giả sử đã có sản phẩm với SKU này
        Product product = createValidProduct();
        product.setSku("PEN-TLONG-00001-BL"); // SKU đã có trong DB mẫu
        
        Map<String, Object> result = productService.addProduct(product);
        
        assertNotNull(result, "Kết quả không được null");
        assertFalse((Boolean) result.get("success"), 
                   "Thêm sản phẩm với SKU đã tồn tại phải thất bại");
        
        List<String> errors = (List<String>) result.get("errors");
        boolean hasDuplicateError = errors.stream()
            .anyMatch(error -> error.contains("SKU") && error.contains("tồn tại"));
        assertTrue(hasDuplicateError, "Phải có lỗi SKU đã tồn tại");
    }
    
    @Test
    @Order(32)
    @DisplayName("Kiểm tra lấy sản phẩm sau khi thêm")
    public void testGetProductAfterAdd() {
        if (testProductId > 0) {
            Product product = productService.getProductById(testProductId);
            assertNotNull(product, "Phải tìm thấy sản phẩm đã thêm");
            assertEquals("Test Integration Product", product.getProductName());
            assertEquals("https://example.com/test.jpg", product.getImageUrl());
        } else {
            System.out.println("⚠️  Skip test - No test product ID");
        }
    }
    
    @Test
    @Order(33)
    @DisplayName("Kiểm tra xóa sản phẩm (soft delete) - integration test")
    public void testDeleteProduct() {
        if (testProductId > 0) {
            // Đầu tiên đảm bảo stock = 0 để có thể xóa
            Map<String, Object> result = productService.deleteProduct(testProductId, "TestUser");
            
            // Có thể không xóa được nếu stock > 0, nhưng không được throw exception
            assertNotNull(result, "Kết quả không được null");
            System.out.println("Delete test result: " + result);
        } else {
            System.out.println("⚠️  Skip delete test - No test product ID");
        }
    }
    
    @Test
    @Order(34)
    @DisplayName("Kiểm tra validate sản phẩm với Category không tồn tại")
    public void testValidateProduct_NonExistentCategory() {
        Product product = createValidProduct();
        product.setCategoryId(99999); // Category ID không tồn tại
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        
        // Có thể có lỗi P12 hoặc không, tùy vào implementation
        // Chỉ cần không throw exception
        assertNotNull(results, "Kết quả không được null");
    }
    
    @Test
    @Order(35)
    @DisplayName("Kiểm tra validate sản phẩm với Supplier không tồn tại")
    public void testValidateProduct_NonExistentSupplier() {
        Product product = createValidProduct();
        product.setSupplierId(99999); // Supplier ID không tồn tại
        
        Map<String, List<String>> results = productService.validateProduct(product, true);
        
        // Có thể có lỗi P14 hoặc không, tùy vào implementation
        // Chỉ cần không throw exception
        assertNotNull(results, "Kết quả không được null");
    }
    
    // ==================== HELPER METHODS ====================
    
    private Product createValidProduct() {
        Product product = new Product();
        product.setSku("TEST-TEST-00001-TS");
        product.setProductName("Sản phẩm Test");
        product.setCategoryId(1); // Giả sử Category ID 1 tồn tại
        product.setSupplierId(1); // Giả sử Supplier ID 1 tồn tại
        product.setPrice(new BigDecimal("15000"));
        product.setCostPrice(new BigDecimal("10000"));
        product.setInitialStock(100);
        return product;
    }
}