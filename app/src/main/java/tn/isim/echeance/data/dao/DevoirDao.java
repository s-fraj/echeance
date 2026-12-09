package tn.isim.echeance.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.echeance.data.entity.Devoir;
import tn.isim.echeance.data.entity.DevoirAvecMatiere;

@Dao
public interface DevoirDao {

    @Insert
    long insert(Devoir devoir);

    @Update
    void update(Devoir devoir);

    @Query("DELETE FROM devoir WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM devoir WHERE id = :id")
    LiveData<Devoir> observeById(long id);

    /**
     * Requete parametree : devoirs d'une matiere.
     * Les devoirs non termines d'abord (termine = 0), du plus proche au plus lointain.
     */
    @Query("SELECT d.*, m.nom AS matiereNom FROM devoir d "
            + "INNER JOIN matiere m ON m.id = d.matiereId "
            + "WHERE d.matiereId = :matiereId "
            + "ORDER BY d.termine ASC, d.dateLimite ASC, d.titre COLLATE NOCASE ASC")
    LiveData<List<DevoirAvecMatiere>> observeByMatiere(long matiereId);

    /** Tous les devoirs, tries par urgence (ecran Urgences). */
    @Query("SELECT d.*, m.nom AS matiereNom FROM devoir d "
            + "INNER JOIN matiere m ON m.id = d.matiereId "
            + "ORDER BY d.termine ASC, d.dateLimite ASC, d.titre COLLATE NOCASE ASC")
    LiveData<List<DevoirAvecMatiere>> observeAll();

    /** Calcul metier : total d'heures des devoirs non termines (0 si aucun). */
    @Query("SELECT COALESCE(SUM(dureeEstimee), 0) FROM devoir WHERE termine = 0")
    LiveData<Integer> observeChargeRestante();
}
