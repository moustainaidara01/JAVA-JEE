package sn.microbank.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Fonctions de formatage de dates exposees aux JSP via functions.tld.
 * JSTL &lt;fmt:formatDate&gt; ne sait formater que java.util.Date : nos entites
 * utilisent java.time.LocalDate/LocalDateTime, d'ou ces fonctions EL dediees.
 */
public final class DateFormatUtil {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private DateFormatUtil() {
    }

    public static String date(LocalDate date) {
        return date == null ? "" : date.format(DATE_FMT);
    }

    public static String datetime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATETIME_FMT);
    }
}
