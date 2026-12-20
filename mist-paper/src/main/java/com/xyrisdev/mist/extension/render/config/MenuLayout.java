package com.xyrisdev.mist.extension.render.config;

import com.xyrisdev.mist.util.logger.MistLogger;
import com.xyrisdev.mist.util.text.TextParser;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public record MenuLayout(
		@NotNull String title,
		@Nullable InventoryType type,
		int rows,
		@NotNull List<Integer> contentSlots,
		@NotNull List<Decoration> decorations
) {

	private static final MenuLayout DEFAULT = new MenuLayout("<player>", null, 0, List.of(), List.of());

	public record Decoration(
			@NotNull Material material,
			@NotNull List<Integer> slots,
			@NotNull String name,
			@NotNull List<String> lore
	) {

		public @NotNull ItemStack item(@NotNull Player viewer) {
			final ItemStack item = new ItemStack(this.material);

			item.editMeta(meta -> {
				meta.displayName(TextParser.parse(viewer, this.name).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
				meta.lore(this.lore.stream()
						.map(line -> TextParser.parse(viewer, line).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
						.toList());
			});

			return item;
		}
	}

	public static @NotNull MenuLayout from(@Nullable ConfigurationSection section) {
		if (section == null) {
			return DEFAULT;
		}

		return new MenuLayout(
				section.getString("title", DEFAULT.title()),
				type(section.getString("type", "")),
				section.getInt("rows", 0),
				slots(section.getStringList("content_slots")),
				decorations(section.getConfigurationSection("decorations"))
		);
	}

	public int slot(int index) {
		if (this.contentSlots.isEmpty()) {
			return index;
		}

		return index < this.contentSlots.size() ? this.contentSlots.get(index) : -1;
	}

	public int size(int items) {
		if (this.rows > 0) {
			return Math.min(this.rows, 6) * 9;
		}

		final int last = this.contentSlots.stream().mapToInt(Integer::intValue).max().orElse(items - 1);

		return Math.clamp((last / 9 + 1) * 9L, 9, 54);
	}

	private static @Nullable InventoryType type(@NotNull String name) {
		if (name.isBlank()) {
			return null;
		}

		try {
			return InventoryType.valueOf(name.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException exception) {
			MistLogger.warn("Unknown menu type in render_menu.yml: " + name);
			return null;
		}
	}

	private static @NotNull List<Integer> slots(@NotNull List<String> entries) {
		final List<Integer> slots = new ArrayList<>();

		for (String entry : entries) {
			try {
				final String[] range = entry.split("-", 2);
				final int from = Integer.parseInt(range[0].trim());
				final int to = range.length > 1 ? Integer.parseInt(range[1].trim()) : from;

				for (int slot = from; slot <= Math.min(to, 53); slot++) {
					slots.add(slot);
				}
			} catch (NumberFormatException exception) {
				MistLogger.warn("Invalid slot in render_menu.yml: " + entry);
			}
		}

		return slots;
	}

	private static @NotNull List<Decoration> decorations(@Nullable ConfigurationSection section) {
		if (section == null) {
			return List.of();
		}

		final List<Decoration> decorations = new ArrayList<>();

		for (String key : section.getKeys(false)) {
			final Material material = Material.matchMaterial(section.getString(key + ".material", ""));

			if (material == null || !material.isItem() || material.isAir()) {
				MistLogger.warn("Invalid material in render_menu.yml: " + key);
				continue;
			}

			decorations.add(new Decoration(
					material,
					slots(section.getStringList(key + ".slots")),
					section.getString(key + ".name", " "),
					section.getStringList(key + ".lore")
			));
		}

		return decorations;
	}
}