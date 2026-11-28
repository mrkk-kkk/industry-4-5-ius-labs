package ua.kneu.creditconclusion.generation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ua.kneu.creditconclusion.analysis.ConclusionFacts;
import ua.kneu.creditconclusion.entity.TextSource;
import ua.kneu.creditconclusion.generation.OpenAiDtos.ChatMessage;
import ua.kneu.creditconclusion.generation.OpenAiDtos.ChatRequest;
import ua.kneu.creditconclusion.generation.OpenAiDtos.ChatResponse;

import java.time.Duration;
import java.util.List;

/**
 * Генерація тексту через будь-який OpenAI-compatible endpoint (Ollama, LM Studio, vLLM, LiteLLM).
 * Бін створюється лише при app.llm.enabled=true.
 */
@Component
@ConditionalOnProperty(name = "app.llm.enabled", havingValue = "true")
public class LlmConclusionGenerator implements ConclusionTextGenerator {

    private final RestClient client;
    private final String model;
    private final double temperature;

    public LlmConclusionGenerator(@Value("${app.llm.base-url}") String baseUrl,
                                  @Value("${app.llm.api-key:}") String apiKey,
                                  @Value("${app.llm.model}") String model,
                                  @Value("${app.llm.temperature:0.2}") double temperature,
                                  @Value("${app.llm.timeout-seconds:180}") int timeoutSeconds) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        RestClient.Builder builder = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory);
        if (apiKey != null && !apiKey.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
        }
        this.client = builder.build();
        this.model = model;
        this.temperature = temperature;
    }

    @Override
    public GeneratedText generate(ConclusionFacts facts) {
        ChatRequest request = new ChatRequest(model, List.of(
                new ChatMessage("system", PromptBuilder.SYSTEM),
                new ChatMessage("user", PromptBuilder.user(facts))
        ), temperature, false);

        ChatResponse response = client.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ChatResponse.class);

        if (response == null || response.choices() == null || response.choices().isEmpty()
                || response.choices().get(0).message() == null
                || response.choices().get(0).message().content() == null
                || response.choices().get(0).message().content().isBlank()) {
            throw new IllegalStateException("LLM повернула порожню відповідь");
        }

        String text = response.choices().get(0).message().content().strip();
        Integer promptTokens = response.usage() != null ? response.usage().promptTokens() : null;
        Integer completionTokens = response.usage() != null ? response.usage().completionTokens() : null;
        String usedModel = response.model() != null ? response.model() : model;
        return new GeneratedText(text, TextSource.LLM, usedModel, promptTokens, completionTokens);
    }
}
