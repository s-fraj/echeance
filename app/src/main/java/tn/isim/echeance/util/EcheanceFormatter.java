package tn.isim.echeance.util;

import android.content.Context;

import androidx.annotation.ColorInt;
import androidx.core.content.ContextCompat;

import tn.isim.echeance.R;

/** Texte et couleur de l'echeance d'un devoir (a partir des jours restants). */
public final class EcheanceFormatter {

    private EcheanceFormatter() {
    }

    /** "Aujourd'hui", "Demain", "Dans N jours" ou "En retard de N jours" (traduits via strings.xml). */
    public static String libelle(Context ctx, long dateLimite) {
        int jours = DateUtils.joursRestants(dateLimite);
        if (jours == 0) {
            return ctx.getString(R.string.due_today);
        }
        if (jours == 1) {
            return ctx.getString(R.string.due_tomorrow);
        }
        if (jours > 1) {
            return ctx.getString(R.string.due_in_days, jours);
        }
        int retard = -jours;
        return ctx.getResources().getQuantityString(R.plurals.due_late, retard, retard);
    }

    /** Rouge si en retard, orange si aujourd'hui ou demain, vert sinon. */
    @ColorInt
    public static int couleur(Context ctx, long dateLimite) {
        int jours = DateUtils.joursRestants(dateLimite);
        int res;
        if (jours < 0) {
            res = R.color.urgence_retard;
        } else if (jours <= 1) {
            res = R.color.urgence_proche;
        } else {
            res = R.color.urgence_ok;
        }
        return ContextCompat.getColor(ctx, res);
    }
}
