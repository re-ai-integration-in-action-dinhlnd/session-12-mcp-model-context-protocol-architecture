package com.example.mcpdemo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ===================================================================
 * LESSON 02 - XÂY DỰNG MCP SERVER KẾT NỐI HỆ THỐNG NỘI BỘ
 * ===================================================================
 * 
 * Service Cơ sở Dữ liệu H2 (H2 In-Memory Database Service).
 * Truy vấn thực tế cơ sở dữ liệu in-memory H2 bằng JdbcTemplate.
 * Dữ liệu từ đây sẽ được đăng ký thành các MCP Resources qua URI Schemes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InternalDatabaseService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * [Lesson 02] Truy vấn CSDL H2 để tạo ra báo cáo doanh số chi tiết trong ngày dưới dạng chuỗi JSON.
     * Dữ liệu trả về bao gồm thông tin tổng quan doanh số, breakdown doanh số theo từng ngành hàng
     * và danh sách sản phẩm bán chạy nhất trong ngày báo cáo gần nhất.
     * URI đại diện đăng ký trong MCP Server: sales://reports/daily-sales
     *
     * @return Chuỗi JSON biểu diễn chi tiết báo cáo doanh số hoặc chuỗi JSON báo lỗi truy vấn
     */
    public String getDailySalesData() {
        try {
            // Lấy thông tin tóm tắt mới nhất từ daily_sales_summary
            Map<String, Object> summary = jdbcTemplate.queryForMap(
                "SELECT report_date, currency, total_revenue, total_orders, system_status " +
                "FROM daily_sales_summary ORDER BY report_date DESC LIMIT 1"
            );
 
            java.sql.Date reportDate = (java.sql.Date) summary.get("report_date");
 
            // Lấy breakdown phân khúc hàng hóa
            List<Map<String, Object>> categoryBreakdown = jdbcTemplate.queryForList(
                "SELECT category, revenue, units_sold FROM category_sales WHERE report_date = ?",
                reportDate
            );
 
            // Lấy sản phẩm bán chạy nhất
            List<Map<String, Object>> topSellingProducts = jdbcTemplate.queryForList(
                "SELECT name, revenue, quantity FROM top_selling_products WHERE report_date = ?",
                reportDate
            );
 
            Map<String, Object> result = new HashMap<>();
            result.put("reportDate", reportDate.toString());
            result.put("currency", summary.get("currency"));
            result.put("totalRevenue", summary.get("total_revenue"));
            result.put("totalOrders", summary.get("total_orders"));
            result.put("categoryBreakdown", categoryBreakdown);
            result.put("topSellingProducts", topSellingProducts);
            result.put("systemStatus", summary.get("system_status"));
 
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            log.error("Lỗi truy vấn daily sales từ H2 database", e);
            return "{\"error\": \"Lỗi truy vấn CSDL: " + e.getMessage() + "\"}";
        }
    }
 
    /**
     * [Lesson 02] Truy vấn CSDL H2 để kết xuất tóm tắt phân khúc khách hàng dưới dạng chuỗi JSON.
     * Bao gồm các thông số: tổng số khách hàng, số lượng hội viên đang hoạt động, tỷ lệ rời bỏ
     * và thống kê chi tiết theo phân khúc (segmentation) bao gồm số lượng, chi tiêu trung bình.
     * URI đại diện đăng ký trong MCP Server: db://customers/summary
     *
     * @return Chuỗi JSON biểu diễn thống kê khách hàng hoặc chuỗi JSON báo lỗi
     */
    public String getCustomerSummaryData() {
        try {
            // Lấy thông tin tóm tắt khách hàng
            Map<String, Object> summary = jdbcTemplate.queryForMap(
                "SELECT total_customers, active_members, churn_rate_percentage FROM customers_summary LIMIT 1"
            );
 
            // Lấy phân khúc
            List<Map<String, Object>> segments = jdbcTemplate.queryForList(
                "SELECT segment_name, customer_count, average_spend FROM customers_segmentation"
            );
 
            Map<String, Object> segmentation = new HashMap<>();
            for (Map<String, Object> row : segments) {
                Map<String, Object> segmentDetail = new HashMap<>();
                segmentDetail.put("count", row.get("customer_count"));
                segmentDetail.put("averageSpend", row.get("average_spend"));
                segmentation.put((String) row.get("segment_name"), segmentDetail);
            }
 
            Map<String, Object> result = new HashMap<>();
            result.put("totalCustomers", summary.get("total_customers"));
            result.put("activeMembers", summary.get("active_members"));
            result.put("segmentation", segmentation);
            result.put("churnRatePercentage", summary.get("churn_rate_percentage"));
 
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            log.error("Lỗi truy vấn customer summary từ H2 database", e);
            return "{\"error\": \"Lỗi truy vấn CSDL: " + e.getMessage() + "\"}";
        }
    }
 
    /**
     * [Lesson 02] Truy vấn CSDL H2 để lấy cấu hình và nguyên tắc định dạng báo cáo kinh doanh nội bộ.
     * Trả về văn bản nguyên gốc (guidelines text) cho Client.
     * URI đại diện đăng ký trong MCP Server: system://config/internal
     *
     * @return Văn bản thuần nguyên tắc phân tích nội bộ hoặc thông báo lỗi nếu truy vấn thất bại
     */
    public String getInternalSystemConfig() {
        try {
            String value = jdbcTemplate.queryForObject(
                "SELECT config_value FROM system_config WHERE config_key = 'guideline_text'",
                String.class
            );
            return value != null ? value : "Chưa cấu hình guideline nội bộ.";
        } catch (Exception e) {
            log.error("Lỗi truy vấn system config từ H2 database", e);
            return "CHỈ THỊ ĐỊNH DẠNG BÁO CÁO NỘI BỘ (BUSINESS GUIDELINES):\nLỗi đọc cấu hình CSDL: " + e.getMessage();
        }
    }
}
