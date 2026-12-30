package pl.fioletvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import java.util.Random;

public class Hud {
    static final int BG = 0xC0180828, PURPLE = 0xFFA855F7, LIGHT = 0xFFE9D5FF;
    static final int TW = 140, TH = 40, LW = 220, LH = 36;

    static void box(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, BG);
        c.drawStrokedRectangle(x, y, w, h, PURPLE);
    }

    static void render(DrawContext c, boolean preview) {
        Config cfg = Mod.cfg;
        if (cfg.particles) particles(c);
        if (cfg.target || preview) target(c, preview);
        if (cfg.lyrics || preview) lyrics(c, preview);
    }

    static void particles(DrawContext c) {
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        double t = System.currentTimeMillis() / 1000.0;
        Random r = new Random(7);
        for (int i = 0; i < Mod.cfg.amount; i++) {
            double speed = 6 + r.nextDouble() * 18, phase = r.nextDouble() * 6.28;
            int x = (int) (r.nextDouble() * w + Math.sin(t + phase) * 8);
            double start = r.nextDouble() * h;
            int y = (int) (h - (start + t * speed) % h);
            int s = 1 + r.nextInt(3);
            c.fill(x, y, x + s, y + s, i % 2 == 0 ? 0x90A855F7 : 0x70E9D5FF);
        }
    }

    static void target(DrawContext c, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        LivingEntity e = Mod.target;
        boolean active = e != null && e.getEntityWorld() == mc.world
            && System.currentTimeMillis() - Mod.hitTime < 4000;
        if (!active) {
            if (!preview) return;
            e = mc.player;
        }
        if (e == null) return;
        int x = Mod.cfg.targetX, y = Mod.cfg.targetY;
        box(c, x, y, TW, TH);
        TextRenderer font = mc.textRenderer;
        String name = e.getName().getString();
        if (e instanceof AbstractClientPlayerEntity p) {
            PlayerSkinDrawer.draw(c, p.getSkin(), x + 4, y + 4, 32);
        } else {
            c.fill(x + 4, y + 4, x + 36, y + 36, 0xFF3B0764);
            c.drawCenteredTextWithShadow(font, name.isEmpty() ? "?" : name.substring(0, 1), x + 20, y + 16, LIGHT);
        }
        float hp = Math.max(0, e.getHealth()), max = Math.max(1, e.getMaxHealth());
        c.drawTextWithShadow(font, font.trimToWidth(name, TW - 46), x + 41, y + 6, LIGHT);
        c.drawTextWithShadow(font, String.format("%.1f / %.0f HP", hp, max), x + 41, y + 18, LIGHT);
        c.fill(x + 41, y + 30, x + TW - 5, y + 35, 0xFF3B0764);
        c.fill(x + 41, y + 30, x + 41 + (int) ((TW - 46) * Math.min(1, hp / max)), y + 35, PURPLE);
    }

    static void lyrics(DrawContext c, boolean preview) {
        Spotify s = Mod.spotify;
        if (s.title.isEmpty() && !preview) return;
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int x = Mod.cfg.lyricsX, y = Mod.cfg.lyricsY;
        box(c, x, y, LW, LH);
        String head = s.title.isEmpty() ? "Spotify - nic nie gra" : s.artist + " - " + s.title;
        c.drawTextWithShadow(font, font.trimToWidth(head, LW - 12), x + 6, y + 6, PURPLE);
        c.drawTextWithShadow(font, font.trimToWidth(s.currentLine(), LW - 12), x + 6, y + 21, LIGHT);
    }
}
