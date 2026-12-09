package com.example.conversor.history;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Most recent conversions and operations, newest first. Listeners run after every change.
 */
public class History {
    public static final int MAX_ENTRIES = 50;

    private final List<HistoryEntry> entries = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    public List<HistoryEntry> entries() { return Collections.unmodifiableList(entries); }

    public void addListener(Runnable r) { listeners.add(r); }

    /** Adds an entry at the top; repeating a calculation moves it to the top instead of duplicating it. */
    public void add(HistoryEntry e) {
        entries.removeIf(old -> old.sameAs(e));
        entries.add(0, e);
        while (entries.size() > MAX_ENTRIES) entries.remove(entries.size() - 1);
        changed();
    }

    public void clear() {
        entries.clear();
        changed();
    }

    public List<String> encode() {
        List<String> lines = new ArrayList<>();
        for (HistoryEntry e : entries) lines.add(e.encode());
        return lines;
    }

    /** History from saved lines, skipping invalid ones. */
    public static History decode(List<String> lines) {
        History h = new History();
        for (String line : lines) {
            HistoryEntry e = HistoryEntry.decode(line);
            if (e != null && h.entries.size() < MAX_ENTRIES) h.entries.add(e);
        }
        return h;
    }

    private void changed() {
        for (Runnable r : listeners) r.run();
    }
}
