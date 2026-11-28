package ua.kneu.articleai.model;

import java.time.LocalDateTime;

/**
 * Результат одного звернення до LLM: структурована стаття, сирий JSON від моделі,
 * час генерації та повідомлення про помилку (якщо була).
 */
public record GenerationResult(
        SaveArticleToEntity article,
        String rawResponse,
        String model,
        long durationMs,
        LocalDateTime generatedAt,
        boolean success,
        String error
) {
}
