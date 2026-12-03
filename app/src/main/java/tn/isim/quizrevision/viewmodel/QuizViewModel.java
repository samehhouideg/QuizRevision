package tn.isim.quizrevision.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tn.isim.quizrevision.data.dao.QuestionDao;
import tn.isim.quizrevision.data.database.AppDatabase;
import tn.isim.quizrevision.data.entity.Question;

/**
 * Conserve l'état du quiz (question courante, score, réponse choisie).
 * Le ViewModel survit à la rotation : le quiz ne repart pas de zéro.
 */
public class QuizViewModel extends AndroidViewModel {

    private final QuestionDao dao;
    private final MutableLiveData<List<Question>> questions = new MutableLiveData<>();
    private boolean loading = false;

    private int index = 0;
    private int score = 0;
    private int selected = -1;
    private boolean answered = false;

    public QuizViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).questionDao();
    }

    public LiveData<List<Question>> getQuestions() {
        return questions;
    }

    /** Charge (hors thread principal), mélange et limite les questions. max = 0 : toutes. */
    public void load(int categorieId, int max) {
        if (questions.getValue() != null || loading) return;
        loading = true;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Question> list = new ArrayList<>(dao.getByCategorieSync(categorieId));
            Collections.shuffle(list);
            if (max > 0 && list.size() > max) {
                list = new ArrayList<>(list.subList(0, max));
            }
            questions.postValue(list);
        });
    }

    public Question current() {
        return questions.getValue().get(index);
    }

    public int total() {
        List<Question> l = questions.getValue();
        return l == null ? 0 : l.size();
    }

    public int getIndex() {
        return index;
    }

    public int getScore() {
        return score;
    }

    public int getSelected() {
        return selected;
    }

    public void setSelected(int s) {
        selected = s;
    }

    public boolean isAnswered() {
        return answered;
    }

    public boolean isLast() {
        return index >= total() - 1;
    }

    /** Valide la réponse choisie. */
    public boolean validate() {
        answered = true;
        boolean ok = selected == current().bonneReponse;
        if (ok) score++;
        return ok;
    }

    public void next() {
        index++;
        selected = -1;
        answered = false;
    }
}
