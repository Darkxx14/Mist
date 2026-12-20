package com.xyrisdev.mist.extension.render.inventory;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public interface InventoryRender {

	// do NOT rename the key
	@NotNull String key();

	@Nullable List<ItemStack> collect(@NotNull Player player, int number);

	default @NotNull String fill(@NotNull String text, int number) {
		return text;
	}

	default @NotNull Component decorate(@NotNull Component display, @NotNull List<ItemStack> items) {
		return display;
	}

	static @NotNull List<ItemStack> snapshot(ItemStack @NotNull [] contents) {
		final List<ItemStack> items = new ArrayList<>(contents.length);

		for (ItemStack item : contents) {
			items.add(item != null ? item.clone() : null);
		}

		return items;
	}
}