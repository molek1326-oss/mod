package pl.fioletvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class Mod implements ClientModInitializer {
    static Config cfg;
    static LivingEntity target;
    static long hitTime;
    static final Spotify spotify = new Spotify();

    @Override
    public void onInitializeClient() {
        cfg = Config.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("Fiolet Visuals - menu", GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("fioletvisuals", "main"))));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                target = living;
                hitTime = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new EditScreen());
        });
        HudElementRegistry.addLast(Identifier.of("fioletvisuals", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden || mc.currentScreen instanceof EditScreen) return;
            Hud.render(ctx, false);
        });
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> spotify.start());
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> spotify.stop());
    }
}
