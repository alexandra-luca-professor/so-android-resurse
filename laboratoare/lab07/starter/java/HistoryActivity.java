package ro.so.android.numeprenume;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Ecranul cu istoricul: citeste partidele din Room si le afiseaza in RecyclerView.
public class HistoryActivity extends AppCompatActivity {
    private static final String TAG = "Lab07";

    private GameResultDao dao;
    private GameResultAdapter adapter;
    private RecyclerView list;
    private TextView textStatus;
    private Button buttonRetry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, getClass().getSimpleName() + " onCreate");

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_history);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.historyRoot),
                (view, windowInsets) -> {
                    Insets insets = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );
                    view.setPadding(
                            insets.left, insets.top,
                            insets.right, insets.bottom
                    );
                    return windowInsets;
                }
        );

        GameDatabase db = GameDatabase.getInstance(this);
        dao = db.gameResultDao();

        list = findViewById(R.id.listHistory);
        textStatus = findViewById(R.id.textHistoryStatus);
        buttonRetry = findViewById(R.id.buttonHistoryRetry);

        // LayoutManager aranjeaza randurile, Adapterul le umple cu date.
        adapter = new GameResultAdapter(this);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        buttonRetry.setOnClickListener(v -> loadHistory());

        Button buttonBack = findViewById(R.id.buttonHistoryBack);

        buttonBack.setOnClickListener(view -> {
            Log.d(TAG, "Inchidem HistoryActivity");

            finish();
        });

        loadHistory();
    }

    // Citim pe firul de lucru, apoi actualizam ecranul pe firul principal.
    private void loadHistory() {
        showLoading();

        GameDatabase.IO.execute(() -> {
            try {
                List<GameResult> results = dao.getAll();
                Log.d(TAG, "ISTORIC citit: " + results.size() + " partide");
                runOnUiThread(() -> showResults(results));
            } catch (Exception e) {
                Log.e(TAG, "ISTORIC eroare la citire", e);
                runOnUiThread(this::showError);
            }
        });
    }

    // Incarcare: doar mesajul, fara lista.
    private void showLoading() {
        textStatus.setText(R.string.history_loading);
        textStatus.setVisibility(View.VISIBLE);
        buttonRetry.setVisibility(View.GONE);
        list.setVisibility(View.GONE);
    }

    // Succes: lista cu partide sau mesajul pentru lista goala.
    // "Gol" se decide doar dupa o citire reusita.
    private void showResults(List<GameResult> results) {
        if (isFinishing() || isDestroyed()) {
            return; // ecranul a fost inchis intre timp
        }

        adapter.setItems(results);

        boolean empty = results.isEmpty();
        list.setVisibility(empty ? View.GONE : View.VISIBLE);
        textStatus.setVisibility(empty ? View.VISIBLE : View.GONE);
        textStatus.setText(R.string.history_empty);
    }

    // Eroare: alt mesaj decat la lista goala, plus buton de reincercare.
    private void showError() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        list.setVisibility(View.GONE);
        textStatus.setText(R.string.history_error);
        textStatus.setVisibility(View.VISIBLE);
        buttonRetry.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, getClass().getSimpleName() + " onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, getClass().getSimpleName() + " onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, getClass().getSimpleName() + " onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, getClass().getSimpleName() + " onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, getClass().getSimpleName() + " onRestart");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, getClass().getSimpleName() + " onDestroy");
    }
}
