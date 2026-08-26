package com.example.mcpdemo.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * ===================================================================
 * LESSON 03 - TÍCH HỢP MCP SERVER VỚI SPRING AI (JAVA ECOSYSTEM)
 * ===================================================================
 * 
 * Lớp cấu hình này xử lý chọn lựa ChatModel theo Spring Profile đang kích hoạt:
 * - Khi `spring.profiles.active=local`: Chọn OllamaChatModel.
 * - Khi `spring.profiles.active=cloud`: Chọn OpenAiChatModel.
 * Giúp tích hợp tự động các năng lực của MCP (như ChatModel và ChatClient) vào hệ sinh thái Spring AI.
 */
@Slf4j
@Configuration
public class SpringAiConfig {

    @Value("${app.environment-name:UNKNOWN}")
    private String environmentName;

    @Value("${spring.profiles.active:local}")
    private String activeProfile;

    @Value("${spring.ai.openai.chat.options.model:openrouter/free}")
    private String cloudModel;

    /**
     * [Lesson 03] Bean ChatModel đại diện chính (Primary) giải quyết tranh chấp khi cả 2 beans (OllamaChatModel và OpenAiChatModel)
     * cùng tồn tại trong ApplicationContext.
     * Dựa trên active profile để quyết định sử dụng mô hình chạy Local (Ollama) hay Cloud (OpenAI/OpenRouter).
     *
     * @param ollamaChatModelProvider Provider để lấy OllamaChatModel nếu khả dụng
     * @param openAiChatModelProvider Provider để lấy OpenAiChatModel nếu khả dụng
     * @return Đối tượng ChatModel thích hợp được chọn lựa làm đối tượng chính
     * @throws IllegalStateException nếu không tìm thấy bất kỳ ChatModel nào khả dụng
     */
    @Bean
    @Primary
    public ChatModel primaryChatModel(
            ObjectProvider<OllamaChatModel> ollamaChatModelProvider,
            ObjectProvider<OpenAiChatModel> openAiChatModelProvider) {
 
        log.info("[SPRING AI CONFIG] Đang chọn ChatModel cho Profile active: '{}'", activeProfile);
 
        if ("cloud".equalsIgnoreCase(activeProfile)) {
            OpenAiChatModel openAiModel = openAiChatModelProvider.getIfAvailable();
            if (openAiModel != null) {
                log.info("[SPRING AI CONFIG] -> Đã kích hoạt OpenAiChatModel (Cloud)");
                return openAiModel;
            }
        }
 
        // Mặc định hoặc profile local: ưu tiên OllamaChatModel
        OllamaChatModel ollamaModel = ollamaChatModelProvider.getIfAvailable();
        if (ollamaModel != null) {
            log.info("[SPRING AI CONFIG] -> Đã kích hoạt OllamaChatModel (Local)");
            return ollamaModel;
        }
 
        // Fallback: nếu Ollama không khả dụng thì dùng OpenAiChatModel
        OpenAiChatModel fallbackOpenAi = openAiChatModelProvider.getIfAvailable();
        if (fallbackOpenAi != null) {
            log.info("[SPRING AI CONFIG] -> Fallback kích hoạt OpenAiChatModel");
            return fallbackOpenAi;
        }
 
        throw new IllegalStateException("Không tìm thấy ChatModel khả dụng cho profile: " + activeProfile);
    }
 
    /**
     * [Lesson 03] Khởi tạo Bean ChatClient được bao gói (wrap) từ ChatModel chính đã chọn.
     * Cung cấp cơ chế xây dựng ChatClient.Builder linh hoạt, đồng thời áp dụng cấu hình mặc định (default options)
     * cho môi trường Cloud (OpenRouter) để tối ưu hóa tokens và nhiệt độ sáng tạo (temperature).
     *
     * @param chatModel Đối tượng ChatModel chính được tiêm vào (inject)
     * @return Đối tượng ChatClient hoàn chỉnh để sử dụng trong toàn ứng dụng
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        log.info("=======================================================================");
        log.info("   ĐANG KHỞI TẠO SPRING AI CHATCLIENT CHO MÔI TRƯỜNG: {}   ", environmentName);
        log.info("   ChatModel implementation class: {}", chatModel.getClass().getName());
        log.info("=======================================================================");
 
        ChatClient.Builder builder = ChatClient.builder(chatModel);
 
        // Áp dụng model & maxTokens an toàn khi ở profile cloud để không vọt hạn ngạch hoặc gửi model null
        if ("cloud".equalsIgnoreCase(activeProfile)) {
            log.info("[SPRING AI CONFIG] Áp dụng defaultOptions: model={}, maxTokens=2000, temperature=0.3 cho Profile Cloud", cloudModel);
            builder.defaultOptions(OpenAiChatOptions.builder()
                    .model(cloudModel)
                    .maxTokens(2000)
                    .temperature(0.3)
                    .build());
        }
 
        return builder.build();
    }
}
