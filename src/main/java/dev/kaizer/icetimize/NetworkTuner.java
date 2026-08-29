package dev.kaizer.icetimize;

import dev.kaizer.icetimize.mixin.ConnectionAccessor;
import io.netty.channel.Channel;
import io.netty.channel.ChannelOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;

/**
 * Applies low-latency socket options to the active server connection:
 * - TCP_NODELAY: send packets immediately instead of batching them (Nagle off)
 * - IP_TOS 0x10 (low delay): asks routers to prioritize latency over throughput
 *
 * These are honest, safe, client-side tweaks. They can shave a few ms of jitter,
 * but no client mod can change the physical distance to the server.
 */
public final class NetworkTuner {
	private static boolean applied = false;

	private NetworkTuner() {
	}

	/** Force re-application (e.g. after toggling the setting in the menu). */
	public static void reset() {
		applied = false;
	}

	public static void tick(Minecraft client) {
		ClientPacketListener listener = client.getConnection();
		if (listener == null) {
			applied = false;
			return;
		}
		if (applied) {
			return;
		}
		applied = true;

		IcetimizeConfig cfg = IcetimizeConfig.get();
		if (!cfg.enabled || !cfg.lowLatencyNetwork) {
			return;
		}

		try {
			Connection connection = listener.getConnection();
			Channel channel = ((ConnectionAccessor) connection).icetimize$getChannel();
			if (channel != null && channel.isOpen()) {
				channel.config().setOption(ChannelOption.TCP_NODELAY, true);
				try {
					channel.config().setOption(ChannelOption.IP_TOS, 0x10);
				} catch (Exception ignored) {
					// IP_TOS is not supported on every platform/socket type; not critical.
				}
				IcetimizeClient.LOGGER.info("[Icetimize] Low-latency socket options applied.");
			}
		} catch (Exception e) {
			IcetimizeClient.LOGGER.warn("[Icetimize] Could not apply low-latency socket options", e);
		}
	}
}
