package com.xyrisdev.mist.api.event.share;

import com.xyrisdev.mist.api.event.MistEvent;
import com.xyrisdev.mist.api.share.MistShare;
import org.jetbrains.annotations.NotNull;

/**
 * Posted when a player shares something. Usually called off the main thread.
 *
 * @since 1.2.1
 */
public final class MistShareEvent implements MistEvent {

	private final MistShare share;

	public MistShareEvent(@NotNull MistShare share) {
		this.share = share;
	}

	public @NotNull MistShare share() {
		return share;
	}
}
