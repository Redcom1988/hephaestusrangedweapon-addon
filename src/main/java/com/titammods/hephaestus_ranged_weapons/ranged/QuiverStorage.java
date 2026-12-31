package com.titammods.hephaestus_ranged_weapons.ranged;

import com.titammods.hephaestus_ranged_weapons.item.RangedAmmo;
import com.titammods.hephaestus_ranged_weapons.registry.RangedComponents;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Quiver support for bows and crossbows. Loading uses sneak + use, and a trick quiver
 * cycles its selected arrow when the player attacks an entity.
 */
public final class QuiverStorage {

    public static final int BULK_PER_LEVEL = 128;
    public static final int TRICK_SLOTS = QuiverData.TRICK_SLOTS;
    public static final int TRICK_LIMIT = QuiverData.TRICK_LIMIT;

    private QuiverStorage() {}

    public static int bulkLevel(ItemStack tool) {
        return ToolStack.isInitialized(tool) ? RangedUpgrades.level(tool, RangedUpgrades.BULK_QUIVER) : 0;
    }

    public static int trickLevel(ItemStack tool) {
        return ToolStack.isInitialized(tool) ? RangedUpgrades.level(tool, RangedUpgrades.TRICK_QUIVER) : 0;
    }

    public static boolean hasQuiver(ItemStack tool) {
        return bulkLevel(tool) > 0 || trickLevel(tool) > 0;
    }

    public static QuiverData data(ItemStack tool) {
        return tool.getOrDefault(RangedComponents.QUIVER.get(), QuiverData.EMPTY);
    }

    public static void save(ItemStack tool, QuiverData data) {
        if (data.isEmpty() && data.selected() == 0) tool.remove(RangedComponents.QUIVER.get());
        else tool.set(RangedComponents.QUIVER.get(), data);
    }

    /** Returns the next ammo stack that would be used, without removing it. */
    public static ItemStack peekAmmo(Player player, ItemStack tool) {
        QuiverData data = data(tool);
        if (trickLevel(tool) > 0 && data.selected() < TRICK_SLOTS) {
            ItemStack selected = data.trick().get(data.selected());
            if (!selected.isEmpty()) return selected;
        }
        ItemStack inventoryAmmo = RangedAmmo.find(player, RangedAmmo.ARROWS);
        if (!inventoryAmmo.isEmpty()) return inventoryAmmo;
        if (bulkLevel(tool) > 0 && !data.bulk().isEmpty()) return data.bulk();
        return ItemStack.EMPTY;
    }

    public static boolean hasAmmo(Player player, ItemStack tool, boolean creative) {
        if (creative) return true;
        QuiverData data = data(tool);
        if (trickLevel(tool) > 0 && data.selected() < TRICK_SLOTS && !data.trick().get(data.selected()).isEmpty()) return true;
        if (!RangedAmmo.find(player, RangedAmmo.ARROWS).isEmpty()) return true;
        return bulkLevel(tool) > 0 && !data.bulk().isEmpty();
    }

    /**
     * Removes up to {@code count} arrows from the trick quiver, the inventory, and the bulk quiver,
     * in that order. A creative player gets arrows without removing them.
     */
    public static List<ItemStack> takeAmmo(Player player, ItemStack tool, int count, boolean creative) {
        List<ItemStack> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            if (takeTrick(tool, creative, out)) continue;
            ItemStack inventoryAmmo = RangedAmmo.find(player, RangedAmmo.ARROWS);
            if (!inventoryAmmo.isEmpty()) {
                out.add(inventoryAmmo.copyWithCount(1));
                if (!creative) inventoryAmmo.shrink(1);
                continue;
            }
            if (takeBulk(tool, creative, out)) continue;
            if (creative) {
                out.add(new ItemStack(Items.ARROW));
                continue;
            }
            break;
        }
        return out;
    }

    private static boolean takeTrick(ItemStack tool, boolean creative, List<ItemStack> out) {
        if (trickLevel(tool) <= 0) return false;
        QuiverData data = data(tool);
        int selected = data.selected();
        if (selected < 0 || selected >= TRICK_SLOTS) return false;
        List<ItemStack> trick = new ArrayList<>(data.trick());
        ItemStack stored = trick.get(selected);
        if (stored.isEmpty()) return false;
        out.add(stored.copyWithCount(1));
        if (creative) return true;
        ItemStack left = stored.copyWithCount(stored.getCount() - 1);
        trick.set(selected, left.getCount() <= 0 ? ItemStack.EMPTY : left);
        save(tool, data.withTrick(trick));
        return true;
    }

    private static boolean takeBulk(ItemStack tool, boolean creative, List<ItemStack> out) {
        if (bulkLevel(tool) <= 0) return false;
        QuiverData data = data(tool);
        ItemStack bulk = data.bulk();
        if (bulk.isEmpty()) return false;
        out.add(bulk.copyWithCount(1));
        if (creative) return true;
        ItemStack left = bulk.copyWithCount(bulk.getCount() - 1);
        save(tool, data.withBulk(left.getCount() <= 0 ? ItemStack.EMPTY : left));
        return true;
    }

    /** Moves arrows from the player's inventory into the quiver. Returns the moved amount. */
    public static int loadFromInventory(Player player, ItemStack tool) {
        int trickLv = trickLevel(tool);
        int bulkLv = bulkLevel(tool);
        if (trickLv <= 0 && bulkLv <= 0) return 0;

        QuiverData data = data(tool);
        List<ItemStack> trick = new ArrayList<>(data.trick());
        ItemStack bulk = data.bulk();
        int moved = 0;
        var inventory = player.getInventory();

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack source = inventory.getItem(i);
            if (source.isEmpty() || !RangedAmmo.ARROWS.test(source)) continue;

            if (trickLv > 0) {
                int slot = matchingTrickSlot(trick, source);
                if (slot >= 0) {
                    ItemStack existing = trick.get(slot);
                    int space = TRICK_LIMIT - (existing.isEmpty() ? 0 : existing.getCount());
                    int take = Math.min(space, source.getCount());
                    if (take > 0) {
                        trick.set(slot, existing.isEmpty() ? source.copyWithCount(take) : existing.copyWithCount(existing.getCount() + take));
                        source.shrink(take);
                        moved += take;
                    }
                }
            }

            if (bulkLv > 0 && !source.isEmpty()) {
                int space = BULK_PER_LEVEL * bulkLv - (bulk.isEmpty() ? 0 : bulk.getCount());
                boolean matches = bulk.isEmpty() || ItemStack.isSameItemSameComponents(bulk, source);
                if (matches && space > 0) {
                    int take = Math.min(space, source.getCount());
                    bulk = bulk.isEmpty() ? source.copyWithCount(take) : bulk.copyWithCount(bulk.getCount() + take);
                    source.shrink(take);
                    moved += take;
                }
            }
        }

        if (moved > 0) {
            save(tool, new QuiverData(bulk, trick, data.selected()));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUNDLE_INSERT,
                    SoundSource.PLAYERS, 1.0f, 1.0f);
            overlay(player, Component.translatable("message.hephaestus_ranged_weapons.quiver.loaded", moved)
                    .withStyle(ChatFormatting.GRAY));
        }
        return moved;
    }

    private static int matchingTrickSlot(List<ItemStack> trick, ItemStack source) {
        for (int i = 0; i < TRICK_SLOTS; i++) {
            ItemStack existing = trick.get(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, source) && existing.getCount() < TRICK_LIMIT) return i;
        }
        for (int i = 0; i < TRICK_SLOTS; i++) {
            if (trick.get(i).isEmpty()) return i;
        }
        return -1;
    }

    /** Cycles the trick quiver selection. Slot 3 means the trick quiver is off. */
    public static boolean cycleTrick(Player player, ItemStack tool) {
        if (trickLevel(tool) <= 0) return false;
        QuiverData data = data(tool);
        int current = data.selected();
        for (int step = 1; step <= TRICK_SLOTS + 1; step++) {
            int next = (current + step) % (TRICK_SLOTS + 1);
            if (next == TRICK_SLOTS || !data.trick().get(next).isEmpty()) {
                save(tool, data.withSelected(next));
                if (next == TRICK_SLOTS) {
                    overlay(player, Component.translatable("message.hephaestus_ranged_weapons.trick_quiver.off")
                            .withStyle(ChatFormatting.GRAY));
                } else {
                    overlay(player, Component.translatable("message.hephaestus_ranged_weapons.trick_quiver.selected",
                                    next + 1, data.trick().get(next).getHoverName(), data.trick().get(next).getCount())
                            .withStyle(ChatFormatting.GRAY));
                }
                return true;
            }
        }
        return false;
    }

    private static void overlay(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    public static void appendTooltip(ItemStack tool, Consumer<Component> tooltip) {
        if (!ToolStack.isInitialized(tool)) return;
        int bulkLv = bulkLevel(tool);
        int trickLv = trickLevel(tool);
        if (bulkLv <= 0 && trickLv <= 0) return;

        QuiverData data = data(tool);
        if (bulkLv > 0) {
            int capacity = BULK_PER_LEVEL * bulkLv;
            if (data.bulk().isEmpty()) {
                tooltip.accept(Component.translatable("tooltip.hephaestus_ranged_weapons.bulk_quiver.empty", capacity)
                        .withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.accept(Component.translatable("tooltip.hephaestus_ranged_weapons.bulk_quiver",
                                data.bulk().getHoverName(), data.bulk().getCount(), capacity)
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        if (trickLv > 0) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_ranged_weapons.trick_quiver.header")
                    .withStyle(ChatFormatting.GRAY));
            for (int i = 0; i < TRICK_SLOTS; i++) {
                ItemStack stored = data.trick().get(i);
                boolean selected = data.selected() == i;
                if (stored.isEmpty()) {
                    tooltip.accept(Component.translatable(selected
                                    ? "tooltip.hephaestus_ranged_weapons.trick_quiver.selected_empty"
                                    : "tooltip.hephaestus_ranged_weapons.trick_quiver.empty_slot", i + 1)
                            .withStyle(selected ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY));
                } else {
                    tooltip.accept(Component.translatable(selected
                                    ? "tooltip.hephaestus_ranged_weapons.trick_quiver.selected"
                                    : "tooltip.hephaestus_ranged_weapons.trick_quiver.slot",
                                    i + 1, stored.getHoverName(), stored.getCount(), TRICK_LIMIT)
                            .withStyle(selected ? ChatFormatting.WHITE : ChatFormatting.GRAY));
                }
            }
            if (data.selected() == TRICK_SLOTS) {
                tooltip.accept(Component.translatable("tooltip.hephaestus_ranged_weapons.trick_quiver.off")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
