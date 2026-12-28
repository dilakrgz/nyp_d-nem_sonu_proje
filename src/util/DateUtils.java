package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

//Tarih biçimlendirme, ayrıştırma ve hesaplama işlemlerini toplayan yardımcı sınıf

public final class DateUtils {

    //Ekranda gösterilen tarih biçimi (gün.ay.yıl)
    public static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    //Log kayıtlarında kullanılan tarih-saat biçimi
    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private DateUtils() {
    }


    public static LocalDate today() {
        return LocalDate.now();
    }


    //Tarihi "gg.aa.yyyy" biçiminde metne çevirir
    public static String format(LocalDate date) {
        return date == null ? "-" : date.format(DISPLAY_FORMAT);
    }


    public static String nowAsText() {
        return LocalDateTime.now().format(DATE_TIME_FORMAT);
    }

    /**
     * @throws DateTimeParseException metin geçerli bir tarih değilse
     */
    public static LocalDate parse(String text) throws DateTimeParseException {
        return LocalDate.parse(text.trim(), DISPLAY_FORMAT);
    }

    public static LocalDate addDays(LocalDate date, long days) {
        return date.plusDays(days);
    }


     //İki tarih arasındaki gün farkını hesaplar
    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }


     //Son teslim tarihi bugünden önceyse gecikme vardır(isBefore)

    public static boolean isOverdue(LocalDate dueDate) {
        return dueDate.isBefore(today());
    }
}
