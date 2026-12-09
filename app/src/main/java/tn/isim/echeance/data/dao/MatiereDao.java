package tn.isim.echeance.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.echeance.data.entity.Matiere;

@Dao
public interface MatiereDao {

    @Insert
    long insert(Matiere matiere);

    @Update
    void update(Matiere matiere);

    /** Requete parametree. Les devoirs lies disparaissent grace a CASCADE. */
    @Query("DELETE FROM matiere WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM matiere ORDER BY nom COLLATE NOCASE ASC")
    LiveData<List<Matiere>> observeAll();

    @Query("SELECT * FROM matiere WHERE id = :id")
    LiveData<Matiere> observeById(long id);
}
