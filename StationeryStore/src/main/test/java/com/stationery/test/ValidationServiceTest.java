package com.stationery.test;

import com.stationery.service.ValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.List;

public class ValidationServiceTest {
    
    private ValidationService validationService;
    
    @BeforeEach
    public void setUp() {
        validationService = new ValidationService();
    }
    
    // ==================== SKU VALIDATION TESTS ====================
    
    @Test
    @DisplayName("Kiểm tra SKU hợp lệ - PEN-THIENLONG-00001-BL")
    public void testValidSKU() {
        String validSKU = "PEN-THIENLONG-00001-BL";
        Map<String, String> errors = validationService.validateProductSKU(validSKU, false);
        assertTrue(errors.isEmpty(), "SKU hợp lệ không được có lỗi: " + errors);
    }
    
    @Test
    @DisplayName("Kiểm tra SKU bị trống - P01")
    public void testInvalidSKU_Empty() {
        Map<String, String> errors = validationService.validateProductSKU("", false);
        assertTrue(errors.containsKey("P01"), "SKU trống phải có lỗi P01");
        assertEquals("SKU không được để trống", errors.get("P01"));
    }
    
    @Test
    @DisplayName("Kiểm tra SKU null - P01")
    public void testInvalidSKU_Null() {
        Map<String, String> errors = validationService.validateProductSKU(null, false);
        assertTrue(errors.containsKey("P01"), "SKU null phải có lỗi P01");
        assertEquals("SKU không được để trống", errors.get("P01"));
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "PEN-THIENLONG-00001-BL-EXTRA",
        "BOOK-ABCDEFG-12345-XYZ-EXTRA",
        "ABC-DEFGH-12345-XYZ-EXTRA"
    })
    @DisplayName("Kiểm tra SKU quá dài (>20 ký tự) - P03")
    public void testInvalidSKU_TooLong(String sku) {
        Map<String, String> errors = validationService.validateProductSKU(sku, false);
        assertTrue(errors.containsKey("P03"), "SKU > 20 ký tự phải có lỗi P03: " + sku);
        assertEquals("SKU không được vượt quá 20 ký tự", errors.get("P03"));
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "pen-thienlong-00001-bl",
        "Pen-ThienLong-00001-Bl",
        "PEN-thienLONG-00001-BL"
    })
    @DisplayName("Kiểm tra SKU sai định dạng (chữ thường) - P20")
    public void testInvalidSKU_WrongFormat_Lowercase(String sku) {
        Map<String, String> errors = validationService.validateProductSKU(sku, false);
        assertTrue(errors.containsKey("P20"), "SKU có chữ thường phải có lỗi P20: " + sku);
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "PEN-THIENL@NG-00001-BL",
        "PEN-THIENLONG-00001-BL@",
        "PEN@THIENLONG-00001-BL",
        "PEN-THIENLONG-00001-BL#"
    })
    @DisplayName("Kiểm tra SKU với ký tự đặc biệt - P02")
    public void testInvalidSKU_InvalidChars(String sku) {
        Map<String, String> errors = validationService.validateProductSKU(sku, false);
        assertTrue(errors.containsKey("P02"), "SKU có ký tự đặc biệt phải có lỗi P02: " + sku);
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "PEN-THIENLONG-001-BL",      // 3 số
        "PEN-THIENLONG-12-BL",       // 2 số
        "PEN-THIENLONG-1-BL",        // 1 số
        "PEN-THIENLONG-ABCDE-BL",    // Chữ thay số
        "PEN-THIENLONG-0000A-BL"     // 4 số + 1 chữ
    })
    @DisplayName("Kiểm tra SKU với ProductNumber sai - P21")
    public void testInvalidSKU_ProductNumberWrong(String sku) {
        Map<String, String> errors = validationService.validateProductSKU(sku, false);
        assertTrue(errors.containsKey("P21"), "ProductNumber sai phải có lỗi P21: " + sku);
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "P-THIENLONG-00001-BL",      // 1 ký tự
        "PENCI-THIENLONG-00001-BL",  // 5 ký tự
        "PE-THIENLONG-00001-BL",     // 2 ký tự (hợp lệ)
        "PEN-THIENLONG-00001-BL"     // 3 ký tự (hợp lệ)
    })
    @DisplayName("Kiểm tra SKU với CategoryCode sai")
    public void testInvalidSKU_CategoryCodeWrong(String sku) {
        Map<String, String> errors = validationService.validateProductSKU(sku, false);
        if (sku.startsWith("PENCI") || sku.startsWith("P-")) {
            assertTrue(errors.containsKey("P20"), "CategoryCode sai phải có lỗi: " + sku);
        } else {
            assertTrue(errors.isEmpty() || !errors.containsKey("P20"), 
                      "CategoryCode 2-3 ký tự hợp lệ: " + sku);
        }
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "PEN-HP-00001-BL",          // 2 ký tự (sai)
        "PEN-A-00001-BL",           // 1 ký tự (sai)
        "PEN-ABCDEFG-00001-BL",     // 7 ký tự (sai)
        "PEN-TLONG-00001-BL",       // 4 ký tự (hợp lệ)
        "PEN-THIENLONG-00001-BL"    // 9 ký tự (sai)
    })
    @DisplayName("Kiểm tra SKU với SupplierCode sai")
    public void testInvalidSKU_SupplierCodeWrong(String sku) {
        Map<String, String> errors = validationService.validateProductSKU(sku, false);
        if (sku.contains("-HP-") || sku.contains("-A-") || 
            sku.contains("-ABCDEFG-") || sku.contains("-THIENLONG-")) {
            assertTrue(errors.containsKey("P20"), "SupplierCode sai phải có lỗi: " + sku);
        }
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "PEN-TLONG-00001-B",        // 1 ký tự (hợp lệ)
        "PEN-TLONG-00001-BL",       // 2 ký tự (hợp lệ)
        "PEN-TLONG-00001-BLU",      // 3 ký tự (hợp lệ)
        "PEN-TLONG-00001-BLUE",     // 4 ký tự (sai)
        "PEN-TLONG-00001-"          // 0 ký tự (sai)
    })
    @DisplayName("Kiểm tra SKU với Variant sai")
    public void testInvalidSKU_VariantWrong(String sku) {
        Map<String, String> errors = validationService.validateProductSKU(sku, false);
        if (sku.endsWith("BLUE") || sku.endsWith("-")) {
            assertTrue(errors.containsKey("P20"), "Variant sai phải có lỗi: " + sku);
        }
    }
    
    @ParameterizedTest
    @CsvSource({
        "PEN, TLONG, 1, BL, PEN-TLONG-00001-BL",
        "BOOK, HP, 123, L, BOOK-HP-00123-L",
        "NOT, STAPLE, 99999, RD, NOT-STAPLE-99999-RD"
    })
    @DisplayName("Kiểm tra generate SKU từ các phần")
    public void testGenerateSKU(String category, String supplier, 
                               String number, String variant, String expected) {
        String sku = validationService.generateSKU(category, supplier, number, variant);
        assertEquals(expected, sku, "Generated SKU không đúng");
    }
    
    @Test
    @DisplayName("Kiểm tra generate SKU với số invalid")
    public void testGenerateSKU_InvalidNumber() {
        String sku = validationService.generateSKU("PEN", "TLONG", "ABC", "BL");
        assertNull(sku, "Số không phải numeric phải trả về null");
    }
    
    // ==================== PRODUCT NAME VALIDATION TESTS ====================
    
    @ParameterizedTest
    @ValueSource(strings = {
        "Bút bi Thiên Long",
        "Sách vở 100 trang",
        "Giấy note 3M",
        "Bút chì 2B",
        "Máy tính Casio FX-580VN X"
    })
    @DisplayName("Kiểm tra tên sản phẩm hợp lệ")
    public void testValidProductName(String name) {
        Map<String, String> errors = validationService.validateProductName(name);
        assertTrue(errors.isEmpty(), "Tên hợp lệ không được có lỗi: " + name);
    }
    
    @Test
    @DisplayName("Kiểm tra tên sản phẩm quá ngắn (1 ký tự) - P06")
    public void testInvalidProductName_TooShort() {
        Map<String, String> errors = validationService.validateProductName("A");
        assertTrue(errors.containsKey("P06"), "Tên < 2 ký tự phải có lỗi P06");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "Bút bi @#$%",
        "Sản phẩm&đặc biệt",
        "Test!product",
        "Item#1",
        "Product@Home"
    })
    @DisplayName("Kiểm tra tên sản phẩm có ký tự đặc biệt - P07")
    public void testInvalidProductName_SpecialChars(String name) {
        Map<String, String> errors = validationService.validateProductName(name);
        assertTrue(errors.containsKey("P07"), "Tên có ký tự đặc biệt phải có lỗi P07: " + name);
    }
    
    @Test
    @DisplayName("Kiểm tra tên sản phẩm quá dài (>255 ký tự) - P08")
    public void testInvalidProductName_TooLong() {
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 256; i++) {
            longName.append("a");
        }
        Map<String, String> errors = validationService.validateProductName(longName.toString());
        assertTrue(errors.containsKey("P08"), "Tên > 255 ký tự phải có lỗi P08");
    }
    
    @Test
    @DisplayName("Kiểm tra tên sản phẩm bị trống - P05")
    public void testInvalidProductName_Empty() {
        Map<String, String> errors = validationService.validateProductName("");
        assertTrue(errors.containsKey("P05"), "Tên trống phải có lỗi P05");
    }
    
    @Test
    @DisplayName("Kiểm tra tên sản phẩm null - P05")
    public void testInvalidProductName_Null() {
        Map<String, String> errors = validationService.validateProductName(null);
        assertTrue(errors.containsKey("P05"), "Tên null phải có lỗi P05");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "Bút bi, máy tính.",
        "Sản phẩm. Đặc biệt",
        "Item 1, Item 2, Item 3",
        "Test. Test, Test"
    })
    @DisplayName("Kiểm tra tên sản phẩm có dấu chấm và phẩy hợp lệ")
    public void testValidProductName_WithDotComma(String name) {
        Map<String, String> errors = validationService.validateProductName(name);
        assertTrue(errors.isEmpty(), "Tên có dấu chấm, phẩy hợp lệ: " + name);
    }
    
    @Test
    @DisplayName("Kiểm tra tên sản phẩm với khoảng trắng thừa")
    public void testValidProductName_WithSpaces() {
        Map<String, String> errors = validationService.validateProductName("  Bút  bi  Thiên  Long  ");
        assertTrue(errors.isEmpty(), "Khoảng trắng thừa phải được trim");
    }
    
    // ==================== PRICE VALIDATION TESTS ====================
    
    @ParameterizedTest
    @CsvSource({
        "15000, 10000",
        "10000, 10000",
        "20000, 15000",
        "10500, 10000",
        "11000, 10000"
    })
    @DisplayName("Kiểm tra giá sản phẩm hợp lệ")
    public void testValidProductPrice(String priceStr, String costStr) {
        BigDecimal price = new BigDecimal(priceStr);
        BigDecimal costPrice = new BigDecimal(costStr);
        Map<String, String> errors = validationService.validateProductPrice(price, costPrice);
        assertTrue(errors.isEmpty(), "Giá hợp lệ không được có lỗi");
    }
    
    @Test
    @DisplayName("Kiểm tra giá sản phẩm âm - P10")
    public void testInvalidProductPrice_Negative() {
        BigDecimal price = new BigDecimal("-1000");
        Map<String, String> errors = validationService.validateProductPrice(price, null);
        assertTrue(errors.containsKey("P10"), "Giá âm phải có lỗi P10");
    }
    
    @ParameterizedTest
    @CsvSource({
        "9000, 10000",
        "5000, 10000",
        "0, 10000",
        "-5000, 10000"
    })
    @DisplayName("Kiểm tra giá bán thấp hơn giá vốn - P22")
    public void testInvalidProductPrice_LowerThanCost(String priceStr, String costStr) {
        BigDecimal price = new BigDecimal(priceStr);
        BigDecimal costPrice = new BigDecimal(costStr);
        Map<String, String> errors = validationService.validateProductPrice(price, costPrice);
        
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            assertTrue(errors.containsKey("P10"), "Giá âm phải có lỗi P10");
        } else if (price.compareTo(costPrice) < 0) {
            assertTrue(errors.containsKey("P22"), "Giá bán < giá vốn phải có lỗi P22");
        }
    }
    
    @Test
    @DisplayName("Kiểm tra lợi nhuận âm - P23")
    public void testInvalidProductPrice_NegativeProfit() {
        BigDecimal price = new BigDecimal("8000");
        BigDecimal costPrice = new BigDecimal("10000");
        Map<String, String> errors = validationService.validateProductPrice(price, costPrice);
        assertTrue(errors.containsKey("P23"), "Lợi nhuận âm phải có lỗi P23");
    }
    
    @Test
    @DisplayName("Kiểm tra giá bán null - P09")
    public void testInvalidProductPrice_Null() {
        Map<String, String> errors = validationService.validateProductPrice(null, null);
        assertTrue(errors.containsKey("P09"), "Giá null phải có lỗi P09");
    }
    
    @Test
    @DisplayName("Kiểm tra giá vốn null (vẫn hợp lệ)")
    public void testValidProductPrice_NullCost() {
        BigDecimal price = new BigDecimal("15000");
        Map<String, String> errors = validationService.validateProductPrice(price, null);
        assertTrue(errors.isEmpty(), "Giá vốn null vẫn hợp lệ nếu giá bán không âm");
    }
    
    @Test
    @DisplayName("Kiểm tra giá bằng 0 với giá vốn null")
    public void testProductPrice_ZeroWithNullCost() {
        Map<String, String> errors = validationService.validateProductPrice(BigDecimal.ZERO, null);
        assertTrue(errors.isEmpty(), "Giá bằng 0 với giá vốn null là hợp lệ");
    }
    
    @Test
    @DisplayName("Kiểm tra giá bằng 0 với giá vốn > 0")
    public void testProductPrice_ZeroWithCost() {
        BigDecimal costPrice = new BigDecimal("10000");
        Map<String, String> errors = validationService.validateProductPrice(BigDecimal.ZERO, costPrice);
        assertTrue(errors.containsKey("P22"), "Giá 0 < giá vốn phải có lỗi P22");
    }
    
    // ==================== STOCK VALIDATION TESTS ====================
    
    @ParameterizedTest
    @ValueSource(ints = {0, 1, 100, 1000, 9999})
    @DisplayName("Kiểm tra số lượng tồn kho hợp lệ")
    public void testValidStock(int stock) {
        Map<String, String> errors = validationService.validateStock(stock);
        assertTrue(errors.isEmpty(), "Số lượng hợp lệ không có lỗi: " + stock);
    }
    
    @ParameterizedTest
    @ValueSource(ints = {-1, -10, -100, -1000, Integer.MIN_VALUE})
    @DisplayName("Kiểm tra số lượng tồn kho âm - P16")
    public void testInvalidStock_Negative(int stock) {
        Map<String, String> errors = validationService.validateStock(stock);
        assertTrue(errors.containsKey("P16"), "Số lượng âm phải có lỗi P16: " + stock);
    }
    
    @Test
    @DisplayName("Kiểm tra số lượng tồn kho null - P15")
    public void testInvalidStock_Null() {
        Map<String, String> errors = validationService.validateStock(null);
        assertTrue(errors.containsKey("P15"), "Số lượng null phải có lỗi P15");
    }
    
    // ==================== DESCRIPTION VALIDATION TESTS ====================
    
    @ParameterizedTest
    @ValueSource(strings = {
        "Bút bi chất lượng cao, mực đều, viết êm",
        "Sản phẩm nhập khẩu chính hãng",
        "Giấy A4 80gsm, định lượng cao",
        "",
        "   ",
        null
    })
    @DisplayName("Kiểm tra mô tả hợp lệ")
    public void testValidDescription(String description) {
        Map<String, String> errors = validationService.validateDescription(description);
        assertTrue(errors.isEmpty(), "Mô tả hợp lệ không có lỗi: " + description);
    }
    
    @Test
    @DisplayName("Kiểm tra mô tả quá dài (>1000 ký tự) - P19")
    public void testInvalidDescription_TooLong() {
        StringBuilder longDesc = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            longDesc.append("a");
        }
        Map<String, String> errors = validationService.validateDescription(longDesc.toString());
        assertTrue(errors.containsKey("P19"), "Mô tả > 1000 ký tự phải có lỗi P19");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "<script>alert('xss')</script>",
        "<img src=x onerror=alert(1)>",
        "javascript:alert('xss')",
        "onclick=alert('xss')",
        "onload=alert('xss')",
        "<iframe src=javascript:alert(1)>",
        "alert('xss')",
        "eval('code')"
    })
    @DisplayName("Kiểm tra mô tả chứa XSS - P28")
    public void testInvalidDescription_XSS(String description) {
        Map<String, String> errors = validationService.validateDescription(description);
        assertTrue(errors.containsKey("P28") || errors.containsKey("P19"), 
                  "Mô tả XSS phải có lỗi: " + description);
    }
    
    @Test
    @DisplayName("Kiểm tra mô tả 1000 ký tự (giới hạn) - hợp lệ")
    public void testValidDescription_MaxLength() {
        StringBuilder maxDesc = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            maxDesc.append("a");
        }
        Map<String, String> errors = validationService.validateDescription(maxDesc.toString());
        assertTrue(errors.isEmpty(), "Mô tả 1000 ký tự phải hợp lệ");
    }
    
    // ==================== IMAGE URL VALIDATION TESTS ====================
    
    @ParameterizedTest
    @ValueSource(strings = {
        "https://example.com/image.jpg",
        "https://example.com/image.png",
        "https://example.com/image.jpeg",
        "http://example.com/image.jpg",
        "https://example.com/photo.webp",
        "",
        "   ",
        null
    })
    @DisplayName("Kiểm tra URL ảnh hợp lệ")
    public void testValidImageUrl(String url) {
        Map<String, String> errors = validationService.validateImageUrl(url);
        assertTrue(errors.isEmpty(), "URL ảnh hợp lệ không có lỗi: " + url);
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "ftp://example.com/image.jpg",
        "file:///path/to/image.jpg",
        "//example.com/image.jpg",
        "example.com/image.jpg",
        "www.example.com/image.jpg"
    })
    @DisplayName("Kiểm tra URL ảnh sai protocol - P26")
    public void testInvalidImageUrl_WrongProtocol(String url) {
        Map<String, String> errors = validationService.validateImageUrl(url);
        assertTrue(errors.containsKey("P26"), "URL sai protocol phải có lỗi P26: " + url);
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "https://example.com/image.pdf",
        "https://example.com/image.doc",
        "https://example.com/image.txt",
        "https://example.com/image",
        "https://example.com/image.",
        "https://example.com/"
    })
    @DisplayName("Kiểm tra URL ảnh sai định dạng - P17")
    public void testInvalidImageUrl_WrongFormat(String url) {
        Map<String, String> errors = validationService.validateImageUrl(url);
        assertTrue(errors.containsKey("P17"), "URL sai định dạng phải có lỗi P17: " + url);
    }
    
    @Test
    @DisplayName("Kiểm tra URL ảnh quá dài (>500 ký tự) - P25")
    public void testInvalidImageUrl_TooLong() {
        StringBuilder longUrl = new StringBuilder("https://example.com/");
        for (int i = 0; i < 500; i++) {
            longUrl.append("a");
        }
        longUrl.append(".jpg");
        
        Map<String, String> errors = validationService.validateImageUrl(longUrl.toString());
        assertTrue(errors.containsKey("P25"), "URL > 500 ký tự phải có lỗi P25");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "javascript:alert('xss')",
        "https://example.com/image.jpg?param=<script>alert(1)</script>",
        "https://example.com/\"onload=\"alert(1)\".jpg"
    })
    @DisplayName("Kiểm tra URL ảnh chứa XSS - P27")
    public void testInvalidImageUrl_XSS(String url) {
        Map<String, String> errors = validationService.validateImageUrl(url);
        assertTrue(errors.containsKey("P27") || errors.containsKey("P26"), 
                  "URL XSS phải có lỗi: " + url);
    }
    
    @Test
    @DisplayName("Kiểm tra URL ảnh 500 ký tự (giới hạn) - hợp lệ")
    public void testValidImageUrl_MaxLength() {
        StringBuilder maxUrl = new StringBuilder("https://example.com/");
        for (int i = 0; i < (500 - maxUrl.length() - 4); i++) {
            maxUrl.append("a");
        }
        maxUrl.append(".jpg");
        
        Map<String, String> errors = validationService.validateImageUrl(maxUrl.toString());
        assertTrue(errors.isEmpty(), "URL 500 ký tự phải hợp lệ");
    }
    
    // ==================== IMAGE FILE VALIDATION TESTS ====================
    
    @ParameterizedTest
    @CsvSource({
        "image.jpg, 1024",
        "image.png, 2097152",    // 2MB
        "image.jpeg, 5242880",   // 5MB (giới hạn)
        "image.webp, 1048576",
        "'', 1024",
        "image.jpg, "            // null size
    })
    @DisplayName("Kiểm tra file ảnh hợp lệ")
    public void testValidImageFile(String fileName, Long fileSize) {
        Map<String, String> errors = validationService.validateImageFile(fileName, fileSize);
        assertTrue(errors.isEmpty(), "File ảnh hợp lệ không có lỗi");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "image.gif",
        "image.bmp",
        "image.tiff",
        "image.svg",
        "image.pdf",
        "image.doc",
        "image",
        ".jpg",
        "image."
    })
    @DisplayName("Kiểm tra file ảnh sai định dạng - P17")
    public void testInvalidImageFile_WrongFormat(String fileName) {
        Map<String, String> errors = validationService.validateImageFile(fileName, 1024L);
        assertTrue(errors.containsKey("P17"), "File sai định dạng phải có lỗi P17: " + fileName);
    }
    
    @Test
    @DisplayName("Kiểm tra file ảnh quá lớn (>5MB) - P18")
    public void testInvalidImageFile_TooLarge() {
        Map<String, String> errors = validationService.validateImageFile("image.jpg", 6 * 1024 * 1024L);
        assertTrue(errors.containsKey("P18"), "File > 5MB phải có lỗi P18");
    }
    
    @Test
    @DisplayName("Kiểm tra file ảnh 5MB (giới hạn) - hợp lệ")
    public void testValidImageFile_MaxSize() {
        Map<String, String> errors = validationService.validateImageFile("image.jpg", 5 * 1024 * 1024L);
        assertTrue(errors.isEmpty(), "File 5MB phải hợp lệ");
    }
    
    // ==================== CATEGORY/SUPPLIER NAME TESTS ====================
    
    @ParameterizedTest
    @ValueSource(strings = {
        "Bút viết",
        "Sách vở",
        "Giấy note",
        "Văn phòng phẩm cao cấp"
    })
    @DisplayName("Kiểm tra tên thể loại hợp lệ")
    public void testValidCategoryName(String name) {
        Map<String, String> errors = validationService.validateCategoryName(name);
        assertTrue(errors.isEmpty(), "Tên thể loại hợp lệ: " + name);
    }
    
    @Test
    @DisplayName("Kiểm tra tên thể loại trống - P11")
    public void testInvalidCategoryName_Empty() {
        Map<String, String> errors = validationService.validateCategoryName("");
        assertTrue(errors.containsKey("P11"), "Tên thể loại trống phải có lỗi P11");
    }
    
    @Test
    @DisplayName("Kiểm tra tên thể loại null - P11")
    public void testInvalidCategoryName_Null() {
        Map<String, String> errors = validationService.validateCategoryName(null);
        assertTrue(errors.containsKey("P11"), "Tên thể loại null phải có lỗi P11");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {
        "Công ty Thiên Long",
        "Nhà cung cấp HP",
        "Staples Vietnam",
        "Đối tác phân phối"
    })
    @DisplayName("Kiểm tra tên nhà cung cấp hợp lệ")
    public void testValidSupplierName(String name) {
        Map<String, String> errors = validationService.validateSupplierName(name);
        assertTrue(errors.isEmpty(), "Tên nhà cung cấp hợp lệ: " + name);
    }
    
    @Test
    @DisplayName("Kiểm tra tên nhà cung cấp trống - P13")
    public void testInvalidSupplierName_Empty() {
        Map<String, String> errors = validationService.validateSupplierName("");
        assertTrue(errors.containsKey("P13"), "Tên nhà cung cấp trống phải có lỗi P13");
    }
    
    @Test
    @DisplayName("Kiểm tra tên nhà cung cấp null - P13")
    public void testInvalidSupplierName_Null() {
        Map<String, String> errors = validationService.validateSupplierName(null);
        assertTrue(errors.containsKey("P13"), "Tên nhà cung cấp null phải có lỗi P13");
    }
    
    // ==================== SANITIZE TESTS ====================
    
    @ParameterizedTest
    @CsvSource({
        "<script>alert('xss')</script>, &lt;script&gt;alert('xss')&lt;/script&gt;",
        "<div>Test</div>, &lt;div&gt;Test&lt;/div&gt;",
        "Test & More, Test &amp; More",
        "A\"B\"C, A&quot;B&quot;C",
        "A'B'C, A&#39;B&#39;C",
        "A<B>C, A&lt;B&gt;C",
        "Test\nNewline, Test<br>Newline",
        "javascript:alert(1), alert(1)",
        "onclick=alert(1), =alert(1)",
        "   Test   , Test"
    })
    @DisplayName("Kiểm tra sanitize input")
    public void testSanitizeInput(String input, String expected) {
        String sanitized = validationService.sanitizeInput(input);
        assertEquals(expected, sanitized, "Input sanitize không đúng");
    }
    
    @Test
    @DisplayName("Kiểm tra sanitize input null")
    public void testSanitizeInput_Null() {
        String sanitized = validationService.sanitizeInput(null);
        assertNull(sanitized, "Input null trả về null");
    }
    
    @Test
    @DisplayName("Kiểm tra sanitize input empty")
    public void testSanitizeInput_Empty() {
        String sanitized = validationService.sanitizeInput("");
        assertEquals("", sanitized, "Input empty trả về empty");
    }
    
    // ==================== ERROR MESSAGE TESTS ====================
    
    @ParameterizedTest
    @CsvSource({
        "P01, SKU không được để trống",
        "P02, SKU chỉ được chứa chữ hoa (A-Z), số (0-9) và dấu gạch ngang",
        "P03, SKU không được vượt quá 20 ký tự",
        "P04, SKU đã tồn tại trong hệ thống",
        "P05, Tên sản phẩm không được để trống",
        "P06, Tên sản phẩm phải có ít nhất 2 ký tự",
        "P07, Tên sản phẩm chỉ được chứa chữ cái, số, khoảng trắng, dấu chấm và dấu phẩy",
        "P08, Tên sản phẩm không được vượt quá 255 ký tự",
        "P09, Giá sản phẩm không được để trống",
        "P10, Giá sản phẩm không được âm",
        "P11, Tên thể loại không được để trống",
        "P12, Thể loại không tồn tại",
        "P13, Tên nhà cung cấp không được để trống",
        "P14, Nhà cung cấp không tồn tại",
        "P15, Số lượng tồn kho không được để trống",
        "P16, Số lượng tồn kho không được âm",
        "P17, Định dạng ảnh không hợp lệ (chỉ chấp nhận JPG/PNG/GIF/WEBP)",
        "P18, Kích thước ảnh quá lớn (tối đa 5MB)",
        "P19, Mô tả không được vượt quá 1000 ký tự",
        "P20, Cấu trúc SKU không đúng định dạng",
        "P21, ProductNumber phải là 5 chữ số",
        "P22, Giá bán không được thấp hơn giá vốn",
        "P23, Lợi nhuận không được âm",
        "P25, URL ảnh không được vượt quá 500 ký tự",
        "P26, URL ảnh phải bắt đầu với http:// hoặc https://",
        "P27, URL ảnh chứa nội dung không an toàn",
        "P28, Mô tả chứa nội dung không an toàn",
        "P30, Không được phép sửa SKU",
        "P31, Không thể xóa vì tồn kho > 0",
        "P32, Không thể xóa vì có trong đơn hàng đang hoạt động"
    })
    @DisplayName("Kiểm tra thông báo lỗi theo mã lỗi")
    public void testGetErrorDescription(String errorCode, String expectedMessage) {
        String message = validationService.getErrorDescription(errorCode);
        assertEquals(expectedMessage, message, "Thông báo lỗi không đúng");
    }
    
    @Test
    @DisplayName("Kiểm tra thông báo lỗi cho mã không tồn tại")
    public void testGetErrorDescription_InvalidCode() {
        String message = validationService.getErrorDescription("INVALID_CODE");
        assertEquals("Lỗi không xác định: INVALID_CODE", message);
    }
    
    // ==================== UTILITY TESTS ====================
    
    @ParameterizedTest
    @CsvSource({
        "image.jpg, true",
        "image.png, true",
        "image.jpeg, true",
        "image.JPG, true",
        "image.PNG, true",
        "image.webp, true",
        "image.gif, false",
        "image.bmp, false",
        "image.pdf, false",
        "'', true",
        ", true"
    })
    @DisplayName("Kiểm tra định dạng file ảnh")
    public void testIsValidImageFile(String fileName, boolean expected) {
        boolean result = validationService.isValidImageFile(fileName);
        assertEquals(expected, result, "Kiểm tra định dạng file không đúng");
    }
    
    @ParameterizedTest
    @CsvSource({
        "5242880, true",     // 5MB
        "5242879, true",     // < 5MB
        "1024, true",        // 1KB
        "0, true",
        "5242881, false",    // > 5MB
        "6291456, false",    // 6MB
        "10485760, false"    // 10MB
    })
    @DisplayName("Kiểm tra kích thước file ảnh")
    public void testIsValidImageSize(Long fileSize, boolean expected) {
        boolean result = validationService.isValidImageSize(fileSize);
        assertEquals(expected, result, "Kiểm tra kích thước file không đúng");
    }
    
    @Test
    @DisplayName("Kiểm tra kích thước file null")
    public void testIsValidImageSize_Null() {
        boolean result = validationService.isValidImageSize(null);
        assertTrue(result, "File size null phải hợp lệ");
    }
}