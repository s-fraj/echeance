package tn.isim.echeance.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Calendar;

/** Jeu de test du calcul des jours restants (sprint 2). */
public class DateUtilsTest {

    private static long date(int annee, int mois, int jour, int heure, int minute) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(annee, mois, jour, heure, minute, 0);
        return c.getTimeInMillis();
    }

    @Test
    public void memeJour_donneZero() {
        assertEquals(0, DateUtils.joursEntre(date(2026, Calendar.DECEMBER, 9, 8, 0),
                date(2026, Calendar.DECEMBER, 9, 23, 59)));
    }

    @Test
    public void lendemain_donneUn_memeSiMoinsDe24Heures() {
        // 23h50 -> 00h10 le lendemain : 20 minutes seulement, mais bien "demain".
        assertEquals(1, DateUtils.joursEntre(date(2026, Calendar.DECEMBER, 9, 23, 50),
                date(2026, Calendar.DECEMBER, 10, 0, 10)));
    }

    @Test
    public void troisJours() {
        assertEquals(3, DateUtils.joursEntre(date(2026, Calendar.DECEMBER, 9, 15, 0),
                date(2026, Calendar.DECEMBER, 12, 1, 0)));
    }

    @Test
    public void retardDeDeuxJours_donneMoinsDeux() {
        assertEquals(-2, DateUtils.joursEntre(date(2026, Calendar.DECEMBER, 9, 10, 0),
                date(2026, Calendar.DECEMBER, 7, 22, 0)));
    }

    @Test
    public void changementDeMois() {
        assertEquals(2, DateUtils.joursEntre(date(2026, Calendar.DECEMBER, 30, 12, 0),
                date(2027, Calendar.JANUARY, 1, 12, 0)));
    }

    @Test
    public void conversionUtcAllerRetour_conserveLeJour() {
        long minuitLocal = date(2026, Calendar.DECEMBER, 9, 0, 0);
        assertEquals(minuitLocal, DateUtils.fromUtcMidnight(DateUtils.toUtcMidnight(minuitLocal)));
    }
}
