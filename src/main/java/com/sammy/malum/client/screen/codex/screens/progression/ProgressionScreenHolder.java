package com.sammy.malum.client.screen.codex.screens.progression;

import com.sammy.malum.client.screen.codex.screens.*;
import com.sammy.malum.registry.common.sound.*;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.sounds.*;
import net.minecraft.world.item.ItemStack;

import java.util.function.*;

public class ProgressionScreenHolder<T extends AbstractProgressionCodexScreen> extends MalumScreenHolder<T> {

    public static ProgressionScreenHolder<?> mostRecentScreen;
    public static ItemStack openedBook = ItemStack.EMPTY;

    protected final Holder<SoundEvent> transitionSound;

    protected boolean accessibleFromEsoterica;

    public ProgressionScreenHolder(Supplier<T> screenSupplier, Holder<SoundEvent> transitionSound) {
        super(screenSupplier);
        this.transitionSound = transitionSound;
    }

    public static ProgressionScreenHolder<?> getAppropriateCodexScreen() {
        return mostRecentScreen != null ? mostRecentScreen : ArcanaProgressionScreen.SCREEN;
    }

    public static ProgressionScreenHolder<?> getAppropriateCodexScreen(Predicate<ProgressionScreenHolder<?>> canAccess, ProgressionScreenHolder<?> fallback) {
        return mostRecentScreen != null && canAccess.test(mostRecentScreen) ? mostRecentScreen : fallback;
    }

    public ProgressionScreenHolder<T> setAccessibleFromEsoterica() {
        this.accessibleFromEsoterica = true;
        return this;
    }

    public boolean isAccessibleFromEsoterica() {
        return accessibleFromEsoterica;
    }

    public void reopenCodexFromEntryScreen(boolean isVoidTouched, boolean ignoreNextMouseInput) {
        openCodex(isVoidTouched, ignoreNextMouseInput);
    }

    public void openCodexViaItem(boolean isVoidTouched, ItemStack book) {
        openedBook = book.copy();
        openCodex(isVoidTouched, true);
    }

    public void openCodex(boolean isVoidTouched, boolean ignoreNextMouseInput) {
        var minecraft = Minecraft.getInstance();
        var openScreen = minecraft.screen;
        var screen = getScreen();
        openCodex(screen, isVoidTouched, ignoreNextMouseInput);
        if (openScreen == null) {
            screen.playSweetenedSound(MalumSoundEvents.ARCANA_CODEX_OPEN, 1.25f);
        }
        mostRecentScreen = this;
    }

    public void openCodexViaTransition() {
        openCodexViaTransition(getScreen().isVoidTouched());
    }

    public void openCodexViaTransition(boolean isVoidTouched) {
        var screen = getScreen();
        Minecraft.getInstance().setScreen(screen);
        screen.setVoidTouched(isVoidTouched);
        screen.setBook(openedBook);
        screen.ignoreNextMouseInput = false;
        screen.voidFadeoutCounter++;
        screen.voidFadeoutTimer = screen.getVoidFadeoutDuration();
        screen.faceOrigin();
        screen.playSound(transitionSound, 1.25f, 1f);
        mostRecentScreen = this;
    }

    public static void openCodex(AbstractMalumCodexScreen screen, boolean isVoidTouched, boolean ignoreNextMouseInput) {
        var minecraft = Minecraft.getInstance();
        minecraft.setScreen(screen);
        screen.setVoidTouched(isVoidTouched);
        if (screen instanceof AbstractProgressionCodexScreen progressionScreen) {
            progressionScreen.setBook(openedBook);
            progressionScreen.ignoreNextMouseInput = ignoreNextMouseInput;
            progressionScreen.correctOOBB();
        }
    }
}
