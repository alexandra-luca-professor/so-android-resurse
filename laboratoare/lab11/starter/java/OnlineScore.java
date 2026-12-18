package ro.so.android.numeprenume;

// Laboratorul 11: un rand din clasamentul online.
// uid este identitatea anonima a jucatorului, score este recordul lui.
public class OnlineScore {
    public final String uid;
    public final long score;

    public OnlineScore(String uid, long score) {
        this.uid = uid;
        this.score = score;
    }
}
