package com.sammy.malum.registry.common;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.payloads.*;
import com.sammy.malum.common.payloads.block.coffer.CofferStateUpdatePayload;
import com.sammy.malum.common.payloads.block.waveform.GustGizmoStateUpdatePayload;
import com.sammy.malum.common.payloads.block.waveform.WaveformDiodeStateUpdatePayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import team.lodestar.lodestone.registry.common.LodestoneNetworkPayloads;

@SuppressWarnings("unused")
@EventBusSubscriber(modid = MalumMod.MALUM)
public class MalumPayloadTypes {

    public static LodestoneNetworkPayloads.LodestonePayloadRegistryHelper MALUM_CHANNEL = new LodestoneNetworkPayloads.LodestonePayloadRegistryHelper(MalumMod.MALUM);

    @SubscribeEvent
    public static void registerNetworkStuff(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");

        MALUM_CHANNEL.playToClient(registrar, "void_rejection", VoidRejectionPayload.class, VoidRejectionPayload::new);

        MALUM_CHANNEL.playToServer(registrar, "coffer_state_update", CofferStateUpdatePayload.class, CofferStateUpdatePayload::new);
        MALUM_CHANNEL.playToServer(registrar, "gust_gizmo_state_update", GustGizmoStateUpdatePayload.class, GustGizmoStateUpdatePayload::new);
        MALUM_CHANNEL.playToServer(registrar, "waveform_diode_state_update", WaveformDiodeStateUpdatePayload.class, WaveformDiodeStateUpdatePayload::new);

    }
}