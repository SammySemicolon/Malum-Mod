package com.sammy.malum.client.screen.codex.chapters;

import com.sammy.malum.client.screen.codex.EntryStorage;
import com.sammy.malum.client.screen.codex.EntryAcceptor;
import com.sammy.malum.client.screen.codex.handlers.ProgressionObjectHandler;
import com.sammy.malum.client.screen.codex.screens.progression.AbstractProgressionCodexScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;
import java.util.function.Predicate;

import static com.sammy.malum.registry.common.item.MalumDataComponents.UNLOCKED_RESEARCH;

public abstract class BookChapter implements EntryAcceptor {

    private final EntryStorage entries = new EntryStorage();
    private boolean initialized;
    private Predicate<ItemStack> unlockCondition = book -> true;
    private int chapterIndex;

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

    public BookChapter setUnlockCondition(Predicate<ItemStack> unlockCondition) {
        this.unlockCondition = unlockCondition;
        return this;
    }

    public BookChapter requiresResearch(ResourceLocation note) {
        return setUnlockCondition(book -> {
            var research = book.get(UNLOCKED_RESEARCH);
            return research != null && research.contains(note);
        });
    }

    public BookChapter setChapterIndex(int chapterIndex) {
        this.chapterIndex = chapterIndex;
        return this;
    }

    public int getChapterIndex() {
        return chapterIndex;
    }

    public boolean isUnlocked(ItemStack book) {
        return unlockCondition.test(book);
    }

    public void place(AbstractProgressionCodexScreen screen, ProgressionObjectHandler handler) {
        handler.setupEntryObjects(screen, getEntryStorage(), this);
    }
}
