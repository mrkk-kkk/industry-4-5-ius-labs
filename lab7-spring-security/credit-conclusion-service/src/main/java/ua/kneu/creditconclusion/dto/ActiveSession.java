package ua.kneu.creditconclusion.dto;

import java.util.Date;

/** Активна сесія з SessionRegistry. */
public record ActiveSession(String username, String sessionId, Date lastRequest, boolean current) {

    /** Скорочений ідентифікатор для таблиці. */
    public String shortId() {
        return sessionId.length() > 8 ? sessionId.substring(0, 8) + "…" : sessionId;
    }
}
