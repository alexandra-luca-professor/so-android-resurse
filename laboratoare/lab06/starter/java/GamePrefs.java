package ro.so.android.numeprenume;

import android.content.Context;
import android.content.SharedPreferences;

// GamePrefs salveaza si citeste recordul si viteza jocului.
// Toate citirile si scrierile din SharedPreferences stau aici, intr-un singur loc.
public class GamePrefs {
    // Numele fisierului si cheile. Le scriem o singura data, ca sa nu gresim o litera.
    private static final String FILE_NAME = "snake";
    private static final String KEY_BEST_SCORE = "best_score";
    private static final String KEY_INTERVAL_MS = "interval_ms";

    // Cele doua viteze ale jocului, in milisecunde intre doi pasi.
    public static final int INTERVAL_SLOW_MS = 300;
    public static final int INTERVAL_FAST_MS = 150;

    // Viteza de la prima rulare, cand nu am salvat inca nimic: Lent.
    private static final int DEFAULT_INTERVAL_MS = INTERVAL_SLOW_MS;

    private final SharedPreferences prefs;

    public GamePrefs(Context context) {
        // Deschide fisierul "snake". Daca nu exista, Android il creeaza.
        prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    // true daca am salvat vreodata un record, false la prima rulare.
    public boolean hasBestScore() {
        return prefs.contains(KEY_BEST_SCORE);
    }

    // Citeste recordul. Daca nu exista inca, primim 0.
    public int getBestScore() {
        return prefs.getInt(KEY_BEST_SCORE, 0);
    }

    // Salveaza recordul. apply() scrie pe disc fara sa blocheze jocul.
    public void saveBestScore(int score) {
        prefs.edit().putInt(KEY_BEST_SCORE, score).apply();
    }

    // Citeste viteza salvata. Acceptam doar Lent sau Rapid; altfel revenim la Lent.
    public int getIntervalMs() {
        int saved = prefs.getInt(KEY_INTERVAL_MS, DEFAULT_INTERVAL_MS);

        if (saved != INTERVAL_SLOW_MS && saved != INTERVAL_FAST_MS) {
            return DEFAULT_INTERVAL_MS;
        }

        return saved;
    }

    // Salveaza viteza aleasa de jucator.
    public void saveIntervalMs(int intervalMs) {
        prefs.edit().putInt(KEY_INTERVAL_MS, intervalMs).apply();
    }
}
