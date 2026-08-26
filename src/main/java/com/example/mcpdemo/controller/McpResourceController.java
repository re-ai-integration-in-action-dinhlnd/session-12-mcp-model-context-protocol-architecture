package com.example.mcpdemo.controller;

import com.example.mcpdemo.mcp.resource.InternalDataResourceProvider;
import com.example.mcpdemo.mcp.resource.InternalDataResourceProvider.McpResourceRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * ===================================================================
 * LESSON 02 - XÂY DỰNG MCP SERVER KẾT NỐI HỆ THỐNG NỘI BỘ
 * ===================================================================
 * 
 * Controller kiểm thử truy cập các MCP Resources.
 */
@RestController
@RequestMapping("/api/v1/mcp/resources")
@RequiredArgsConstructor
public class McpResourceController {

    private final InternalDataResourceProvider resourceProvider;

    /**
     * [Lesson 02] Điểm cuối API (endpoint GET) để truy xuất danh sách tất cả các MCP Resources được định nghĩa trên Server.
     * Trả về thông tin đăng ký bao gồm tên, mô tả và kiểu dữ liệu (MimeType) của tài nguyên.
     *
     * @return ResponseEntity chứa bản đồ (Map) các tài nguyên đăng ký
     */
    @GetMapping
    public ResponseEntity<Map<String, McpResourceRegistration>> listAvailableResources() {
        return ResponseEntity.ok(resourceProvider.getAvailableResources());
    }
 
    /**
     * [Lesson 02] Điểm cuối API (endpoint GET) để đọc nội dung thực tế của một MCP Resource dựa trên tham số URI truyền vào.
     * Ví dụ: GET /api/v1/mcp/resources/read?uri=sales://reports/daily-sales
     *
     * @param uri Chuỗi URI định danh của tài nguyên cần đọc
     * @return ResponseEntity chứa nội dung văn bản của tài nguyên (hoặc 404 Not Found nếu không tìm thấy URI hợp lệ)
     */
    @GetMapping("/read")
    public ResponseEntity<String> readResource(@RequestParam("uri") String uri) {
        return resourceProvider.readResourceContent(uri)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
