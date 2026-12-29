package com.sammy.malum.registry.common.magic;

import com.sammy.malum.*;
import com.sammy.malum.common.geas.authority.*;
import com.sammy.malum.common.geas.oath.deliverance.*;
import com.sammy.malum.common.geas.oath.staff.*;
import com.sammy.malum.common.geas.pact.aerial.*;
import com.sammy.malum.common.geas.pact.aqueous.*;
import com.sammy.malum.common.geas.pact.arcane.*;
import com.sammy.malum.common.geas.pact.earthen.*;
import com.sammy.malum.common.geas.pact.eldritch.*;
import com.sammy.malum.common.geas.pact.infernal.*;
import com.sammy.malum.common.geas.pact.sacred.*;
import com.sammy.malum.common.geas.pact.wicked.*;
import com.sammy.malum.core.systems.geas.*;
import com.sammy.malum.core.systems.registry.*;
import net.minecraft.core.*;
import net.minecraft.resources.*;

import static com.sammy.malum.registry.common.magic.MalumSpiritTypes.*;

public class MalumGeasEffectTypes {

    public static ResourceKey<Registry<GeasEffectType>> GEAS_TYPES_KEY = ResourceKey.createRegistryKey(MalumMod.malumPath("geas_types"));
    public static final DeferredGeasTypes GEAS_TYPES = DeferredGeasTypes.create(MalumMod.MALUM);
    public static final Registry<GeasEffectType> GEAS_TYPES_REGISTRY = GEAS_TYPES.makeRegistry(builder -> builder.sync(true).defaultKey(MalumMod.malumPath("creed_of_the_blight_eater")));

    //Sacred
    public static final GeasHolder<GeasEffectType> PACT_OF_DEFIANCE = GEAS_TYPES.register("pact_of_defiance", () -> new GeasEffectType(DefianceGeas::new, SACRED_SPIRIT, EARTHEN_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_PARASITE = GEAS_TYPES.register("pact_of_the_parasite", () -> new GeasEffectType(ParasiteGeas::new, SACRED_SPIRIT, INFERNAL_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_LIFEWEAVER = GEAS_TYPES.register("pact_of_the_lifeweaver", () -> new GeasEffectType(LifeweaverGeas::new, SACRED_SPIRIT, ELDRITCH_SPIRIT));

    //Wicked
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_WARLOCK = GEAS_TYPES.register("pact_of_the_warlock", () -> new GeasEffectType(WarlockGeas::new, WICKED_SPIRIT, AQUEOUS_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_REAPER = GEAS_TYPES.register("pact_of_the_reaper", () -> new GeasEffectType(ReaperGeas::new, WICKED_SPIRIT, AERIAL_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_BERSERKER = GEAS_TYPES.register("pact_of_the_berserker", () -> new GeasEffectType(BerserkerGeas::new, WICKED_SPIRIT, ELDRITCH_SPIRIT));

    //Arcane
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_FORTRESS = GEAS_TYPES.register("pact_of_the_fortress", () -> new GeasEffectType(FortressGeas::new, ARCANE_SPIRIT, AQUEOUS_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_SHIELD = GEAS_TYPES.register("pact_of_the_shield", () -> new GeasEffectType(ShieldGeas::new, ARCANE_SPIRIT, AERIAL_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_RECIPROCATION = GEAS_TYPES.register("pact_of_reciprocation", () -> new GeasEffectType(ReciprocationGeas::new, ARCANE_SPIRIT, ELDRITCH_SPIRIT));

    //Eldritch
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_SHATTERING_ADDICT = GEAS_TYPES.register("pact_of_the_shattering_addict", () -> new GeasEffectType(ShatteringAddictGeas::new, ELDRITCH_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_ARCANAPHAGE = GEAS_TYPES.register("pact_of_the_arcanaphage", () -> new GeasEffectType(ArcanaphageGeas::new, ELDRITCH_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_RUNE_EXPLOITATION = GEAS_TYPES.register("pact_of_rune_exploitation", () -> new GeasEffectType(RuneExploitationGeas::new, ELDRITCH_SPIRIT));

    //Aqueous
    public static final GeasHolder<GeasEffectType> PACT_OF_SELF_CARE = GEAS_TYPES.register("pact_of_self_care", () -> new GeasEffectType(SelfCareGeas::new, AQUEOUS_SPIRIT, SACRED_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_HIGH_PRIEST = GEAS_TYPES.register("pact_of_the_high_priest", () -> new GeasEffectType(HighPriestGeas::new, AQUEOUS_SPIRIT, AERIAL_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_PATIENCE_REPAID = GEAS_TYPES.register("pact_of_patience_repaid", () -> new GeasEffectType(PatienceRepaidGeas::new, AQUEOUS_SPIRIT, EARTHEN_SPIRIT));

    //Aerial
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_WINDSWEPT = GEAS_TYPES.register("pact_of_the_windswept", () -> new GeasEffectType(WindsweptGeas::new, AERIAL_SPIRIT, ARCANE_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_CONTINUING_SHOT = GEAS_TYPES.register("pact_of_the_continuing_shot", () -> new GeasEffectType(ContinuingShotGeas::new, AERIAL_SPIRIT, INFERNAL_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_SKYBREAKER = GEAS_TYPES.register("pact_of_the_skybreaker", () -> new GeasEffectType(SkyBreakerGeas::new, AERIAL_SPIRIT, EARTHEN_SPIRIT));

    //Earthen
    public static final GeasHolder<GeasEffectType> PACT_OF_CONTENTEDNESS = GEAS_TYPES.register("pact_of_contentedness", () -> new GeasEffectType(ContentednessGeas::new, EARTHEN_SPIRIT, AQUEOUS_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_LONE_DRUID = GEAS_TYPES.register("pact_of_the_lone_druid", () -> new GeasEffectType(LoneDruidGeas::new, EARTHEN_SPIRIT, ARCANE_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_PROFANE_ASCETIC = GEAS_TYPES.register("pact_of_the_profane_ascetic", () -> new GeasEffectType(ProfaneAsceticGeas::new, EARTHEN_SPIRIT, SACRED_SPIRIT));

    //Infernal
    public static final GeasHolder<GeasEffectType> PACT_OF_COMBUSTION = GEAS_TYPES.register("pact_of_combustion", () -> new GeasEffectType(CombustionGeas::new, INFERNAL_SPIRIT, WICKED_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_THE_PROSPECTOR = GEAS_TYPES.register("pact_of_the_prospector", () -> new GeasEffectType(ProspectorGeas::new, INFERNAL_SPIRIT, SACRED_SPIRIT));
    public static final GeasHolder<GeasEffectType> PACT_OF_WYRD_RECONSTRUCTION = GEAS_TYPES.register("pact_of_wyrd_reconstruction", () -> new GeasEffectType(WyrdReconstructionGeas::new, INFERNAL_SPIRIT, SACRED_SPIRIT));


    public static final GeasHolder<GeasEffectType> OATH_OF_THE_OVERKEEN_EYE = GEAS_TYPES.register("oath_of_the_overkeen_eye", () -> new GeasEffectType(OverkeenEyeGeas::new, ARCANE_SPIRIT, AERIAL_SPIRIT, ELDRITCH_SPIRIT));
    public static final GeasHolder<GeasEffectType> OATH_OF_THE_OVERBURDENED_MIND = GEAS_TYPES.register("oath_of_the_overburdened_mind", () -> new GeasEffectType(OverburdenedMindGeas::new, ARCANE_SPIRIT, AQUEOUS_SPIRIT, ELDRITCH_SPIRIT));
    public static final GeasHolder<GeasEffectType> OATH_OF_THE_OVEREAGER_FIST = GEAS_TYPES.register("oath_of_the_overeager_fist", () -> new GeasEffectType(OvereagerFistGeas::new, ARCANE_SPIRIT, INFERNAL_SPIRIT, ELDRITCH_SPIRIT));

    public static final GeasHolder<GeasEffectType> OATH_OF_UNMAKERS_DISDAIN = GEAS_TYPES.register("oath_of_unmakers_disdain", () -> new GeasEffectType(UnmakersDisdainGeas::new, ARCANE_SPIRIT, WICKED_SPIRIT, ELDRITCH_SPIRIT));
    public static final GeasHolder<GeasEffectType> OATH_OF_UNSIGHTED_RESISTANCE = GEAS_TYPES.register("oath_of_unsighted_resistance", () -> new GeasEffectType(UnsightedResistanceGeas::new, ARCANE_SPIRIT, EARTHEN_SPIRIT, ELDRITCH_SPIRIT));
    public static final GeasHolder<GeasEffectType> OATH_OF_THE_UNDISCERNED_MAW = GEAS_TYPES.register("oath_of_the_undiscerned_maw", () -> new GeasEffectType(UndiscernedMawGeas::new, ARCANE_SPIRIT, SACRED_SPIRIT, ELDRITCH_SPIRIT));

    public static final GeasHolder<GeasEffectType> AUTHORITY_OF_THE_INVERTED_HEART = GEAS_TYPES.register("authority_of_the_inverted_heart", () -> new GeasEffectType(InvertedHeartAuthority::new, ARCANE_SPIRIT, SACRED_SPIRIT, ELDRITCH_SPIRIT));
//    public static final GeasHolder<GeasEffectType> AUTHORITY_OF_CRUSHING_MELANCHOLY = GEAS_TYPES.register("authority_of_crushing_melancholy", () -> new GeasEffectType(CrushingMelancholyAuthority::new, ARCANE_SPIRIT, AERIAL_SPIRIT, ELDRITCH_SPIRIT));
    public static final GeasHolder<GeasEffectType> AUTHORITY_OF_THE_GLEEFUL_TARGET = GEAS_TYPES.register("authority_of_the_gleeful_target", () -> new GeasEffectType(GleefulTargetAuthority::new, ARCANE_SPIRIT, AQUEOUS_SPIRIT, ELDRITCH_SPIRIT));

}
