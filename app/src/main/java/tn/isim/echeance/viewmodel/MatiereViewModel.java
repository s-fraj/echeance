package tn.isim.echeance.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.echeance.data.EcheanceRepository;
import tn.isim.echeance.data.entity.Matiere;

/** Intermediaire entre les ecrans "matieres" et le repository. Survit a la rotation. */
public class MatiereViewModel extends AndroidViewModel {

    private final EcheanceRepository repo;
    private final LiveData<List<Matiere>> matieres;

    public MatiereViewModel(@NonNull Application app) {
        super(app);
        repo = new EcheanceRepository(app);
        matieres = repo.getMatieres();
    }

    public LiveData<List<Matiere>> getMatieres() {
        return matieres;
    }

    public LiveData<Matiere> getMatiere(long id) {
        return repo.getMatiere(id);
    }

    public void insert(String nom, String enseignant) {
        repo.insertMatiere(new Matiere(nom, enseignant));
    }

    public void update(long id, String nom, String enseignant) {
        Matiere m = new Matiere(nom, enseignant);
        m.id = id;
        repo.updateMatiere(m);
    }

    public void delete(long id) {
        repo.deleteMatiere(id);
    }
}
