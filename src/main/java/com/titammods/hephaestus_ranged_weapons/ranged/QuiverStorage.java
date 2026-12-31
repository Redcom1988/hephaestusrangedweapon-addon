package com.titammods.hephaestus_ranged_weapons.ranged;

import com.titammods.hephaestus_ranged_weapons.item.RangedAmmo;
import com.titammods.hephaestus_ranged_weapons.registry.RangedComponents;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Quiver storage and controls for bows and crossbows. */
public final class QuiverStorage {

    public static final int BULK_SLOTS_PER_LEVEL = 2;
    public static final int BULK_LIMIT = QuiverData.BULK_LIMIT;
    public static final int TRICK_SLOTS_PER_LEVEL = 3;
    public static final int TRICK_LIMIT = QuiverData.TRICK_LIMIT;

    private QuiverStorage() {}

    public static int bulkLevel(ItemStack tool) {
        return ToolStack.isInitialized(tool) ? RangedUpgrades.level(tool, RangedUpgrades.BULK_QUIVER) : 0;
    }

    public static int trickLevel(ItemStack tool) {
        return ToolStack.isInitialized(tool) ? RangedUpgrades.level(tool, RangedUpgrades.TRICK_QUIVER) : 0;
    }

    public static int bulkSlots(ItemStack tool) {
        return Math.min(QuiverData.MAX_BULK_SLOTS, bulkLevel(tool) * BULK_SLOTS_PER_LEVEL);
    }

    public static int trickSlots(ItemStack tool) {
        return trickLevel(tool) > 0 ? QuiverData.TRICK_SLOTS : 0;
    }

    public static boolean hasQuiver(ItemStack tool) {
        return bulkSlots(tool) > 0 || trickSlots(tool) > 0;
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
        if (trickSlots(tool) > 0 && data.selected() < QuiverData.TRICK_SLOTS) {
            ItemStack selected = data.trick().get(data.selected());
            if (!selected.isEmpty()) return selected;
        }
        ItemStack inventoryAmmo = RangedAmmo.find(player, RangedAmmo.ARROWS);
        if (!inventoryAmmo.isEmpty()) return inventoryAmmo;
        int bulkSlots = bulkSlots(tool);
        for (int i = 0; i < bulkSlots; i++) {
            ItemStack bulk = data.bulk().get(i);
            if (!bulk.isEmpty()) return bulk;
        }
        return ItemStack.EMPTY;
    }

    public static boolean hasAmmo(Player player, ItemStack tool, boolean creative) {
        if (creative) return true;
        if (!peekAmmoWithoutCreative(player, tool).isEmpty()) return true;
        return false;
    }

    private static ItemStack peekAmmoWithoutCreative(Player player, ItemStack tool) {
        QuiverData data = data(tool);
        if (trickSlots(tool) > 0 && data.selected() < QuiverData.TRICK_SLOTS) {
            ItemStack selected = data.trick().get(data.selected());
            if (!selected.isEmpty()) return selected;
        }
        ItemStack inventoryAmmo = RangedAmmo.find(player, RangedAmmo.ARROWS);
        if (!inventoryAmmo.isEmpty()) return inventoryAmmo;
        int bulkSlots = bulkSlots(tool);
        for (int i = 0; i < bulkSlots; i++) {
            ItemStack bulk = data.bulk().get(i);
            if (!bulk.isEmpty()) return bulk;
        }
        return ItemStack.EMPTY;
    }

    /**
     * Removes up to {@code count} arrows from the selected trick slot, the inventory, and the bulk quiver,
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
        if (trickSlots(tool) <= 0) return false;
        QuiverData data = data(tool);
        int selected = data.selected();
        if (selected < 0 || selected >= QuiverData.TRICK_SLOTS) return false;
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
        int slots = bulkSlots(tool);
        if (slots <= 0) return false;
        QuiverData data = data(tool);
        List<ItemStack> bulk = new ArrayList<>(data.bulk());
        for (int i = 0; i < slots; i++) {
            ItemStack stored = bulk.get(i);
            if (stored.isEmpty()) continue;
            out.add(stored.copyWithCount(1));
            if (creative) return true;
            ItemStack left = stored.copyWithCount(stored.getCount() - 1);
            bulk.set(i, left.getCount() <= 0 ? ItemStack.EMPTY : left);
            save(tool, data.withBulk(bulk));
            return true;
        }
        return false;
    }

    /** Cycles the trick quiver selection. Slot 3 means the trick quiver is off. */
    public static boolean cycleTrick(Player player, ItemStack tool) {
        if (trickSlots(tool) <= 0) return false;
        QuiverData data = data(tool);
        int current = data.selected();
        for (int step = 1; step <= QuiverData.TRICK_SLOTS + 1; step++) {
            int next = (current + step) % (QuiverData.TRICK_SLOTS + 1);
            if (next == QuiverData.TRICK_SLOTS || !data.trick().get(next).isEmpty()) {
                save(tool, data.withSelected(next));
                if (next == QuiverData.TRICK_SLOTS) {
                    player.displayClientMessage(Component.translatable("message.hephaestus_ranged_weapons.trick_quiver.off")
                            .withStyle(ChatFormatting.GRAY), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.hephaestus_ranged_weapons.trick_quiver.selected",
                                    next + 1, data.trick().get(next).getHoverName(), data.trick().get(next).getCount())
                            .withStyle(ChatFormatting.GRAY), true);
                }
                return true;
            }
        }
        return false;
    }

    public static void appendTooltip(ItemStack tool, Consumer<Component> tooltip) {
        if (!ToolStack.isInitialized(tool)) return;
        int bulkSlots = bulkSlots(tool);
        int trickSlots = trickSlots(tool);
        if (bulkSlots <= 0 && trickSlots <= 0) return;

        QuiverData data = data(tool);
        if (bulkSlots > 0) {
            int count = 0;
            String name = null;
            for (int i = 0; i < bulkSlots; i++) {
                ItemStack stored = data.bulk().get(i);
                if (stored.isEmpty()) continue;
                count += stored.getCount();
                if (name == null) name = stored.getHoverName().getString();
            }
            int capacity = bulkSlots * BULK_LIMIT;
            if (count == 0) {
                tooltip.accept(Component.translatable("tooltip.hephaestus_ranged_weapons.bulk_quiver.empty", capacity)
                        .withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.accept(Component.translatable("tooltip.hephaestus_ranged_weapons.bulk_quiver", name, count, capacity)
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        if (trickSlots > 0) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_ranged_weapons.trick_quiver.header")
                    .withStyle(ChatFormatting.GRAY));
            for (int i = 0; i < QuiverData.TRICK_SLOTS; i++) {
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
            if (data.selected() == QuiverData.TRICK_SLOTS) {
                tooltip.accept(Component.translatable("tooltip.hephaestus_ranged_weapons.trick_quiver.off")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
