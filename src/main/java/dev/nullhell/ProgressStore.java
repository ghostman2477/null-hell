package dev.nullhell;

interface ProgressStore {
    Progress load();
    void save(Progress progress);
}
