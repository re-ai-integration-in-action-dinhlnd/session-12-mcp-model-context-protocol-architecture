package com.example.mcpdemo.controller;

import com.example.mcpdemo.mcp.tool.DataAnalysisToolProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * ===================================================================
 * LESSON 04 - XÂY DỰNG AI DATA ANALYST AGENT QUA MCP TOOLS
 * ===================================================================
 * 
 * Controller kiểm thử thực thi trực tiếp các MCP Tools.
 */
@RestController
@RequestMapping("/api/v1/mcp/tools")
@RequiredArgsConstructor
public class McpToolController {

    private final DataAnalysisToolProvider toolProvider;

    /**
     * [Lesson 04] Điểm cuối API (endpoint POST) để kiểm tra việc gọi trực tiếp tool tính toán chỉ số tài chính KPI.
     * Phương thức này gọi trực tiếp helper của DataAnalysisToolProvider.
     *
     * @param totalRevenue Tổng doanh thu trong ngày (VND)
     * @param totalOrders Tổng số đơn đặt hàng trong ngày
     * @param electronicsRevenue Doanh thu riêng từ ngành hàng Điện tử (VND)
     * @return ResponseEntity chứa kết quả JSON biểu diễn các metrics tính toán được
     */
    @PostMapping("/calculate")
    public ResponseEntity<String> calculateMetrics(
            @RequestParam(defaultValue = "450000000") double totalRevenue,
            @RequestParam(defaultValue = "1250") int totalOrders,
            @RequestParam(defaultValue = "210000000") double electronicsRevenue) {
        
        String result = toolProvider.calculateSalesMetrics(totalRevenue, totalOrders, electronicsRevenue);
        return ResponseEntity.ok(result);
    }
 
    /**
     * [Lesson 04] Điểm cuối API (endpoint POST) để kiểm tra việc gọi trực tiếp tool xuất file báo cáo Markdown.
     * Cho phép truyền thông tin qua JSON body và tạo file trực tiếp trên ổ đĩa.
     *
     * @param body Bản đồ (Map) JSON chứa các trường: 'title', 'content', 'filename'
     * @return ResponseEntity chứa thông điệp kết quả đường dẫn file đã tạo thành công
     */
    @PostMapping("/export-report")
    public ResponseEntity<String> exportReport(
            @RequestBody Map<String, String> body) {
        
        String title = body.getOrDefault("title", "Báo Cáo Kiểm Thử MCP Tool");
        String content = body.getOrDefault("content", "### Nội dung kiểm thực thi MCP Tool trực tiếp từ REST Controller.");
        String filename = body.getOrDefault("filename", "manual_test_report.md");
 
        String result = toolProvider.exportMarkdownReport(title, content, filename);
        return ResponseEntity.ok(result);
    }
}
