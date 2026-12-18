package com.xyrisdev.mist.extension.format.entry;

import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record ClickAction(
		@NotNull Type type,
		@NotNull String value
) {

	public static @Nullable Type parseType(@NotNull String raw) {
		final String normalized = raw.trim()
								 .toUpperCase()
								 .replace(' ', '_')
								 .replace('-', '_');

		for (Type type : Type.values()) {
			if (type.name().equals(normalized)) {
				return type;
			}
		}

		return null;
	}

	public @Nullable ClickEvent toEvent(@NotNull String resolvedValue) {
		return switch (type) {
			case OPEN_URL -> ClickEvent.openUrl(resolvedValue);
			case RUN_COMMAND -> ClickEvent.runCommand(resolvedValue);
			case SUGGEST_COMMAND -> ClickEvent.suggestCommand(resolvedValue);
			case COPY_TO_CLIPBOARD -> ClickEvent.copyToClipboard(resolvedValue);
			case CHANGE_PAGE -> {
				try {
					yield ClickEvent.changePage(Integer.parseInt(resolvedValue.trim()));
				} catch (NumberFormatException ignored) {
					yield null;
				}
			}
		};
	}

	public enum Type {
		OPEN_URL,
		RUN_COMMAND,
		SUGGEST_COMMAND,
		COPY_TO_CLIPBOARD,
		CHANGE_PAGE
	}
}
