package tn.isim.echeance.ui;

import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Comportements communs : fleche "retour" et marges pour les barres systeme
 * (Android 15+ affiche les applications de bord a bord).
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public void setContentView(View view) {
        super.setContentView(view);
        View content = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets clavier = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, clavier.bottom));
            return insets;
        });
    }

    /** Affiche la fleche "retour" dans la barre de titre. */
    protected void enableUp() {
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
        }
    }

    /** On ferme simplement l'ecran : l'ecran precedent reste tel quel (extras conserves). */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
