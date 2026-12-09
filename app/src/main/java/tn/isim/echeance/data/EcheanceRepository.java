package tn.isim.echeance.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.echeance.data.dao.DevoirDao;
import tn.isim.echeance.data.dao.MatiereDao;
import tn.isim.echeance.data.database.AppDatabase;
import tn.isim.echeance.data.entity.Devoir;
import tn.isim.echeance.data.entity.DevoirAvecMatiere;
import tn.isim.echeance.data.entity.Matiere;

/**
 * Point d'entree unique vers les donnees.
 * Les lectures retournent des LiveData (Room les execute hors du thread principal).
 * Les ecritures passent par un ExecutorService : jamais sur le thread principal.
 */
public class EcheanceRepository {

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private final MatiereDao matiereDao;
    private final DevoirDao devoirDao;

    public EcheanceRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        matiereDao = db.matiereDao();
        devoirDao = db.devoirDao();
    }

    // ---------- Matieres ----------

    public LiveData<List<Matiere>> getMatieres() {
        return matiereDao.observeAll();
    }

    public LiveData<Matiere> getMatiere(long id) {
        return matiereDao.observeById(id);
    }

    public void insertMatiere(Matiere matiere) {
        IO.execute(() -> matiereDao.insert(matiere));
    }

    public void updateMatiere(Matiere matiere) {
        IO.execute(() -> matiereDao.update(matiere));
    }

    public void deleteMatiere(long id) {
        IO.execute(() -> matiereDao.deleteById(id));
    }

    // ---------- Devoirs ----------

    public LiveData<List<DevoirAvecMatiere>> getDevoirsByMatiere(long matiereId) {
        return devoirDao.observeByMatiere(matiereId);
    }

    public LiveData<List<DevoirAvecMatiere>> getTousLesDevoirs() {
        return devoirDao.observeAll();
    }

    public LiveData<Devoir> getDevoir(long id) {
        return devoirDao.observeById(id);
    }

    public LiveData<Integer> getChargeRestante() {
        return devoirDao.observeChargeRestante();
    }

    public void insertDevoir(Devoir devoir) {
        IO.execute(() -> devoirDao.insert(devoir));
    }

    public void updateDevoir(Devoir devoir) {
        IO.execute(() -> devoirDao.update(devoir));
    }

    public void deleteDevoir(long id) {
        IO.execute(() -> devoirDao.deleteById(id));
    }
}
