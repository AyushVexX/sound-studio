package aai.clearblocks;
import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    public static final String[] NAMES = {"Place", "Break", "Footsteps", "Rain", "Mobs", "Music"};
    public static final String[] STYLES = {"Normal", "Soft", "Crunchy", "Deep"};
    public float[] vol = {1f, 1f, 0.8f, 0.6f, 0.65f, 0.5f};
    public int style = 0;
    public boolean combo = true;
        public boolean boostBreak = false;
    public static transient boolean recording;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("clearblocks.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {}
        return new Config();
    }
    public void save() {
        try { Files.writeString(FILE, new Gson().toJson(this)); } catch (Exception ignored) {}
    }
}
