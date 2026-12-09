package tn.isim.echeance.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import tn.isim.echeance.databinding.ActivitySplashBinding;

/** Ecran de demarrage : logo pendant 1,5 s, puis ouverture de l'accueil. */
public class SplashActivity extends BaseActivity {

    private static final long DELAI_MS = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable versAccueil = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish(); // le Splash ne doit pas rester dans la pile : "Retour" quitte l'application
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.postDelayed(versAccueil, DELAI_MS);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Evite une double ouverture (rotation) ou un lancement alors que l'application est en arriere-plan.
        handler.removeCallbacks(versAccueil);
    }
}
