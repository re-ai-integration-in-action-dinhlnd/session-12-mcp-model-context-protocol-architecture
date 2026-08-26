-- Nạp dữ liệu doanh số tổng hợp hàng ngày
INSERT INTO daily_sales_summary (report_date, currency, total_revenue, total_orders, system_status)
VALUES ('2026-07-30', 'VND', 450000000.0, 1250, 'HOẠT ĐỘNG BÌNH THƯỜNG');

-- Nạp dữ liệu phân rã theo ngành hàng
INSERT INTO category_sales (report_date, category, revenue, units_sold) VALUES
('2026-07-30', 'Điện tử & Gia dụng', 210000000.0, 350),
('2026-07-30', 'Thời trang & Phụ kiện', 140000000.0, 600),
('2026-07-30', 'Sách & VPP', 100000000.0, 300);

-- Nạp dữ liệu sản phẩm bán chạy
INSERT INTO top_selling_products (report_date, name, revenue, quantity) VALUES
('2026-07-30', 'Laptop Dell XPS 15', 95000000.0, 3),
('2026-07-30', 'Tai nghe Bluetooth Sony WH-1000XM5', 45000000.0, 6),
('2026-07-30', 'Áo sơ mi nam Premium', 30000000.0, 50);

-- Nạp thông số khách hàng
INSERT INTO customers_summary (total_customers, active_members, churn_rate_percentage)
VALUES (58000, 12400, 2.1);

-- Nạp phân khúc khách hàng
INSERT INTO customers_segmentation (segment_name, customer_count, average_spend) VALUES
('VIP', 1200, 150000000.0),
('Loyal', 11200, 35000000.0),
('New', 45600, 2500000.0);

-- Nạp chỉ thị hệ thống
INSERT INTO system_config (config_key, config_value) VALUES
('conversion_target_percentage', '3.0'),
('electronics_share_target_percentage', '40.0'),
('guideline_text', 'CHỈ THỊ ĐỊNH DẠNG BÁO CÁO NỘI BỘ (BUSINESS GUIDELINES):
1. Tỉ lệ chuyển đổi mục tiêu: > 3.0%.
2. Doanh thu ngành hàng Điện tử phải đóng góp > 40% tổng doanh thu.
3. Báo cáo phân tích phải bao gồm 3 phần: (A) Tổng quan chỉ số, (B) Phân tích sâu theo danh mục, (C) Đề xuất hành động cụ thể.');
