package com.xyrisdev.mist.extension.render.inventory;

import com.xyrisdev.mist.Mist;
import com.xyrisdev.mist.api.chat.context.ChatContext;
import com.xyrisdev.mist.hook.impl.AxVaultsHook;
import com.xyrisdev.mist.extension.render.inventory.impl.InventoryRenderService;
import net.kyori.adventure.text.event.ClickCallback;
import java.time.Duration;
import com.xyrisdev.mist.api.chat.extension.ExtensionHandler;
import com.xyrisdev.mist.extension.render.common.RenderHandler;
import com.xyrisdev.mist.extension.render.config.RenderConfiguration;
import com.xyrisdev.mist.extension.render.inventory.impl.object.InventoryRenderRequest;
import com.xyrisdev.mist.extension.render.inventory.impl.object.InventoryRenderType;
import com.xyrisdev.mist.util.inventory.ShulkerUtil;
import com.xyrisdev.mist.util.text.TextParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.atteo.evo.inflector.English;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.UUID;
import java.util.stream.Collectors;

// todo: make menus configurable
@SuppressWarnings("java:S1135")
public record InventoryRenderHandler(@NotNull RenderConfiguration config) implements RenderHandler {

	@ExtensionHandler
	public void handle(@NotNull ChatContext ctx) {
		final String message = ctx.plain();
		final Player player = ctx.sender();

		if (this.config.inventory().enabled()) {
			for (String prefix : this.config.inventory().prefix()) {
				if (message.contains(prefix)) {
					render(ctx, player, InventoryRenderType.INVENTORY, this.config.inventory().processor(), prefix);
				}
			}
		}

		if (this.config.item().enabled()) {
			for (String prefix : this.config.item().prefix()) {
				if (message.contains(prefix)) {
					render(ctx, player, InventoryRenderType.ITEM, this.config.item().processor(), prefix);
				}
			}
		}

		if (this.config.enderChest().enabled()) {
			for (String prefix : this.config.enderChest().prefix()) {
				if (message.contains(prefix)) {
					render(ctx, player, InventoryRenderType.ENDER_CHEST, this.config.enderChest().processor(), prefix);
				}
			}
		}

		if (this.config.vault().enabled()) {
			for (String prefix : this.config.vault().prefix()) {
				renderVaults(ctx, player, message, prefix);
			}
		}

		if (this.config.shulkerBox().enabled()) {
			for (String prefix : this.config.shulkerBox().prefix()) {
				if (message.contains(prefix)) {
					render(ctx, player, InventoryRenderType.SHULKER_BOX, this.config.shulkerBox().processor(), prefix);
				}
			}
		}
	}

	/** Every number typed with the prefix, such as <pv1> and <pv2>. Unknown vaults stay as typed. */
	private void renderVaults(@NotNull ChatContext ctx, @NotNull Player player, @NotNull String message, @NotNull String prefix) {
		final int at = prefix.indexOf("$num");

		if (at < 0) {
			return;
		}

		final Matcher matcher = Pattern.compile(
				Pattern.quote(prefix.substring(0, at)) + "([1-9][0-9]{0,2})" + Pattern.quote(prefix.substring(at + 4))
		).matcher(message);
		final Set<String> done = new HashSet<>();

		while (matcher.find()) {
			if (!done.add(matcher.group())) {
				continue;
			}

			final int number = Integer.parseInt(matcher.group(1));
			final List<ItemStack> items = AxVaultsHook.vault(player, number);

			if (items != null) {
				share(ctx, player, InventoryRenderType.VAULT, this.config.vault().processor(), matcher.group(), items, number);
			}
		}
	}

	private void render(@NotNull ChatContext ctx, @NotNull Player player, @NotNull InventoryRenderType type, @NotNull String processor, @NotNull String prefix) {
		share(ctx, player, type, processor, prefix, collect(player, type), 0);
	}

	private void share(@NotNull ChatContext ctx, @NotNull Player player, @NotNull InventoryRenderType type, @NotNull String processor,
					   @NotNull String prefix, @NotNull List<ItemStack> items, int vault) {

		final UUID id = InventoryRenderRequest.builder()
				.owner(player)
				.type(type)
				.items(items)
				.vault(vault)
				.build()
				.capture();

		final List<String> hoverText = switch (type) {
			case INVENTORY -> this.config.inventory().hoverText();
			case ITEM -> List.of();
			case ENDER_CHEST -> this.config.enderChest().hoverText();
			case SHULKER_BOX -> this.config.shulkerBox().hoverText();
			case VAULT -> this.config.vault().hoverText().stream()
					.map(line -> line.replace("<vault>", String.valueOf(vault)))
					.toList();
		};

		final Component display = displayComponent(
				player,
				type,
				processor.replace("<vault>", String.valueOf(vault)),
				id,
				items,
				hoverText
		);

		ctx.message(ctx.message().replaceText(builder ->
				builder.matchLiteral(prefix).replacement(display)
		));
	}

	private @NotNull List<ItemStack> collect(@NotNull Player player, @NotNull InventoryRenderType type) {
		return switch (type) {
			case INVENTORY -> {
				final List<ItemStack> items = new ArrayList<>();

				for (ItemStack item : player.getInventory().getContents()) {
					items.add(item != null ? item.clone() : null);
				}

				yield items;
			}

			case ITEM -> List.of(player.getInventory().getItemInMainHand().clone());

			case ENDER_CHEST -> {
				final List<ItemStack> items = new ArrayList<>();

				for (ItemStack item : player.getEnderChest().getContents()) {
					items.add(item != null ? item.clone() : null);
				}

				yield items;
			}

			case VAULT -> List.of(); // read by renderVaults

			case SHULKER_BOX -> {
				final ItemStack hand = player.getInventory().getItemInMainHand();

				if (hand.getType().name().contains("SHULKER_BOX")) {
					yield ShulkerUtil.contents(hand);
				}

				yield List.of();
			}
		};
	}

	private @NotNull Component displayComponent(
			@NotNull Player player, @NotNull InventoryRenderType type,
			@NotNull String processor, @NotNull UUID id,
			@NotNull List<ItemStack> items, @NotNull List<String> hoverText
	) {
		Component result = TextParser.parse(player, processor)
				.clickEvent(
						ClickEvent.callback(
									audience -> {
										if (audience instanceof Player clicker) {
											Mist.INSTANCE.scheduler().runAtEntity(clicker, task ->
													InventoryRenderService.get().render(clicker, id)
											);
										}
									},
									ClickCallback.Options.builder()
											.uses(ClickCallback.UNLIMITED_USES)
											.lifetime(Duration.ofHours(1))
											.build()
							)
				);

		// discordchat finds the share by this; shift-clicking it only pastes the text
		result = result.insertion("mist:share:" + id);

		if (type == InventoryRenderType.ITEM && !items.isEmpty()) {
			final ItemStack item = items.getFirst();

			if (item != null && !item.getType().isAir()) {
				final int amount = item.getAmount();

				final Component itemName = item.hasItemMeta() && item.getItemMeta().hasDisplayName()
						? item.getItemMeta().displayName()
						: item.hasItemMeta() && item.getItemMeta().hasItemName()
						  ? item.getItemMeta().itemName()
						  : Component.text(
						English.plural(
								Arrays.stream(item.getType().name().split("_"))
										.map(word -> word.charAt(0) + word.substring(1).toLowerCase())
										.collect(Collectors.joining(" ")),
								amount
						)
				);

				result = result.replaceText(builder ->
						builder.matchLiteral("<item>").replacement(itemName)
				);

				return result.hoverEvent(item);
			}
		}

		if (!hoverText.isEmpty()) {
			final Component hover = Component.join(
					JoinConfiguration.separator(Component.newline()),
					hoverText.stream()
							.map(line -> TextParser.parse(player, line))
							.toList()
			);

			result = result.hoverEvent(HoverEvent.showText(hover));
		}

		return result;
	}
}
