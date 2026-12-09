package tn.isim.echeance.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import tn.isim.echeance.data.EcheanceRepository;
import tn.isim.echeance.data.entity.Devoir;
import tn.isim.echeance.data.entity.DevoirAvecMatiere;
import tn.isim.echeance.data.entity.Matiere;

/** ViewModel des ecrans "liste des devoirs d'une matiere" et "formulaire devoir". */
public class DevoirViewModel extends AndroidViewModel {

    private final EcheanceRepository repo;
    private final MutableLiveData<Long> matiereId = new MutableLiveData<>();
    private final LiveData<List<DevoirAvecMatiere>> devoirs;

    public DevoirViewModel(@NonNull Application app) {
        super(app);
        repo = new EcheanceRepository(app);
        // Quand matiereId change, on relance la requete parametree du DAO.
        devoirs = Transformations.switchMap(matiereId, id -> repo.getDevoirsByMatiere(id));
    }

    public void setMatiereId(long id) {
        Long courant = matiereId.getValue();
        if (courant == null || courant != id) {
            matiereId.setValue(id);
        }
    }

    public LiveData<List<DevoirAvecMatiere>> getDevoirs() {
        return devoirs;
    }

    public LiveData<Matiere> getMatiere(long id) {
        return repo.getMatiere(id);
    }

    public LiveData<Devoir> getDevoir(long id) {
        return repo.getDevoir(id);
    }

    public void insert(Devoir devoir) {
        repo.insertDevoir(devoir);
    }

    public void update(Devoir devoir) {
        repo.updateDevoir(devoir);
    }

    public void delete(long id) {
        repo.deleteDevoir(id);
    }
}
