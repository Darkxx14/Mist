package com.xyrisdev.mist.extension.render.inventory.impl;

import com.xyrisdev.library.menu.Menu;
import com.xyrisdev.mist.api.MistAPI;
import com.xyrisdev.mist.api.event.share.MistShareEvent;
import com.xyrisdev.mist.api.share.MistShare;
import com.xyrisdev.mist.api.share.MistShares;
import com.xyrisdev.mist.extension.render.inventory.impl.cache.InventoryRenderCache;
import com.xyrisdev.mist.extension.render.inventory.impl.object.InventoryRenderEntry;
import com.xyrisdev.mist.Mist;
import com.xyrisdev.mist.config.ConfigType;
import com.xyrisdev.mist.extension.render.config.MenuLayout;
import com.xyrisdev.mist.extension.render.inventory.InventoryRender;
import com.xyrisdev.mist.util.inventory.ShulkerUtil;
import com.xyrisdev.mist.util.text.TextParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

@SuppressWarnings("java:S6548")
public class InventoryRenderService implements MistShares {

	private static final InventoryRenderService INSTANCE = new InventoryRenderService();
	private final InventoryRenderCache cache = new InventoryRenderCache();

	public @NotNull UUID capture(@NotNull Player owner, @NotNull InventoryRender render, @NotNull List<ItemStack> items, int number) {
		final List<ItemStack> filled = items.stream()
				.map(item -> item != null ? item : new ItemStack(Material.AIR))
				.toList();

		final InventoryRenderEntry entry = new InventoryRenderEntry(UUID.randomUUID(), owner, render, filled, number);

		this.cache.put(entry);
		MistAPI.eventBus().post(new MistShareEvent(share(entry)));
		return entry.id();
	}

	@Override
	public @Nullable MistShare get(@NotNull UUID id) {
		final InventoryRenderEntry entry = this.cache.get(id);

		return entry != null ? share(entry) : null;
	}

	private static @NotNull MistShare share(@NotNull InventoryRenderEntry entry) {
		return new MistShare(
				entry.id(),
				entry.owner().getUniqueId(),
				entry.owner().getName(),
				entry.render().key(),
				entry.number(),
				entry.items().stream().map(ItemStack::clone).toList()
		);
	}

	public void limits(@NotNull Duration expiry, int maxPerPlayer) {
		this.cache.limits(expiry, maxPerPlayer);
	}

	public void invalidate(@NotNull Player player) {
		this.cache.invalidate(player);
	}

	public void render(@NotNull Player viewer, @NotNull UUID id) {
		final InventoryRenderEntry entry = this.cache.get(id);

		if (entry == null) {
			return;
		}

		menu(viewer, entry.owner(), entry.render().key(), title -> entry.render().fill(title, entry.number()), entry.items())
				.open(viewer);
	}

	private @NotNull Menu menu(@NotNull Player viewer, @NotNull Player owner, @NotNull String key,
						   @NotNull UnaryOperator<String> placeholders, @NotNull List<ItemStack> items) {
		final MenuLayout layout = MenuLayout.from(Mist.INSTANCE.config()
				.get(ConfigType.RENDER_MENU)
				.getSection(key));

		final Component title = TextParser.parse(owner, placeholders.apply(layout.title()),
				Placeholder.unparsed("player", owner.getName()));

		final Menu menu = layout.type() != null
						? new Menu(layout.type(), title)
						: new Menu(layout.size(items.size()), title);

		fill(menu, layout, items, owner, viewer);
		return menu;
	}

	private void fill(@NotNull Menu menu, @NotNull MenuLayout layout, @NotNull List<ItemStack> items,
					  @NotNull Player owner, @NotNull Player viewer) {
		final int size = menu.getInventory().getSize();

		for (MenuLayout.Decoration decoration : layout.decorations()) {
			final ItemStack item = decoration.item(viewer);

			for (int slot : decoration.slots()) {
				if (slot >= 0 && slot < size) {
					menu.item(slot, item);
				}
			}
		}

		for (int i = 0; i < items.size(); i++) {
			final ItemStack item = items.get(i);
			final int slot = layout.slot(i);

			if (item != null && !item.getType().isAir() && slot >= 0 && slot < size) {
				if (Tag.SHULKER_BOXES.isTagged(item.getType())) {
					menu.item(slot, item, click -> openShulker(viewer, owner, item, menu));
				} else {
					menu.item(slot, item);
				}
			}
		}
	}

	private void openShulker(@NotNull Player viewer, @NotNull Player owner, @NotNull ItemStack shulker, @NotNull Menu parent) {
		final Menu menu = menu(viewer, owner, "shulker_box", UnaryOperator.identity(), ShulkerUtil.contents(shulker));

		menu.onClose(event -> {
			if (event.getReason() == InventoryCloseEvent.Reason.PLAYER) {
				Mist.INSTANCE.scheduler().runAtEntity(viewer, task -> parent.open(viewer));
			}
		});

		Mist.INSTANCE.scheduler().runAtEntity(viewer, task -> menu.open(viewer));
	}

	public static @NotNull InventoryRenderService get() {
		return INSTANCE;
	}
}
