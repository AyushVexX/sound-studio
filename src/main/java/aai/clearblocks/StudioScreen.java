package aai.clearblocks;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public class StudioScreen extends Screen {
    private static final String[] NAMES = {"Break Boost", "Combo", "Rec Mode", "Style",
            "Mixer", "Presets", "Test Place", "Test Break"};
    private static final Item[][] ICONS = {
            {Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE, Items.TNT},
            {Items.NOTE_BLOCK, Items.AMETHYST_SHARD, Items.BELL},
            {Items.SPYGLASS, Items.CLOCK, Items.ENDER_EYE},
            {Items.OAK_LOG, Items.STONE, Items.GLASS},
            {Items.JUKEBOX, Items.COMPARATOR, Items.REPEATER},
            {Items.BOOK, Items.CHEST, Items.COMPASS},
            {Items.GRASS_BLOCK, Items.BRICKS, Items.OAK_PLANKS},
            {Items.STONE_PICKAXE, Items.COBBLESTONE, Items.GRAVEL}};
    private static final String[] PRESETS = {"Building", "Mining", "Cinema", "ASMR"};
    private static final float[][] VALUES = {
            {1f, 1f, .7f, .5f, .5f, .4f}, {.9f, 1f, .5f, .4f, .8f, .3f},
            {.8f, .8f, .6f, .8f, .6f, .8f}, {1f, 1f, 1f, .2f, 0f, 0f}};
    private int x, y, preset = -1, dragging = -1;
    private boolean mixer;

    public StudioScreen() { super(Text.literal("AAI Sound Studio")); }

    @Override protected void init() {
        x = width / 2 - 162;
        y = height / 2 - 112;
    }

    private void box(DrawContext ctx, int bx, int by, int w, int h, int fill, boolean hover) {
        ctx.fill(bx + 1, by, bx + w - 1, by + h, hover ? 0xFFC084FC : 0xFF6D3BB8);
        ctx.fill(bx, by + 1, bx + w, by + h - 1, hover ? 0xFFC084FC : 0xFF6D3BB8);
        ctx.fill(bx + 1, by + 1, bx + w - 1, by + h - 1, fill);
    }

    private void label(DrawContext ctx, String s, int cx, int ty, int color) {
        ctx.drawCenteredTextWithShadow(textRenderer, s, cx, ty, color);
    }

    private static boolean in(double mx, double my, int bx, int by, int w, int h) {
        return mx >= bx && mx < bx + w && my >= by && my < by + h;
    }

    private String status(int i) {
        Config c = Config.INSTANCE;
        return switch (i) {
            case 0 -> c.boostBreak ? "ON" : "OFF";
            case 1 -> c.combo ? "ON" : "OFF";
            case 2 -> Config.recording ? "ON" : "OFF";
            case 3 -> Config.STYLES[c.style];
            case 4 -> "6 sliders";
            case 5 -> preset < 0 ? "Pick one" : PRESETS[preset];
            default -> "Listen";
        };
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        box(ctx, x, y, 324, 224, 0xF5140828, true);
        ctx.fillGradient(x + 6, y + 6, x + 318, y + 24, 0xFF7C2AE8, 0xFFB56CFF);
        label(ctx, mixer ? "Sound Mixer" : "AAI Sound Studio", x + 162, y + 11, 0xFFFFFFFF);
        box(ctx, x + 298, y + 8, 16, 14, 0xFF241040, in(mx, my, x + 298, y + 8, 16, 14));
        label(ctx, "x", x + 306, y + 11, 0xFFFFFFFF);

        if (mixer) {
            for (int i = 0; i < 6; i++) {
                int ry = y + 34 + i * 26;
                float v = Config.INSTANCE.vol[i];
                box(ctx, x + 8, ry, 308, 20, 0xFF1E0D3A, in(mx, my, x + 8, ry, 308, 20));
                ctx.fill(x + 9, ry + 1, x + 9 + Math.round(306 * v), ry + 19, 0xFF7C3AED);
                ctx.drawTextWithShadow(textRenderer, Config.NAMES[i], x + 16, ry + 6, 0xFFFFFFFF);
                ctx.drawTextWithShadow(textRenderer, Math.round(v * 100) + "%", x + 280, ry + 6, 0xFFFFFFFF);
            }
        } else {
            for (int i = 0; i < 8; i++) {
                int cx = x + 8 + (i % 4) * 78, cy = y + 30 + (i / 4) * 84;
                box(ctx, cx, cy, 74, 80, 0xFF1E0D3A, in(mx, my, cx, cy, 74, 80));
                for (int k = 0; k < 3; k++) ctx.drawItem(new ItemStack(ICONS[i][k]), cx + 9 + k * 20, cy + 8);
                label(ctx, NAMES[i], cx + 37, cy + 31, 0xFFFFFFFF);
                label(ctx, status(i), cx + 37, cy + 45, 0xFFB9A3E8);
                box(ctx, cx + 30, cy + 60, 14, 14, 0xFF2D1656, false);
                label(ctx, String.valueOf(i + 1), cx + 37, cy + 63, 0xFFFFFFFF);
            }
        }
        label(ctx, "DEVELOPED BY AAI", x + 80, y + 205, 0xFFC084FC);
        box(ctx, x + 216, y + 200, 100, 18, 0xFF241040, in(mx, my, x + 216, y + 200, 100, 18));
        label(ctx, mixer ? "Back" : "Done", x + 266, y + 205, 0xFFFFFFFF);
        super.render(ctx, mx, my, delta);
    }

    private void use(int i) {
        Config c = Config.INSTANCE;
        switch (i) {
            case 0 -> c.boostBreak = !c.boostBreak;
            case 1 -> c.combo = !c.combo;
            case 2 -> ClearBlocks.toggleRecording(client);
            case 3 -> c.style = (c.style + 1) % 4;
            case 4 -> mixer = true;
            case 5 -> {
                preset = (preset + 1) % 4;
                c.vol = VALUES[preset].clone();
            }
            case 6 -> {
                if (client.player != null) client.player.playSound(SoundEvents.BLOCK_STONE_PLACE, 1f, 1f);
            }
            case 7 -> {
                if (client.player != null) client.player.playSound(SoundEvents.BLOCK_STONE_BREAK, 1f, 1f);
            }
            default -> {}
        }
    }

    private void slide(double mx) {
        Config.INSTANCE.vol[dragging] = (float) Math.max(0, Math.min(1, (mx - x - 9) / 306.0));
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (in(mx, my, x + 298, y + 8, 16, 14)) { close(); return true; }
        if (in(mx, my, x + 216, y + 200, 100, 18)) {
            if (mixer) mixer = false; else close();
            return true;
        }
        if (mixer) {
            for (int i = 0; i < 6; i++) {
                if (in(mx, my, x + 8, y + 34 + i * 26, 308, 20)) {
                    dragging = i;
                    slide(mx);
                    return true;
                }
            }
        } else {
            for (int i = 0; i < 8; i++) {
                if (in(mx, my, x + 8 + (i % 4) * 78, y + 30 + (i / 4) * 84, 74, 80)) {
                    use(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean keyPressed(KeyInput input) {
        int n = input.key() - 49;
        if (!mixer && n >= 0 && n < 8) { use(n); return true; }
        return super.keyPressed(input);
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
