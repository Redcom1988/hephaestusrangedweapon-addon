package com.titammods.hephaestus_ranged_weapons.ranged;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.entity.ModularArrow;
import com.titammods.hephaestus_ranged_weapons.entity.ThrownShuriken;
import com.titammods.hephaestus_ranged_weapons.entity.ThrownTool;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import com.titammods.hephaestus_tools.table.ToolRole;
import com.titammods.hephaestus_tools.table.ToolUpgrades;
import com.titammods.hephaestus_tools.table.ToolXp;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Gives Hephaestus Tools XP for projectile hits and kills made with this addon's weapons. */
@EventBusSubscriber(modid = HephaestusRangedWeapons.MOD_ID)
public final class RangedXpEvents {

    private RangedXpEvents() {}

    private static ItemStack weaponFor(Entity direct, Player owner) {
        if (direct instanceof ModularArrow arrow) return arrow.getXpWeapon();
        if (direct instanceof ThrownTool tool) return tool.getXpWeapon();
        if (direct instanceof ThrownShuriken shuriken) {
            var inv = owner.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack stack = inv.getItem(i);
                if (stack.is(RangedItems.SHURIKEN.get()) && ToolStack.isUsable(stack)) return stack;
            }
            return shuriken.getItem();
        }
        return ItemStack.EMPTY;
    }

    private static boolean combatTool(ItemStack tool) {
        return !tool.isEmpty() && ToolStack.isUsable(tool)
                && ToolUpgrades.rolesOf(tool.getItem()).contains(ToolRole.COMBAT);
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        Entity direct = event.getSource().getDirectEntity();
        if (!(direct instanceof ModularArrow || direct instanceof ThrownTool || direct instanceof ThrownShuriken)) return;
        ItemStack tool = weaponFor(direct, player);
        if (!combatTool(tool)) return;
        ToolXp.addXp(tool, player, Math.max(1, (int) (event.getNewDamage() / 3f)));
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        Entity direct = event.getSource().getDirectEntity();
        if (!(direct instanceof ModularArrow || direct instanceof ThrownTool || direct instanceof ThrownShuriken)) return;
        ItemStack tool = weaponFor(direct, player);
        if (combatTool(tool)) ToolXp.addXp(tool, player, 5);
    }
}
