package com.xyrisdev.mist.extension.render.config;

import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record RenderSection(
		boolean enabled,
		@NotNull List<String> prefix,
		@NotNull String processor,
		@NotNull List<String> hoverText
) {

	private static final RenderSection DISABLED = new RenderSection(false, List.of(), "", List.of());

	public static @NotNull RenderSection from(@Nullable ConfigurationSection section) {
		if (section == null) {
			return DISABLED;
		}

		return new RenderSection(
				section.getBoolean("enabled", false),
				section.getStringList("prefix"),
				section.getString("processor", ""),
				section.getStringList("hover_text")
		);
	}
}