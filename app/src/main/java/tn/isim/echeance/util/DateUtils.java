package tn.isim.echeance.util;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

/**
 * Calculs de dates. Volontairement sans java.time (disponible seulement a partir de l'API 26,
 * alors que minSdk = 24) : on utilise Calendar et TimeUnit.
 */
public final class DateUtils {

    private static final long DAY_MS = TimeUnit.DAYS.toMillis(1);

    private DateUtils() {
    }

    /** Ramene un instant a minuit (heure locale) du meme jour. */
    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /**
     * Nombre de jours calendaires entre deux instants (negatif si "to" est avant "from").
     * Les deux dates sont d'abord ramenees a minuit : l'heure ne fausse donc pas le resultat
     * (23h50 -> 00h10 le lendemain = 1 jour). Math.round absorbe un eventuel changement d'heure.
     */
    public static int joursEntre(long from, long to) {
        long diff = startOfDay(to) - startOfDay(from);
        return (int) Math.round(diff / (double) DAY_MS);
    }

    /** Jours restants avant la date limite, par rapport a maintenant. */
    public static int joursRestants(long dateLimite) {
        return joursEntre(System.currentTimeMillis(), dateLimite);
    }

    /** Date au format court de la langue du telephone. */
    public static String formatDate(long millis) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(millis));
    }

    /**
     * Le selecteur de date Material et le calendrier Android (evenement "toute la journee")
     * travaillent en UTC : on convertit minuit local en minuit UTC du meme jour.
     */
    public static long toUtcMidnight(long localMillis) {
        Calendar local = Calendar.getInstance();
        local.setTimeInMillis(localMillis);
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH));
        return utc.getTimeInMillis();
    }

    /** Operation inverse : minuit UTC (selecteur de date) -> minuit local du meme jour. */
    public static long fromUtcMidnight(long utcMillis) {
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setTimeInMillis(utcMillis);
        Calendar local = Calendar.getInstance();
        local.clear();
        local.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH));
        return local.getTimeInMillis();
    }
}
