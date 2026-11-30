package ru.fullbright1214;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class FullBright1214 implements ClientModInitializer {
    private static KeyBinding fullBrightKey;
    private static KeyBinding playerEspKey;
    private static boolean fullBrightEnabled = false;
    private static boolean playerEspEnabled = false;
    private static double previousGamma = 1.0;

    @Override
    public void onInitializeClient() {
        fullBrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fullbright1214.fullbright",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                "category.fullbright1214"
        ));

        playerEspKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fullbright1214.player_esp",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.fullbright1214"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (fullBrightKey.wasPressed()) {
                toggleFullBright(client);
            }
            while (playerEspKey.wasPressed()) {
                playerEspEnabled = !playerEspEnabled;
                client.inGameHud.setOverlayMessage(
                        net.minecraft.text.Text.literal("Player highlight: " + (playerEspEnabled ? "ON" : "OFF")),
                        false
                );
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!playerEspEnabled) return;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null || context.matrixStack() == null) return;

            Vec3d cameraPos = context.camera().getPos();
            VertexConsumer lines = context.consumers() == null
                    ? null
                    : context.consumers().getBuffer(RenderLayer.getLines());
            if (lines == null) return;

            context.matrixStack().push();
            context.matrixStack().translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            for (var player : client.world.getPlayers()) {
                if (player == client.player || !player.isAlive()) continue;
                if (client.player.squaredDistanceTo(player) > 300.0 * 300.0) continue;

                Box box = player.getBoundingBox().expand(0.04);
                VertexRendering.drawBox(context.matrixStack(), lines, box, 1.0f, 0.05f, 0.05f, 1.0f);
            }

            context.matrixStack().pop();
        });
    }

    private static void toggleFullBright(MinecraftClient client) {
        if (client.options == null) return;
        if (!fullBrightEnabled) {
            previousGamma = client.options.getGamma().getValue();
            client.options.getGamma().setValue(16.0);
            fullBrightEnabled = true;
        } else {
            client.options.getGamma().setValue(previousGamma);
            fullBrightEnabled = false;
        }
        client.inGameHud.setOverlayMessage(
                net.minecraft.text.Text.literal("FullBright: " + (fullBrightEnabled ? "ON" : "OFF")),
                false
        );
    }
}
