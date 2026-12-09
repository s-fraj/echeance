package tn.isim.echeance;

import android.app.Application;

import tn.isim.echeance.util.PrefsManager;

/** Classe Application : applique le theme memorise avant l'affichage du premier ecran. */
public class EcheanceApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        new PrefsManager(this).applyTheme();
    }
}
