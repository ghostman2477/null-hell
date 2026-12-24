package dev.nullhell;

import org.springframework.stereotype.Service;
import static dev.nullhell.Campaign.LEVELS;

@Service
public class GameService {
    private final ProgressStore store;

    GameService(ProgressStore store) {
        this.store = store;
    }

    // Serialize state changes from multiple tabs of this single-player local instance.
    public synchronized Progress current() {
        return store.load();
    }

    public synchronized String apply(int index, int choice) {
        Progress p = store.load();
        if (index != p.index() || p.finished() || p.solved()) {
            return null; // stale form
        }
        var patches = LEVELS.get(index).patches();
        if (choice < 0 || choice >= patches.size()) {
            return "Select a patch from the list.";
        }
        var patch = patches.get(choice);
        store.save(new Progress(p.id(), index, p.attempts() + 1, patch.correct()));
        return patch.correct() ? null : patch.feedback();
    }

    public synchronized void advance(int index) {
        Progress p = store.load();
        if (p.index() == index && p.solved() && !p.finished()) {
            store.save(new Progress(p.id(), index + 1, p.attempts(), false));
        }
    }

    public synchronized void replay() {
        if (store.load().finished()) {
            store.save(Progress.NEW);
        }
    }
}
