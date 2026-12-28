package com.zeul.skate;

import com.zeul.skate.entity.SkateboardEntity;
import com.zeul.skate.network.OlliePayload;
import com.zeul.skate.network.SkateControlPayload;
import com.zeul.skate.registry.ModEntities;
import com.zeul.skate.registry.ModItemGroups;
import com.zeul.skate.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZeulSkateMod implements ModInitializer {
    public static final String MOD_ID = "zeul_skate";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();
        ModItemGroups.register();
        registerNetworking();
        LOGGER.info("ZEUL Skate cargado correctamente para Fabric 1.21.1!");
    }

    private void registerNetworking() {
        PayloadTypeRegistry.playC2S().register(OlliePayload.ID, OlliePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SkateControlPayload.ID, SkateControlPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(OlliePayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    if (context.player().getVehicle() instanceof SkateboardEntity board) {
                        board.triggerOllie();
                    }
                })
        );

        ServerPlayNetworking.registerGlobalReceiver(SkateControlPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    if (context.player().getVehicle() instanceof SkateboardEntity board) {
                        board.updateInput(payload.forward(), payload.back(), payload.left(), payload.right());
                    }
                })
        );
    }
}
