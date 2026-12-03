package tn.isim.quizrevision.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.quizrevision.R;
import tn.isim.quizrevision.data.entity.CategorieStats;
import tn.isim.quizrevision.databinding.ItemCategorieBinding;

public class CategorieAdapter extends ListAdapter<CategorieStats, CategorieAdapter.VH> {

    /** Les clics sont remontés à l'Activity par cette interface. */
    public interface OnCategorieClickListener {
        void onOpen(CategorieStats c);

        void onEdit(CategorieStats c);

        void onDelete(CategorieStats c);
    }

    private static final DiffUtil.ItemCallback<CategorieStats> DIFF = new DiffUtil.ItemCallback<CategorieStats>() {
        @Override
        public boolean areItemsTheSame(@NonNull CategorieStats a, @NonNull CategorieStats b) {
            return a.categorie.id == b.categorie.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull CategorieStats a, @NonNull CategorieStats b) {
            return a.nbQuestions == b.nbQuestions
                    && a.categorie.meilleurScore == b.categorie.meilleurScore
                    && Objects.equals(a.categorie.nom, b.categorie.nom);
        }
    };

    private final OnCategorieClickListener listener;

    public CategorieAdapter(OnCategorieClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategorieBinding b = ItemCategorieBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        CategorieStats s = getItem(position);
        Context c = holder.itemView.getContext();
        holder.b.tvNom.setText(s.categorie.nom);
        String best = s.categorie.meilleurScore < 0
                ? c.getString(R.string.jamais_joue)
                : c.getString(R.string.meilleur_score, s.categorie.meilleurScore);
        holder.b.tvInfo.setText(c.getString(R.string.info_categorie, s.nbQuestions, best));
    }

    class VH extends RecyclerView.ViewHolder {
        final ItemCategorieBinding b;

        VH(ItemCategorieBinding b) {
            super(b.getRoot());
            this.b = b;
            // La position est lue AU MOMENT du clic
            b.getRoot().setOnClickListener(v -> {
                CategorieStats x = current();
                if (x != null) listener.onOpen(x);
            });
            b.btnEdit.setOnClickListener(v -> {
                CategorieStats x = current();
                if (x != null) listener.onEdit(x);
            });
            b.btnDelete.setOnClickListener(v -> {
                CategorieStats x = current();
                if (x != null) listener.onDelete(x);
            });
        }

        private CategorieStats current() {
            int p = getBindingAdapterPosition();
            return p == RecyclerView.NO_POSITION ? null : getItem(p);
        }
    }
}
