package com.xyrisdev.mist.extension.render.inventory.impl.object;

import com.xyrisdev.mist.extension.render.inventory.impl.InventoryRenderService;
import lombok.Builder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

@Builder
public record InventoryRenderRequest(
		@NotNull Player owner,
		@NotNull InventoryRenderType type,
		@NotNull List<ItemStack> items,
		int vault
) {

	public @NotNull UUID capture() {
		final UUID id = UUID.randomUUID();

		final List<ItemStack> filteredItems = items.stream()
				.map(item -> item != null ? item : new ItemStack(Material.AIR))
				.toList();

		final InventoryRenderEntry entry = new InventoryRenderEntry(
				id,
				owner,
				type,
				filteredItems,
				vault
		);

		return InventoryRenderService.get().capture(entry);
	}
}