package dev.kaizer.icetimize;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Icetimize settings, stored as JSON in the config folder (config/icetimize.json).
 */
public class IcetimizeConfig {
	// Master switch
	public boolean enabled = true;

	// --- IceView (extended render distance, Bobby-lite) ---
	public boolean extendedRenderDistance = true;
	/** Target render distance in chunks (also used as the chunk-retention radius). */
	public int renderDistanceChunks = 32;
	/** Keep chunks the server unloads so already-explored terrain stays visible. */
	public boolean chunkRetention = true;

	// --- FPS optimizations ---
	public boolean cullEntities = true;
	/** Entities farther than this many blocks are not rendered (players are never culled). */
	public int entityCullDistance = 64;
	public boolean cullParticles = true;
	/** Particles farther than this many blocks are never spawned. */
	public int particleCullDistance = 48;
	/** Drop the FPS cap while the game window is unfocused. */
	public boolean dynamicFps = true;
	public int unfocusedFps = 10;

	// --- Ping / latency ---
	/** Applies TCP_NODELAY + low-delay IP TOS to the server connection. */
	public boolean lowLatencyNetwork = true;

	private static IcetimizeConfig INSTANCE;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static IcetimizeConfig get() {
		if (INSTANCE == null) {
			load();
		}
		return INSTANCE;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("icetimize.json");
	}

	public static void load() {
		try {
			Path path = path();
			if (Files.exists(path)) {
				INSTANCE = GSON.fromJson(Files.readString(path), IcetimizeConfig.class);
			}
		} catch (Exception e) {
			IcetimizeClient.LOGGER.warn("[Icetimize] Failed to read config, using defaults", e);
		}
		if (INSTANCE == null) {
			INSTANCE = new IcetimizeConfig();
			save();
		}
		clamp();
	}

	public static void save() {
		try {
			Files.writeString(path(), GSON.toJson(get()));
		} catch (IOException e) {
			IcetimizeClient.LOGGER.warn("[Icetimize] Failed to save config", e);
		}
	}

	private static void clamp() {
		IcetimizeConfig c = get();
		c.renderDistanceChunks = Math.max(8, Math.min(64, c.renderDistanceChunks));
		c.entityCullDistance = Math.max(16, Math.min(256, c.entityCullDistance));
		c.particleCullDistance = Math.max(8, Math.min(128, c.particleCullDistance));
		c.unfocusedFps = Math.max(5, Math.min(60, c.unfocusedFps));
	}
}
