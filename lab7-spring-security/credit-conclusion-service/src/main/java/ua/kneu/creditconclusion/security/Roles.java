package ua.kneu.creditconclusion.security;

import java.util.List;
import java.util.Map;

/** Назви ролей. Префікс ROLE_ потрібен для hasRole()/hasAnyRole() у Spring Security. */
public final class Roles {

    public static final String USER = "ROLE_USER";
    public static final String MANAGER = "ROLE_MANAGER";
    public static final String ADMIN = "ROLE_ADMIN";

    public static final List<String> ALL = List.of(USER, MANAGER, ADMIN);

    /** Підписи для сторінок. */
    public static final Map<String, String> LABELS = Map.of(
            USER, "Кредитний аналітик",
            MANAGER, "Керівник кредитного підрозділу",
            ADMIN, "Адміністратор");

    private Roles() {
    }
}
