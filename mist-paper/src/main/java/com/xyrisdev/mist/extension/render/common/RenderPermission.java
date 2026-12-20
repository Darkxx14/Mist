package com.xyrisdev.mist.extension.render.common;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public final class RenderPermission {

	private static final String PREFIX = "mist.render.";

	public static void register(@NotNull String key) {
		if (Bukkit.getPluginManager().getPermission(PREFIX + key) == null) {
			Bukkit.getPluginManager().addPermission(new Permission(PREFIX + key, PermissionDefault.TRUE));
		}
	}

	public static boolean has(@NotNull Player player, @NotNull String key) {
		return player.hasPermission(PREFIX + key);
	}
}
