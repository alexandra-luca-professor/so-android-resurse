package ro.so.android.numeprenume;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Baza de date a jocului: leaga entitatea GameResult si ofera DAO-ul.
// version = 1. Daca schimbam tabela mai tarziu, crestem versiunea si scriem o migrare.
@Database(entities = {GameResult.class}, version = 1, exportSchema = false)
public abstract class GameDatabase extends RoomDatabase {
    // Firul de lucru pentru baza, ca sa nu blocam firul principal.
    public static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private static volatile GameDatabase instance;

    public abstract GameResultDao gameResultDao();

    // O singura instanta pentru toata aplicatia.
    public static GameDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (GameDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            GameDatabase.class,
                            "snake_history.db"
                    ).build();
                }
            }
        }

        return instance;
    }
}
