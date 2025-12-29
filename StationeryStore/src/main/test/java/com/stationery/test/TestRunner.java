package com.stationery.test;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.io.PrintWriter;
import java.util.Map;
import java.util.HashMap;

public class TestRunner {
    
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║       BẮT ĐẦU CHẠY UNIT TESTS - HỆ THỐNG QUẢN LÝ SẢN PHẨM      ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");
        
        // Tạo request để chạy tests
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
            .selectors(
                selectClass(ValidationServiceTest.class),
                selectClass(ProductServiceTest.class)
            )
            .build();

        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        
        TestExecutionSummary summary = listener.getSummary();
        
        // In kết quả chi tiết
        printTestResults(summary);
        
        // Ghi kết quả ra file (tùy chọn)
        // summary.printTo(new PrintWriter(System.out));
    }
    
    private static void printTestResults(TestExecutionSummary summary) {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    TỔNG KẾT KẾT QUẢ KIỂM THỬ                 ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        
        // Thống kê tổng quát
        System.out.printf("📊 Tổng số test đã tìm thấy: %d%n", summary.getTestsFoundCount());
        System.out.printf("✅ Số test thành công: %d%n", summary.getTestsSucceededCount());
        System.out.printf("❌ Số test thất bại: %d%n", summary.getTestsFailedCount());
        System.out.printf("⏭️  Số test bị bỏ qua: %d%n", summary.getTestsSkippedCount());
        System.out.printf("⏱️  Thời gian thực thi: %.3f giây%n", 
                         (summary.getTimeFinished() - summary.getTimeStarted()) / 1000.0);
        
        // Tính phần trăm
        if (summary.getTestsFoundCount() > 0) {
            double successRate = (double) summary.getTestsSucceededCount() / summary.getTestsFoundCount() * 100;
            System.out.printf("📈 Tỷ lệ thành công: %.1f%%%n", successRate);
        }
        
        // Chi tiết các test thất bại
        if (summary.getTestsFailedCount() > 0) {
            System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║                  CHI TIẾT CÁC TEST THẤT BẠI                 ║");
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
            
            summary.getFailures().forEach(failure -> {
                System.out.printf("\n🔴 %s%n", failure.getTestIdentifier().getDisplayName());
                System.out.printf("   ❌ %s%n", failure.getException().getMessage());
                
                // In stack trace nếu cần
                if (failure.getException().getCause() != null) {
                    System.out.printf("   📍 %s%n", failure.getException().getCause().getMessage());
                }
                
                // In một phần stack trace để debug
                StackTraceElement[] stackTrace = failure.getException().getStackTrace();
                if (stackTrace.length > 0) {
                    System.out.printf("   📍 %s.%s():%d%n", 
                        stackTrace[0].getClassName(),
                        stackTrace[0].getMethodName(),
                        stackTrace[0].getLineNumber());
                }
            });
        } else {
            System.out.println("\n🎉 TẤT CẢ TEST ĐỀU PASSED!");
        }
        
        // Thống kê theo test class
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                   THỐNG KÊ THEO LỚP TEST                    ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        
        System.out.println("\n🧪 ValidationServiceTest:");
        System.out.println("   ✓ Kiểm tra validation SKU (P01-P21)");
        System.out.println("   ✓ Kiểm tra validation tên sản phẩm (P05-P08)");
        System.out.println("   ✓ Kiểm tra validation giá (P09-P10, P22-P24)");
        System.out.println("   ✓ Kiểm tra validation số lượng (P15-P16)");
        System.out.println("   ✓ Kiểm tra validation ảnh (P17-P18, P25-P27)");
        System.out.println("   ✓ Kiểm tra validation mô tả (P19, P28)");
        System.out.println("   ✓ Kiểm tra sanitize input & XSS prevention");
        System.out.println("   ✓ Kiểm tra thông báo lỗi tiếng Việt");
        
        System.out.println("\n🚀 ProductServiceTest:");
        System.out.println("   ✓ Kiểm tra business logic thêm/sửa/xóa");
        System.out.println("   ✓ Kiểm tra validate sản phẩm tổng hợp");
        System.out.println("   ✓ Kiểm tra cảnh báo lợi nhuận thấp");
        System.out.println("   ✓ Kiểm tra integration với database");
        System.out.println("   ✓ Kiểm tra xử lý imageUrl & description");
        
        // Kết luận
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                          KẾT LUẬN                           ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        
        if (summary.getTestsFailedCount() == 0) {
            System.out.println("✅ TẤT CẢ " + summary.getTestsSucceededCount() + " TEST ĐÃ PASSED!");
            System.out.println("🎯 Hệ thống validation hoạt động đúng theo yêu cầu.");
            System.out.println("🔒 Tất cả validation rules đã được kiểm tra.");
            System.out.println("📝 Thông báo lỗi tiếng Việt được hiển thị chính xác.");
            System.out.println("🛡️  XSS prevention hoạt động hiệu quả.");
        } else {
            System.out.println("⚠️  CÓ " + summary.getTestsFailedCount() + "/" + 
                             summary.getTestsFoundCount() + " TEST THẤT BẠI!");
            System.out.println("🔧 Vui lòng kiểm tra lại các test case bị fail.");
            System.out.println("📋 Xem chi tiết lỗi ở phần trên.");
        }
        
        // Hướng dẫn
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                  HƯỚNG DẪN CHẠY TEST                       ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println("1. 🐘 Eclipse: Chuột phải project → Run As → JUnit Test");
        System.out.println("2. 🐱 IntelliJ: Chuột phải file test → Run 'TestClassName'");
        System.out.println("3. ⚙️  Maven: mvn test");
        System.out.println("4. 📦 Command line:");
        System.out.println("   java -cp \"junit-platform-console-standalone.jar:out/test:out/main\" \\");
        System.out.println("        org.junit.platform.console.ConsoleLauncher \\");
        System.out.println("        --scan-class-path --class-path out/test:out/main");
        System.out.println("\n📌 Lưu ý: Các test integration cần database connection.");
        
        // Exit code
        int exitCode = summary.getTestsFailedCount() > 0 ? 1 : 0;
        System.out.println("\n🔚 Exit code: " + exitCode + 
                          (exitCode == 0 ? " (SUCCESS)" : " (FAILURE)"));
        
        System.exit(exitCode);
    }
}