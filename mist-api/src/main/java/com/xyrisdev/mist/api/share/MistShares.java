package com.xyrisdev.mist.api.share;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Looks up the shares players made in chat.
 *
 * @since 1.2.1
 */
public interface MistShares {

	/**
	 * @return the share, or null if it expired, its owner left or it never existed
	 */
	@Nullable MistShare get(@NotNull UUID id);
}
