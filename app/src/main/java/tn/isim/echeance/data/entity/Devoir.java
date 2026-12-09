package tn.isim.echeance.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entite enfant : un devoir rattache a une matiere.
 * La cle etrangere matiereId pointe vers Matiere.id ;
 * onDelete = CASCADE : supprimer une matiere supprime ses devoirs.
 */
@Entity(
        tableName = "devoir",
        foreignKeys = @ForeignKey(
                entity = Matiere.class,
                parentColumns = "id",
                childColumns = "matiereId",
                onDelete = ForeignKey.CASCADE),
        indices = @Index("matiereId"))
public class Devoir {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long matiereId;

    @NonNull
    public String titre;

    public String description;

    /** Date limite en millisecondes, ramenee a minuit (heure locale). */
    public long dateLimite;

    /** Duree estimee en heures (1 a 100). */
    public int dureeEstimee;

    public boolean termine;

    public Devoir(long matiereId, @NonNull String titre, String description,
                  long dateLimite, int dureeEstimee, boolean termine) {
        this.matiereId = matiereId;
        this.titre = titre;
        this.description = description;
        this.dateLimite = dateLimite;
        this.dureeEstimee = dureeEstimee;
        this.termine = termine;
    }
}
