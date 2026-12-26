package aai.clearblocks.mixin;
import aai.clearblocks.Config;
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
    @Unique private long clearblocks$last;
    @Unique private int clearblocks$combo;

    @Inject(method = "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F", at = @At("RETURN"), cancellable = true)
    private void clearblocks$volume(SoundInstance s, CallbackInfoReturnable<Float> cir) {
        String p = s.getId().getPath();
        int i = -1;
        if (s.getCategory() == SoundCategory.MUSIC) i = 5;
        else if (p.startsWith("weather.")) i = 3;
        else if (p.startsWith("block.") && p.endsWith(".place")) i = 0;
        else if (p.startsWith("block.") && (p.endsWith(".break") || p.endsWith(".hit"))) i = 1;
        else if (p.endsWith(".step")) i = 2;
        else if (p.startsWith("entity.") && p.contains(".ambient")) i = 4;
        float v = cir.getReturnValueF();
        if (i >= 0) v *= Config.INSTANCE.vol[i];
        boolean background = i >= 3 || p.startsWith("ambient.");
        if (Config.recording && background) v *= 0.6f;
        cir.setReturnValue(v);
    }

    @Inject(method = "getAdjustedPitch", at = @At("RETURN"), cancellable = true)
    private void clearblocks$pitch(SoundInstance s, CallbackInfoReturnable<Float> cir) {
        String p = s.getId().getPath();
        boolean place = p.endsWith(".place");
        if (!p.startsWith("block.") || !(place || p.endsWith(".break"))) return;
        float[] styles = {1f, 0.92f, 1.15f, 0.75f};
        float v = cir.getReturnValueF() * styles[Config.INSTANCE.style];
        if (place && Config.INSTANCE.combo) {
            long now = System.currentTimeMillis();
            clearblocks$combo = now - clearblocks$last < 600 ? Math.min(clearblocks$combo + 1, 10) : 0;
            clearblocks$last = now;
            v *= 1f + clearblocks$combo * 0.03f;
        }
        cir.setReturnValue(Math.max(0.5f, Math.min(2f, v)));
    }
}
