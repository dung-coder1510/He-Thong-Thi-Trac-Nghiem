
package config;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public final class ExamTime {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("HH:mm dd/MM/uuuu");
    private static final DateTimeFormatter DATABASE = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSS");

    private ExamTime() {}

    public static LocalDateTime currentMinute() {
        return LocalDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MINUTES);
    }

    public static LocalDateTime fromLocalInput(String value) {
        return LocalDateTime.parse(value).atZone(VIETNAM).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }

    public static String input(LocalDateTime utc) {
        return format(utc, INPUT);
    }

    public static String display(LocalDateTime utc) {
        return format(utc, DISPLAY);
    }

    public static String database(LocalDateTime utc) {
        return utc == null ? null : DATABASE.format(utc);
    }

    private static String format(LocalDateTime utc, DateTimeFormatter formatter) {
        return utc == null ? "" : utc.atOffset(ZoneOffset.UTC).atZoneSameInstant(VIETNAM).format(formatter);
    }
}
