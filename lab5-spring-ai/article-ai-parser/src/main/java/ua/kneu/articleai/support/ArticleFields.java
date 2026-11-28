package ua.kneu.articleai.support;

import ua.kneu.articleai.model.SaveArticleToEntity;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Українські підписи полів і перетворення Record у список рядків для таблиці на сторінці. */
public final class ArticleFields {

    public record FieldView(String key, String label, String value) {
    }

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("title_of_the_article", "Назва статті"),
            Map.entry("title_in_english", "Назва англійською"),
            Map.entry("author_set", "Автори"),
            Map.entry("first_author", "Перший автор"),
            Map.entry("authors_count", "Кількість авторів"),
            Map.entry("publication_type", "Тип публікації"),
            Map.entry("language", "Мова"),
            Map.entry("name_journal", "Назва журналу (видання)"),
            Map.entry("year_of_publication", "Рік видання"),
            Map.entry("volume", "Том"),
            Map.entry("issue_number", "Випуск / номер"),
            Map.entry("publisher", "Видавець"),
            Map.entry("city_of_publication", "Місто видання"),
            Map.entry("country_of_publication", "Країна видання"),
            Map.entry("page_first", "Перша сторінка"),
            Map.entry("page_last", "Остання сторінка"),
            Map.entry("total_volume_of_printed_sheets", "Обсяг (сторінок)"),
            Map.entry("doi", "DOI"),
            Map.entry("issn", "ISSN"),
            Map.entry("isbn", "ISBN"),
            Map.entry("udc", "УДК"),
            Map.entry("url", "URL"),
            Map.entry("published_in_ukraine", "Видано в Україні"),
            Map.entry("published_abroad", "Видано за кордоном"),
            Map.entry("specialized", "Категорія фахового видання"),
            Map.entry("scopus", "Scopus"),
            Map.entry("web_of_science", "Web of Science"),
            Map.entry("peer_reviewed", "Рецензоване видання"),
            Map.entry("conference_name", "Назва конференції"),
            Map.entry("conference_date", "Дата конференції"),
            Map.entry("keywords", "Ключові слова"),
            Map.entry("bibliographic_description", "Бібліографічний опис"),
            Map.entry("notes", "Примітки")
    );

    private ArticleFields() {
    }

    /** Порядок полів відповідає порядку компонентів Record. */
    public static List<FieldView> toViews(SaveArticleToEntity article) {
        List<FieldView> views = new ArrayList<>();
        for (RecordComponent c : SaveArticleToEntity.class.getRecordComponents()) {
            try {
                Object value = c.getAccessor().invoke(article);
                views.add(new FieldView(c.getName(), LABELS.getOrDefault(c.getName(), c.getName()), String.valueOf(value)));
            } catch (ReflectiveOperationException e) {
                views.add(new FieldView(c.getName(), LABELS.getOrDefault(c.getName(), c.getName()), ""));
            }
        }
        return views;
    }

    public static int fieldCount() {
        return SaveArticleToEntity.class.getRecordComponents().length;
    }
}
