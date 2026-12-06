package com.vanillatitlerestore.client;

import com.vanillatitlerestore.VanillaTitleRestore;
import com.vanillatitlerestore.config.Colors;
import com.vanillatitlerestore.config.Config;
import com.vanillatitlerestore.config.ConfigManager;
import com.vanillatitlerestore.config.SourceMode;
import com.vanillatitlerestore.resource.ResourceSources;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;

/**
 * Mod Menu configuration screen.
 *
 * <p>One centred column in the style of the vanilla options screens: the English
 * feature name on the left, the controls aligned in a single column on the
 * right, and a thin separator between the feature groups. All labels come from
 * the language files (feature names stay English, helper labels are localised).</p>
 */
public final class ConfigScreen extends Screen {
	private static final int MAX_CONTENT_WIDTH = 400;
	private static final int ROW_HEIGHT = 18;
	private static final int ROW_PITCH = 20;
	private static final int GROUP_GAP = 3;
	private static final int ROWS = 8;
	private static final int TOGGLE_WIDTH = 60;
	private static final int WIDE_MODE_WIDTH = 128;
	private static final int WIDE_PACK_WIDTH = 100;
	private static final int NARROW_MODE_WIDTH = 112;
	private static final int NARROW_PACK_WIDTH = 84;
	private static final int CONTROL_GAP = 4;
	private static final int SUB_LABEL_INDENT = 10;
	private static final int COLOUR_EDIT_WIDTH = 80;
	private static final int COLOUR_SWATCH_WIDTH = 14;

	private final Screen parent;
	private Config draft;

	private List<String> packIds = List.of();
	private Map<String, String> packNames = Map.of();

	private EditBox colourBox;
	private int tickCounter;
	private int statusTicks;
	private boolean rebuildPending;

	private int contentWidth;
	private int left;
	private int controlX;
	private int modeWidth;
	private int packWidth;
	private int topOffset;
	private final int[] rowY = new int[ROWS];
	private int buttonY;

	public ConfigScreen(Screen parent) {
		super(Component.translatable("vtr.config.title"));
		this.parent = parent;
		this.draft = VanillaTitleRestore.config().copy();
	}

	@Override
	protected void init() {
		this.reloadPacks();
		this.layout();

		this.addToggle(this.rowY[0], this.draft.splashText.enabled, "vtr.option.splash",
			value -> this.draft.splashText.enabled = value);

		this.colourBox = new EditBox(this.font, this.controlX + COLOUR_SWATCH_WIDTH + 4, this.rowY[1],
			COLOUR_EDIT_WIDTH, ROW_HEIGHT, Component.translatable("vtr.option.splash_colour"));
		this.colourBox.setMaxLength(9);
		this.colourBox.setHint(Component.translatable("vtr.hint.colour"));
		this.colourBox.setValue(this.draft.splashText.color);
		this.colourBox.setResponder(value -> this.draft.splashText.color = value);
		this.addRenderableWidget(this.colourBox);

		this.addSourceRow(this.rowY[2], this.draft.splashText.source);

		this.addToggle(this.rowY[3], this.draft.panorama.enabled, "vtr.option.panorama",
			value -> this.draft.panorama.enabled = value);

		this.addSourceRow(this.rowY[4], this.draft.panorama.textureSource);

		this.addToggle(this.rowY[5], this.draft.panorama.restoreOverlay, "vtr.option.overlay",
			value -> this.draft.panorama.restoreOverlay = value);

		this.addSourceRow(this.rowY[6], this.draft.panorama.overlaySource);

		this.addToggle(this.rowY[7], this.draft.panorama.restoreBlur, "vtr.option.blur",
			value -> this.draft.panorama.restoreBlur = value);

		int buttonWidth = (this.contentWidth - 8) / 3;
		int gap = (this.contentWidth - buttonWidth * 3) / 2;

		this.addRenderableWidget(Button.builder(Component.translatable("vtr.button.save"), button -> this.save())
			.bounds(this.left, this.buttonY, buttonWidth, 20)
			.build());

		this.addRenderableWidget(Button.builder(Component.translatable("vtr.button.reload"), button -> this.reload())
			.bounds(this.left + buttonWidth + gap, this.buttonY, buttonWidth, 20)
			.build());

		this.addRenderableWidget(Button.builder(Component.translatable("vtr.button.done"), button -> this.onClose())
			.bounds(this.left + (buttonWidth + gap) * 2, this.buttonY, buttonWidth, 20)
			.build());
	}

	private void layout() {
		this.contentWidth = Math.min(MAX_CONTENT_WIDTH, this.width - 24);
		this.left = (this.width - this.contentWidth) / 2;

		boolean narrow = this.contentWidth < 380;
		this.modeWidth = narrow ? NARROW_MODE_WIDTH : WIDE_MODE_WIDTH;
		this.packWidth = narrow ? NARROW_PACK_WIDTH : WIDE_PACK_WIDTH;

		int controls = this.modeWidth + CONTROL_GAP + this.packWidth;
		this.controlX = this.left + Math.max(120, this.contentWidth - controls);

		this.topOffset = Math.max(4, (this.height - 232) / 2);

		int y = this.topOffset + 21;

		for (int i = 0; i < ROWS; i++) {
			this.rowY[i] = y;
			y += ROW_PITCH;

			if (i == 2 || i == 4 || i == 6) {
				y += GROUP_GAP;
			}
		}

		this.buttonY = this.rowY[ROWS - 1] + ROW_HEIGHT + 10;
	}

	private void addToggle(int y, boolean value, String labelKey, java.util.function.Consumer<Boolean> setter) {
		this.addRenderableWidget(CycleButton.onOffBuilder(value)
			.displayOnlyValue()
			.create(this.controlX, y, TOGGLE_WIDTH, ROW_HEIGHT, Component.translatable(labelKey),
				(button, newValue) -> setter.accept(newValue)));
	}

	private void addSourceRow(int y, Config.Source source) {
		SourceMode mode = source.mode();

		CycleButton<SourceMode> modeButton = this.addRenderableWidget(
			CycleButton.builder(ConfigScreen::formatMode, mode)
				.withValues(SourceMode.values())
				.displayOnlyValue()
				.create(this.controlX, y, this.modeWidth, ROW_HEIGHT, Component.translatable("vtr.option.source"),
					(button, value) -> {
						source.mode = value.name();

						if (value == SourceMode.SPECIFIC_PACK && isBlank(source.pack) && !this.packIds.isEmpty()) {
							source.pack = this.packIds.get(0);
						}

						this.rebuildPending = true;
					}));
		modeButton.setTooltip(Tooltip.create(Component.translatable("vtr.tooltip.source")));

		// The pack selector only exists in "Specific Resource Pack" mode, so it
		// cannot be misread as a setting of the other modes.
		if (mode == SourceMode.SPECIFIC_PACK) {
			this.addPackRow(y, source);
		}
	}

	private void addPackRow(int y, Config.Source source) {
		CycleButton<String> packButton = this.addRenderableWidget(
			CycleButton.builder(this::formatPack, this.packInitial(source.pack))
				.withValues(this.packValues(source.pack))
				.displayOnlyValue()
				.create(this.controlX + this.modeWidth + CONTROL_GAP, y, this.packWidth, ROW_HEIGHT,
					Component.translatable("vtr.option.pack"),
					(button, value) -> {
						source.pack = value;
						button.setTooltip(Tooltip.create(this.packTooltip(value)));
					}));

		packButton.setTooltip(Tooltip.create(this.packTooltip(packButton.getValue())));
		packButton.active = !this.packIds.isEmpty();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		this.drawPanel(graphics);

		super.extractRenderState(graphics, mouseX, mouseY, partialTick);

		graphics.text(this.font, this.title, (this.width - this.font.width(this.title)) / 2, this.topOffset, 0xFFFFFFFF);

		this.drawLabel(graphics, "vtr.option.splash", 0, 0xFFFFFFFF, 0);
		this.drawLabel(graphics, "vtr.option.splash_colour", 1, 0xFFA8A8A8, SUB_LABEL_INDENT);
		this.drawLabel(graphics, "vtr.option.splash_source", 2, 0xFFA8A8A8, SUB_LABEL_INDENT);
		this.drawLabel(graphics, "vtr.option.panorama", 3, 0xFFFFFFFF, 0);
		this.drawLabel(graphics, "vtr.option.panorama_source", 4, 0xFFA8A8A8, SUB_LABEL_INDENT);
		this.drawLabel(graphics, "vtr.option.overlay", 5, 0xFFFFFFFF, 0);
		this.drawLabel(graphics, "vtr.option.overlay_source", 6, 0xFFA8A8A8, SUB_LABEL_INDENT);
		this.drawLabel(graphics, "vtr.option.blur", 7, 0xFFFFFFFF, 0);

		this.drawSeparator(graphics, 2);
		this.drawSeparator(graphics, 4);
		this.drawSeparator(graphics, 6);

		int swatchY = this.rowY[1] + 2;
		int swatchColour = Colors.parse(this.draft.splashText.color, Colors.VANILLA_YELLOW);
		graphics.fill(this.controlX, swatchY, this.controlX + COLOUR_SWATCH_WIDTH, swatchY + COLOUR_SWATCH_WIDTH, swatchColour);

		if (this.statusTicks > 0) {
			Component status = Component.translatable("vtr.status.saved");
			graphics.text(this.font, status, (this.width - this.font.width(status)) / 2, this.buttonY + 24, 0xFF55FF55);
		}
	}

	private void drawPanel(GuiGraphicsExtractor graphics) {
		int x0 = this.left - 8;
		int x1 = this.left + this.contentWidth + 8;
		int y0 = this.topOffset + 13;
		int y1 = Math.min(this.height - 2, this.rowY[ROWS - 1] + 62);

		graphics.fill(x0, y0, x1, y1, 0x66000000);
		graphics.fill(x0, y0, x1, y0 + 1, 0xFF101010);
		graphics.fill(x0, y1 - 1, x1, y1, 0xFF101010);
		graphics.fill(x0, y0, x0 + 1, y1, 0xFF101010);
		graphics.fill(x1 - 1, y0, x1, y1, 0xFF101010);
	}

	private void drawLabel(GuiGraphicsExtractor graphics, String key, int row, int colour, int indent) {
		graphics.text(this.font, Component.translatable(key), this.left + 4 + indent, this.rowY[row] + 5, colour);
	}

	private void drawSeparator(GuiGraphicsExtractor graphics, int row) {
		int y = this.rowY[row] + ROW_HEIGHT + (GROUP_GAP + 2) / 2;
		graphics.fill(this.left + 8, y, this.left + this.contentWidth - 8, y + 1, 0x30FFFFFF);
	}

	@Override
	public void tick() {
		if (this.statusTicks > 0) {
			this.statusTicks--;
		}

		if (this.rebuildPending) {
			this.rebuildPending = false;
			this.rebuildWidgets();
			return;
		}

		// The enabled pack list can change while the game is running; refresh the
		// options instead of showing a stale selection.
		if (++this.tickCounter % 20 == 0 && !ResourceSources.enabledPackIds().equals(this.packIds)) {
			this.rebuildWidgets();
		}
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	private void save() {
		this.draft.splashText.color = Colors.toHex(Colors.parse(this.draft.splashText.color, Colors.VANILLA_YELLOW));
		normalise(this.draft.splashText.source);
		normalise(this.draft.panorama.textureSource);
		normalise(this.draft.panorama.overlaySource);

		ConfigManager.save(this.draft);
		this.colourBox.setValue(this.draft.splashText.color);
		this.statusTicks = 40;
	}

	private void reload() {
		ConfigManager.load();
		this.draft = VanillaTitleRestore.config().copy();
		this.statusTicks = 0;
		this.rebuildPending = false;
		this.rebuildWidgets();
	}

	private static void normalise(Config.Source source) {
		source.mode = source.mode().name();
	}

	private void reloadPacks() {
		List<Pack> packs = ResourceSources.enabledPacks();
		List<String> ids = new ArrayList<>(packs.size());
		Map<String, String> names = new HashMap<>();

		for (Pack pack : packs) {
			ids.add(pack.getId());
			names.put(pack.getId(), pack.getTitle().getString());
		}

		this.packIds = List.copyOf(ids);
		this.packNames = Map.copyOf(names);
	}

	private List<String> packValues(String current) {
		List<String> values = new ArrayList<>(this.packIds);

		if (values.isEmpty() || isBlank(current)) {
			if (!values.contains("")) {
				values.add(0, "");
			}
		} else if (!values.contains(current)) {
			// Keep a configured pack selectable even if it is currently disabled.
			values.add(0, current);
		}

		return List.copyOf(values);
	}

	private String packInitial(String current) {
		List<String> values = this.packValues(current);
		return values.contains(current) ? current : values.get(0);
	}

	private Component formatPack(String id) {
		if (isBlank(id)) {
			return Component.translatable("vtr.pack.none");
		}

		String name = this.packNames.get(id);

		if (name == null) {
			return Component.translatable("vtr.pack.unavailable", this.font.plainSubstrByWidth(id, this.packWidth - 34));
		}

		return Component.literal(this.font.plainSubstrByWidth(name, this.packWidth - 12));
	}

	private Component packTooltip(String id) {
		if (isBlank(id)) {
			return Component.translatable("vtr.tooltip.pack_empty");
		}

		String name = this.packNames.getOrDefault(id, id);
		return Component.translatable("vtr.tooltip.pack", name);
	}

	private static boolean isBlank(String value) {
		return value == null || value.isEmpty();
	}

	private static Component formatMode(SourceMode mode) {
		return switch (mode) {
			case VANILLA -> Component.translatable("vtr.source.vanilla");
			case FOLLOW -> Component.translatable("vtr.source.follow");
			case SPECIFIC_PACK -> Component.translatable("vtr.source.specific");
		};
	}
}
