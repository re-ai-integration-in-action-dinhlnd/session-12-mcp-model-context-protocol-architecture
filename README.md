# Session 12: Kiến Trúc MCP (Model Context Protocol) với Spring AI & Gradle

Dự án mẫu Spring Boot hoàn chỉnh sử dụng Gradle (`build.gradle`) minh họa trọn vẹn kiến trúc **Model Context Protocol (MCP)** do Anthropic khởi xướng và được Spring AI hỗ trợ chính thức.

---

## 📌 Các Bài Học Được Hiện Thực Hóa (Lessons Covered)

| Lesson | Chủ đề | Lớp Java / File Cấu hình | Mô tả |
| :--- | :--- | :--- | :--- |
| **Lesson 01 & 02** | Xây dựng MCP Server & MCP Resources | `InternalDataResourceProvider.java`, `McpServerConfig.java` | Khai báo các MCP Resources (`sales://`, `db://`, `system://`) cho phép AI đọc dữ liệu nội bộ an toàn qua URI scheme qua Stdio transport. |
| **Lesson 03** | MCP Client Integration với Spring AI | `McpClientConfig.java`, `SpringAiConfig.java` | Khởi tạo MCP Client, tự động bắt tay (handshake) và định tuyến nạp Resources/Tools vào `ChatClient` của Spring AI. |
| **Lesson 04** | AI Data Analyst Agent qua MCP Tools | `DataAnalysisToolProvider.java`, `DataAnalystAgentService.java` | Khai báo các MCP Tools (`calculateSalesMetrics`, `exportMarkdownReport`) và xây dựng Agent tự động phân tích & xuất báo cáo Markdown. |

---

## ⚙️ Cấu Hinh Đa Môi Trường (Profiles Local & Cloud)

Ứng dụng cho phép chuyển đổi môi trường linh hoạt thông qua Spring Profiles:

### 1. Profile Local (Ollama)
- File cấu hình: `src/main/resources/application-local.yml`
- Endpoint: `http://localhost:11434`
- Model mặc định: `qwen2.5:1.5b`
- Kích hoạt bằng lệnh:
  ```bash
  ./gradlew bootRun --args='--spring.profiles.active=local'
  ```

### 2. Profile Cloud (OpenAI / OpenRouter / 9Router)
- File cấu hình: `src/main/resources/application-cloud.yml`
- Endpoint: `http://localhost:20128` (hoặc endpoint Cloud)
- Model mặc định: `ag/gemini-2.5-flash`
- Kích hoạt bằng lệnh:
  ```bash
  ./gradlew bootRun --args='--spring.profiles.active=cloud'
  ```

---

## 🚀 Hướng Dẫn Khởi Động & Kiểm Thử

### Bước 1: Biên dịch dự án với Gradle
```bash
./gradlew compileJava
```

### Bước 2: Chạy ứng dụng
```bash
./gradlew bootRun
```

### Bước 3: Kiểm thử bằng file `requests.http`
Sử dụng REST Client trong VS Code / IDE hoặc cURL để gọi các endpoints:
1. `GET /api/v1/agent/info`: Xem thông tin môi trường LLM đang chạy.
2. `GET /api/v1/mcp/resources`: Liệt kê các MCP Resources.
3. `GET /api/v1/mcp/resources/read?uri=sales://reports/daily-sales`: Đọc trực tiếp Resource qua URI.
4. `POST /api/v1/mcp/tools/calculate`: Gọi thử MCP Tool tính chỉ số tài chính.
5. `POST /api/v1/agent/analyze-and-report`: Kích hoạt trọn vẹn AI Data Analyst Agent.

---

## 🛠️ Tổng Quan Kiến Trúc MCP trong Dự Án

```
 +-----------------------------------------------------------------------+
 |                         SPRING BOOT APPLICATION                       |
 |                                                                       |
 |  +--------------------+        JSON-RPC        +-------------------+  |
 |  |    MCP CLIENT      | <====================> |    MCP SERVER     |  |
 |  | (SpringAiConfig)   |     (Stdio/Channel)    | (McpServerConfig) |  |
 |  +---------+----------+                        +---------+---------+  |
 |            |                                             |            |
 |            v                                             v            |
 |    +---------------+                             +---------------+    |
 |    |   ChatClient  |                             | MCP Resources |    |
 |    | (Local/Cloud) |                             |  sales://...  |    |
 |    +-------+-------+                             +-------+-------+    |
 |            |                                             |            |
 |            v                                             v            |
 |    +---------------+                             +---------------+    |
 |    | AI Data       |                             |   MCP Tools   |    |
 |    | Analyst Agent | --------------------------> | (Export Md)   |    |
 |    +---------------+                             +---------------+    |
 +-----------------------------------------------------------------------+
```
