package com.example.mcpdemo.controller;

import com.example.mcpdemo.dto.AnalysisRequest;
import com.example.mcpdemo.dto.AnalysisResponse;
import com.example.mcpdemo.service.DataAnalystAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * ===================================================================
 * LESSON 04 - XÂY DỰNG AI DATA ANALYST AGENT QUA MCP TOOLS
 * ===================================================================
 * 
 * Controller kích hoạt AI Data Analyst Agent sử dụng kiến trúc MCP.
 */
@RestController
@RequestMapping("/api/v1/agent")
@RequiredArgsConstructor
public class AgentController {

    private final DataAnalystAgentService agentService;

    @Value("${app.environment-name:UNKNOWN}")
    private String environmentName;

    /**
     * [Lesson 01 & 04] Truy xuất thông tin cấu hình môi trường LLM hiện hành (Local hay Cloud) của ứng dụng.
     * Cung cấp thông tin phiên bản giao thức MCP và trạng thái hệ thống.
     *
     * @return ResponseEntity chứa Map các cặp khóa-giá trị thông tin môi trường
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> getEnvironmentInfo() {
        return ResponseEntity.ok(Map.of(
                "activeEnvironment", environmentName,
                "mcpProtocolVersion", "2024-11-05 (Draft Specification)",
                "status", "MCP Client & Server đang hoạt động"
        ));
    }
 
    /**
     * [Lesson 04] Điểm cuối API (endpoint POST) để kích hoạt toàn bộ quy trình làm việc tự động của AI Agent:
     * 1. Đọc nạp tài nguyên từ MCP Server qua URI.
     * 2. Gửi ngữ cảnh tới LLM kèm theo các MCP Tools động.
     * 3. LLM phân tích, tự động gọi các tool tính toán chỉ số, cập nhật CSDL và xuất file báo cáo Markdown.
     *
     * @param request Đối tượng chứa thông tin tùy chỉnh prompt, tiêu đề và tên file báo cáo đầu ra (tùy chọn)
     * @return ResponseEntity chứa đối tượng phản hồi AnalysisResponse lưu lại kết quả phân tích
     */
    @PostMapping("/analyze-and-report")
    public ResponseEntity<AnalysisResponse> analyzeAndReport(
            @RequestBody(required = false) AnalysisRequest request) {
        
        AnalysisRequest finalRequest = (request != null) ? request : new AnalysisRequest();
        AnalysisResponse response = agentService.executeAnalysisWorkflow(finalRequest);
        return ResponseEntity.ok(response);
    }
}
