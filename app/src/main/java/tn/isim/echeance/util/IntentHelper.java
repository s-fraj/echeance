package tn.isim.echeance.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.provider.CalendarContract;
import android.widget.Toast;

import tn.isim.echeance.R;

/**
 * Les deux Intents implicites de l'application.
 * Chacun est protege par try/catch ActivityNotFoundException : si aucune application
 * ne peut traiter l'Intent, on affiche un message au lieu de planter.
 */
public final class IntentHelper {

    private IntentHelper() {
    }

    /** Intent implicite n 1 : ajoute la date limite au calendrier (evenement toute la journee). */
    public static void addToCalendar(Context ctx, String titre, String description, long dateLimite) {
        long debut = DateUtils.toUtcMidnight(dateLimite);
        Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, debut)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, debut + 24L * 60 * 60 * 1000)
                .putExtra(CalendarContract.Events.TITLE, titre)
                .putExtra(CalendarContract.Events.DESCRIPTION, description);
        try {
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.msg_no_calendar, Toast.LENGTH_LONG).show();
        }
    }

    /** Intent implicite n 2 : partage un texte via le selecteur d'applications. */
    public static void share(Context ctx, String texte) {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, texte);
        try {
            ctx.startActivity(Intent.createChooser(send, ctx.getString(R.string.share_chooser)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.msg_no_share, Toast.LENGTH_LONG).show();
        }
    }
}
