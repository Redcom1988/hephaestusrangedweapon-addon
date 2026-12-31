package com.titammods.hephaestus_ranged_weapons.ranged;

import com.titammods.hephaestus_ranged_weapons.item.ModularArrowItem;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Container view over a weapon's QuiverData component. */
public class QuiverContainer implements Container {

    private final ItemStack tool;
    private final int bulkSlots;
    private final int trickSlots;
    private final List<ItemStack> bulk;
    private final List<ItemStack> trick;
    private final int selected;

    public QuiverContainer(ItemStack tool) {
        this.tool = tool;
        QuiverData data = QuiverStorage.data(tool);
        this.bulkSlots = QuiverStorage.bulkSlots(tool);
        this.trickSlots = QuiverStorage.trickSlots(tool);
        this.bulk = new ArrayList<>(data.bulk());
        this.trick = new ArrayList<>(data.trick());
        this.selected = data.selected();
    }

    public int bulkSlots() {
        return bulkSlots;
    }

    public int trickSlots() {
        return trickSlots;
    }

    public int slotLimit(int slot, ItemStack stack) {
        if (stack.getItem() instanceof ModularArrowItem) return 1;
        return slot < bulkSlots ? QuiverData.BULK_LIMIT : QuiverData.TRICK_LIMIT;
    }

    private int sizeFor(int slot, ItemStack stack) {
        return slotLimit(slot, stack);
    }

    @Override
    public int getContainerSize() {
        return bulkSlots + trickSlots;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); i++) {
            if (!getItem(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        if (slot < 0) return ItemStack.EMPTY;
        if (slot < bulkSlots) return bulk.get(slot);
        int trickIndex = slot - bulkSlots;
        return trickIndex < trickSlots ? trick.get(trickIndex) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack current = getItem(slot);
        if (current.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        ItemStack taken = current.split(amount);
        setItem(slot, current);
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack current = getItem(slot);
        setItem(slot, ItemStack.EMPTY);
        return current;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0) return;
        ItemStack stored = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(Math.min(stack.getCount(), sizeFor(slot, stack)));
        if (slot < bulkSlots) {
            if (slot < bulk.size()) bulk.set(slot, stored);
        } else {
            int trickIndex = slot - bulkSlots;
            if (trickIndex < trickSlots && trickIndex < trick.size()) trick.set(trickIndex, stored);
        }
        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return QuiverData.BULK_LIMIT;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (!QuiverStorage.hasQuiver(tool) || !com.titammods.hephaestus_ranged_weapons.item.RangedAmmo.isUsableAmmo(stack)) return false;
        ItemStack existing = getItem(slot);
        if (!existing.isEmpty() && (existing.getItem() instanceof ModularArrowItem || stack.getItem() instanceof ModularArrowItem)) return false;
        return true;
    }

    @Override
    public void setChanged() {
        QuiverStorage.save(tool, new QuiverData(bulk, trick, selected));
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < getContainerSize(); i++) setItem(i, ItemStack.EMPTY);
    }
}
