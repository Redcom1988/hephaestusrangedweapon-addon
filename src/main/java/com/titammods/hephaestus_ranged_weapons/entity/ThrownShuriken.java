package com.titammods.hephaestus_ranged_weapons.entity;

import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
import com.titammods.hephaestus_ranged_weapons.registry.RangedEntities;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownShuriken extends ThrowableItemProjectile {

    private static final EntityDataAccessor<Boolean> DATA_IN_GROUND =
            SynchedEntityData.defineId(ThrownShuriken.class, EntityDataSerializers.BOOLEAN);
    private int pickupDelay = 0;
    private float damage = 2.0f;
    private boolean pickupAllowed = true;

    public ThrownShuriken(EntityType<? extends ThrownShuriken> type, Level level) {
        super(type, level);
    }

    public ThrownShuriken(Level level, LivingEntity owner, ItemStack stack, float damage, boolean pickupAllowed) {
        super(RangedEntities.THROWN_SHURIKEN.get(), owner, level);
        this.setItem(stack);
        this.damage = damage;
        this.pickupAllowed = pickupAllowed;
    }

    @Override
    protected Item getDefaultItem() {
        return RangedItems.SHURIKEN.get();
    }

    public boolean isInGround() {
        return this.getEntityData().get(DATA_IN_GROUND);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_IN_GROUND, false);
    }

    @Override
    public void tick() {
        if (this.isInGround()) {
            if (!this.level().isClientSide() && this.pickupDelay > 0) this.pickupDelay--;
            return;
        }
        super.tick();
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; i++) {
                this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(),
                        this.random.nextGaussian() * 0.1, this.random.nextGaussian() * 0.1, this.random.nextGaussian() * 0.1);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        ItemStack stack = this.getItem();
        boolean hit = false;
        if (target instanceof LivingEntity living && living != this.getOwner()) {
            hit = living.hurt(this.damageSources().thrown(this, this.getOwner()), this.damage);
        }
        if (!this.level().isClientSide()) {
            if (this.pickupAllowed && RangedUpgrades.hasReclaim(stack)) {
                this.dropItem(stack, true);
            } else if (!hit && this.pickupAllowed && !stack.isEmpty()) {
                this.dropItem(stack, false);
            }
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            if (!this.pickupAllowed) {
                this.discard();
                return;
            }
            this.getEntityData().set(DATA_IN_GROUND, true);
            this.pickupDelay = 10;
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level().isClientSide() || result.getType() == HitResult.Type.BLOCK) return;
        this.discard();
    }

    @Override
    public void playerTouch(Player player) {
        if (this.level().isClientSide() || !this.isInGround() || !this.pickupAllowed || this.pickupDelay > 0 || player.isSpectator()) return;
        ItemStack stack = this.getItem().copy();
        if (stack.isEmpty()) return;
        if (player.getInventory().add(stack)) {
            player.take(this, stack.getCount());
            this.discard();
        }
    }

    private void dropItem(ItemStack stack, boolean indestructible) {
        if (stack.isEmpty()) return;
        ItemEntity drop = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack.copy());
        drop.setDefaultPickUpDelay();
        if (indestructible) drop.setUnlimitedLifetime();
        this.level().addFreshEntity(drop);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("in_ground", this.isInGround());
        tag.putInt("pickup_delay", this.pickupDelay);
        tag.putFloat("damage", this.damage);
        tag.putBoolean("pickup_allowed", this.pickupAllowed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.getEntityData().set(DATA_IN_GROUND, tag.getBoolean("in_ground"));
        this.pickupDelay = tag.getInt("pickup_delay");
        this.damage = tag.getFloat("damage");
        this.pickupAllowed = tag.getBoolean("pickup_allowed");
    }
}
