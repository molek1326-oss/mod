package pl.fioletvisuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class EditScreen extends Screen {
    private int drag = 0, dx, dy;

    public EditScreen() { super(Text.literal("Fiolet Visuals")); }

    @Override
    protected void init() {
        Config c = Mod.cfg;
        add(0, "Kwadracik celu: " + on(c.target), () -> c.target = !c.target);
        add(1, "Partikle: " + on(c.particles), () -> c.particles = !c.particles);
        add(2, "Ilość partikli: " + c.amount, () -> c.amount = c.amount >= 150 ? 30 : c.amount + 30);
        add(3, "Tekst piosenki: " + on(c.lyrics), () -> c.lyrics = !c.lyrics);
    }
    private static String on(boolean b) { return b ? "WŁ" : "WYŁ"; }

    private void add(int i, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            clearAndInit();
        }).dimensions(width / 2 - 80, height / 2 - 20 + i * 24, 160, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        Hud.render(ctx, true);
        ctx.drawCenteredTextWithShadow(textRenderer, "Przeciągnij ramki myszką", width / 2, height / 2 - 36, Hud.LIGHT);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        Config c = Mod.cfg;
        if (inside(mx, my, c.targetX, c.targetY, Hud.TW, Hud.TH)) {
            drag = 1; dx = (int) mx - c.targetX; dy = (int) my - c.targetY; return true;
        }
        if (inside(mx, my, c.lyricsX, c.lyricsY, Hud.LW, Hud.LH)) {
            drag = 2; dx = (int) mx - c.lyricsX; dy = (int) my - c.lyricsY; return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mx = click.x(), my = click.y();
        Config c = Mod.cfg;
        if (drag == 1) { c.targetX = (int) mx - dx; c.targetY = (int) my - dy; return true; }
        if (drag == 2) { c.lyricsX = (int) mx - dx; c.lyricsY = (int) my - dy; return true; }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        drag = 0;
        return super.mouseReleased(click);
    }

    @Override
    public void removed() { Mod.cfg.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
