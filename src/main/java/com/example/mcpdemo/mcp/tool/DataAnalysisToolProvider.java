package com.example.mcpdemo.mcp.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * ===================================================================
 * LESSON 04 - XÂY DỰNG AI DATA ANALYST AGENT QUA MCP TOOLS
 * ===================================================================
 * 
 * Khái niệm MCP Tools:
 * Trong giao thức MCP, Tools cho phép AI LLM thực thi các hàm/tác vụ có hiệu ứng phụ (side-effects)
 * trên hệ thống như: tính toán dữ liệu phức tạp, gọi API bên ngoài, ghi file hoặc tương tác CSDL.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataAnalysisToolProvider {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * [Lesson 04] Tool 1: Tính toán các chỉ số kinh doanh chuyên sâu: AOV, tỉ lệ ngành Điện tử và so sánh mục tiêu KPI.
     * Trả về kết quả dưới dạng chuỗi JSON.
     *
     * @param totalRevenue Tổng doanh thu trong ngày (VND)
     * @param totalOrders Tổng số lượng đơn hàng trong ngày
     * @param electronicsRevenue Doanh thu riêng của ngành hàng Điện tử (VND)
     * @return Chuỗi JSON biểu diễn các kết quả tính toán hoặc thông điệp lỗi
     */
    @Tool(
        name = "calculateSalesMetrics",
        description = "Tính toán chuyên sâu các chỉ số kinh doanh: Tỉ lệ đóng góp của ngành hàng Điện tử, doanh thu trung bình trên mỗi đơn hàng (AOV), và so sánh với mục tiêu KPI."
    )
    public String calculateSalesMetrics(Double totalRevenue, Integer totalOrders, Double electronicsRevenue) {
        double rev = totalRevenue != null ? totalRevenue : 0.0;
        int orders = totalOrders != null ? totalOrders : 0;
        double elec = electronicsRevenue != null ? electronicsRevenue : 0.0;
 
        log.info("[MCP TOOL EXECUTION] Thực thi Tool 'calculateSalesMetrics' với totalRevenue={}, totalOrders={}, electronicsRevenue={}",
                rev, orders, elec);
 
        double aov = orders > 0 ? rev / orders : 0;
        double electronicsSharePercentage = rev > 0 ? (elec / rev) * 100 : 0;
        boolean isElectronicsTargetMet = electronicsSharePercentage >= 40.0;
 
        Map<String, Object> result = new HashMap<>();
        result.put("averageOrderValueVND", Math.round(aov));
        result.put("electronicsSharePercentage", Math.round(electronicsSharePercentage * 100.0) / 100.0);
        result.put("targetElectronicsShareMet", isElectronicsTargetMet);
        result.put("kpiStatus", isElectronicsTargetMet ? "ĐẠT CHỈ TIÊU KPI (>40%)" : "CHƯA ĐẠT CHỈ TIÊU KPI (<40%)");
        result.put("calculatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
 
        try {
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            log.error("Lỗi parse kết quả tính toán Tool", e);
            return "{\"error\": \"Không thể tính toán chỉ số\"}";
        }
    }
 
    /**
     * [Lesson 04] Tool 2: Ghi và xuất báo cáo phân tích dưới dạng file Markdown (.md) lưu vào hệ thống thư mục của Server.
     * Tự động tạo thư mục 'reports' nếu chưa tồn tại.
     *
     * @param reportTitle Tiêu đề của báo cáo phân tích
     * @param markdownContent Nội dung chi tiết của báo cáo định dạng Markdown
     * @param filename Tên tệp tin Markdown đầu ra
     * @return Chuỗi JSON trả về trạng thái lưu file thành công (SUCCESS) kèm đường dẫn tuyệt đối hoặc lỗi (ERROR)
     */
    @Tool(
        name = "exportMarkdownReport",
        description = "Tạo và xuất file báo cáo định dạng Markdown (.md) lưu trữ trực tiếp vào hệ thống file của server."
    )
    public String exportMarkdownReport(String reportTitle, String markdownContent, String filename) {
        log.info("[MCP TOOL EXECUTION] Thực thi Tool 'exportMarkdownReport' - Title: {}, File: {}", reportTitle, filename);
 
        try {
            Path reportsDir = Paths.get("reports");
            if (!Files.exists(reportsDir)) {
                Files.createDirectories(reportsDir);
            }
 
            String safeTitle = (reportTitle == null || reportTitle.isBlank()) ? "Báo Cáo Phân Tích Dữ Liệu" : reportTitle;
            String safeContent = (markdownContent == null) ? "" : markdownContent;
            String finalFilename = (filename == null || filename.isBlank()) ? "sales_analysis_report.md" : filename;
 
            if (!finalFilename.endsWith(".md")) {
                finalFilename += ".md";
            }
 
            Path targetFile = reportsDir.resolve(finalFilename);
 
            StringBuilder fullMarkdown = new StringBuilder();
            fullMarkdown.append("# ").append(safeTitle).append("\n\n");
            fullMarkdown.append("> **Báo cáo được khởi tạo tự động bởi AI Data Analyst Agent qua giao thức MCP (Model Context Protocol)**\n");
            fullMarkdown.append("> **Thời gian xuất báo cáo:** ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n\n");
            fullMarkdown.append("---\n\n");
            fullMarkdown.append(safeContent).append("\n\n");
            fullMarkdown.append("---\n");
            fullMarkdown.append("*Hệ thống Spring Boot MCP Server Engine v1.0*\n");
 
            try (FileWriter writer = new FileWriter(targetFile.toFile())) {
                writer.write(fullMarkdown.toString());
            }
 
            String absolutePath = targetFile.toAbsolutePath().toString();
            log.info("[MCP TOOL SUCCESS] Đã xuất thành công file báo cáo Markdown tại: {}", absolutePath);
 
            Map<String, String> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "File báo cáo đã được lưu trữ thành công");
            response.put("filePath", absolutePath);
            response.put("fileName", finalFilename);
 
            return objectMapper.writeValueAsString(response);
 
        } catch (Exception e) {
            log.error("Lỗi khi xuất file Markdown báo cáo", e);
            return "{\"status\": \"ERROR\", \"message\": \"" + e.getMessage() + "\"}";
        }
     }
 
    /**
     * [Lesson 04] Tool 3: Thực thi thay đổi dữ liệu (Mutable Data) qua các câu lệnh SQL INSERT/UPDATE/DELETE.
     * Chạy an toàn trực tiếp trên CSDL H2 In-Memory của server qua JdbcTemplate.
     *
     * @param sqlQuery Câu lệnh truy vấn SQL thay đổi dữ liệu
     * @return Chuỗi JSON trả về trạng thái thực thi thành công và số lượng bản ghi bị ảnh hưởng
     */
    @Tool(
        name = "execute_data_mutation",
        description = "Thực thi câu lệnh SQL chỉnh sửa dữ liệu (INSERT, UPDATE, DELETE) an toàn trên CSDL H2."
    )
    public String executeDataMutation(String sqlQuery) {
        log.info("[MCP TOOL EXECUTION] Thực thi SQL Mutation: {}", sqlQuery);
        try {
            int rows = jdbcTemplate.update(sqlQuery);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Thực thi thành công");
            response.put("affectedRows", rows);
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            log.error("Lỗi thực thi SQL Mutation", e);
            return "{\"status\": \"ERROR\", \"message\": \"" + e.getMessage() + "\"}";
        }
    }
}
