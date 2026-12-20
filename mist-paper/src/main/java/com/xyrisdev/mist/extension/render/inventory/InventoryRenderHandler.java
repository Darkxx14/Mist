package com.xyrisdev.mist.extension.render.inventory;

import com.xyrisdev.library.config.CachableConfiguration;
import com.xyrisdev.mist.Mist;
import com.xyrisdev.mist.api.chat.context.ChatContext;
import com.xyrisdev.mist.extension.render.common.RenderHandler;
import com.xyrisdev.mist.extension.render.common.RenderPermission;
import com.xyrisdev.mist.extension.render.config.RenderSection;
import com.xyrisdev.mist.extension.render.inventory.impl.InventoryRenderService;
import com.xyrisdev.mist.extension.render.inventory.type.EnderChestRender;
import com.xyrisdev.mist.extension.render.inventory.type.ItemRender;
import com.xyrisdev.mist.extension.render.inventory.type.PlayerInventoryRender;
import com.xyrisdev.mist.extension.render.inventory.type.ShulkerBoxRender;
import com.xyrisdev.mist.extension.render.inventory.type.VaultRender;
import com.xyrisdev.mist.util.text.TextParser;
import com.xyrisdev.mist.util.time.DurationParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class InventoryRenderHandler implements RenderHandler {

	private final List<Entry> entries;
	private final Duration expiry;

	public InventoryRenderHandler(@NotNull CachableConfiguration config) {
		this.expiry = DurationParser.parse(config.getString("share_expiry", "10 minutes"));
		InventoryRenderService.get().limits(this.expiry, config.getInt("shares_per_player", 5));

		final List<InventoryRender> renders = List.of(
				new PlayerInventoryRender(),
				new ItemRender(config.getBoolean("pluralize_items")),
				new EnderChestRender(),
				new VaultRender(),
				new ShulkerBoxRender()
		);

		renders.forEach(render -> RenderPermission.register(render.key()));

		this.entries = renders.stream()
				.map(render -> new Entry(render, RenderSection.from(config.getSection(render.key()))))
				.filter(entry -> entry.section().enabled())
				.toList();
	}

	@Override
	public void handle(@NotNull ChatContext ctx) {
		final String message = ctx.plain();

		for (Entry entry : this.entries) {
			for (String prefix : entry.section().prefix()) {
				for (Match match : matches(message, prefix)) {
					share(ctx, entry, match);
				}
			}
		}
	}

	private void share(@NotNull ChatContext ctx, @NotNull Entry entry, @NotNull Match match) {
		final Player player = ctx.sender();
		if (!RenderPermission.has(player, entry.render().key())) {
			return;
		}

		final List<ItemStack> items = entry.render().collect(player, match.number());

		if (items == null) {
			return;
		}

		final UUID id = InventoryRenderService.get().capture(player, entry.render(), items, match.number());

		final Component display = entry.render().decorate(display(player, entry, id, match.number()), items);

		replace(ctx, match, display);
	}

	private static void replace(@NotNull ChatContext ctx, @NotNull Match match, @NotNull Component text) {
		ctx.message(ctx.message().replaceText(builder -> builder.matchLiteral(match.text()).replacement(text)));
	}

	private static @NotNull List<Match> matches(@NotNull String message, @NotNull String prefix) {
		final int at = prefix.indexOf("$num");

		if (at < 0) {
			return message.contains(prefix) ? List.of(new Match(prefix, 0)) : List.of();
		}

		final Matcher matcher = Pattern.compile(
				Pattern.quote(prefix.substring(0, at)) + "([1-9][0-9]{0,2})" + Pattern.quote(prefix.substring(at + 4))
		).matcher(message);
		final List<Match> matches = new ArrayList<>();

		while (matcher.find()) {
			final Match match = new Match(matcher.group(), Integer.parseInt(matcher.group(1)));

			if (!matches.contains(match)) {
				matches.add(match);
			}
		}

		return matches;
	}

	private @NotNull Component display(@NotNull Player player, @NotNull Entry entry, @NotNull UUID id, int number) {
		final RenderSection section = entry.section();
		final Component display = TextParser.parse(player, entry.render().fill(section.processor(), number))
				.clickEvent(ClickEvent.callback(
						audience -> {
							if (audience instanceof Player clicker) {
								Mist.INSTANCE.scheduler().runAtEntity(clicker, task ->
										InventoryRenderService.get().render(clicker, id)
								);
							}
						},
						ClickCallback.Options.builder()
								.uses(ClickCallback.UNLIMITED_USES)
								.lifetime(this.expiry)
								.build()
				))

				.insertion("mist:share:" + id);

		if (section.hoverText().isEmpty()) {
			return display;
		}

		return display.hoverEvent(HoverEvent.showText(Component.join(
				JoinConfiguration.separator(Component.newline()),
				section.hoverText().stream()
						.map(line -> TextParser.parse(player, entry.render().fill(line, number)))
						.toList()
		)));
	}

	private record Entry(@NotNull InventoryRender render, @NotNull RenderSection section) {}

	private record Match(@NotNull String text, int number) {}
}