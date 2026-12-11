package com.sammy.malum.client.screen.codex.chapters;

import com.sammy.malum.client.screen.codex.EntryStorage;
import com.sammy.malum.client.screen.codex.EntryAcceptor;
import com.sammy.malum.client.screen.codex.handlers.ProgressionObjectHandler;
import com.sammy.malum.client.screen.codex.screens.progression.AbstractProgressionCodexScreen;

import java.util.function.Consumer;

public abstract class BookChapter implements EntryAcceptor {

    private final EntryStorage entries = new EntryStorage();
    private boolean initialized;

    public BookChapter() {
    }

    public static BookChapter create(Consumer<EntryAcceptor> entries) {
        return new BookChapter() {
            @Override
            public void init() {
                entries.accept(this);
            }
        };
    }

    public abstract void init();

    @Override
    public EntryStorage getEntryStorage() {
        if (!initialized) {
            initialized = true;
            init();
        }
        return entries;
    }

    public void place(AbstractProgressionCodexScreen screen, ProgressionObjectHandler handler) {
        handler.setupEntryObjects(screen, getEntryStorage());
    }
}
