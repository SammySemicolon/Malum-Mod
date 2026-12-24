package com.sammy.malum.registry.client;

import com.sammy.malum.client.renderer.renderpass.ParallelWorldRenderer;
import net.minecraft.client.renderer.*;
import team.lodestar.lodestone.modules.rendering.material.MaterialPreset;
import team.lodestar.lodestone.systems.rendering.*;
import team.lodestar.lodestone.systems.rendering.rendeertype.*;

import static com.mojang.blaze3d.vertex.DefaultVertexFormat.*;
import static com.mojang.blaze3d.vertex.VertexFormat.Mode.*;
import static team.lodestar.lodestone.modules.rendering.material.MaterialPreset.*;

public class MalumRenderTypes {


//    public static final RenderTypeProvider PALETTE_SWAP = new RenderTypeProvider((token) ->
//            createGenericRenderType(token, "palette_swap", POSITION_COLOR_TEX_LIGHTMAP, QUADS,
//                    b -> b.setStateShards(StateShards.NORMAL_TRANSPARENCY, MalumShaders.PALETTE_SWAP, NO_CULL)));



    public static final MaterialProvider WEEPING_SKYBOX = new MaterialProvider("weeping_skybox", b -> b.format(POSITION_TEX_COLOR).state(ParallelWorldRenderer.getOutputState()), TRANSLUCENT, MalumShaders.WEEPING_SKYBOX);
    public static final MaterialProvider WEEPING_SPYHOLE = new MaterialProvider("weeping_spyhole", MalumShaders.WEEPING_SPYHOLE, TRANSLUCENT, COLOR_WRITE, LIGHTMAP);

}
