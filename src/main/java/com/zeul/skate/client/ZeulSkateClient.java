package com.zeul.skate.client;

import com.zeul.skate.ZeulSkateMod;
import com.zeul.skate.client.model.SkateboardEntityModel;
import com.zeul.skate.client.render.SkateboardEntityRenderer;
import com.zeul.skate.entity.SkateboardEntity;
import com.zeul.skate.network.OlliePayload;
import com.zeul.skate.network.SkateControlPayload;
import com.zeul.skate.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;

public class ZeulSkateClient implements ClientModInitializer {
    public static final EntityModelLayer SKATEBOARD_LAYER =
            new EntityModelLayer(ZeulSkateMod.id("skateboard"), "main");

    private boolean wasJumpPressed;

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(SKATEBOARD_LAYER, SkateboardEntityModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.SKATEBOARD, SkateboardEntityRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.player.input == null) {
                wasJumpPressed = false;
                return;
            }
            if (client.player.getVehicle() instanceof SkateboardEntity) {
                boolean forward = client.player.input.pressingForward;
                boolean back = client.player.input.pressingBack;
                boolean left = client.player.input.pressingLeft;
                boolean right = client.player.input.pressingRight;
                boolean jump = client.player.input.jumping;

                ClientPlayNetworking.send(new SkateControlPayload(forward, back, left, right));

                if (jump && !wasJumpPressed) {
                    ClientPlayNetworking.send(new OlliePayload());
                }
                wasJumpPressed = jump;
            } else {
                wasJumpPressed = false;
            }
        });
    }
}
