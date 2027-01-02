package com.sammy.malum.client.screen.codex.objects;

import com.sammy.malum.client.screen.codex.chapters.BookChapter;
import com.mojang.blaze3d.vertex.*;
import com.sammy.malum.client.screen.codex.*;
import com.sammy.malum.client.screen.codex.display.gizmo.GizmoTooltipBuilder;
import com.sammy.malum.client.screen.codex.screens.progression.*;
import com.sammy.malum.client.screen.codex.tooltip.EntryHeaderTooltipComponent;
import com.sammy.malum.registry.common.sound.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.*;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.modules.toolkit.tooltip.ClientTooltipComponentWrapper;
import team.lodestar.lodestone.modules.toolkit.util.StringUtils;

import static com.sammy.malum.client.screen.codex.helper.CodexRenderHelper.renderTexture;

public class ProgressionEntryObject extends SelectableEntryObject<AbstractProgressionCodexScreen> {

    public static final int OBJECT_SPACING = 32;

    protected final EntryWidgetDesign design;
    protected final BookChapter chapter;

    protected int oldOutlineVisibility;
    protected int outlineVisibility;

    public ProgressionEntryObject(PlacedBookEntry entry) {
        super(entry, 32, 32);
        design = entry.getDesign();
        chapter = entry.getChapter();
    }

    @Override
    public boolean isInView(AbstractProgressionCodexScreen screen) {
        int posX = getOffsetX() - 16;
        int posY = getOffsetY() - 16;
        return posX + 32 >= 0
                && posY + 32 >= 0
                && posX <= AbstractProgressionCodexScreen.BOOK_WIDTH
                && posY <= AbstractProgressionCodexScreen.BOOK_HEIGHT;
    }

    @Override
    public boolean isHovering(AbstractProgressionCodexScreen screen, double mouseX, double mouseY) {
        if (isInSubspace) {
            double bookX = mouseX - screen.getGuiLeft();
            double bookY = mouseY - screen.getGuiTop();
            boolean insideBook = bookX >= 0 && bookY >= 0
                    && bookX <= AbstractProgressionCodexScreen.BOOK_WIDTH
                    && bookY <= AbstractProgressionCodexScreen.BOOK_HEIGHT;
            int left = getOffsetX();
            int top = getOffsetY();
            return insideBook && mouseX > left && mouseX < left + width && mouseY > top && mouseY < top + height;
        }
        return super.isHovering(screen, mouseX, mouseY);
    }

    @Override
    public void tick(AbstractProgressionCodexScreen screen, double mouseX, double mouseY) {
        oldOutlineVisibility = outlineVisibility;
        if (isHoveredOver) {
            if (outlineVisibility == 6) {
                screen.playSound(MalumSoundEvents.ARCANA_ENTRY_HOVER, 0.2f, 1f);
            }
            if (outlineVisibility < 20) {
                outlineVisibility = Math.min(outlineVisibility + 2, 20);
            }
            return;
        }
        if (outlineVisibility == 15) {
            screen.playSound(MalumSoundEvents.ARCANA_ENTRY_UNHOVER, 0.1f, 0.75f);
        }
        if (outlineVisibility > 0) {
            outlineVisibility--;
        }
    }

    @Override
    public void applyTransforms(AbstractProgressionCodexScreen screen, PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        float effectStrength = Mth.lerp(partialTicks, oldOutlineVisibility, outlineVisibility) / 20f;
        if (effectStrength > 0) {
            float offset = Easing.CIRC_OUT.ease(effectStrength) * 2;
            poseStack.translate(0, -offset, 0);
        }
    }

    @Override
    public void render(AbstractProgressionCodexScreen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        var poseStack = guiGraphics.pose();
        int left = getOffsetX();
        int top = getOffsetY();
        int centerX = getCenterX();
        int centerY = getCenterY();

        renderTexture(WIDGET_FADE_TEXTURE, poseStack, centerX - 29, centerY - 29, 0, 0, 58, 58);
        if (design != null) {
            float effectStrength = Mth.lerp(partialTicks, oldOutlineVisibility, outlineVisibility) / 20f;
            design.render(poseStack, left, top, effectStrength);
        }
        icon.render(screen, this, guiGraphics, centerX - 8, centerY - 8, mouseX, mouseY, partialTicks);
    }

    @Override
    public void addGizmoTooltip(GizmoTooltipBuilder builder) {
        super.addGizmoTooltip(builder);
        entry.addBookmarks(builder::add);
        String chapterNumeral = chapter != null ? StringUtils.intToRoman(chapter.getChapterIndex()) : null;
        String entryNumeral = entry.hasContents() ? StringUtils.intToRoman(entry.entryIndex+1) : null;
        if (chapterNumeral != null || entryNumeral != null) {
            var component = new EntryHeaderTooltipComponent(chapterNumeral, entryNumeral, 5592405);
            builder.addComponent(ClientTooltipComponentWrapper.wrap(component));
        }
    }

    @Override
    public int getOffsetX() {
        return (int) (x * OBJECT_SPACING + xOffset);
    }

    @Override
    public int getOffsetY() {
        return (int) (y * OBJECT_SPACING + yOffset);
    }

    public int getCenterX() {
        return getOffsetX() + width / 2;
    }

    public int getCenterY() {
        return getOffsetY() + height / 2;
    }
}
