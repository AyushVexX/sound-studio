package aai.clearblocks.mixin;

import aai.clearblocks.Config;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundSystem.class)
public class SoundSystemMixin {
    @Unique private boolean clearblocks$copying;
    @Unique private long clearblocks$last;
    @Unique private int clearblocks$combo;

    @Unique private static boolean clearblocks$boosted(SoundInstance s) {
        String p = s.getId().getPath();
        return p.startsWith("block.") && (p.endsWith(".place")
                || (p.endsWith(".break") && Config.INSTANCE.boostBreak));
    }

    @Inject(method = "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F", at = @At("RETURN"), cancellable = true)
    private void clearblocks$volume(SoundInstance s, CallbackInfoReturnable<Float> cir) {
        String p = s.getId().getPath();
        float v = cir.getReturnValueF();
        if (p.startsWith("ui.")) return;
        if (p.startsWith("block.") && p.endsWith(".place")) v *= Config.INSTANCE.vol[0];
        else if (p.startsWith("block.") && (p.endsWith(".break") || p.endsWith(".hit"))) v *= Config.INSTANCE.vol[1];
        else {
            if (s.getCategory() == SoundCategory.MUSIC) v *= Config.INSTANCE.vol[5];
            else if (p.startsWith("weather.")) v *= Config.INSTANCE.vol[3];
            else if (p.endsWith(".step")) v *= Config.INSTANCE.vol[2];
            else if (p.startsWith("entity.") && p.contains(".ambient")) v *= Config.INSTANCE.vol[4];
            v *= Config.recording ? 0.2f : 0.35f;
        }
        cir.setReturnValue(v);
    }

    @Inject(method = "getAdjustedPitch", at = @At("RETURN"), cancellable = true)
    private void clearblocks$pitch(SoundInstance s, CallbackInfoReturnable<Float> cir) {
        String p = s.getId().getPath();
        boolean place = p.endsWith(".place");
        if (!p.startsWith("block.") || !(place || p.endsWith(".break"))) return;
        float[] styles = {1f, 0.92f, 1.15f, 0.75f};
        float v = cir.getReturnValueF() * styles[Config.INSTANCE.style];
        if (place && Config.INSTANCE.combo && !clearblocks$copying) {
            long now = System.currentTimeMillis();
            clearblocks$combo = now - clearblocks$last < 600 ? Math.min(clearblocks$combo + 1, 10) : 0;
            clearblocks$last = now;
        }
        if (place && Config.INSTANCE.combo) v *= 1f + clearblocks$combo * 0.03f;
        cir.setReturnValue(Math.max(0.5f, Math.min(2f, v)));
    }

    @Inject(method = "play", at = @At("TAIL"))
    private void clearblocks$double(SoundInstance s, CallbackInfoReturnable<?> cir) {
        if (clearblocks$copying || !clearblocks$boosted(s) || s.getSound() == null) return;
        clearblocks$copying = true;
        ((SoundSystem) (Object) this).play(new PositionedSoundInstance(
                s.getId(), s.getCategory(), s.getVolume(), s.getPitch(), SoundInstance.createRandom(),
                false, 0, s.getAttenuationType(), s.getX(), s.getY(), s.getZ(), s.isRelative()));
        clearblocks$copying = false;
    }
}
