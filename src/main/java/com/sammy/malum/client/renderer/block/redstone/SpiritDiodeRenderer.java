package com.sammy.malum.client.renderer.block.redstone;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlock;
import com.sammy.malum.common.block.curiosities.artifice.waveform.SpiritDiodeBlockEntity;
import com.sammy.malum.core.systems.item.HeldItemTracker;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import com.sammy.malum.registry.common.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import team.lodestar.lodestone.modules.rendering.LodestoneRenderingSystem;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.rendering.builder.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.builder.data.CubeVertexData;

import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;
import team.lodestar.lodestone.systems.rendering.wrapper.LodestoneBufferWrapper;

import java.awt.*;


public abstract class SpiritDiodeRenderer<T extends SpiritDiodeBlockEntity> implements BlockEntityRenderer<T> {

    private static final MultiBufferSource TEXT = new LodestoneBufferWrapper(LodestoneRenderTypes.ADDITIVE_TEXT, LodestoneRenderingSystem.DEFERRED_RENDER.getTarget());

    protected final String langKey;

    public static final HeldItemTracker CLAW_TRACKER = new HeldItemTracker(p -> p.is(MalumTags.Items.IS_REDSTONE_TOOL));

    public SpiritDiodeRenderer(BlockEntityRendererProvider.Context context, String langKey) {
        this.langKey = langKey;
    }

    @Override
    public void render(T blockEntityIn, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        if (!CLAW_TRACKER.isVisible()) {
            return;
        }
        var minecraft = Minecraft.getInstance();
        var font = minecraft.font;
        float delta = CLAW_TRACKER.getDelta(partialTicks);
        float eased = Easing.SINE_IN_OUT.ease(delta);
        float scale = Easing.CIRC_IN_OUT.lerp(delta, 0, 0.016f);
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.75f, 0.55f);
        poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(scale, -scale, -scale);

        var text = getDisplayedText(blockEntityIn);
        var textComponent = text.copy().withStyle(ChatFormatting.RED);
        var outlineComponent = text.withStyle(ChatFormatting.DARK_RED);

        float f = (-font.width(textComponent) / 2f);
        float xPos = 0 + f;
        Matrix4f pose = poseStack.last().pose();
        float alpha = 0.38f * eased;
        int color = ColorHelper.getColor(1, 1, 1, alpha);
        if (alpha > 0.02f) {
            renderText(textComponent, xPos, 0, color, pose);
        }
        alpha = 0.18f * eased;
        if (alpha > 0.02f) {
            color = ColorHelper.getColor(1, 1, 1, alpha);
            renderText(textComponent, xPos - 0.5f, 0, color, pose);
            renderText(textComponent, xPos - 0.5f, 0, color, pose);
            renderText(textComponent, xPos, 0.5f, color, pose);
            renderText(textComponent, xPos, -0.5f, color, pose);
        }
        alpha = 0.12f * eased;
        if (alpha > 0.02f) {
            color = ColorHelper.getColor(1, 1, 1, alpha);
            renderText(textComponent, xPos - 1, 0, color, pose);
            renderText(outlineComponent, xPos + 1, 0, color, pose);
            renderText(outlineComponent, xPos, 1, color, pose);
            renderText(textComponent, xPos, -1, color, pose);
            renderText(outlineComponent, xPos - 0.5f, -0.5f, color, pose);
            renderText(textComponent, xPos - 0.5f, 0.5f, color, pose);
            renderText(outlineComponent, xPos + 0.5f, 0.5f, color, pose);
            renderText(textComponent, xPos + 0.5f, -0.5f, color, pose);
        }
        poseStack.popPose();
    }

    private @NotNull MutableComponent getDisplayedText(T blockEntityIn) {
        Component component = blockEntityIn.type.getText(blockEntityIn);
        int value = blockEntityIn.frequency;
        return Component.translatable(langKey).append(Component.translatable("malum.waveform_artifice.value_display", value, component));
    }

    public static void renderText(MutableComponent component, float xPos, float yPos, int color, Matrix4f pose) {
        var font = Minecraft.getInstance().font;
        font.drawInBatch(component, xPos, yPos, color, false, pose, TEXT, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }
}
