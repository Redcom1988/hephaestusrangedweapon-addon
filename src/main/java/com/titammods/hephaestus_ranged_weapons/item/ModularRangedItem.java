package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_ranged_weapons.ranged.QuiverStorage;
import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
import com.titammods.hephaestus_tools.tools.item.ModifiableItem;
import com.titammods.hephaestus_tools.tools.item.ToolCategory;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Shared base for Hephaestus Ranged Weapons tools. Ranged weapons have no melee attributes. */
public abstract class ModularRangedItem extends ModifiableItem {

    protected ModularRangedItem(Properties properties) {
        super(properties);
    }

    @Override
    public Set<ToolCategory> categories() {
        return Set.of();
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return ItemAttributeModifiers.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        QuiverStorage.appendTooltip(stack, tooltip::add);
        if (ToolStack.isInitialized(stack) && RangedUpgrades.level(stack, RangedUpgrades.BALLISTA) > 0) {
            tooltip.add(Component.translatable("tooltip.hephaestus_ranged_weapons.ballista")
                    .withStyle(this instanceof ModularLongbowItem ? ChatFormatting.GRAY : ChatFormatting.DARK_RED));
        }
    }

    protected static void stripMeleeAttributes(ItemStack stack) {
        ItemAttributeModifiers current = stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                ItemAttributeModifiers.EMPTY);
        List<ItemAttributeModifiers.Entry> entries = new ArrayList<>(current.modifiers());
        entries.removeIf(entry -> entry.modifier().id().equals(Item.BASE_ATTACK_DAMAGE_ID)
                || entry.modifier().id().equals(Item.BASE_ATTACK_SPEED_ID));
        stack.set(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                new ItemAttributeModifiers(List.copyOf(entries), current.showInTooltip()));
    }
}
