package ro.so.android.numeprenume;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

// Operatiile pe tabela game_results. Room genereaza codul lor la compilare.
// Metodele sunt sincrone, deci le apelam doar pe firul de lucru (GameDatabase.IO).
@Dao
public interface GameResultDao {
    // IGNORE: daca roundId exista deja, randul vechi ramane, iar insert intoarce -1.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(GameResult result);

    // Toate partidele, cele mai recente primele.
    @Query("SELECT * FROM game_results " +
           "ORDER BY finishedAt DESC, roundId ASC")
    List<GameResult> getAll();
}
