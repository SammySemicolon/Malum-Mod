package com.sammy.malum.registry.client;

import com.sammy.malum.MalumMod;
import team.lodestar.lodestone.systems.rendering.rendeertype.*;

import static com.sammy.malum.MalumMod.*;
import static team.lodestar.lodestone.LodestoneLib.*;

public class MalumRenderTypeTokens {

    public static final TextureMaterialToken CONCENTRATED_TRAIL = TextureMaterialToken.createToken(malumPath("textures/vfx/concentrated_trail.png"));
    public static final TextureMaterialToken TWINKLE = TextureMaterialToken.createToken(lodestonePath("textures/particle/twinkle.png"));
    public static final TextureMaterialToken STAR = TextureMaterialToken.createToken(malumPath("textures/particle/star.png"));

    public static final TextureMaterialToken DEBUG_GIZMO = TextureMaterialToken.createToken(malumPath("textures/particle/funky_star.png"));

    public static final TextureMaterialToken DIODE_LOCKED = TextureMaterialToken.createToken(malumPath("textures/block/waveform_artifice/runewood_frame_locked_overlay.png"));
    public static final TextureMaterialToken DIODE_INPUT = TextureMaterialToken.createToken(malumPath("textures/block/waveform_artifice/runewood_frame_input_overlay.png"));

    public static final TextureMaterialToken WIND_COVERAGE_BORDER = TextureMaterialToken.createToken(malumPath("textures/block/artifice/wind_tunnel/wind_border.png"));
    public static final TextureMaterialToken WIND_TUNNEL = TextureMaterialToken.createToken(malumPath("textures/block/artifice/wind_tunnel/wind_tunnel.png"));
    public static final TextureMaterialToken WIND_STREAKS = TextureMaterialToken.createToken(malumPath("textures/block/artifice/wind_tunnel/wind_streaks.png"));

    public static final TextureMaterialToken PYLON_GLOW_TOP = TextureMaterialToken.createToken(MalumMod.malumPath("textures/vfx/arcana_pylon_glow_top.png"));
    public static final TextureMaterialToken PYLON_GLOW_SIDE = TextureMaterialToken.createToken(MalumMod.malumPath("textures/vfx/arcana_pylon_glow_side.png"));

    public static final TextureMaterialToken RITE_ANCHOR_GLOW_TOP = TextureMaterialToken.createToken(MalumMod.malumPath("textures/vfx/rite_anchor_glow_top.png"));
    public static final TextureMaterialToken RITE_ANCHOR_GLOW_SIDE = TextureMaterialToken.createToken(MalumMod.malumPath("textures/vfx/rite_anchor_glow_side.png"));
    public static final TextureMaterialToken RITE_ANCHOR_GLOW_POINTER = TextureMaterialToken.createToken(MalumMod.malumPath("textures/vfx/rite_anchor_glow_pointer.png"));
    public static final TextureMaterialToken RITE_ANCHOR_GLOW_POINTER_SMALL = TextureMaterialToken.createToken(MalumMod.malumPath("textures/vfx/rite_anchor_glow_pointer_small.png"));


    public static final TextureMaterialToken AREA_COVERAGE_BORDER = TextureMaterialToken.createToken(malumPath("textures/vfx/area_coverage_border.png"));
    public static final TextureMaterialToken AREA_COVERAGE_SQUIGGLES = TextureMaterialToken.createToken(malumPath("textures/vfx/area_coverage_squiggles.png"));
    public static final TextureMaterialToken AREA_COVERAGE_CHECKERBOARD = TextureMaterialToken.createToken(malumPath("textures/vfx/area_coverage_checkerboard.png"));

    public static final TextureMaterialToken VOID_VIGNETTE = TextureMaterialToken.createToken(malumPath("textures/vfx/void_vignette.png"));
    public static final TextureMaterialToken VOID_NOISE = TextureMaterialToken.createToken(malumPath("textures/vfx/void_noise.png"));

    public static final TextureMaterialToken SCARF = TextureMaterialToken.createToken(malumPath("textures/vfx/scarf/default.png"));

}
