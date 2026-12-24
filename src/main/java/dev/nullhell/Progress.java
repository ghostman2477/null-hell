package dev.nullhell;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** One save slot for this local game. Solved incidents wait for explicit acknowledgement. */
@Document("player_progress")
public record Progress(@Id String id, int index, int attempts, boolean solved) {
    static final Progress NEW = new Progress("local", 0, 0, false);

    public boolean finished() {
        return index == Campaign.LEVELS.size();
    }

    public int completed() {
        return index + (solved ? 1 : 0);
    }
}
