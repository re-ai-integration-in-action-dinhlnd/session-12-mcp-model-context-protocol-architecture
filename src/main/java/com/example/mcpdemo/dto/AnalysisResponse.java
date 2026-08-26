package com.example.mcpdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO trả về kết quả quy trình phân tích từ AI Data Analyst Agent.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResponse {

    /**
     * Môi trường AI đang kích hoạt (Local Ollama hoặc Cloud OpenAI)
     */
    private String environment;

    /**
     * Nội dung báo cáo phân tích tổng hợp từ LLM
     */
    private String analysisResult;

    /**
     * Đường dẫn file Markdown báo cáo đã được xuất tự động bởi MCP Tool
     */
    private String exportedFilePath;

    /**
     * Các tài nguyên (MCP Resources) đã được nạp làm ngữ cảnh
     */
    private List<String> resourcesUsed;

    /**
     * Các công cụ (MCP Tools) đã được LLM gọi thực thi
     */
    private List<String> toolsExecuted;

    /**
     * Thời gian hoàn thành xử lý
     */
    private LocalDateTime timestamp;
}
