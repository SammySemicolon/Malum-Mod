package com.sammy.malum.client.screen.container.coffer;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.block.curiosities.artifice.elemental.ElementalArtificeUpdateData;
import com.sammy.malum.common.block.storage.coffer.CofferBlockEntity;
import com.sammy.malum.common.block.storage.coffer.CofferStorageData;
import com.sammy.malum.common.payloads.block.coffer.CofferStateUpdatePayload;
import com.sammy.malum.common.payloads.block.waveform.GustGizmoStateUpdatePayload;
import com.sammy.malum.registry.common.sound.MalumSoundEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

public class CofferPinButton extends AbstractButton {

    private static final ResourceLocation PIN_OFF = MalumMod.malumPath("textures/gui/container/coffer/coffer_pin_disabled.png");
    private static final ResourceLocation PIN_ON = MalumMod.malumPath("textures/gui/container/coffer/coffer_pin_enabled.png");

    private final CofferContainerScreen screen;
    private final int index;

    protected CofferPinButton(CofferContainerScreen screen, int x, int y, int index) {
        super(x, y, 15, 11, CommonComponents.EMPTY);
        this.screen = screen;
        this.index = index;
    }

    @Override
    public void onPress() {
        var pinData = screen.getStateData();
        pinData.modifyPin(index, CofferStorageData.PinState::flipActive);
        //TODO: This is a bit ineffective, we're sending the entire updated pin data which consists of 90% the same exact data already on the server
        // Ideally our payload would instead communicate an index and an operation and that is it, the server would resolve everything else on its own
        PacketDistributor.sendToServer(new CofferStateUpdatePayload(screen.container.blockEntity.getBlockPos(), pinData));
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
        var texture = isActive ? PIN_ON : PIN_OFF;

        int xOffset = -2;
        int yOffset = 1;

        if (isActive) {
            xOffset += 4;
        }
        if (isHovered) {
            yOffset -= 1;
        }
        for (int i = 0; i < index; i++) {
            if (pinData.getPinState(i).isActive()) {
                yOffset += 2;
            }
        }

        guiGraphics.blit(texture, getX() + xOffset, getY() + yOffset, 0, 0, 15, 11, 15, 11  );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }
}
