package com.titammods.hephaestus_ranged_weapons.entity;

import com.titammods.hephaestus_ranged_weapons.registry.RangedEntities;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/** Projectile built from a real Modular Arrow stack. It keeps the stack for pickup and rendering. */
public class ModularArrow extends AbstractArrow implements ItemSupplier {

    private static final EntityDataAccessor<ItemStack> STACK =
            SynchedEntityData.defineId(ModularArrow.class, EntityDataSerializers.ITEM_STACK);
    private ItemStack xpWeapon = ItemStack.EMPTY;
    private boolean reclaim = false;
    private boolean reclaimedDrop = false;

    public ModularArrow(EntityType<? extends ModularArrow> type, Level level) {
        super(type, level);
    }

    public ModularArrow(Level level, LivingEntity owner, ItemStack ammo, ItemStack weapon, double baseDamage, boolean reclaim) {
        super(RangedEntities.MODULAR_ARROW.get(), owner, level, ammo.copyWithCount(1), weapon);
        this.setItemStack(ammo.copyWithCount(1));
        this.xpWeapon = weapon == null ? ItemStack.EMPTY : weapon.copy();
        if (ToolStack.isBroken(ammo)) this.pickup = Pickup.DISALLOWED;
        this.reclaim = reclaim && this.pickup != Pickup.DISALLOWED;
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
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.reclaim && !this.level().isClientSide() && !this.reclaimedDrop) {
            this.reclaimedDrop = true;
            ItemStack stack = this.getItem().copy();
            if (!stack.isEmpty()) {
                ItemEntity drop = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack);
                drop.setDefaultPickUpDelay();
                drop.setUnlimitedLifetime();
                this.level().addFreshEntity(drop);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("reclaim", this.reclaim);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setItemStack(this.getPickupItemStackOrigin());
        if (this.xpWeapon.isEmpty()) this.xpWeapon = this.getPickupItemStackOrigin().copy();
        this.reclaim = tag.getBoolean("reclaim");
    }
}
