package com.example.mcpdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ===================================================================
 * SESSION 12: KIẾN TRÚC MCP (MODEL CONTEXT PROTOCOL) VỚI SPRING AI
 * ===================================================================
 * 
 * Ứng dụng Spring Boot minh họa đầy đủ:
 * 1. Chuyển đổi linh hoạt môi trường Local (Ollama) và Cloud (OpenAI/OpenRouter).
 * 2. Đóng vai trò MCP Server cung cấp MCP Resources (URI scheme sales://) & MCP Tools.
 * 3. Đóng vai trò MCP Client tích hợp tự động dữ liệu & công cụ MCP vào Spring AI ChatModel.
 * 4. AI Data Analyst Agent tự động phân tích ngữ cảnh và xuất báo cáo Markdown.
 */
@SpringBootApplication
public class McpDemoApplication {

    /**
     * Phương thức khởi chạy (main) của ứng dụng Spring Boot.
     * Khởi động servlet container Tomcat, nạp cấu hình và thiết lập ứng dụng MCP Demo.
     *
     * @param args Các tham số dòng lệnh truyền vào khi chạy ứng dụng
     */
    public static void main(String[] args) {
        SpringApplication.run(McpDemoApplication.class, args);
    }
}
