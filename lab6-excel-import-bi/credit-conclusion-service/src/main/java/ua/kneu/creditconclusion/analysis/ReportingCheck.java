package ua.kneu.creditconclusion.analysis;

/**
 * Результат перевірки подання річної звітності.
 *
 * @param missing      true, якщо обов'язкову річну звітність не подано
 * @param overdueDays  кількість днів після строку подання (null, якщо ознаки немає)
 * @param requiredYear рік, за який звітність мала бути подана (null для нерезидентів)
 */
public record ReportingCheck(boolean missing, Integer overdueDays, Integer requiredYear) {
}
