package com.sammy.malum.client.screen.codex.display.gizmo;

import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record GizmoTooltipBuilder(ArrayList<Either<FormattedText, TooltipComponent>> tooltip) {

    public GizmoTooltipBuilder() {
        this(new ArrayList<>());
    }

    public void addComponent(TooltipComponent component) {
        tooltip.add(Either.right(component));
    }

    public void addDefaultTitle(String key) {
        addTitle(DisplayedGizmo.title(key));
    }

    public void addDefaultSubtext(String key) {
        addSubtext(DisplayedGizmo.subtext(key));
    }

    public void addTitle(String key) {
        add(Component.translatable(key).withStyle(ChatFormatting.GOLD));
    }

    public void addSubtext(String key) {
        add(Component.translatable(key).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    public void add(Component component) {
        tooltip.add(Either.left(component));
    }

    public void addAll(List<Component> tooltip) {
        for (Component component : tooltip) {
            this.tooltip.add(Either.left(component));
        }
    }

    public boolean isEmpty() {
        return tooltip.isEmpty();
    }
}
