package com.example.mcpdemo.config;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * ===================================================================
 * LESSON 01 - TỔNG QUAN KIẾN TRÚC MCP & CẤU HÌNH CLIENT
 * ===================================================================
 * 
 * Lớp cấu hình MCP Client:
 * 1. Đóng vai trò thiết lập kết nối Client trong mô hình MCP.
 * 2. Khởi tạo kết nối trễ (Lazy Connection) để tránh xung đột cổng mạng HTTP lúc khởi hành.
 * 3. Thực hiện bắt tay (Handshake) và kết nối tới MCP Server qua HTTP SSE.
 * 4. Hỗ trợ truy xuất nội dung Resource thực tế thông qua API mcpSyncClient.readResource.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class McpClientConfig {

    private McpSyncClient mcpSyncClient;

    /**
     * [Lesson 01] Khởi tạo hoặc trả về thực thể MCP Sync Client (McpSyncClient) đã kết nối thực tế tới Server.
     * Sử dụng kỹ thuật lazy initialization đồng bộ (synchronized) để đảm bảo an toàn luồng và tránh
     * việc kết nối tới server trước khi server khởi động xong.
     *
     * @return thực thể McpSyncClient đã thực hiện handshake thành công
     * @throws IllegalStateException nếu không thể kết nối hoặc handshake thất bại với MCP Server
     */
    public synchronized McpSyncClient getMcpClient() {
        if (this.mcpSyncClient == null) {
            log.info("=======================================================================");
            log.info("   ĐANG KHỞI TẠO MCP CLIENT (MODEL CONTEXT PROTOCOL CLIENT ENGINE)    ");
            log.info("=======================================================================");
            log.info("[MCP CLIENT] Kết nối tới HTTP SSE Endpoint của Server: http://localhost:8080");
            try {
                // Tạo transport kết nối SSE của Server
                var transport = new HttpClientSseClientTransport("http://localhost:8080");
                
                // Khởi tạo client đồng bộ
                this.mcpSyncClient = McpClient.sync(transport)
                        .requestTimeout(Duration.ofSeconds(60))
                        .build();
 
                log.info("[MCP CLIENT] Đang thực hiện handshake với MCP Server...");
                this.mcpSyncClient.initialize();
                log.info("[MCP CLIENT] Kết nối bắt tay và đồng bộ hóa thành công!");
                log.info("=======================================================================");
            } catch (Exception e) {
                log.error("[MCP CLIENT ERROR] Bắt tay thất bại!", e);
                throw new IllegalStateException("Không thể kết nối và bắt tay tới MCP Server: " + e.getMessage(), e);
            }
        }
        return this.mcpSyncClient;
    }
 
    /**
     * [Lesson 01] Hàm trợ giúp (helper) để gửi yêu cầu đọc dữ liệu từ một MCP Resource theo URI Scheme thông qua giao thức MCP.
     * Phương thức này sẽ lấy thực thể client, gửi yêu cầu đọc tài nguyên và trích xuất nội dung văn bản (Text contents).
     *
     * @param uri Chuỗi URI định danh tài nguyên (ví dụ: sales://reports/daily-sales)
     * @return Nội dung văn bản của tài nguyên nhận được từ MCP Server
     * @throws IllegalArgumentException nếu nội dung rỗng hoặc xảy ra lỗi trong quá trình giao tiếp qua mạng
     */
    public String fetchResourceContent(String uri) {
        log.info("[MCP CLIENT REQUEST] Đang gửi yêu cầu đọc Resource tới MCP Server: {}", uri);
        try {
            var client = getMcpClient();
            var request = new io.modelcontextprotocol.spec.McpSchema.ReadResourceRequest(uri);
            var response = client.readResource(request);
 
            if (response.contents() != null && !response.contents().isEmpty()) {
                var content = response.contents().get(0);
                if (content instanceof io.modelcontextprotocol.spec.McpSchema.TextResourceContents textContent) {
                    log.info("[MCP CLIENT RESPONSE] Đọc tài nguyên thành công!");
                    return textContent.text();
                }
            }
            throw new IllegalArgumentException("Nội dung Resource rỗng hoặc không phải định dạng text");
        } catch (Exception e) {
            log.error("[MCP CLIENT ERROR] Lỗi đọc tài nguyên: {}", uri, e);
            throw new IllegalArgumentException("Lỗi khi đọc Resource cho URI: " + uri, e);
        }
    }
}
