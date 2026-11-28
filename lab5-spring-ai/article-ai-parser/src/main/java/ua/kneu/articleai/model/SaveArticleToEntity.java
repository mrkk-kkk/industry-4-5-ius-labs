package ua.kneu.articleai.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Locale;
import java.util.Set;

/**
 * Структуровані бібліографічні дані статті, які повертає LLM.
 * Назви компонентів збігаються з ключами JSON, тому окремі @JsonProperty не потрібні.
 * Компактний конструктор гарантує відсутність null: текстові поля отримують "",
 * числові "0", логічні прапорці нормалізуються до "1" або "0".
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SaveArticleToEntity(
        // --- основні відомості ---
        String title_of_the_article,
        String title_in_english,
        String author_set,
        String first_author,
        String authors_count,
        String publication_type,
        String language,
        // --- джерело ---
        String name_journal,
        String year_of_publication,
        String volume,
        String issue_number,
        String publisher,
        String city_of_publication,
        String country_of_publication,
        // --- сторінки ---
        String page_first,
        String page_last,
        String total_volume_of_printed_sheets,
        // --- ідентифікатори ---
        String doi,
        String issn,
        String isbn,
        String udc,
        String url,
        // --- класифікація ---
        String published_in_ukraine,
        String published_abroad,
        String specialized,
        String scopus,
        String web_of_science,
        String peer_reviewed,
        // --- конференція (якщо це тези) ---
        String conference_name,
        String conference_date,
        // --- інше ---
        String keywords,
        String bibliographic_description,
        String notes
) {

    private static final Set<String> TRUE_VALUES = Set.of("1", "true", "так", "yes", "y");

    public SaveArticleToEntity {
        title_of_the_article = text(title_of_the_article);
        title_in_english = text(title_in_english);
        author_set = text(author_set);
        first_author = text(first_author);
        authors_count = number(authors_count);
        publication_type = text(publication_type);
        language = language(language);

        name_journal = text(name_journal);
        year_of_publication = number(year_of_publication);
        volume = text(volume);
        issue_number = text(issue_number);
        publisher = text(publisher);
        city_of_publication = text(city_of_publication);
        country_of_publication = text(country_of_publication);

        page_first = number(page_first);
        page_last = number(page_last);
        total_volume_of_printed_sheets = number(total_volume_of_printed_sheets);

        doi = text(doi);
        issn = text(issn);
        isbn = text(isbn);
        udc = text(udc);
        url = text(url);

        published_in_ukraine = flag(published_in_ukraine);
        published_abroad = flag(published_abroad);
        specialized = text(specialized);
        scopus = flag(scopus);
        web_of_science = flag(web_of_science);
        peer_reviewed = flag(peer_reviewed);

        conference_name = text(conference_name);
        conference_date = text(conference_date);

        keywords = text(keywords);
        bibliographic_description = text(bibliographic_description);
        notes = text(notes);
    }

    /** Порожній об'єкт: повертається, якщо модель не дала коректного JSON. */
    public static SaveArticleToEntity empty() {
        return new SaveArticleToEntity(null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null);
    }

    private static String text(String v) {
        return v == null ? "" : v.trim();
    }

    private static String number(String v) {
        return (v == null || v.isBlank()) ? "0" : v.trim();
    }

    private static String flag(String v) {
        return v != null && TRUE_VALUES.contains(v.trim().toLowerCase(Locale.ROOT)) ? "1" : "0";
    }

    private static String language(String v) {
        if (v == null || v.isBlank()) {
            return "";
        }
        String l = v.trim().toLowerCase(Locale.ROOT);
        return switch (l) {
            case "ukr", "uk", "ua", "українська" -> "ukr";
            case "eng", "en", "english", "англійська" -> "eng";
            default -> "other";
        };
    }
}
