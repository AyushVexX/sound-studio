package aai.clearblocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class StudioScreen extends Screen {
    private static final int[] COLORS = {0xFF4ADE80, 0xFFF87171, 0xFFFBBF24, 0xFF38BDF8, 0xFFC084FC, 0xFFF472B6};
    public StudioScreen() { super(Text.literal("AAI Sound Studio")); }

    @Override protected void init() {
        Config c = Config.INSTANCE;
        int left = width / 2 - 154, right = width / 2 + 6;
        for (int i = 0; i < 6; i++) addDrawableChild(new Volume(left, 44 + i * 22, i));
        button(right, 44, 148, "Style: " + Config.STYLES[c.style], () -> c.style = (c.style + 1) % 4);
        button(right, 66, 148, "Combo pitch: " + (c.combo ? "ON" : "OFF"), () -> c.combo = !c.combo);
        button(right, 88, 148, "Recording: " + (Config.recording ? "ON" : "OFF"), () -> ClearBlocks.toggleRecording(client));
        button(right, 110, 148, "♪ Test place", () -> play(SoundEvents.BLOCK_AMETHYST_BLOCK_PLACE));
        button(right, 132, 148, "♪ Test break", () -> play(SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK));
        button(right, 154, 148, "Done", this::close);
        preset(0, "Building", 1f, 1f, .7f, .5f, .5f, .4f);
        preset(1, "Mining", .9f, 1f, .5f, .4f, .8f, .3f);
        preset(2, "Cinematic", .8f, .8f, .6f, .8f, .6f, .8f);
        preset(3, "ASMR", 1f, 1f, 1f, .2f, 0f, 0f);
    }
    private void preset(int n, String name, float... values) {
        button(width / 2 - 154 + n * 78, 182, 74, name, () -> Config.INSTANCE.vol = values.clone());
    }
    private void button(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            if (client.currentScreen == this) clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }
    private void play(SoundEvent sound) {
        if (client.player != null) client.player.playSound(sound, 1f, 1f);
    }
    private int rainbow(float offset) {
        float hue = (System.currentTimeMillis() % 4000) / 4000f + offset;
        return 0xFF000000 | MathHelper.hsvToRgb(hue % 1f, 0.7f, 1f);
    }
    @Override public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xE61E0A3C, 0xE6062B45);
        int x = width / 2 - 164;
        ctx.fill(x, 6, x + 328, 232, 0xB0101020);
        for (int i = 0; i < 328; i += 4) {
            int color = rainbow(i / 328f);
            ctx.fill(x + i, 6, x + i + 4, 9, color);
            ctx.fill(x + i, 229, x + i + 4, 232, color);
        }
    }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "✦ AAI SOUND STUDIO ✦", width / 2, 18, rainbow(0));
        ctx.drawCenteredTextWithShadow(textRenderer, Config.recording ? "● REC MODE" : "Make every block sound great", width / 2, 30, Config.recording ? 0xFFFF5555 : 0xFFB8C4FF);
        for (int i = 0; i < 6; i++) ctx.fill(width / 2 - 160, 44 + i * 22, width / 2 - 156, 64 + i * 22, COLORS[i]);
        ctx.drawCenteredTextWithShadow(textRenderer, "DEVELOPED BY AAI", width / 2, 212, rainbow(0.5f));
    }
    @Override public void removed() { Config.INSTANCE.save(); }
    @Override public boolean shouldPause() { return false; }

    private static class Volume extends SliderWidget {
        private final int i;
        Volume(int x, int y, int i) {
            super(x, y, 148, 20, Text.empty(), Config.INSTANCE.vol[i]);
            this.i = i;
            updateMessage();
        }
        @Override protected void updateMessage() { setMessage(Text.literal(Config.NAMES[i] + ": " + Math.round(value * 100) + "%")); }
        @Override protected void applyValue() { Config.INSTANCE.vol[i] = (float) value; }
    }
}
