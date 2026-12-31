package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Predicate;

public final class RangedAmmo {

    private RangedAmmo() {}

    public static boolean isUsableAmmo(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(ItemTags.ARROWS)) return false;
        if (stack.getItem() instanceof ModularArrowItem) return ToolStack.isUsable(stack);
        return true;
    }

    public static final Predicate<ItemStack> ARROWS = RangedAmmo::isUsableAmmo;
    public static final Predicate<ItemStack> ARROWS_OR_FIREWORK = ARROWS.or(stack -> stack.is(Items.FIREWORK_ROCKET));

    public static ItemStack find(Player player, Predicate<ItemStack> valid) {
        ItemStack offhand = player.getOffhandItem();
        if (valid.test(offhand)) return offhand;
        ItemStack mainhand = player.getMainHandItem();
        if (valid.test(mainhand)) return mainhand;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (valid.test(stack)) return stack;
        }
        return ItemStack.EMPTY;
    }

    public static boolean isArrow(ItemStack stack) {
        return stack.getItem() instanceof ArrowItem || stack.is(ItemTags.ARROWS);
    }

    public static ArrowItem arrowItem(ItemStack stack) {
        return stack.getItem() instanceof ArrowItem arrow ? arrow : (ArrowItem) Items.ARROW;
    }

    public static float arrowBonus(ItemStack stack) {
        return ModularArrowItem.bonusDamage(stack);
    }
}
