package tn.isim.echeance.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entite parent : une matiere (ex. "Android", "Base de donnees").
 * Une matiere possede plusieurs devoirs (relation 1-N).
 */
@Entity(tableName = "matiere")
public class Matiere {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String nom;

    /** Nom de l'enseignant (facultatif). */
    public String enseignant;

    public Matiere(@NonNull String nom, String enseignant) {
        this.nom = nom;
        this.enseignant = enseignant;
    }
}
