package com.taskmasters;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;

public class TaskMastersClient implements ClientModInitializer {
    private static volatile boolean black = false;
    private static volatile String line1 = "";
    private static volatile String line2 = "";

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(StatePayload.ID, (payload, context) -> {
            black = payload.black();
            line1 = payload.line1();
            line2 = payload.line2();
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> black = false);

        // Desenhado por cima de TODO o HUD (hotbar, vida, chat, etc.)
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            if (!black) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();
            ctx.fill(0, 0, w, h, 0xFF000000);
            TextRenderer tr = mc.textRenderer;
            ctx.drawCenteredTextWithShadow(tr, line1, w / 2, h / 2 - 10, 0xFFFFFF);
            if (!line2.isEmpty()) {
                ctx.drawCenteredTextWithShadow(tr, line2, w / 2, h / 2 + 6, 0xAAAAAA);
            }
        });
    }
}
