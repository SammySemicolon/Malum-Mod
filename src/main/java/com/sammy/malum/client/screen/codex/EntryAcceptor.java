package com.sammy.malum.client.screen.codex;

import com.sammy.malum.client.screen.codex.objects.ProgressionEntryObject;
import com.sammy.malum.client.screen.codex.objects.subspace.SubspaceBookObjectSupplier;
import com.sammy.malum.client.screen.codex.screens.progression.AbstractProgressionCodexScreen;
import com.sammy.malum.client.screen.codex.screens.progression.ProgressionScreenHolder;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public interface EntryAcceptor {

    default SubspaceBookObjectSupplier addSubspaceEntry(String identifier, int x, int y, Consumer<PlacedBookEntryBuilder> config) {
        var subspace = new SubspaceBookObjectSupplier(x, y);
        var builder = addEntry(identifier, x, y);
        builder.setObjectBuilder(subspace);
        config.accept(builder);
        return subspace;
    }

    default PlacedBookEntryBuilder addScreenOpenerEntry(String identifier, int x, int y, Supplier<? extends ProgressionScreenHolder<?>> destination) {
        return addScreenOpenerEntry(identifier, x, y, destination, s -> true);
    }

    default PlacedBookEntryBuilder addScreenOpenerEntry(String identifier, int x, int y, Supplier<? extends ProgressionScreenHolder<?>> destination, Predicate<AbstractProgressionCodexScreen> condition) {
        var builder = addEntry(identifier, x, y);
        builder.setObjectBuilder(e -> new ProgressionEntryObject(e) {
            @Override
            public boolean isValid(AbstractProgressionCodexScreen screen) {
                return condition.test(screen);
            }

            @Override
            public boolean click(AbstractProgressionCodexScreen screen, double mouseX, double mouseY) {
                destination.get().openCodexViaTransition(screen.isVoidTouched());
                return true;
            }
        });
        return builder;
    }

    default PlacedBookEntryBuilder addEntry(String identifier, int x, int y) {
        var builder = PlacedBookEntry.create(identifier, x, -y);
        getEntryStorage().add(builder);
        return builder;
    }

    default Optional<PlacedBookEntryBuilder> findEntry(String identifier) {
        return getEntryStorage().find(identifier);
    }

    EntryStorage getEntryStorage();
}
