package com.titammods.hephaestus_ranged_weapons.entity;

import com.titammods.hephaestus_ranged_weapons.registry.RangedEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A thrown javelin, or a melee tool fired by a Ballista longbow. */
public class ThrownTool extends ThrowableItemProjectile {

    private static final EntityDataAccessor<Float> DATA_DAMAGE =
            SynchedEntityData.defineId(ThrownTool.class, EntityDataSerializers.FLOAT);
    private boolean dropItem = true;

    public ThrownTool(EntityType<? extends ThrownTool> type, Level level) {
        super(type, level);
    }

    public ThrownTool(Level level, LivingEntity owner, ItemStack stack, float damage, boolean dropItem) {
        super(RangedEntities.THROWN_TOOL.get(), owner, level);
        this.setItem(stack);
        this.setDamage(damage);
        this.dropItem = dropItem;
    }

    public float getDamage() {
        return this.getEntityData().get(DATA_DAMAGE);
    }

    public void setDamage(float damage) {
        this.getEntityData().set(DATA_DAMAGE, damage);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DAMAGE, 4.0f);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.IRON_SWORD;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("damage", this.getDamage());
        tag.putBoolean("drop_item", this.dropItem);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDamage(tag.getFloat("damage"));
        this.dropItem = tag.getBoolean("drop_item");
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
        if (target instanceof LivingEntity living && living != this.getOwner()) {
            living.hurt(this.damageSources().thrown(this, this.getOwner()), this.getDamage());
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            if (this.dropItem) {
                ItemStack stack = this.getItem();
                if (!stack.isEmpty()) {
                    ItemEntity entity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack.copy());
                    entity.setDefaultPickUpDelay();
                    this.level().addFreshEntity(entity);
                }
            }
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
