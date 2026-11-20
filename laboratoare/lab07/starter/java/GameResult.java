package ro.so.android.numeprenume;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

// O partida terminata = un rand in tabela game_results.
@Entity(tableName = "game_results")
public class GameResult {
    // ID-ul rundei, generat la inceputul ei. Doua runde cu acelasi scor au ID-uri diferite.
    @PrimaryKey @NonNull public String roundId;

    // Rezultatul, in unitatea scrisa in metric (la Snake: puncte).
    public int resultValue;
    public String metric;

    // Cum s-a terminat runda: GAME_OVER sau WON.
    public String outcome;

    // Momentul finalului, in milisecunde Unix (System.currentTimeMillis()).
    public long finishedAt;

    public GameResult(@NonNull String roundId, int resultValue, String metric,
                      String outcome, long finishedAt) {
        this.roundId = roundId;
        this.resultValue = resultValue;
        this.metric = metric;
        this.outcome = outcome;
        this.finishedAt = finishedAt;
    }
}
