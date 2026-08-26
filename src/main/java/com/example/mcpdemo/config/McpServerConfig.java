package com.example.mcpdemo.config;

import com.example.mcpdemo.service.InternalDatabaseService;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * ===================================================================
 * CẤU HÌNH MCP SERVER (SSE TRANSPORT & REGISTRATION)
 * ===================================================================
 * 
 * Lớp cấu hình chịu trách nhiệm khởi tạo và đăng ký các thành phần của MCP Server:
 * 1. Khai báo các MCP Resources thực tế thông qua SyncResourceRegistration (Lesson 02).
 * 2. Tự động đồng bộ các Resources (sales://, db://, system://) của Server (Lesson 02).
 * 3. Đăng ký các MCP Tools động của Server thông qua ToolCallbackProvider (Lesson 04).
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class McpServerConfig {

    private final InternalDatabaseService databaseService;

    /**
     * [Lesson 02 - Xây dựng MCP Server kết nối Hệ thống Nội bộ]
     * Khai báo danh sách các MCP Resources dưới dạng Spring beans.
     * Spring AI MCP Server Auto-Configuration sẽ tự động phát hiện và đăng ký chúng.
     * Cung cấp các URI tài nguyên:
     * - sales://reports/daily-sales: Báo cáo doanh số hằng ngày.
     * - db://customers/summary: Báo cáo thống kê khách hàng.
     * - system://config/internal: Cấu hình quy tắc kinh doanh nội bộ.
     *
     * @return Danh sách các SyncResourceRegistration đăng ký tài nguyên của server
     */
    @Bean
    public List<McpServerFeatures.SyncResourceRegistration> mcpResources() {
        log.info("[MCP SERVER CONFIG] Khởi tạo đăng ký các MCP Resources thực tế...");
 
        // 1. Resource: sales://reports/daily-sales
        var salesResource = new McpSchema.Resource(
                "sales://reports/daily-sales",
                "Daily Sales Report",
                "Dữ liệu chi tiết doanh số bán hàng trong ngày dưới dạng JSON từ CSDL",
                "application/json",
                null
        );
        var salesRegistration = new McpServerFeatures.SyncResourceRegistration(
                salesResource,
                request -> {
                    log.info("[MCP SERVER RESOURCE READ] Đọc tài nguyên doanh số: {}", request.uri());
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                     request.uri(),
                                     "application/json",
                                     databaseService.getDailySalesData()
                             ))
                    );
                }
        );
 
        // 2. Resource: db://customers/summary
        var customerResource = new McpSchema.Resource(
                "db://customers/summary",
                "Customer Analytics Summary",
                "Thống kê tổng quan phân khúc và số lượng khách hàng từ CSDL",
                "application/json",
                null
        );
        var customerRegistration = new McpServerFeatures.SyncResourceRegistration(
                customerResource,
                request -> {
                    log.info("[MCP SERVER RESOURCE READ] Đọc tài nguyên khách hàng: {}", request.uri());
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                     request.uri(),
                                     "application/json",
                                     databaseService.getCustomerSummaryData()
                             ))
                    );
                }
        );
 
        // 3. Resource: system://config/internal
        var systemConfigResource = new McpSchema.Resource(
                "system://config/internal",
                "Internal Business Guidelines",
                "Quy tắc và chỉ thị định dạng báo cáo kinh doanh nội bộ từ CSDL",
                "text/plain",
                null
        );
        var systemConfigRegistration = new McpServerFeatures.SyncResourceRegistration(
                systemConfigResource,
                request -> {
                    log.info("[MCP SERVER RESOURCE READ] Đọc tài nguyên guideline: {}", request.uri());
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                     request.uri(),
                                     "text/plain",
                                     databaseService.getInternalSystemConfig()
                             ))
                    );
                }
        );
 
        return List.of(salesRegistration, customerRegistration, systemConfigRegistration);
    }
 
    /**
     * [Lesson 04 - Xây dựng AI Data Analyst Agent qua MCP Tools]
     * Đăng ký các MCP Tools động của Server thông qua ToolCallbackProvider.
     * Spring AI MCP Server Auto-Configuration sẽ tự động phát hiện và đăng ký chúng thành các MCP Tools.
     * Lấy các phương thức có gắn annotation @Tool trong lớp DataAnalysisToolProvider để tạo callbacks.
     *
     * @param toolProvider Thực thể cung cấp các phương thức tool phân tích và chỉnh sửa
     * @return Một instance ToolCallbackProvider chứa danh sách các MCP tools được ánh xạ từ phương thức
     */
    @Bean
    public ToolCallbackProvider mcpTools(com.example.mcpdemo.mcp.tool.DataAnalysisToolProvider toolProvider) {
        log.info("[MCP SERVER CONFIG] Khởi tạo đăng ký các MCP Tools thực tế từ DataAnalysisToolProvider...");
        return MethodToolCallbackProvider.builder()
                .toolObjects(toolProvider)
                .build();
    }
}
