package com.sammy.malum.client.screen.codex.screens;

import java.util.function.*;

public class MalumScreenHolder<T extends AbstractMalumCodexScreen> {

    private T screen;
    private boolean isCreatingScreen;

    protected final Supplier<T> screenSupplier;

    public MalumScreenHolder(Supplier<T> screenSupplier) {
        this.screenSupplier = screenSupplier;
    }

    public T getScreen() {
        if (screen == null) {
            isCreatingScreen = true;
            try {
                screen = screenSupplier.get();
            } finally {
                isCreatingScreen = false;
            }
        }
        return screen;
    }

    public boolean isHolding(AbstractMalumCodexScreen screen) {
        return isCreatingScreen || (this.screen != null && this.screen == screen);
    }
}
