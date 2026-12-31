package com.titammods.hephaestus_ranged_weapons.ranged;

import com.titammods.hephaestus_ranged_weapons.registry.RangedMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class QuiverMenu extends AbstractContainerMenu {

    public static final int SLOT_SIZE = 18;

    private final ItemStack tool;
    private final int toolSlot;
    private final QuiverContainer container;
    private final int bulkSlots;
    private final int trickSlots;
    private final int quiverStart;
    private final int playerStart;

    public QuiverMenu(int id, Inventory playerInventory, ItemStack tool, int toolSlot) {
        this(RangedMenus.QUIVER.get(), id, playerInventory, tool, toolSlot);
    }

    public QuiverMenu(MenuType<?> type, int id, Inventory playerInventory, ItemStack tool, int toolSlot) {
        super(type, id);
        this.tool = tool;
        this.toolSlot = toolSlot;
        this.container = new QuiverContainer(tool);
        this.bulkSlots = container.bulkSlots();
        this.trickSlots = container.trickSlots();
        this.quiverStart = this.slots.size();

        int index = 0;
        int y = 18;
        int bulkAdded = 0;
        for (int i = 0; i < bulkSlots; i++) {
            addSlot(new QuiverSlot(container, index++, 8 + (i % 9) * SLOT_SIZE, y + (i / 9) * SLOT_SIZE, QuiverData.BULK_LIMIT));
        }
        if (bulkSlots > 0) {
            y += ((bulkSlots + 8) / 9) * SLOT_SIZE;
            if (trickSlots > 0) y += 2;
        }
        for (int i = 0; i < trickSlots; i++) {
            addSlot(new QuiverSlot(container, index++, 8 + (i % 9) * SLOT_SIZE, y + (i / 9) * SLOT_SIZE, QuiverData.TRICK_LIMIT));
        }
        this.playerStart = this.slots.size();

        int rows = (bulkSlots + trickSlots + 8) / 9;
        int playerY = 31 + rows * SLOT_SIZE;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                int invIndex = c + r * 9 + 9;
                addSlot(playerSlot(playerInventory, invIndex, 8 + c * SLOT_SIZE, playerY + r * SLOT_SIZE));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(playerSlot(playerInventory, c, 8 + c * SLOT_SIZE, playerY + 58));
        }
    }

    private Slot playerSlot(Inventory inventory, int index, int x, int y) {
        if (index == toolSlot) return new LockedSlot(inventory, index, x, y);
        return new Slot(inventory, index, x, y);
    }

    public static QuiverMenu fromNetwork(int id, Inventory playerInventory, FriendlyByteBuf buf) {
        int slot = buf.readVarInt();
        ItemStack stack = playerInventory.getItem(slot);
        return new QuiverMenu(RangedMenus.QUIVER.get(), id, playerInventory, stack, slot);
    }

    public static void open(ServerPlayer player, ItemStack tool) {
        int slot = -1;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i) == tool) {
                slot = i;
                break;
            }
        }
        if (slot < 0 || !QuiverStorage.hasQuiver(tool)) return;
        final int toolSlot = slot;
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new QuiverMenu(id, inv, tool, toolSlot),
                Component.translatable("container.hephaestus_ranged_weapons.quiver")), buf -> buf.writeVarInt(toolSlot));
    }

    public int rows() {
        return (bulkSlots + trickSlots + 8) / 9;
    }

    @Override
    public boolean stillValid(Player player) {
        Inventory inventory = player.getInventory();
        return toolSlot >= 0 && toolSlot < inventory.getContainerSize() && inventory.getItem(toolSlot) == tool && !tool.isEmpty();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < playerStart) {
            if (!moveItemStackTo(stack, playerStart, this.slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, quiverStart, playerStart, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    private static class QuiverSlot extends Slot {
        private final int limit;

        QuiverSlot(QuiverContainer container, int index, int x, int y, int limit) {
            super(container, index, x, y);
            this.limit = limit;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return container.canPlaceItem(getContainerSlot(), stack);
        }

        @Override
        public int getMaxStackSize() {
            if (getItem().getItem() instanceof com.titammods.hephaestus_ranged_weapons.item.ModularArrowItem) return 1;
            return limit;
        }
    }

    private static class LockedSlot extends Slot {
        LockedSlot(Inventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
