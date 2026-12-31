package com.titammods.hephaestus_ranged_weapons.ranged;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.item.ModularRangedItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

@EventBusSubscriber(modid = HephaestusRangedWeapons.MOD_ID)
public final class RangedEvents {

    private RangedEvents() {}

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        ItemStack weapon = player.getWeaponItem();
        if (!(weapon.getItem() instanceof ModularRangedItem)) return;
        if (player.isCrouching() && QuiverStorage.hasQuiver(weapon)) {
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) QuiverMenu.open(serverPlayer, weapon);
            return;
        }
        if (QuiverStorage.trickLevel(weapon) <= 0) return;
        QuiverStorage.cycleTrick(player, weapon);
    }
}
