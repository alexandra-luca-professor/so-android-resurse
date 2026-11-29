package ro.so.android.numeprenume;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Laboratorul 8: lista cu istoricul este acum un Fragment, adica o bucata de
// interfata reutilizabila, cu layout si lifecycle propriu. O putem pune in
// HistoryActivity sau, mai tarziu, in orice alt ecran.
// Codul de citire este cel de la Laboratorul 7, mutat din HistoryActivity.
public class HistoryFragment extends Fragment {
    private static final String TAG = "Lab08";

    private GameResultDao dao;
    private GameResultAdapter adapter;
    private RecyclerView list;
    private TextView textStatus;
    private Button buttonRetry;

    // Fragmentul isi umple singur layout-ul fragment_history.xml.
    public HistoryFragment() {
        super(R.layout.fragment_history);
    }

    // View-ul fragmentului exista: luam elementele si pornim citirea.
    // In Fragment folosim view.findViewById(), nu findViewById() direct.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, getClass().getSimpleName() + " onViewCreated");

        dao = GameDatabase.getInstance(requireContext()).gameResultDao();

        list = view.findViewById(R.id.listHistory);
        textStatus = view.findViewById(R.id.textHistoryStatus);
        buttonRetry = view.findViewById(R.id.buttonHistoryRetry);

        // LayoutManager aranjeaza randurile, Adapterul le umple cu date.
        adapter = new GameResultAdapter(requireContext());
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        buttonRetry.setOnClickListener(v -> loadHistory());

        loadHistory();
    }

    // Citim pe firul de lucru, apoi actualizam ecranul pe firul principal.
    private void loadHistory() {
        showLoading();

        GameDatabase.IO.execute(() -> {
            try {
                List<GameResult> results = dao.getAll();
                Log.d(TAG, "ISTORIC citit: " + results.size() + " partide");
                runOnUi(() -> showResults(results));
            } catch (Exception e) {
                Log.e(TAG, "ISTORIC eroare la citire", e);
                runOnUi(this::showError);
            }
        });
    }

    // Un Fragment nu are runOnUiThread(); il folosim pe al activitatii.
    // Daca fragmentul nu mai este atasat, nu mai avem ce actualiza.
    private void runOnUi(Runnable action) {
        Activity activity = getActivity();
        if (activity != null) {
            activity.runOnUiThread(action);
        }
    }

    // Ecranul poate fi inchis cat timp citim din baza: atunci view-ul nu mai exista.
    private boolean viewGone() {
        return !isAdded() || getView() == null;
    }

    // Incarcare: doar mesajul, fara lista.
    private void showLoading() {
        textStatus.setText(R.string.history_loading);
        textStatus.setVisibility(View.VISIBLE);
        buttonRetry.setVisibility(View.GONE);
        list.setVisibility(View.GONE);
    }

    // Succes: lista cu partide sau mesajul pentru lista goala.
    private void showResults(List<GameResult> results) {
        if (viewGone()) {
            return;
        }

        adapter.setItems(results);

        boolean empty = results.isEmpty();
        list.setVisibility(empty ? View.GONE : View.VISIBLE);
        textStatus.setVisibility(empty ? View.VISIBLE : View.GONE);
        textStatus.setText(R.string.history_empty);
    }

    // Eroare: alt mesaj decat la lista goala, plus buton de reincercare.
    private void showError() {
        if (viewGone()) {
            return;
        }

        list.setVisibility(View.GONE);
        textStatus.setText(R.string.history_error);
        textStatus.setVisibility(View.VISIBLE);
        buttonRetry.setVisibility(View.VISIBLE);
    }

    // View-ul fragmentului este distrus; fragmentul poate ramane in memorie.
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, getClass().getSimpleName() + " onDestroyView");
    }
}
