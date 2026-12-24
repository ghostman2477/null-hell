package dev.nullhell;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
@Profile("mongo")
class MongoProgressStore implements ProgressStore {
    private final MongoTemplate template;

    MongoProgressStore(MongoTemplate template) {
        this.template = template;
    }

    public Progress load() {
        Progress saved = template.findById(Progress.NEW.id(), Progress.class);
        return saved == null ? Progress.NEW : saved;
    }

    public void save(Progress progress) {
        template.save(progress);
    }
}
