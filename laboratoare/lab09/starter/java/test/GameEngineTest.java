package ro.so.android.numeprenume;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

// Laboratorul 9: teste locale pentru regulile jocului.
// Ruleaza pe calculator (JVM), fara emulator, pentru ca GameEngine
// nu foloseste clase Android (Laboratorul 8).
// Fiecare test are trei parti: Arrange (pregatim), Act (apelam), Assert (verificam).
public class GameEngineTest {

    private GameEngine engine;

    // Ruleaza inainte de FIECARE test: fiecare test primeste o partida noua,
    // deci testele nu depind unul de altul si nici de ordinea in care ruleaza.
    @Before
    public void setUp() {
        engine = new GameEngine(10, 10);

        // Hrana apare la intamplare (Random). O mutam intr-un colt, departe de sarpe,
        // ca rezultatul sa fie mereu acelasi.
        engine.food = new Cell(0, 0);
    }

    // ---------- Starea de inceput ----------

    @Test
    public void newGame_isRunningWithScoreZero() {
        assertEquals(GameEngine.Status.RUNNING, engine.getStatus());
        assertEquals(0, engine.getScore());
        assertEquals(3, engine.snake.size());
        assertFalse(engine.isGameOver());
    }

    // ---------- Directia ----------

    @Test
    public void movingRight_turnUp_isAllowed() {
        boolean allowed = engine.requestDirection(0, -1);

        assertTrue(allowed);
    }

    @Test
    public void movingRight_turnLeft_isRejected() {
        // Sarpele merge spre dreapta; stanga ar fi intoarcere in propriul corp.
        boolean allowed = engine.requestDirection(-1, 0);

        assertFalse(allowed);
    }

    @Test
    public void secondTurnInSameStep_isRejected() {
        engine.requestDirection(0, -1);

        boolean allowed = engine.requestDirection(-1, 0);

        assertFalse(allowed);
    }

    // ---------- Marginea tablei: cazuri-limita ----------

    @Test
    public void columnEqualToWidth_isOutside() {
        assertFalse(GameEngine.isInside(10, 4, 10, 10));
    }

    @Test
    public void lastColumn_isInside() {
        assertTrue(GameEngine.isInside(9, 4, 10, 10));
    }

    @Test
    public void firstColumn_isInside() {
        assertTrue(GameEngine.isInside(0, 4, 10, 10));
    }

    @Test
    public void negativeColumn_isOutside() {
        assertFalse(GameEngine.isInside(-1, 4, 10, 10));
    }

    @Test
    public void rowEqualToHeight_isOutside() {
        assertFalse(GameEngine.isInside(4, 10, 10, 10));
    }

    // ---------- Partida ----------

    @Test
    public void movingRight_hitsWallAfterSixSteps() {
        // Capul pleaca din coloana 4. Dupa 5 pasi ajunge in coloana 9, ultima.
        for (int i = 0; i < 5; i++) {
            engine.update();
        }
        assertEquals(GameEngine.Status.RUNNING, engine.getStatus());

        // Al 6-lea pas l-ar duce in coloana 10, care nu exista.
        engine.update();

        assertEquals(GameEngine.Status.GAME_OVER, engine.getStatus());
        assertTrue(engine.isGameOver());
    }

    @Test
    public void eatingFood_increasesScoreAndLength() {
        // Punem hrana exact in fata capului (capul e in (4, 4) si merge spre dreapta).
        engine.food = new Cell(5, 4);

        engine.update();

        assertEquals(1, engine.getScore());
        assertEquals(4, engine.snake.size());
    }

    @Test
    public void afterGameOver_nothingChanges() {
        for (int i = 0; i < 6; i++) {
            engine.update();
        }

        engine.update();

        assertEquals(GameEngine.Status.GAME_OVER, engine.getStatus());
        assertFalse(engine.requestDirection(0, -1));
    }

    @Test
    public void reset_startsANewGame() {
        engine.food = new Cell(5, 4);
        engine.update();

        engine.reset();

        assertEquals(GameEngine.Status.RUNNING, engine.getStatus());
        assertEquals(0, engine.getScore());
        assertEquals(3, engine.snake.size());
    }
}
