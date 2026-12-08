package com.syl.fachwerk.network;

import com.syl.fachwerk.network.beam.BeamBreakRequestPayload;
import com.syl.fachwerk.network.beam.BeamCancelPayload;
import com.syl.fachwerk.network.beam.BeamSyncPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class FachwerkNetworking {

    private static final String PROTOCOL_VERSION = "2";

    private FachwerkNetworking() {}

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
