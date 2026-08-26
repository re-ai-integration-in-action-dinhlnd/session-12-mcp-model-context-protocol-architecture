DROP TABLE IF EXISTS top_selling_products;
DROP TABLE IF EXISTS category_sales;
DROP TABLE IF EXISTS daily_sales_summary;
DROP TABLE IF EXISTS customers_segmentation;
DROP TABLE IF EXISTS customers_summary;
DROP TABLE IF EXISTS system_config;

-- Bảng lưu trữ doanh số tổng hợp hàng ngày
CREATE TABLE daily_sales_summary (
    report_date DATE PRIMARY KEY,
    currency VARCHAR(10) NOT NULL,
    total_revenue DOUBLE NOT NULL,
    total_orders INT NOT NULL,
    system_status VARCHAR(50) NOT NULL
);

-- Bảng phân rã doanh số theo ngành hàng
CREATE TABLE category_sales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    report_date DATE,
    category VARCHAR(100) NOT NULL,
    revenue DOUBLE NOT NULL,
    units_sold INT NOT NULL,
    FOREIGN KEY (report_date) REFERENCES daily_sales_summary(report_date)
);

-- Bảng sản phẩm bán chạy nhất trong ngày
CREATE TABLE top_selling_products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    report_date DATE,
    name VARCHAR(255) NOT NULL,
    revenue DOUBLE NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (report_date) REFERENCES daily_sales_summary(report_date)
);

-- Bảng thông số chung của khách hàng
CREATE TABLE customers_summary (
    id INT AUTO_INCREMENT PRIMARY KEY,
    total_customers INT NOT NULL,
    active_members INT NOT NULL,
    churn_rate_percentage DOUBLE NOT NULL
);

-- Bảng phân khúc khách hàng chi tiết
CREATE TABLE customers_segmentation (
    segment_name VARCHAR(50) PRIMARY KEY,
    customer_count INT NOT NULL,
    average_spend DOUBLE NOT NULL
);

-- Bảng cấu hình hệ thống/chỉ thị kinh doanh
CREATE TABLE system_config (
    config_key VARCHAR(100) PRIMARY KEY,
    config_value VARCHAR(1000) NOT NULL
);
