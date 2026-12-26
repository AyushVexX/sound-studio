package aai.clearblocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ClearBlocks implements ClientModInitializer {
    private static boolean hudWasHidden;

    @Override public void onInitializeClient() {
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("clearblocks", "main"));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.clearblocks.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));
        KeyBinding rec = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.clearblocks.record", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, cat));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new StudioScreen());
            while (rec.wasPressed()) toggleRecording(client);
        });
    }
    static void toggleRecording(MinecraftClient client) {
        Config.recording = !Config.recording;
        if (Config.recording) { hudWasHidden = client.options.hudHidden; client.options.hudHidden = true; }
        else client.options.hudHidden = hudWasHidden;
        if (client.player != null) client.player.sendMessage(Text.literal(Config.recording ? "§c● Recording mode ON" : "§7Recording mode OFF"), true);
    }
}
