package com.doublehit;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class DoubleHitClient implements ClientModInitializer {
    private static final int DELAY_TICKS = 1;

    private static KeyBinding toggleKey;
    private static boolean enabled = false;

    private static Entity pendingTarget = null;
    private static int pendingTicks = 0;
    private static boolean sendingSecondHit = false;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("doublehit", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.doublehit.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (enabled && world.isClient() && !sendingSecondHit) {
                pendingTarget = entity;
                pendingTicks = DELAY_TICKS;
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                pendingTarget = null;
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("Double Hit: " + (enabled ? "ON" : "OFF")), true);
                }
            }
            runPendingSecondHit(client);
        });
    }

    private static void runPendingSecondHit(MinecraftClient client) {
        if (pendingTarget == null) return;
        if (pendingTicks-- > 0) return;

        Entity target = pendingTarget;
        pendingTarget = null;
        if (client.player == null || client.interactionManager == null) return;
        if (!target.isAlive() || target.isRemoved()) return;
        if (client.player.squaredDistanceTo(target) > 36.0) return;

        sendingSecondHit = true;
        try {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        } finally {
            sendingSecondHit = false;
        }
    }
}
