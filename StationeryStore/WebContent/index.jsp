<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Hệ Thống Quản Lý Văn Phòng Phẩm</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        :root {
            --primary-color: #2c3e50;
            --secondary-color: #3498db;
            --accent-color: #e74c3c;
            --success-color: #27ae60;
            --warning-color: #f39c12;
        }
        
        body {
            background-color: #f8f9fa;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        
        .header {
            background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
            color: white;
            padding: 2rem 0;
            margin-bottom: 2rem;
            box-shadow: 0 4px 12px rgba(0,0,0,0.1);
        }
        
        .feature-card {
            transition: transform 0.3s, box-shadow 0.3s;
            border: none;
            border-radius: 15px;
            overflow: hidden;
            height: 100%;
        }
        
        .feature-card:hover {
            transform: translateY(-10px);
            box-shadow: 0 10px 25px rgba(0,0,0,0.15);
        }
        
        .card-icon {
            font-size: 3rem;
            margin-bottom: 1rem;
            color: var(--secondary-color);
        }
        
        .btn-custom {
            background: linear-gradient(to right, var(--secondary-color), var(--primary-color));
            border: none;
            color: white;
            padding: 0.75rem 2rem;
            border-radius: 25px;
            font-weight: 600;
            transition: all 0.3s;
        }
        
        .btn-custom:hover {
            transform: scale(1.05);
            box-shadow: 0 5px 15px rgba(52, 152, 219, 0.3);
        }
        
        .stats-card {
            background: white;
            border-radius: 10px;
            padding: 1.5rem;
            margin-bottom: 1rem;
            box-shadow: 0 3px 10px rgba(0,0,0,0.08);
        }
        
        .status-badge {
            padding: 0.25rem 0.75rem;
            border-radius: 20px;
            font-size: 0.85rem;
            font-weight: 600;
        }
        
        .status-active {
            background-color: #d4edda;
            color: #155724;
        }
        
        .status-inactive {
            background-color: #f8d7da;
            color: #721c24;
        }
        
        .quick-actions {
            position: fixed;
            bottom: 2rem;
            right: 2rem;
            z-index: 1000;
        }
        
        .floating-btn {
            width: 60px;
            height: 60px;
            border-radius: 50%;
            background-color: var(--accent-color);
            color: white;
            border: none;
            box-shadow: 0 4px 15px rgba(231, 76, 60, 0.3);
            transition: all 0.3s;
        }
        
        .floating-btn:hover {
            transform: scale(1.1);
            box-shadow: 0 6px 20px rgba(231, 76, 60, 0.4);
        }
        
        .system-info {
            background-color: white;
            border-radius: 10px;
            padding: 1.5rem;
            margin-top: 2rem;
            box-shadow: 0 3px 10px rgba(0,0,0,0.08);
        }
        
        .info-item {
            display: flex;
            align-items: center;
            margin-bottom: 1rem;
            padding: 0.75rem;
            border-radius: 8px;
            background-color: #f8f9fa;
        }
        
        .info-item i {
            width: 40px;
            text-align: center;
            color: var(--secondary-color);
            font-size: 1.2rem;
        }
        
        @media (max-width: 768px) {
            .header h1 {
                font-size: 1.8rem;
            }
            
            .quick-actions {
                bottom: 1rem;
                right: 1rem;
            }
        }
    </style>
</head>
<body>
    <!-- Header -->
    <div class="header">
        <div class="container">
            <div class="row align-items-center">
                <div class="col-md-8">
                    <h1 class="display-4 mb-3">
                        <i class="fas fa-store me-3"></i>
                        Hệ Thống Quản Lý Văn Phòng Phẩm
                    </h1>
                    <p class="lead mb-0">Quản lý sản phẩm, kho hàng và bán hàng online chuyên nghiệp</p>
                </div>
                <div class="col-md-4 text-end">
                    <div class="system-info">
                        <div class="info-item">
                            <i class="fas fa-database"></i>
                            <div class="ms-3">
                                <small class="text-muted d-block">Database</small>
                                <strong>StationeryStoreDB</strong>
                            </div>
                        </div>
                        <div class="info-item">
                            <i class="fas fa-server"></i>
                            <div class="ms-3">
                                <small class="text-muted d-block">Server</small>
                                <strong>SQL Server</strong>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Main Content -->
    <div class="container">
        <!-- Stats Overview -->
        <div class="row mb-4">
            <div class="col-md-3">
                <div class="stats-card text-center">
                    <i class="fas fa-boxes text-primary fa-2x mb-3"></i>
                    <h3 class="mb-2" id="productCount">0</h3>
                    <p class="text-muted mb-0">Tổng sản phẩm</p>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stats-card text-center">
                    <i class="fas fa-tags text-success fa-2x mb-3"></i>
                    <h3 class="mb-2">3</h3>
                    <p class="text-muted mb-0">Thể loại</p>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stats-card text-center">
                    <i class="fas fa-truck text-warning fa-2x mb-3"></i>
                    <h3 class="mb-2">5</h3>
                    <p class="text-muted mb-0">Nhà cung cấp</p>
                </div>
            </div>
            <div class="col-md-3">
                <div class="stats-card text-center">
                    <i class="fas fa-chart-line text-danger fa-2x mb-3"></i>
                    <h3 class="mb-2" id="stockValue">0</h3>
                    <p class="text-muted mb-0">Giá trị tồn kho</p>
                </div>
            </div>
        </div>

        <!-- Features Grid -->
        <div class="row g-4 mb-5">
            <div class="col-md-4">
                <div class="card feature-card h-100">
                    <div class="card-body text-center p-4">
                        <div class="card-icon">
                            <i class="fas fa-plus-circle"></i>
                        </div>
                        <h4 class="card-title mb-3">Thêm Sản Phẩm</h4>
                        <p class="card-text mb-4">
                            Thêm sản phẩm mới với đầy đủ thông tin và validation tự động.
                            Hệ thống tự động tạo SKU theo chuẩn.
                        </p>
                        <a href="products?action=add" class="btn btn-custom">
                            <i class="fas fa-plus me-2"></i>Thêm mới
                        </a>
                    </div>
                </div>
            </div>
            
            <div class="col-md-4">
                <div class="card feature-card h-100">
                    <div class="card-body text-center p-4">
                        <div class="card-icon">
                            <i class="fas fa-list"></i>
                        </div>
                        <h4 class="card-title mb-3">Danh Sách Sản Phẩm</h4>
                        <p class="card-text mb-4">
                            Xem toàn bộ sản phẩm trong hệ thống với đầy đủ thông tin
                            và khả năng tìm kiếm, lọc nâng cao.
                        </p>
                        <a href="products?action=list" class="btn btn-custom">
                            <i class="fas fa-eye me-2"></i>Xem danh sách
                        </a>
                    </div>
                </div>
            </div>
            
            <div class="col-md-4">
                <div class="card feature-card h-100">
                    <div class="card-body text-center p-4">
                        <div class="card-icon">
                            <i class="fas fa-search"></i>
                        </div>
                        <h4 class="card-title mb-3">Tìm Kiếm & Sửa</h4>
                        <p class="card-text mb-4">
                            Tìm kiếm sản phẩm theo SKU, tên, thể loại.
                            Chỉnh sửa thông tin sản phẩm với validation thông minh.
                        </p>
                        <a href="products?action=search" class="btn btn-custom">
                            <i class="fas fa-edit me-2"></i>Tìm & Sửa
                        </a>
                    </div>
                </div>
            </div>
        </div>

        <!-- System Features -->
        <div class="row mb-5">
            <div class="col-lg-6">
                <div class="card h-100">
                    <div class="card-header bg-white">
                        <h4 class="mb-0">
                            <i class="fas fa-shield-alt text-primary me-2"></i>
                            Validation Hệ Thống
                        </h4>
                    </div>
                    <div class="card-body">
                        <div class="mb-3">
                            <h6><i class="fas fa-check-circle text-success me-2"></i>Validation SKU</h6>
                            <small class="text-muted">
                                • Định dạng: [CategoryCode]-[SupplierCode]-[ProductNumber]-[Variant]<br>
                                • CategoryCode: 2-3 ký tự (PEN, BOOK, NOT)<br>
                                • SupplierCode: 3-6 ký tự chữ hoa<br>
                                • ProductNumber: 5 chữ số (00001-99999)<br>
                                • Variant: 1-3 ký tự chữ hoa
                            </small>
                        </div>
                        <div class="mb-3">
                            <h6><i class="fas fa-check-circle text-success me-2"></i>Validation Tên Sản Phẩm</h6>
                            <small class="text-muted">
                                • Độ dài: 2-255 ký tự<br>
                                • Chỉ chứa: chữ Unicode, số, khoảng trắng, dấu chấm, dấu phẩy<br>
                                • Không chứa ký tự đặc biệt
                            </small>
                        </div>
                        <div>
                            <h6><i class="fas fa-check-circle text-success me-2"></i>Validation Giá & Số Lượng</h6>
                            <small class="text-muted">
                                • Giá không âm, không thấp hơn giá vốn<br>
                                • Cảnh báo lợi nhuận thấp (<10%)<br>
                                • Số lượng không âm
                            </small>
                        </div>
                    </div>
                </div>
            </div>
            
            <div class="col-lg-6">
                <div class="card h-100">
                    <div class="card-header bg-white">
                        <h4 class="mb-0">
                            <i class="fas fa-cogs text-warning me-2"></i>
                            Chức Năng Nâng Cao
                        </h4>
                    </div>
                    <div class="card-body">
                        <div class="mb-3">
                            <h6><i class="fas fa-undo-alt text-info me-2"></i>Soft Delete</h6>
                            <small class="text-muted">
                                • Xóa mềm sản phẩm (không xóa vật lý)<br>
                                • Kiểm tra tồn kho = 0 trước khi xóa<br>
                                • Kiểm tra đơn hàng đang xử lý<br>
                                • Giữ nguyên lịch sử bán hàng
                            </small>
                        </div>
                        <div class="mb-3">
                            <h6><i class="fas fa-history text-secondary me-2"></i>Audit & Logging</h6>
                            <small class="text-muted">
                                • Ghi log mọi thay đổi sản phẩm<br>
                                • Lịch sử chỉnh sửa chi tiết<br>
                                • Theo dõi ai thay đổi, khi nào thay đổi
                            </small>
                        </div>
                        <div>
                            <h6><i class="fas fa-bell text-danger me-2"></i>Cảnh Báo Thông Minh</h6>
                            <small class="text-muted">
                                • Cảnh báo khi sửa giá với hàng tồn kho<br>
                                • Cảnh báo lợi nhuận thấp<br>
                                • Cảnh báo khi xóa sản phẩm có lịch sử
                            </small>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- SKU Examples -->
        <div class="row">
            <div class="col-12">
                <div class="card">
                    <div class="card-header bg-white">
                        <h4 class="mb-0">
                            <i class="fas fa-barcode text-success me-2"></i>
                            Ví Dụ SKU Hợp Lệ
                        </h4>
                    </div>
                    <div class="card-body">
                        <div class="row">
                            <div class="col-md-6">
                                <h6>✅ SKU Hợp Lệ:</h6>
                                <div class="mb-3">
                                    <code class="bg-success bg-opacity-10 p-2 rounded d-block mb-1">PEN-TLONG-00001-BL</code>
                                    <small class="text-muted">Category: PEN (3), Supplier: TLONG (5), Product: 00001, Variant: BL</small>
                                </div>
                                <div class="mb-3">
                                    <code class="bg-success bg-opacity-10 p-2 rounded d-block mb-1">BOOK-STAPLE-12345-L</code>
                                    <small class="text-muted">Category: BOOK (4), Supplier: STAPLE (6), Product: 12345, Variant: L</small>
                                </div>
                                <div>
                                    <code class="bg-success bg-opacity-10 p-2 rounded d-block mb-1">NOT-BIC-99999-RD</code>
                                    <small class="text-muted">Category: NOT (3), Supplier: BIC (3), Product: 99999, Variant: RD</small>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <h6>❌ SKU Không Hợp Lệ:</h6>
                                <div class="mb-3">
                                    <code class="bg-danger bg-opacity-10 p-2 rounded d-block mb-1">PEN-THIENLONG-00001-BL</code>
                                    <small class="text-muted">SupplierCode 9 ký tự > 6 (P20)</small>
                                </div>
                                <div class="mb-3">
                                    <code class="bg-danger bg-opacity-10 p-2 rounded d-block mb-1">PEN-HP-00001-BL</code>
                                    <small class="text-muted">SupplierCode 2 ký tự < 3 (P20)</small>
                                </div>
                                <div>
                                    <code class="bg-danger bg-opacity-10 p-2 rounded d-block mb-1">PENCIL-TLONG-00001-BL</code>
                                    <small class="text-muted">CategoryCode 5 ký tự > 3 (P20)</small>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Quick Actions Floating Button -->
    <div class="quick-actions">
        <div class="btn-group dropup">
            <button type="button" class="btn floating-btn" data-bs-toggle="dropdown" aria-expanded="false">
                <i class="fas fa-bolt"></i>
            </button>
            <ul class="dropdown-menu dropdown-menu-end">
                <li><a class="dropdown-item" href="products?action=add"><i class="fas fa-plus me-2"></i>Thêm nhanh</a></li>
                <li><a class="dropdown-item" href="products?action=list"><i class="fas fa-list me-2"></i>Danh sách</a></li>
                <li><hr class="dropdown-divider"></li>
                <li><a class="dropdown-item" href="#" onclick="testValidation()"><i class="fas fa-vial me-2"></i>Test Validation</a></li>
                <li><a class="dropdown-item" href="#" onclick="testDatabase()"><i class="fas fa-database me-2"></i>Test Database</a></li>
            </ul>
        </div>
    </div>

    <!-- Footer -->
    <footer class="mt-5 py-4 bg-light">
        <div class="container">
            <div class="row">
                <div class="col-md-6">
                    <h5>Hệ Thống Quản Lý Văn Phòng Phẩm</h5>
                    <p class="text-muted mb-0">
                        Phát triển bởi Java, JSP, Servlet, SQL Server
                        <br>
                        Version 1.0.0 | © 2024
                    </p>
                </div>
                <div class="col-md-6 text-end">
                    <div class="mb-2">
                        <span class="badge bg-primary me-2">Java 8</span>
                        <span class="badge bg-success me-2">SQL Server</span>
                        <span class="badge bg-warning">JUnit 5</span>
                    </div>
                    <p class="text-muted mb-0">
                        <i class="fas fa-code me-1"></i>
                        Clean Code Architecture
                        <i class="fas fa-shield-alt ms-3 me-1"></i>
                        Full Validation
                        <i class="fas fa-tasks ms-3 me-1"></i>
                        Unit Tested
                    </p>
                </div>
            </div>
        </div>
    </footer>

    <!-- Scripts -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script>
        // Load stats on page load
        $(document).ready(function() {
            loadStats();
            simulateLiveUpdates();
        });
        
        function loadStats() {
            // Simulate loading stats (in real app, this would be an AJAX call)
            setTimeout(function() {
                $('#productCount').text('8');
                $('#stockValue').text('2.450.000 VND');
            }, 1000);
        }
        
        function simulateLiveUpdates() {
            // Simulate live updates every 30 seconds
            setInterval(function() {
                let currentCount = parseInt($('#productCount').text());
                $('#productCount').fadeOut(200, function() {
                    $(this).text(currentCount + Math.floor(Math.random() * 3)).fadeIn(200);
                });
            }, 30000);
        }
        
        function testValidation() {
            alert('Chức năng test validation đang được phát triển.\n\nCó thể chạy MainApp.java để test validation từ console.');
            window.location.href = '#';
        }
        
        function testDatabase() {
            $.ajax({
                url: 'products?action=testdb',
                type: 'GET',
                success: function(response) {
                    alert('✅ Kết nối database thành công!');
                },
                error: function() {
                    alert('❌ Không thể kết nối database. Vui lòng kiểm tra kết nối.');
                }
            });
        }
        
        // Keyboard shortcuts
        $(document).keydown(function(e) {
            // Ctrl + N: Add new product
            if (e.ctrlKey && e.keyCode === 78) {
                e.preventDefault();
                window.location.href = 'products?action=add';
            }
            // Ctrl + L: List products
            if (e.ctrlKey && e.keyCode === 76) {
                e.preventDefault();
                window.location.href = 'products?action=list';
            }
            // Ctrl + S: Search
            if (e.ctrlKey && e.keyCode === 83) {
                e.preventDefault();
                window.location.href = 'products?action=search';
            }
        });
        
        // Show keyboard shortcuts info
        console.log('🎮 Keyboard Shortcuts:');
        console.log('Ctrl + N: Thêm sản phẩm mới');
        console.log('Ctrl + L: Danh sách sản phẩm');
        console.log('Ctrl + S: Tìm kiếm sản phẩm');
    </script>
</body>
</html>