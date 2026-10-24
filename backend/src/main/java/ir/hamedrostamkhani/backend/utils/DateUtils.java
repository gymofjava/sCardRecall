package ir.hamedrostamkhani.backend.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtils {
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy/MM/dd - HH:mm");

        return dateTime.format(formatter);
    }
}
