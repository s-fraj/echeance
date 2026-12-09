package tn.isim.echeance.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.echeance.R;
import tn.isim.echeance.data.entity.Matiere;
import tn.isim.echeance.databinding.ItemMatiereBinding;

/** Liste des matieres. ListAdapter + DiffUtil : seules les lignes modifiees sont redessinees. */
public class MatiereAdapter extends ListAdapter<Matiere, MatiereAdapter.ViewHolder> {

    /** Interface de rappel : l'adapter remonte le clic a l'ecran, qui decide quoi faire. */
    public interface OnMatiereClickListener {
        void onMatiereClick(Matiere matiere);
    }

    private static final DiffUtil.ItemCallback<Matiere> DIFF = new DiffUtil.ItemCallback<Matiere>() {
        @Override
        public boolean areItemsTheSame(@NonNull Matiere a, @NonNull Matiere b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Matiere a, @NonNull Matiere b) {
            return a.nom.equals(b.nom) && Objects.equals(a.enseignant, b.enseignant);
        }
    };

    private final OnMatiereClickListener listener;

    public MatiereAdapter(OnMatiereClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMatiereBinding binding = ItemMatiereBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemMatiereBinding binding;

        ViewHolder(ItemMatiereBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Matiere matiere, OnMatiereClickListener listener) {
            binding.tvNom.setText(matiere.nom);
            if (matiere.enseignant == null || matiere.enseignant.isEmpty()) {
                binding.tvEnseignant.setText(R.string.matiere_no_teacher);
            } else {
                binding.tvEnseignant.setText(matiere.enseignant);
            }
            binding.getRoot().setOnClickListener(v -> listener.onMatiereClick(matiere));
        }
    }
}
