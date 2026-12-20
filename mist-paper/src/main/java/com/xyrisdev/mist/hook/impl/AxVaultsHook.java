package com.xyrisdev.mist.hook.impl;

import com.artillexstudios.axvaults.vaults.Vault;
import com.artillexstudios.axvaults.vaults.VaultManager;
import com.artillexstudios.axvaults.vaults.VaultPlayer;
import com.xyrisdev.mist.hook.MistHook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class AxVaultsHook {

	private static boolean enabled;

	public static @NotNull MistHook hook() {
		return MistHook.builder()
				.plugin("AxVaults")
				.onLoad(plugin -> enabled = true)
				.log(true)
				.success("Hooked into AxVaults")
				.failure("AxVaults not found")
				.build();
	}

	public static @Nullable List<ItemStack> vault(@NotNull Player player, int number) {
		if (!enabled) {
			return null;
		}

		final VaultPlayer owner = VaultManager.getPlayerOrNull(player);

		if (owner == null || !owner.getVaultMap().containsKey(number)) {
			return null;
		}

		final Vault vault = owner.getVault(number);

		if (vault == null) {
			return null;
		}

		final List<ItemStack> items = new ArrayList<>();

		for (ItemStack item : vault.getStorage().getContents()) {
			items.add(item != null ? item.clone() : null);
		}

		return items;
	}
}