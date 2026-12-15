package com.sammy.malum.client.screen.container.coffer;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.block.storage.coffer.CofferStorageData;
import com.sammy.malum.registry.common.sound.MalumSoundEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class CofferPinButton extends AbstractButton {

    private static final ResourceLocation PIN = MalumMod.malumPath("textures/gui/container/coffer/coffer_pin.png");
    private static final ResourceLocation PIN_HOVERED = MalumMod.malumPath("textures/gui/container/coffer/coffer_pin_hovered.png");
    private static final ResourceLocation PIN_ACTIVE = MalumMod.malumPath("textures/gui/container/coffer/coffer_pin_active.png");
    private static final ResourceLocation PIN_ACTIVE_HOVERED = MalumMod.malumPath("textures/gui/container/coffer/coffer_pin_active_hovered.png");

    private final CofferContainerScreen screen;
    private final int index;
    private final int baseY;

    protected CofferPinButton(CofferContainerScreen screen, int x, int y, int index) {
        super(x, y, 10, 10, CommonComponents.EMPTY);
        this.screen = screen;
        this.index = index;
        this.baseY = y;
    }

    @Override
    public void onPress() {
        var pinData = screen.getStateData();
        pinData.modifyPin(index, CofferStorageData.PinState::flipActive);
        screen.updateCofferState();
        screen.notifyServer();
    }

    @Override
    public void playDownSound(@NotNull SoundManager handler) {
        handler.play(SimpleSoundInstance.forUI(MalumSoundEvents.ARCANA_BUTTON_CLICK, 1.0F));
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        var pinData = screen.getStateData();
        var state = pinData.getPinState(index);
        boolean isActive = state.isActive();

        var texture = isActive ? (isHovered ? PIN_ACTIVE_HOVERED : PIN_ACTIVE) : (isHovered ? PIN_HOVERED : PIN);

        int yPos = getY();
        if (isHovered) {
            yPos -= 1;
        }
        guiGraphics.blit(texture, getX(), yPos, 0, 0, 10, 10, 10, 10);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }

    public int getBaseY() {
        return baseY;
    }
}
