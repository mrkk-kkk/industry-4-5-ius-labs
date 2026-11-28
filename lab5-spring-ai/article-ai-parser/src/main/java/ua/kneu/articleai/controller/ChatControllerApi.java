package ua.kneu.articleai.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import ua.kneu.articleai.model.GenerationResult;
import ua.kneu.articleai.model.SaveArticleToEntity;
import ua.kneu.articleai.support.ArticleFields;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Перетворює неструктурований бібліографічний опис статті на об'єкт SaveArticleToEntity
 * за допомогою LLM (Spring AI, OpenAiChatModel).
 * GET  /               форма для введення тексту
 * POST /generate-all   обробка форми, результат на сторінці (Thymeleaf)
 * POST /api/generate-all  той самий сценарій як REST API (JSON у відповіді)
 */
@Slf4j
@Controller
public class ChatControllerApi {

    /**
     * Шаблон промпту. Єдина змінна {message}; інших фігурних дужок у тексті немає,
     * бо StTemplateRenderer сприйняв би їх як змінні шаблону.
     */
    static final String PROMPT = """
            Ти — сервіс перетворення JSON-даних. Твоє завдання — витягнути бібліографічні дані наукової публікації
            з вхідного тексту.

            Сформуй результат строго у форматі JSON: один JSON-об'єкт без пояснень, без markdown-розмітки
            і без будь-якого тексту до чи після нього.

            Загальні правила:
            1. Усі значення записуй як рядки в подвійних лапках.
            2. Не вигадуй дані, яких немає в тексті. Якщо значення для текстового поля відсутнє, став порожній рядок "".
               Якщо відсутнє значення для числового поля, став "0".
            3. Не додавай ключів, яких немає в переліку нижче.

            Ключі та правила заповнення:
            - title_of_the_article: назва статті без лапок;
            - title_in_english: назва англійською, лише якщо вона є в тексті, інакше "";
            - author_set: усі автори через кому і пробіл так, як вони записані в тексті;
            - first_author: перший автор із author_set;
            - authors_count: кількість авторів;
            - publication_type: "стаття" для журналу, "тези" для матеріалів конференції, "розділ" для монографії або збірника;
            - language: мова назви статті: "ukr" для української, "eng" для англійської, "other" для інших мов;
            - name_journal: назва журналу або збірника без лапок;
            - year_of_publication: рік видання чотирма цифрами;
            - volume: номер тому, лише число;
            - issue_number: номер випуску або номер журналу, лише число;
            - publisher: видавець, якщо вказаний;
            - city_of_publication: місто видання;
            - country_of_publication: країна видання українською мовою, якщо її можна однозначно визначити з міста або тексту;
            - page_first: перша сторінка статті;
            - page_last: остання сторінка статті;
            - total_volume_of_printed_sheets: кількість сторінок статті, обчисли як page_last мінус page_first плюс 1;
              якщо сторінок у тексті немає, "0";
            - doi: DOI без префікса https://doi.org/;
            - issn: ISSN, якщо вказаний;
            - isbn: ISBN, якщо вказаний;
            - udc: УДК, якщо вказаний;
            - url: посилання на статтю, якщо вказане;
            - published_in_ukraine: "1", якщо видання українське або місто видання в Україні, інакше "0";
            - published_abroad: "1", якщо видання іноземне або місто видання за межами України, інакше "0";
            - specialized: завжди "Category A";
            - scopus: "1", лише якщо в тексті прямо сказано про індексацію в Scopus, інакше "0";
            - web_of_science: "1", лише якщо в тексті прямо сказано про індексацію у Web of Science, інакше "0";
            - peer_reviewed: "1", якщо це журнал, інакше "0";
            - conference_name: назва конференції для тез, інакше "";
            - conference_date: дата конференції для тез, інакше "";
            - keywords: ключові слова, якщо вони є в тексті, інакше "";
            - bibliographic_description: бібліографічний опис публікації за ДСТУ 8302:2015, складений лише з наявних даних;
            - notes: інша корисна інформація з тексту, якої немає в попередніх полях, інакше "".

            Вхідний текст:
            {message}
            """;

    private final OpenAiChatModel chatModel;
    private final PromptTemplate promptTemplate = new PromptTemplate(PROMPT);
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final String modelName;

    // OpenAiChatModel впроваджується через конструктор (автоконфігурація Spring AI)
    public ChatControllerApi(OpenAiChatModel chatModel,
                             @Value("${spring.ai.openai.chat.model:gpt-4o-mini}") String modelName) {
        this.chatModel = chatModel;
        this.modelName = modelName;
    }

    // ---------- UI ----------

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("message", "");
        model.addAttribute("fieldCount", ArticleFields.fieldCount());
        return "index";
    }

    @PostMapping("/generate-all")
    public String generateAll(@RequestParam("message") String message, Model model) {
        GenerationResult result = process(message);
        model.addAttribute("message", message);
        model.addAttribute("fieldCount", ArticleFields.fieldCount());
        model.addAttribute("result", result);
        model.addAttribute("fields", ArticleFields.toViews(result.article()));
        model.addAttribute("seconds", String.format("%.2f", result.durationMs() / 1000.0));
        return "index";
    }

    // ---------- REST API (для Postman) ----------

    @PostMapping(path = "/api/generate-all", consumes = MediaType.TEXT_PLAIN_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public GenerationResult generateAllApi(@RequestBody String message) {
        return process(message);
    }

    // ---------- логіка ----------

    private GenerationResult process(String message) {
        LocalDateTime startedAt = LocalDateTime.now();
        long start = System.nanoTime();

        if (message == null || message.isBlank()) {
            return new GenerationResult(SaveArticleToEntity.empty(), "", modelName, 0, startedAt, false,
                    "Введіть текст з бібліографічними даними статті");
        }

        // 1. Формування запиту: вставляємо вхідний текст у шаблон
        Prompt prompt = promptTemplate.create(Map.of("message", message.trim()));

        // 2. Виклик моделі
        String raw;
        try {
            ChatResponse response = chatModel.call(prompt);
            raw = response.getResult().getOutput().getText();
        } catch (RuntimeException e) {
            log.warn("Помилка звернення до LLM: {}", e.getMessage());
            return new GenerationResult(SaveArticleToEntity.empty(), "", modelName, elapsedMs(start), startedAt, false,
                    "Не вдалося отримати відповідь моделі: " + e.getMessage());
        }
        long duration = elapsedMs(start);

        // 3. Очищення та десеріалізація
        String json = cleanJson(raw);
        try {
            SaveArticleToEntity article = jsonMapper.readValue(json, SaveArticleToEntity.class);
            return new GenerationResult(article, raw, modelName, duration, startedAt, true, null);
        } catch (JacksonException e) {
            // У Jackson 3 JacksonException є неперевірюваним наступником IOException-винятків Jackson 2
            log.warn("Модель повернула некоректний JSON: {}", e.getOriginalMessage());
            return new GenerationResult(SaveArticleToEntity.empty(), raw, modelName, duration, startedAt, false,
                    "Модель повернула некоректний JSON, показано порожній об'єкт: " + e.getOriginalMessage());
        }
    }

    /**
     * Прибирає markdown-обгортку ```json ... ``` і будь-який текст поза JSON-об'єктом:
     * залишається фрагмент від першої '{' до останньої '}'.
     */
    static String cleanJson(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.strip()
                .replace("```json", "")
                .replace("```JSON", "")
                .replace("```", "")
                .strip();
        int first = s.indexOf('{');
        int last = s.lastIndexOf('}');
        return (first >= 0 && last > first) ? s.substring(first, last + 1) : s;
    }

    private static long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
