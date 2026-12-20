package com.xyrisdev.mist.extension.render.inventory.type;

import com.xyrisdev.mist.extension.render.inventory.InventoryRender;
import net.kyori.adventure.text.Component;
import org.atteo.evo.inflector.English;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class ItemRender implements InventoryRender {

    private final boolean pluralize;

    public ItemRender(boolean pluralize) {
        this.pluralize = pluralize;
    }

    @Override
    public @NotNull String key() {
        return "item";
    }

    @Override
    public @Nullable @Unmodifiable List<ItemStack> collect(@NotNull Player player, int number) {
        final ItemStack hand = player.getInventory().getItemInMainHand();

        // empty hand, leave as it is
        return hand.getType().isAir() ? null : List.of(hand.clone());
    }

    @Override
    public @NotNull Component decorate(@NotNull Component display, @NotNull List<ItemStack> items) {
        final ItemStack item = items.getFirst();

        final Component name = name(item);

        return display
                .replaceText(builder -> builder.matchLiteral("<item>").replacement(name))
                .hoverEvent(item);
    }

    private @NotNull Component name(@NotNull ItemStack item) {
        final ItemMeta meta = item.getItemMeta();

        if (!this.pluralize || item.getAmount() == 1 || meta.hasDisplayName() || meta.hasItemName()) {
            return item.effectiveName();
        }

        final String material = Arrays.stream(item.getType().name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));

        // "Oak Planks" already is plural, "Seagrass" only ends like one
        final boolean plural = material.endsWith("s") && !material.endsWith("ss");

        return Component.text(plural ? material : English.plural(material));
    }
}