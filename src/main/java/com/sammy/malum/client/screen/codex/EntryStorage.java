package com.sammy.malum.client.screen.codex;

import com.sammy.malum.MalumMod;

import java.util.*;
import java.util.List;

public class EntryStorage {

    protected final List<PlacedBookEntryBuilder> unbaked = new ArrayList<>();
    protected final List<PlacedBookEntry> baked = new ArrayList<>();

    protected boolean isBaked;

    public List<PlacedBookEntry> placeEntries() {
        if (isBaked) {
            return baked;
        }
        var baked = getBaked();
        for (PlacedBookEntryBuilder builder : unbaked) {
            baked.add(builder.place());
        }
        isBaked = true;
        return baked;
    }

    public void add(PlacedBookEntryBuilder builder) {
        if (isBaked) {
            MalumMod.LOGGER.warn("Codex entry '{}' was added after its chapter was already placed. Add entries during SetupMalumCodexEntriesEvent or earlier.", builder.identifier);
            return;
        }
        unbaked.add(builder);
    }

    public Optional<PlacedBookEntryBuilder> find(String identifier) {
        for (PlacedBookEntryBuilder builder : unbaked) {
            if (builder.identifier.equals(identifier)) {
                return Optional.of(builder);
            }
        }
        return Optional.empty();
    }

    public List<PlacedBookEntry> getBaked() {
        return baked;
    }
}
