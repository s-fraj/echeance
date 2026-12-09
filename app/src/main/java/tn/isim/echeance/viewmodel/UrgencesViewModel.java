package tn.isim.echeance.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import tn.isim.echeance.data.EcheanceRepository;
import tn.isim.echeance.data.entity.DevoirAvecMatiere;
import tn.isim.echeance.util.PrefsManager;

/**
 * ViewModel de l'ecran Urgences : combine la liste de tous les devoirs, le texte de recherche
 * et le mode de tri. La liste "visibles" est recalculee des que l'un des trois change.
 */
public class UrgencesViewModel extends AndroidViewModel {

    private final LiveData<List<DevoirAvecMatiere>> tous;
    private final LiveData<Integer> charge;
    private final MutableLiveData<String> recherche = new MutableLiveData<>("");
    private final MutableLiveData<String> tri = new MutableLiveData<>(PrefsManager.SORT_URGENCE);
    private final MediatorLiveData<List<DevoirAvecMatiere>> visibles = new MediatorLiveData<>();

    public UrgencesViewModel(@NonNull Application app) {
        super(app);
        EcheanceRepository repo = new EcheanceRepository(app);
        tous = repo.getTousLesDevoirs();
        charge = repo.getChargeRestante();
        visibles.addSource(tous, liste -> recalculer());
        visibles.addSource(recherche, texte -> recalculer());
        visibles.addSource(tri, mode -> recalculer());
    }

    public LiveData<List<DevoirAvecMatiere>> getDevoirs() {
        return visibles;
    }

    /** Heures de travail restantes (devoirs non termines). */
    public LiveData<Integer> getCharge() {
        return charge;
    }

    public void setRecherche(String texte) {
        if (!texte.equals(recherche.getValue())) {
            recherche.setValue(texte);
        }
    }

    public void setTri(String mode) {
        if (!mode.equals(tri.getValue())) {
            tri.setValue(mode);
        }
    }

    private void recalculer() {
        List<DevoirAvecMatiere> source = tous.getValue();
        if (source == null) {
            return;
        }
        String saisie = recherche.getValue();
        String q = saisie == null ? "" : saisie.trim().toLowerCase(Locale.ROOT);

        // 1) Filtre par titre
        List<DevoirAvecMatiere> resultat = new ArrayList<>();
        for (DevoirAvecMatiere d : source) {
            if (q.isEmpty() || d.titre.toLowerCase(Locale.ROOT).contains(q)) {
                resultat.add(d);
            }
        }
        // 2) Tri : la requete SQL donne deja l'ordre "urgence" ; on ne retrie que par titre.
        if (PrefsManager.SORT_TITRE.equals(tri.getValue())) {
            Collections.sort(resultat, (a, b) -> {
                if (a.termine != b.termine) {
                    return a.termine ? 1 : -1;
                }
                return a.titre.compareToIgnoreCase(b.titre);
            });
        }
        visibles.setValue(resultat);
    }
}
