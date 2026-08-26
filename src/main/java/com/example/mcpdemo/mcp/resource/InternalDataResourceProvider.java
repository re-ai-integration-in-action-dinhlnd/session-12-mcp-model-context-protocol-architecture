package com.example.mcpdemo.mcp.resource;

import com.example.mcpdemo.service.InternalDatabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * ===================================================================
 * LESSON 02 - XÂY DỰNG MCP SERVER KẾT NỐI HỆ THỐNG NỘI BỘ
 * ===================================================================
 * 
 * Khái niệm MCP Resource:
 * Trong Model Context Protocol (MCP), Resource đóng vai trò giống như một URL / REST Endpoint
 * đọc dữ liệu tĩnh hoặc dữ liệu trạng thái từ hệ thống nội bộ.
 * 
 * Mỗi Resource được định danh bởi một URI duy nhất (URI Scheme) như:
 * - sales://reports/daily-sales (Báo cáo doanh số kinh doanh)
 * - db://customers/summary (Thông tin tóm tắt khách hàng)
 * - system://config/internal (Quy tắc & cấu hình nội bộ)
 * 
 * Ưu điểm của MCP Resource:
 * 1. Đảm bảo an toàn: AI Model chỉ được ĐỌC dữ liệu từ các URI được cấp phép.
 * 2. Tách biệt kênh truyền (Stdio / SSE): Client yêu cầu Resource qua giao thức chuẩn JSON-RPC.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InternalDataResourceProvider {

    private final InternalDatabaseService databaseService;

    /**
     * Cấu trúc dữ liệu đại diện cho 1 MCP Resource
     */
    public record McpResourceRegistration(
            String uri,
            String name,
            String description,
            String mimeType
    ) {}

    /**
     * [Lesson 02] Trả về danh sách tất cả các MCP Resources mà Server đang cấu hình phục vụ khách hàng.
     * Cung cấp ánh xạ từ chuỗi URI scheme tới thực thể đăng ký tài nguyên tương ứng.
     *
     * @return Map liên kết giữa URI tài nguyên và đối tượng đăng ký McpResourceRegistration
     */
    public Map<String, McpResourceRegistration> getAvailableResources() {
        Map<String, McpResourceRegistration> map = new HashMap<>();
        
        map.put("sales://reports/daily-sales", new McpResourceRegistration(
                "sales://reports/daily-sales",
                "Daily Sales Report",
                "Dữ liệu chi tiết doanh số bán hàng trong ngày dưới dạng JSON",
                "application/json"
        ));
        
        map.put("db://customers/summary", new McpResourceRegistration(
                "db://customers/summary",
                "Customer Analytics Summary",
                "Thống kê tổng quan phân khúc và số lượng khách hàng",
                "application/json"
        ));
 
        map.put("system://config/internal", new McpResourceRegistration(
                "system://config/internal",
                "Internal Business Guidelines",
                "Quy tắc và chỉ thị định dạng báo cáo kinh doanh nội bộ",
                "text/plain"
        ));
 
        return map;
    }
 
    /**
     * [Lesson 02] Đọc nội dung thực tế của một MCP Resource dựa vào URI định danh của tài nguyên.
     * Tự động lấy dữ liệu mới nhất từ CSDL H2 thông qua dịch vụ InternalDatabaseService.
     * Hàm này được triệu gọi khi MCP Client gửi yêu cầu JSON-RPC method `resources/read`.
     *
     * @param uri URI đại diện của tài nguyên (ví dụ: sales://reports/daily-sales)
     * @return Optional chứa nội dung chuỗi dữ liệu (JSON hoặc Plain Text) nếu tìm thấy URI hợp lệ, ngược lại trả về Optional.empty()
     */
    public Optional<String> readResourceContent(String uri) {
        log.info("[MCP SERVER] Nhận yêu cầu đọc MCP Resource qua URI: {}", uri);
 
        return switch (uri) {
            case "sales://reports/daily-sales" -> Optional.of(databaseService.getDailySalesData());
            case "db://customers/summary" -> Optional.of(databaseService.getCustomerSummaryData());
            case "system://config/internal" -> Optional.of(databaseService.getInternalSystemConfig());
            default -> {
                log.warn("[MCP SERVER] Không tìm thấy MCP Resource cho URI: {}", uri);
                yield Optional.empty();
            }
        };
    }
}
