package com.sammy.malum.client.screen.codex.pages.recipe.vanilla;

import com.sammy.malum.*;
import com.sammy.malum.client.screen.codex.display.*;
import com.sammy.malum.client.screen.codex.display.gizmo.DisplayedGizmo;
import com.sammy.malum.client.screen.codex.display.gizmo.DisplayedItem;
import com.sammy.malum.client.screen.codex.pages.*;
import com.sammy.malum.client.screen.codex.screens.*;
import com.sammy.malum.registry.common.util.building.WoodBlockSet;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import team.lodestar.lodestone.systems.rendering.builder.VFXBuilders;

import java.util.function.*;

import static com.sammy.malum.client.screen.codex.display.gizmo.DisplayedItem.item;

public class CraftingPage extends BookPage implements IGizmoHolder {

    public static final ResourceLocation CRAFTING_SEGMENTS = MalumMod.malumPath("textures/gui/book/entry_elements/crafting_segments.png");

    private final DisplayedGizmo output;
    private final CraftingGridContents gridContents;

    public static CraftingPage tool(DisplayedItem tool, DisplayedGizmo material, DisplayedGizmo stick) {
        var type = tool.getDisplayedItem().getItem();
        return switch (type) {
            case PickaxeItem pickaxeItem -> pickaxe(tool, material, stick);
            case AxeItem axeItem -> axe(tool, material, stick);
            case HoeItem hoeItem -> hoe(tool, material, stick);
            case ShovelItem shovelItem -> shovel(tool, material, stick);
            case SwordItem swordItem -> sword(tool, material, stick);
            default -> knife(tool, material, stick);
        };
    }

    public static CraftingPage pickaxe(DisplayedGizmo pickaxe, DisplayedGizmo material, DisplayedGizmo stick) {
        return new CraftingPage(pickaxe, c -> c.topRow(material).middle(stick).bottom(stick));
    }

    public static CraftingPage axe(DisplayedGizmo axe, DisplayedGizmo material, DisplayedGizmo stick) {
        return new CraftingPage(axe, c -> c.topLeft(material).top(material).left(material).middle(stick).bottom(stick));
    }

    public static CraftingPage hoe(DisplayedGizmo hoe, DisplayedGizmo material, DisplayedGizmo stick) {
        return new CraftingPage(hoe, c -> c.topLeft(material).top(material).middle(stick).bottom(stick));
    }

    public static CraftingPage shovel(DisplayedGizmo shovel, DisplayedGizmo material, DisplayedGizmo stick) {
        return new CraftingPage(shovel, c -> c.top(material).middle(stick).bottom(stick));
    }

    public static CraftingPage sword(DisplayedGizmo sword, DisplayedGizmo material, DisplayedGizmo stick) {
        return new CraftingPage(sword, c -> c.top(material).middle(material).bottom(stick));
    }

    public static CraftingPage knife(DisplayedGizmo knife, DisplayedGizmo material, DisplayedGizmo stick) {
        return new CraftingPage(knife, c -> c.middle(material).bottom(stick));
    }

    public static CraftingPage scythe(DisplayedGizmo scythe, DisplayedGizmo material, DisplayedGizmo stick) {
        return new CraftingPage(scythe, c -> c.topLeft(material).top(material).right(material).middle(stick).bottomLeft(stick));
    }


    public static CraftingPage pedestal(WoodBlockSet set) {
        return pedestal(item(set.itemPedestal), item(set.planks.block), item(set.planks.slab));
    }

    public static CraftingPage pedestal(DisplayedGizmo pedestal, DisplayedGizmo block, DisplayedGizmo slab) {
        return new CraftingPage(pedestal, c -> c.topRow(slab).middle(block).bottomRow(slab));
    }

    public static CraftingPage stand(WoodBlockSet set) {
        return stand(item(set.itemStand), item(set.planks.block), item(set.planks.slab));
    }

    public static CraftingPage stand(DisplayedGizmo pedestal, DisplayedGizmo block, DisplayedGizmo slab) {
        return new CraftingPage(pedestal, c -> c.middleRow(slab).bottomRow(block));
    }

    public static CraftingPage compacting(DisplayedGizmo input, DisplayedGizmo output) {
        return new CraftingPage(output, c -> c.fill(input));
    }

    public static CraftingPage crafting(DisplayedGizmo output, Consumer<CraftingGridContents> builder) {
        return new CraftingPage(output, builder);
    }

    protected CraftingPage(DisplayedGizmo output, Consumer<CraftingGridContents> builder) {
        this.output = output;
        this.gridContents = new CraftingGridContents();
        builder.accept(gridContents);
    }

    @Override
    public ResourceLocation getBackground() {
        return MalumMod.malumPath("textures/gui/book/pages/crafting_page.png");
    }

    @Override
    public void render(CodexEntryScreen screen, GuiGraphics guiGraphics, int left, int top, int mouseX, int mouseY, float partialTicks, boolean isRepeat) {
        var segments = VFXBuilders.createScreen().setTexture(CRAFTING_SEGMENTS).setShader(GameRenderer::getPositionTexColorShader);
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                int index = x + y * 3;
                var display = gridContents.inputs()[index];
                if (display == null) {
                    continue;
                }
                int itemPosX = left + 43 + x * 20;
                int itemPosY = top + 50 + y * 20;

                segments.setPositionWithWidth(itemPosX, itemPosY, 16, 16)
                        .setUVWithWidth(x*20, y*20, 18, 18, 58, 58)
                        .blit(guiGraphics.pose());

                display.render(screen, this, guiGraphics, itemPosX, itemPosY, mouseX, mouseY, partialTicks);
            }
        }

        output.render(screen, this, guiGraphics, left + 63, top + 162, mouseX, mouseY, partialTicks);
    }
}