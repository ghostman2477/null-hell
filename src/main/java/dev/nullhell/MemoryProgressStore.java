package dev.nullhell;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!mongo")
class MemoryProgressStore implements ProgressStore {
    private Progress current = Progress.NEW;

    public Progress load() {
        return current;
    }

    public void save(Progress progress) {
        current = progress;
    }
}
