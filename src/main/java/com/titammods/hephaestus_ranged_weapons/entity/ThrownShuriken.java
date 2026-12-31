package com.titammods.hephaestus_ranged_weapons.entity;

import com.titammods.hephaestus_ranged_weapons.registry.RangedEntities;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrownShuriken extends ThrowableItemProjectile {

    public ThrownShuriken(EntityType<? extends ThrownShuriken> type, Level level) {
        super(type, level);
    }

    public ThrownShuriken(Level level, LivingEntity owner, ItemStack stack) {
        super(RangedEntities.THROWN_SHURIKEN.get(), owner, level);
        this.setItem(stack);
    }

    @Override
    protected Item getDefaultItem() {
        return RangedItems.SHURIKEN.get();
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
        float damage = 2.0f;
        if (ToolStack.isInitialized(stack)) {
            damage += 0.75f * Math.max(0f, ToolStack.getAttackDamage(stack)) * ToolStack.efficiency(stack);
        }
        if (target instanceof LivingEntity living && living != this.getOwner()) {
            living.hurt(this.damageSources().thrown(this, this.getOwner()), damage);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide() && !this.isRemoved()) {
            ItemStack stack = this.getItem();
            if (!stack.isEmpty()) this.spawnAtLocation(stack.copy());
            this.discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
