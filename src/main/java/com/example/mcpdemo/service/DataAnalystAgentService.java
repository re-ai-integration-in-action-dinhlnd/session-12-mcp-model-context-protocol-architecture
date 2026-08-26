package com.example.mcpdemo.service;

import com.example.mcpdemo.config.McpClientConfig;
import com.example.mcpdemo.dto.AnalysisRequest;
import com.example.mcpdemo.dto.AnalysisResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ===================================================================
 * LESSON 04 - XÂY DỰNG AI DATA ANALYST AGENT QUA MCP TOOLS
 * ===================================================================
 * 
 * Lớp Agent hoàn chỉnh kết hợp toàn bộ sức mạnh của kiến trúc MCP:
 * 1. Bước 1: Kết nối bắt tay và đọc dữ liệu động từ MCP Resources (sales://, system://) qua mcpSyncClient (Lesson 01 & 02).
 * 2. Bước 2: Nạp dữ liệu Resource vào ngữ cảnh Prompt cho ChatClient (Lesson 03).
 * 3. Bước 3: Đọc danh sách MCP Tools động từ Server qua SyncMcpToolCallbackProvider và bind vào ChatClient (Lesson 04).
 * 4. Bước 4: LLM tự phân tích ngữ cảnh và tự động gọi các MCP Tools (calculateSalesMetrics, execute_data_mutation, exportMarkdownReport) (Lesson 04).
 * 5. Bước 5: Tổng hợp và trả về báo cáo kết quả cho người dùng.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataAnalystAgentService {

    private final ChatClient chatClient;
    private final McpClientConfig mcpClientConfig;

    @Value("${app.environment-name:UNKNOWN}")
    private String environmentName;

    /**
     * [Lesson 04] Thực thi toàn bộ quy trình công việc phân tích tự động của AI Agent:
     * 1. Đồng bộ kết nối với MCP Client và gửi yêu cầu GET để lấy nội dung tài nguyên động của 2 MCP Resources.
     * 2. Xây dựng System Prompt kết hợp dữ liệu kinh doanh và guideline nhận được.
     * 3. Lấy danh sách MCP Tools động từ Client và liên kết với ChatClient.
     * 4. Gọi LLM thông qua Spring AI ChatClient để kích hoạt gọi Tool tự động.
     * 5. Đóng gói kết quả phân tích và xuất bản báo cáo thành đối tượng AnalysisResponse.
     *
     * @param request Đối tượng chứa các tùy chọn cấu hình prompt và file báo cáo Markdown đầu ra
     * @return Đối tượng AnalysisResponse chứa thông tin chi tiết kết quả chạy quy trình
     */
    public AnalysisResponse executeAnalysisWorkflow(AnalysisRequest request) {
        log.info("[AI DATA ANALYST AGENT] Bắt đầu quy trình phân tích dữ liệu kinh doanh qua protocol MCP...");

        // 1. Kết nối và đọc dữ liệu từ MCP Resources qua giao thức MCP thực tế
        String salesResourceUri = "sales://reports/daily-sales";
        String configResourceUri = "system://config/internal";

        String dailySalesJson = mcpClientConfig.fetchResourceContent(salesResourceUri);
        String businessConfigText = mcpClientConfig.fetchResourceContent(configResourceUri);

        log.info("[AI DATA ANALYST AGENT] Đã nạp dữ liệu từ 2 MCP Resources qua mạng SSE thành công.");

        // 2. Xây dựng System Prompt tích hợp MCP Resources
        String systemPrompt = """
                Bạn là một Chuyên gia Phân tích Dữ liệu Kinh doanh (AI Data Analyst Agent) cao cấp.
                Nhiệm vụ của bạn là phân tích dữ liệu kinh doanh nội bộ được cung cấp qua giao thức MCP và xuất báo cáo chất lượng cao.

                === DỮ LIỆU NẠP TỪ MCP RESOURCE (%s) ===
                %s

                === QUY TẮC BÁO CÁO TỪ MCP RESOURCE (%s) ===
                %s

                HƯỚNG DẪN THỰC THI QUY TRÌNH (MCP WORKFLOW):
                1. Hãy sử dụng công cụ 'calculateSalesMetrics' để tính toán chính xác chỉ số AOV, tỉ lệ ngành hàng Điện tử và trạng thái KPI.
                2. Nếu bạn phát hiện KPI ngành hàng Điện tử chưa đạt chỉ tiêu (dưới 40%%), hãy tự động thực thi công cụ 'execute_data_mutation' để cập nhật trường system_status trong bảng 'daily_sales_summary' thành 'KPI ĐIỆN TỬ CHƯA ĐẠT' nhằm thông báo cho hệ thống quản trị.
                   Ví dụ câu lệnh: UPDATE daily_sales_summary SET system_status = 'KPI ĐIỆN TỬ CHƯA ĐẠT' WHERE report_date = '2026-07-30'
                3. Tổng hợp nội dung phân tích súc tích, chuyên nghiệp dưới 300 từ.
                4. BẮT BUỘC sử dụng công cụ 'exportMarkdownReport' để lưu file báo cáo với tiêu đề '%s' và tên file '%s'.
                """.formatted(
                salesResourceUri, dailySalesJson,
                configResourceUri, businessConfigText,
                request.getReportTitle() != null ? request.getReportTitle() : "Báo Cáo Phân Tích Kinh Doanh Hàng Ngày",
                request.getOutputFilename() != null ? request.getOutputFilename() : "sales_report.md"
        );

        String userPrompt = (request.getPrompt() != null && !request.getPrompt().isBlank())
                ? request.getPrompt()
                : "Hãy phân tích tổng quan doanh số hôm nay, đánh giá việc đạt KPI và đưa ra 3 đề xuất chiến lược.";

        log.info("[AI DATA ANALYST AGENT] Gửi yêu cầu tới LLM ({}) qua ChatClient...", environmentName);

        // 3. Khởi tạo MCP Tool Callback Provider động từ Client đã bắt tay
        var mcpClient = mcpClientConfig.getMcpClient();
        var mcpToolCallbackProvider = new SyncMcpToolCallbackProvider(List.of(mcpClient));

        var callbacks = mcpToolCallbackProvider.getToolCallbacks();
        log.info("[AI DATA ANALYST AGENT] Số lượng MCP Tool Callbacks lấy được từ Client: {}", callbacks.length);
        for (var cb : callbacks) {
            log.info("[AI DATA ANALYST AGENT] -> Tool Callback: {} - {}", cb.getToolDefinition().name(), cb.getToolDefinition().description());
        }

        // 4. Thực thi ChatClient (LLM tự động phân tích và kích hoạt MCP Tools được bind động)
        String aiResponse = chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .tools((ToolCallback[]) callbacks)
                .call()
                .content();

        log.info("[AI DATA ANALYST AGENT] Hoàn thành xử lý từ LLM!");

        String exportedPath = "reports/" + (request.getOutputFilename() != null ? request.getOutputFilename() : "sales_report.md");

        return AnalysisResponse.builder()
                .environment(environmentName)
                .analysisResult(aiResponse)
                .exportedFilePath(exportedPath)
                .resourcesUsed(List.of(salesResourceUri, configResourceUri))
                .toolsExecuted(List.of("calculateSalesMetrics", "execute_data_mutation", "exportMarkdownReport"))
                .timestamp(LocalDateTime.now())
                .build();
    }
}
