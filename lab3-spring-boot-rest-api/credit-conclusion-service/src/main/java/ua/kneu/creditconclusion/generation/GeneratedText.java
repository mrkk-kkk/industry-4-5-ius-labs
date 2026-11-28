package ua.kneu.creditconclusion.generation;

import ua.kneu.creditconclusion.entity.TextSource;

/** Результат генерації тексту висновку разом з метаданими для журналу. */
public record GeneratedText(
        String text,
        TextSource source,
        String model,
        Integer promptTokens,
        Integer completionTokens
) {
}
