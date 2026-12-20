package com.xyrisdev.mist.extension.render.inventory.type;

import com.xyrisdev.mist.extension.render.inventory.InventoryRender;
import com.xyrisdev.mist.util.inventory.ShulkerUtil;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ShulkerBoxRender implements InventoryRender {

	@Override
	public @NotNull String key() {
		return "shulker_box";
	}

	@Override
	public @Nullable List<ItemStack> collect(@NotNull Player player, int number) {
		final ItemStack hand = player.getInventory().getItemInMainHand();

		// no shulker in hand, leave as it is
		return Tag.SHULKER_BOXES.isTagged(hand.getType())
				? ShulkerUtil.contents(hand)
				: null;
	}
}