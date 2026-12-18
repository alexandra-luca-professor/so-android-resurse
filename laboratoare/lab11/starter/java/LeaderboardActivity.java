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

// Laboratorul 11: ecranul cu clasamentul online.
// Are aceleasi stari ca istoricul de la Laboratorul 7: incarcare, lista,
// lista goala si eroare cu reincercare. Diferenta: datele vin din Firestore.
public class LeaderboardActivity extends AppCompatActivity {
    private static final String TAG = "Lab11";

    private final OnlineScores onlineScores = new OnlineScores();

    private LeaderboardAdapter adapter;
    private RecyclerView list;
    private TextView textStatus;
    private Button buttonReload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, getClass().getSimpleName() + " onCreate");

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_leaderboard);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.leaderboardRoot),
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

        list = findViewById(R.id.listLeaderboard);
        textStatus = findViewById(R.id.textLeaderboardStatus);
        buttonReload = findViewById(R.id.buttonLeaderboardReload);

        adapter = new LeaderboardAdapter(this);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        buttonReload.setOnClickListener(v -> loadLeaderboard());

        Button buttonBack = findViewById(R.id.buttonLeaderboardBack);

        buttonBack.setOnClickListener(view -> {
            Log.d(TAG, "Inchidem LeaderboardActivity");

            finish();
        });

        // Citim o data, la deschiderea ecranului. Apoi doar la Reincarca.
        loadLeaderboard();
    }

    private void loadLeaderboard() {
        showLoading();

        onlineScores.loadTop(new OnlineScores.Callback<List<OnlineScore>>() {
            @Override
            public void onSuccess(List<OnlineScore> scores) {
                showScores(scores);
            }

            @Override
            public void onError(Exception e) {
                showError();
            }
        });
    }

    // Raspunsul poate veni dupa ce ecranul a fost inchis.
    private boolean screenGone() {
        return isFinishing() || isDestroyed();
    }

    private void showLoading() {
        textStatus.setText(R.string.leaderboard_loading);
        textStatus.setVisibility(View.VISIBLE);
        buttonReload.setEnabled(false);
        list.setVisibility(View.GONE);
    }

    // Succes: lista sau mesajul pentru clasament gol.
    private void showScores(List<OnlineScore> scores) {
        if (screenGone()) {
            return;
        }

        adapter.setItems(scores, onlineScores.getUid());

        boolean empty = scores.isEmpty();
        list.setVisibility(empty ? View.GONE : View.VISIBLE);
        textStatus.setVisibility(empty ? View.VISIBLE : View.GONE);
        textStatus.setText(R.string.leaderboard_empty);
        buttonReload.setEnabled(true);
    }

    // Eroare: alt mesaj decat la lista goala. Jocul merge in continuare.
    private void showError() {
        if (screenGone()) {
            return;
        }

        list.setVisibility(View.GONE);
        textStatus.setText(R.string.leaderboard_error);
        textStatus.setVisibility(View.VISIBLE);
        buttonReload.setEnabled(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, getClass().getSimpleName() + " onDestroy");
    }
}
