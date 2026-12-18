package ro.so.android.numeprenume;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Laboratorul 11: tot ce tine de Firebase sta in aceasta clasa.
// Activitatile nu vorbesc direct cu Firebase; cer ceva de aici si primesc
// raspunsul mai tarziu, prin Callback (succes sau eroare).
// GameEngine nu stie nimic despre Firebase: regulile jocului raman locale.
public class OnlineScores {
    private static final String TAG = "Lab11";

    // Colectia din Firestore. Fiecare jucator are un singur document: snake_scores/{uid}.
    public static final String COLLECTION = "snake_scores";
    public static final int TOP_LIMIT = 20;

    // Raspunsul vine mai tarziu, pe firul principal.
    public interface Callback<T> {
        void onSuccess(T value);

        void onError(Exception e);
    }

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // UID-ul contului anonim sau null daca nu ne-am autentificat inca.
    public String getUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    // Autentificare anonima: primim un UID fara email si fara parola.
    // Prima data e nevoie de internet; apoi Firebase tine minte contul pe telefon.
    public void signIn(Callback<String> callback) {
        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            callback.onSuccess(user.getUid());
            return;
        }

        auth.signInAnonymously()
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    Log.d(TAG, "AUTH reusita: uid=" + uid);
                    callback.onSuccess(uid);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "AUTH esuata", e);
                    callback.onError(e);
                });
    }

    // Trimite scorul unei runde. Raspunsul este true daca a devenit recordul online
    // si false daca recordul existent era mai bun sau egal.
    public void submitScore(int candidate, Callback<Boolean> callback) {
        signIn(new Callback<String>() {
            @Override
            public void onSuccess(String uid) {
                runRecordTransaction(uid, candidate, callback);
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    // Tranzactia citeste recordul si il inlocuieste doar daca scorul nou e mai mare.
    // Firestore poate rula din nou acest cod la conflict, deci aici doar comparam
    // si scriem: nu schimbam scorul jocului si nu atingem interfata.
    private void runRecordTransaction(String uid, int candidate, Callback<Boolean> callback) {
        DocumentReference ref = db.collection(COLLECTION).document(uid);

        db.runTransaction(tx -> {
            DocumentSnapshot snapshot = tx.get(ref);
            Long previous = snapshot.getLong("score");

            if (previous == null || candidate > previous) {
                Map<String, Object> values = new HashMap<>();
                values.put("score", candidate);
                values.put("updatedAt", FieldValue.serverTimestamp());
                tx.set(ref, values);
                return true;
            }

            return false;
        }).addOnSuccessListener(isNewRecord -> {
            Log.d(TAG, "ONLINE trimis: scor=" + candidate + ", record nou=" + isNewRecord);
            callback.onSuccess(isNewRecord);
        }).addOnFailureListener(e -> {
            Log.e(TAG, "ONLINE esuat: scor=" + candidate, e);
            callback.onError(e);
        });
    }

    // Citeste primele 20 de recorduri, de la cel mai mare la cel mai mic.
    // Source.SERVER: vrem date proaspete; fara internet primim eroare, nu date vechi.
    public void loadTop(Callback<List<OnlineScore>> callback) {
        signIn(new Callback<String>() {
            @Override
            public void onSuccess(String uid) {
                readTop(callback);
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    private void readTop(Callback<List<OnlineScore>> callback) {
        db.collection(COLLECTION)
                .orderBy("score", Query.Direction.DESCENDING)
                .limit(TOP_LIMIT)
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    List<OnlineScore> scores = new ArrayList<>();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Long score = doc.getLong("score");
                        if (score != null) {
                            scores.add(new OnlineScore(doc.getId(), score));
                        }
                    }

                    Log.d(TAG, "CLASAMENT citit: " + scores.size() + " jucatori");
                    callback.onSuccess(scores);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "CLASAMENT eroare la citire", e);
                    callback.onError(e);
                });
    }
}
