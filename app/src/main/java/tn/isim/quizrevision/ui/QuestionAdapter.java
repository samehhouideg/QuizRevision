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
import tn.isim.quizrevision.data.entity.Question;
import tn.isim.quizrevision.databinding.ItemQuestionBinding;

public class QuestionAdapter extends ListAdapter<Question, QuestionAdapter.VH> {

    public interface OnQuestionClickListener {
        void onEdit(Question q);

        void onDelete(Question q);
    }

    private static final DiffUtil.ItemCallback<Question> DIFF = new DiffUtil.ItemCallback<Question>() {
        @Override
        public boolean areItemsTheSame(@NonNull Question a, @NonNull Question b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Question a, @NonNull Question b) {
            return a.bonneReponse == b.bonneReponse
                    && Objects.equals(a.texte, b.texte)
                    && Objects.equals(a.reponse1, b.reponse1)
                    && Objects.equals(a.reponse2, b.reponse2)
                    && Objects.equals(a.reponse3, b.reponse3)
                    && Objects.equals(a.reponse4, b.reponse4);
        }
    };

    private final OnQuestionClickListener listener;

    public QuestionAdapter(OnQuestionClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemQuestionBinding b = ItemQuestionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Question q = getItem(position);
        Context c = holder.itemView.getContext();
        holder.b.tvTexte.setText(q.texte);
        holder.b.tvBonne.setText(c.getString(R.string.bonne_reponse_label, q.reponse(q.bonneReponse)));
    }

    class VH extends RecyclerView.ViewHolder {
        final ItemQuestionBinding b;

        VH(ItemQuestionBinding b) {
            super(b.getRoot());
            this.b = b;
            b.btnEdit.setOnClickListener(v -> {
                Question x = current();
                if (x != null) listener.onEdit(x);
            });
            b.btnDelete.setOnClickListener(v -> {
                Question x = current();
                if (x != null) listener.onDelete(x);
            });
        }

        private Question current() {
            int p = getBindingAdapterPosition();
            return p == RecyclerView.NO_POSITION ? null : getItem(p);
        }
    }
}
