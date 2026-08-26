package com.example.mcpdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO để gửi yêu cầu phân tích dữ liệu tới AI Data Analyst Agent.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisRequest {

    /**
     * Câu hỏi hoặc chỉ thị phân tích cho AI Agent (Ví dụ: "Hãy phân tích tình hình kinh doanh hôm nay và gợi ý giải pháp tăng doanh thu")
     */
    private String prompt;

    /**
     * Tiêu đề file báo cáo Markdown cần xuất (Mặc định: "Daily_Sales_Analysis_Report")
     */
    private String reportTitle;

    /**
     * Tên file đầu ra (Mặc định: "sales_report.md")
     */
    private String outputFilename;
}
