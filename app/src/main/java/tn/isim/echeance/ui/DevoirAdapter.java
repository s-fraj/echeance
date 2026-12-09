package tn.isim.echeance.ui;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import tn.isim.echeance.R;
import tn.isim.echeance.data.entity.DevoirAvecMatiere;
import tn.isim.echeance.databinding.ItemDevoirBinding;
import tn.isim.echeance.util.DateUtils;
import tn.isim.echeance.util.EcheanceFormatter;

/** Liste des devoirs (par matiere ou tous). Meme adapter pour les deux ecrans. */
public class DevoirAdapter extends ListAdapter<DevoirAvecMatiere, DevoirAdapter.ViewHolder> {

    /** Clic remonte a l'ecran par une interface. */
    public interface OnDevoirClickListener {
        void onDevoirClick(DevoirAvecMatiere devoir);
    }

    private static final DiffUtil.ItemCallback<DevoirAvecMatiere> DIFF =
            new DiffUtil.ItemCallback<DevoirAvecMatiere>() {
                @Override
                public boolean areItemsTheSame(@NonNull DevoirAvecMatiere a, @NonNull DevoirAvecMatiere b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull DevoirAvecMatiere a, @NonNull DevoirAvecMatiere b) {
                    return a.equals(b);
                }
            };

    private final boolean afficherMatiere;
    private final OnDevoirClickListener listener;

    /**
     * @param afficherMatiere vrai sur l'ecran Urgences (devoirs de plusieurs matieres)
     */
    public DevoirAdapter(boolean afficherMatiere, OnDevoirClickListener listener) {
        super(DIFF);
        this.afficherMatiere = afficherMatiere;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDevoirBinding binding = ItemDevoirBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), afficherMatiere, listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemDevoirBinding binding;

        ViewHolder(ItemDevoirBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(DevoirAvecMatiere d, boolean afficherMatiere, OnDevoirClickListener listener) {
            Context ctx = binding.getRoot().getContext();
            String date = DateUtils.formatDate(d.dateLimite);

            binding.tvTitre.setText(d.titre);
            if (afficherMatiere) {
                binding.tvMeta.setText(ctx.getString(R.string.devoir_meta, d.matiereNom, date, d.dureeEstimee));
            } else {
                binding.tvMeta.setText(ctx.getString(R.string.devoir_meta_simple, date, d.dureeEstimee));
            }

            // Le ViewHolder est recycle : on remet toujours le style dans les deux sens.
            int flags = binding.tvTitre.getPaintFlags();
            if (d.termine) {
                binding.tvTitre.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
                binding.tvEcheance.setText(R.string.check_termine);
                binding.tvEcheance.setTextColor(ContextCompat.getColor(ctx, R.color.texte_secondaire));
            } else {
                binding.tvTitre.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
                binding.tvEcheance.setText(EcheanceFormatter.libelle(ctx, d.dateLimite));
                binding.tvEcheance.setTextColor(EcheanceFormatter.couleur(ctx, d.dateLimite));
            }
            binding.getRoot().setOnClickListener(v -> listener.onDevoirClick(d));
        }
    }
}
