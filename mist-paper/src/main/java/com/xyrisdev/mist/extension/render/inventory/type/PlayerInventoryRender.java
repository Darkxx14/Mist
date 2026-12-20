package com.xyrisdev.mist.extension.render.inventory.type;

import com.xyrisdev.mist.extension.render.inventory.InventoryRender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class PlayerInventoryRender implements InventoryRender {

	@Override
	public @NotNull String key() {
		return "inventory";
	}

	@Override
	public @NotNull List<ItemStack> collect(@NotNull Player player, int number) {
		return InventoryRender.snapshot(player.getInventory().getContents());
	}
}