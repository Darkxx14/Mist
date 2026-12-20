package com.xyrisdev.mist.extension.render.inventory.type;

import com.xyrisdev.mist.extension.render.inventory.InventoryRender;
import com.xyrisdev.mist.hook.impl.AxVaultsHook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class VaultRender implements InventoryRender {

	@Override
	public @NotNull String key() {
		return "vault";
	}

	@Override
	public @Nullable List<ItemStack> collect(@NotNull Player player, int number) {
		return AxVaultsHook.vault(player, number);
	}

	@Override
	public @NotNull String fill(@NotNull String text, int number) {
		return text.replace("<vault>", String.valueOf(number));
	}
}