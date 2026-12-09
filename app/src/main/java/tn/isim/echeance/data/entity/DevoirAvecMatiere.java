package tn.isim.echeance.data.entity;

import java.util.Objects;

/**
 * Resultat d'une jointure Devoir + nom de la matiere (pas une table).
 * Utilise par les listes pour afficher le devoir et sa matiere sans second acces a la base.
 */
public class DevoirAvecMatiere {

    public long id;
    public long matiereId;
    public String titre;
    public String description;
    public long dateLimite;
    public int dureeEstimee;
    public boolean termine;
    public String matiereNom;

    // Utilise par DiffUtil.areContentsTheSame : compare tous les champs affiches.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DevoirAvecMatiere)) return false;
        DevoirAvecMatiere d = (DevoirAvecMatiere) o;
        return id == d.id && matiereId == d.matiereId && dateLimite == d.dateLimite
                && dureeEstimee == d.dureeEstimee && termine == d.termine
                && Objects.equals(titre, d.titre)
                && Objects.equals(description, d.description)
                && Objects.equals(matiereNom, d.matiereNom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, matiereId, titre, description, dateLimite,
                dureeEstimee, termine, matiereNom);
    }
}
