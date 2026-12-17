package com.sammy.malum.client.screen.codex.pages.recipe.vanilla;

import com.sammy.malum.client.screen.codex.display.gizmo.DisplayedGizmo;

import java.util.Arrays;
import java.util.function.BiConsumer;

public record CraftingGridContents(DisplayedGizmo[] inputs) {

    public CraftingGridContents() {
        this(new DisplayedGizmo[9]);
    }

    public CraftingGridContents fill(DisplayedGizmo display) {
        Arrays.fill(inputs, display);
        return this;
    }

    @SafeVarargs
    public final CraftingGridContents fill(DisplayedGizmo display, BiConsumer<CraftingGridContents, DisplayedGizmo>... fillers) {
        for (BiConsumer<CraftingGridContents, DisplayedGizmo> filler : fillers) {
            filler.accept(this, display);
        }
        return this;
    }

    public CraftingGridContents checkerboard(DisplayedGizmo firstDisplay, DisplayedGizmo secondDisplay) {
        return topLeft(firstDisplay).top(secondDisplay).left(secondDisplay).middle(firstDisplay);
    }

    public CraftingGridContents topRow(DisplayedGizmo display) {
        return topLeft(display).top(display).topRight(display);
    }

    public CraftingGridContents middleRow(DisplayedGizmo display) {
        return left(display).middle(display).right(display);
    }

    public CraftingGridContents bottomRow(DisplayedGizmo display) {
        return bottomLeft(display).bottom(display).bottomRight(display);
    }

    public CraftingGridContents topLeft(DisplayedGizmo display) {
        return set(0, display);
    }

    public CraftingGridContents top(DisplayedGizmo display) {
        return set(1, display);
    }

    public CraftingGridContents topRight(DisplayedGizmo display) {
        return set(2, display);
    }

    public CraftingGridContents left(DisplayedGizmo display) {
        return set(3, display);
    }

    public CraftingGridContents middle(DisplayedGizmo display) {
        return set(4, display);
    }

    public CraftingGridContents right(DisplayedGizmo display) {
        return set(5, display);
    }

    public CraftingGridContents bottomLeft(DisplayedGizmo display) {
        return set(6, display);
    }

    public CraftingGridContents bottom(DisplayedGizmo display) {
        return set(7, display);
    }

    public CraftingGridContents bottomRight(DisplayedGizmo display) {
        return set(8, display);
    }

    public CraftingGridContents set(int index, DisplayedGizmo display) {
        inputs[index] = display;
        return this;
    }
}
