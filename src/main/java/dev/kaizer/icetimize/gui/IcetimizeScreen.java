package dev.kaizer.icetimize.gui;

import dev.kaizer.icetimize.IcetimizeConfig;
import dev.kaizer.icetimize.NetworkTuner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/**
 * The Icetimize settings menu. Opened with the U key (rebindable in Controls).
 */
public class IcetimizeScreen extends Screen {
	private static final int WIDGET_WIDTH = 150;
	private static final int WIDGET_HEIGHT = 20;
	private static final int GAP = 4;

	private final Screen parent;

	public IcetimizeScreen(Screen parent) {
		super(Component.literal("Icetimize"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		IcetimizeConfig cfg = IcetimizeConfig.get();

		int leftX = this.width / 2 - WIDGET_WIDTH - 5;
		int rightX = this.width / 2 + 5;
		int startY = 40;
		int step = WIDGET_HEIGHT + GAP;

		// --- Left column: IceView + network ---
		int y = startY;
		addToggle(leftX, y, "Icetimize", () -> cfg.enabled, v -> {
			cfg.enabled = v;
			NetworkTuner.reset();
		});
		y += step;
		addToggle(leftX, y, "Extended render distance", () -> cfg.extendedRenderDistance,
				v -> cfg.extendedRenderDistance = v);
		y += step;
		this.addRenderableWidget(new IntSlider(leftX, y, WIDGET_WIDTH, WIDGET_HEIGHT,
				"IceView distance", 8, 64, cfg.renderDistanceChunks,
				v -> cfg.renderDistanceChunks = v, " chunks"));
		y += step;
		addToggle(leftX, y, "Keep explored chunks", () -> cfg.chunkRetention,
				v -> cfg.chunkRetention = v);
		y += step;
		addToggle(leftX, y, "Low-latency network", () -> cfg.lowLatencyNetwork, v -> {
			cfg.lowLatencyNetwork = v;
			NetworkTuner.reset();
		});

		// --- Right column: FPS ---
		y = startY;
		addToggle(rightX, y, "Entity culling", () -> cfg.cullEntities, v -> cfg.cullEntities = v);
		y += step;
		this.addRenderableWidget(new IntSlider(rightX, y, WIDGET_WIDTH, WIDGET_HEIGHT,
				"Entity cull distance", 16, 256, cfg.entityCullDistance,
				v -> cfg.entityCullDistance = v, " blocks"));
		y += step;
		addToggle(rightX, y, "Particle culling", () -> cfg.cullParticles, v -> cfg.cullParticles = v);
		y += step;
		this.addRenderableWidget(new IntSlider(rightX, y, WIDGET_WIDTH, WIDGET_HEIGHT,
				"Particle cull distance", 8, 128, cfg.particleCullDistance,
				v -> cfg.particleCullDistance = v, " blocks"));
		y += step;
		addToggle(rightX, y, "Dynamic FPS (unfocused)", () -> cfg.dynamicFps, v -> cfg.dynamicFps = v);

		// --- Bottom row ---
		int bottomY = startY + step * 5 + 12;
		addToggle(leftX, bottomY, "Entity shadows",
				() -> Minecraft.getInstance().options.entityShadows().get(),
				v -> Minecraft.getInstance().options.entityShadows().set(v));
		this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(rightX, bottomY, WIDGET_WIDTH, WIDGET_HEIGHT)
				.build());
	}

	private void addToggle(int x, int y, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
		Button button = Button.builder(toggleText(label, getter.get()), b -> {
			boolean next = !getter.get();
			setter.accept(next);
			b.setMessage(toggleText(label, next));
		}).bounds(x, y, WIDGET_WIDTH, WIDGET_HEIGHT).build();
		this.addRenderableWidget(button);
	}

	private static Component toggleText(String label, boolean on) {
		return Component.literal(label + ": " + (on ? "§aON" : "§cOFF"));
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFF7FDBFF);
		guiGraphics.drawCenteredString(this.font,
				Component.literal("§7Changes apply instantly and are saved when you close this menu."),
				this.width / 2, this.height - 24, 0xFFAAAAAA);
	}

	@Override
	public void onClose() {
		IcetimizeConfig.save();
		Minecraft.getInstance().setScreen(this.parent);
	}

	/** Simple integer slider built on the vanilla slider widget. */
	private static class IntSlider extends AbstractSliderButton {
		private final String label;
		private final String unit;
		private final int min;
		private final int max;
		private final IntConsumer onChange;

		IntSlider(int x, int y, int width, int height, String label, int min, int max,
				int current, IntConsumer onChange, String unit) {
			super(x, y, width, height, Component.empty(),
					(double) (current - min) / (double) (max - min));
			this.label = label;
			this.min = min;
			this.max = max;
			this.onChange = onChange;
			this.unit = unit;
			updateMessage();
		}

		private int currentValue() {
			return (int) Math.round(this.min + this.value * (this.max - this.min));
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(this.label + ": " + currentValue() + this.unit));
		}

		@Override
		protected void applyValue() {
			this.onChange.accept(currentValue());
		}
	}
}
