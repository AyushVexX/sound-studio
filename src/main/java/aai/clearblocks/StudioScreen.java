package aai.clearblocks;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class StudioScreen extends Screen {
    private static final int[] C = {0xFF00E676, 0xFFFF5252, 0xFFFFD600, 0xFF00B0FF, 0xFFD500F9, 0xFFFF4081};
    private static final String[] PRESETS = {"Building", "Mining", "Cinema", "ASMR"};
    private static final float[][] VALUES = {
        {1f, 1f, .7f, .5f, .5f, .4f}, {.9f, 1f, .5f, .4f, .8f, .3f},
        {.8f, .8f, .6f, .8f, .6f, .8f}, {1f, 1f, 1f, .2f, 0f, 0f}};
    private int x, dragging = -1;

    public StudioScreen() { super(Text.literal("AAI Sound Studio")); }

    @Override protected void init() { x = width / 2 - 150; }

    private void tile(DrawContext ctx, int tx, int ty, int w, String label, int color, boolean on) {
        ctx.fill(tx, ty, tx + w, ty + 18, on ? color : 0xFF23232F);
        ctx.fill(tx, ty + 16, tx + w, ty + 18, color);
        ctx.drawCenteredTextWithShadow(textRenderer, label, tx + w / 2, ty + 5, 0xFFFFFFFF);
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        Config c = Config.INSTANCE;
        ctx.fill(x - 8, 4, x + 308, 234, 0xF00B0B12);
        ctx.fillGradient(x - 8, 4, x + 308, 26, 0xFF7C4DFF, 0xFF00B8D4);
        ctx.drawCenteredTextWithShadow(textRenderer, "✦ AAI SOUND STUDIO ✦", width / 2, 11, 0xFFFFFFFF);

        tile(ctx, x, 32, 72, "Break " + (c.boostBreak ? "ON" : "OFF"), 0xFFE53935, c.boostBreak);
        tile(ctx, x + 76, 32, 72, "Combo " + (c.combo ? "ON" : "OFF"), 0xFF8E24AA, c.combo);
        tile(ctx, x + 152, 32, 72, "Rec " + (Config.recording ? "ON" : "OFF"), 0xFFFF6D00, Config.recording);
        tile(ctx, x + 228, 32, 72, Config.STYLES[c.style], 0xFF1E88E5, true);

        for (int i = 0; i < 6; i++) {
            int y = 56 + i * 22;
            ctx.fill(x, y, x + 300, y + 18, 0xFF1A1A26);
            ctx.fill(x, y, x + Math.round(300 * c.vol[i]), y + 18, (C[i] & 0x00FFFFFF) | 0x99000000);
            ctx.fill(x, y, x + 3, y + 18, C[i]);
            ctx.drawTextWithShadow(textRenderer, Config.NAMES[i], x + 9, y + 5, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, Math.round(c.vol[i] * 100) + "%", x + 268, y + 5, 0xFFFFFFFF);
        }
        for (int i = 0; i < 4; i++) tile(ctx, x + i * 76, 190, 72, PRESETS[i], C[i + 2], false);
        ctx.fill(x, 213, x + 300, 229, 0xFFD81B60);
        ctx.drawCenteredTextWithShadow(textRenderer, "DEVELOPED BY AAI", width / 2, 217, 0xFFFFFFFF);
        super.render(ctx, mx, my, delta);
    }

    private void slide(double mx) {
        Config.INSTANCE.vol[dragging] = (float) Math.max(0, Math.min(1, (mx - x) / 300.0));
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        Config c = Config.INSTANCE;
        double mx = click.x(), my = click.y();
        if (mx < x || mx >= x + 300) return super.mouseClicked(click, doubled);
        int col = (int) (mx - x) / 76;
        if (my >= 32 && my < 50) {
            if (col == 0) c.boostBreak = !c.boostBreak;
            else if (col == 1) c.combo = !c.combo;
            else if (col == 2) ClearBlocks.toggleRecording(client);
            else c.style = (c.style + 1) % 4;
            return true;
        }
        if (my >= 56 && my < 188) {
            dragging = (int) (my - 56) / 22;
            slide(mx);
            return true;
        }
        if (my >= 190 && my < 208) {
            c.vol = VALUES[col].clone();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging < 0) return super.mouseDragged(click, dx, dy);
        slide(click.x());
        return true;
    }

    @Override public boolean mouseReleased(Click click) {
        dragging = -1;
        return super.mouseReleased(click);
    }

    @Override public void removed() { Config.INSTANCE.save(); }
    @Override public boolean shouldPause() { return false; }
}
