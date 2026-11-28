package ua.kneu.creditconclusion.dto;

import java.time.LocalDateTime;
import java.util.Set;

/** Користувач для сторінки адміністратора (без хешу пароля). */
public record UserView(Long id, String username, boolean enabled, LocalDateTime createdAt, Set<String> roles) {
}
