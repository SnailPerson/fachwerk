package com.syl.beams.network;

import com.syl.beams.network.beam.BeamBreakRequestPayload;
import com.syl.beams.network.beam.BeamCancelPayload;
import com.syl.beams.network.beam.BeamSyncPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class BeamsNetworking {

    private static final String PROTOCOL_VERSION = "2";

    private BeamsNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToClient(
                BeamSyncPayload.TYPE,
                BeamSyncPayload.STREAM_CODEC,
                BeamSyncPayload::handleClient
        );

        registrar.playToServer(
                BeamCancelPayload.TYPE,
                BeamCancelPayload.STREAM_CODEC,
                BeamCancelPayload::handle
        );

        registrar.playToServer(
                BeamBreakRequestPayload.TYPE,
                BeamBreakRequestPayload.STREAM_CODEC,
                BeamBreakRequestPayload::handle
        );
    }
}
