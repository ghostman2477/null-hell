package dev.nullhell;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {
    private final GameService game = new GameService(new MemoryProgressStore());

    @Test
    void skipsAndUnknownChoicesAreIgnored() {
        game.advance(0);
        game.apply(1, 0);
        game.apply(0, -1);
        game.apply(0, 3);
        assertEquals(Progress.NEW, game.current());
    }

    @Test
    void incorrectPatchExplainsTheBugAndAllowsRetry() {
        assertTrue(game.apply(0, 0).contains("isBlank"));
        assertFalse(game.current().solved());
        game.advance(0);
        assertEquals(0, game.current().index());
        game.apply(0, 1);
        assertTrue(game.current().solved());
        assertEquals(2, game.current().attempts());
    }

    @Test
    void repeatedOrStalePostsCannotSkipOrDuplicateASolve() {
        game.apply(0, 1);
        game.apply(0, 1);
        game.replay();
        game.advance(0);
        game.advance(0);
        game.apply(0, 1);
        assertEquals(new Progress("local", 1, 1, false), game.current());
    }

    @Test
    void fullCampaignCanBeFinishedAndReplayed() {
        int[] choices = {1, 0, 2};
        for (int i = 0; i < choices.length; i++) {
            assertNull(game.apply(i, choices[i]));
            assertEquals(i + 1, game.current().completed());
            game.advance(i);
        }
        assertTrue(game.current().finished());
        game.apply(3, 0);
        assertEquals(3, game.current().attempts());
        game.replay();
        assertEquals(Progress.NEW, game.current());
    }

    @Test
    void eachIncidentHasOneSolutionAndDisplaysItOnTheIntendedLine() {
        for (var incident : Campaign.LEVELS) {
            assertEquals(1, incident.patches().stream().filter(Campaign.Patch::correct).count());
            var before = incident.lines(false);
            var after = incident.lines(true);
            assertFalse(before.get(incident.failureLine() - 1).isBlank());
            assertEquals(incident.fix().code(), after.get(incident.line() - 1).stripLeading());
            assertNotEquals(before, after);
        }
    }
}
