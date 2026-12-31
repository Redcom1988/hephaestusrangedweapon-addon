package com.titammods.hephaestus_ranged_weapons.entity;

import com.titammods.hephaestus_ranged_weapons.registry.RangedEntities;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Projectile built from a real Modular Arrow stack. It keeps the stack for pickup and rendering. */
public class ModularArrow extends AbstractArrow implements ItemSupplier {

    private static final EntityDataAccessor<ItemStack> STACK =
            SynchedEntityData.defineId(ModularArrow.class, EntityDataSerializers.ITEM_STACK);
    private ItemStack xpWeapon = ItemStack.EMPTY;

    public ModularArrow(EntityType<? extends ModularArrow> type, Level level) {
        super(type, level);
    }

    public ModularArrow(Level level, LivingEntity owner, ItemStack ammo, ItemStack weapon, double baseDamage) {
        super(RangedEntities.MODULAR_ARROW.get(), owner, level, ammo.copyWithCount(1), weapon);
        this.setItemStack(ammo.copyWithCount(1));
        this.xpWeapon = weapon == null ? ItemStack.EMPTY : weapon.copy();
        this.setBaseDamage(baseDamage);
    }

    private void setItemStack(ItemStack stack) {
        this.getEntityData().set(STACK, stack.copyWithCount(1));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STACK, new ItemStack(RangedItems.ARROW.get()));
    }

    @Override
    public ItemStack getItem() {
        return this.getEntityData().get(STACK);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(RangedItems.ARROW.get());
    }

    @Override
    protected void setPickupItemStack(ItemStack stack) {
        super.setPickupItemStack(stack);
        this.setItemStack(stack);
    }

    public ItemStack getXpWeapon() {
        return xpWeapon;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setItemStack(this.getPickupItemStackOrigin());
        if (this.xpWeapon.isEmpty()) this.xpWeapon = this.getPickupItemStackOrigin().copy();
    }
}
