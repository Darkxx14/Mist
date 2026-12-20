package com.xyrisdev.mist.api.share;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Something a player shared in chat, as it was when they shared it.
 *
 * @param id     the id in the chat component's {@code mist:share:<id>} insertion
 * @param type   the share type, such as {@code item} or {@code vault}
 * @param number the number typed with the share, such as the vault number, or 0
 * @param items  copies of the shared items in slot order, empty slots are air
 * @since 1.2.1
 */
public record MistShare(
		@NotNull UUID id,
		@NotNull UUID ownerId,
		@NotNull String ownerName,
		@NotNull String type,
		int number,
		@NotNull List<ItemStack> items
) {}
