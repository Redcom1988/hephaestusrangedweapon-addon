package com.titammods.hephaestus_ranged_weapons.entity;

import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A thrown javelin, or a melee tool fired by a Ballista longbow. It sticks in blocks like a trident. */
public class ThrownTool extends ThrowableItemProjectile {

    private static final EntityDataAccessor<Float> DATA_DAMAGE =
            SynchedEntityData.defineId(ThrownTool.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_IN_GROUND =
            SynchedEntityData.defineId(ThrownTool.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_STUCK_YAW =
            SynchedEntityData.defineId(ThrownTool.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STUCK_PITCH =
            SynchedEntityData.defineId(ThrownTool.class, EntityDataSerializers.FLOAT);
    private boolean dropItem = true;
    private int pickupDelay = 0;
    private ItemStack xpWeapon = ItemStack.EMPTY;

    public ThrownTool(EntityType<? extends ThrownTool> type, Level level) {
        super(type, level);
    }

    public ThrownTool(Level level, LivingEntity owner, ItemStack stack, float damage, boolean dropItem, ItemStack xpWeapon) {
        super(RangedEntities.THROWN_TOOL.get(), owner, level);
        this.setItem(stack);
        this.setDamage(damage);
        this.dropItem = dropItem;
        this.xpWeapon = xpWeapon == null ? ItemStack.EMPTY : xpWeapon.copy();
    }

    public ItemStack getXpWeapon() {
        return this.xpWeapon;
    }

    public boolean isInGround() {
        return this.getEntityData().get(DATA_IN_GROUND);
    }

    public float getStuckYaw() {
        return this.getEntityData().get(DATA_STUCK_YAW);
    }

    public float getStuckPitch() {
        return this.getEntityData().get(DATA_STUCK_PITCH);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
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
        builder.define(DATA_IN_GROUND, false);
        builder.define(DATA_STUCK_YAW, 0.0f);
        builder.define(DATA_STUCK_PITCH, 0.0f);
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
        tag.putBoolean("in_ground", this.isInGround());
        tag.putFloat("stuck_yaw", this.getStuckYaw());
        tag.putFloat("stuck_pitch", this.getStuckPitch());
        tag.putInt("pickup_delay", this.pickupDelay);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDamage(tag.getFloat("damage"));
        this.dropItem = tag.getBoolean("drop_item");
        this.getEntityData().set(DATA_IN_GROUND, tag.getBoolean("in_ground"));
        this.getEntityData().set(DATA_STUCK_YAW, tag.getFloat("stuck_yaw"));
        this.getEntityData().set(DATA_STUCK_PITCH, tag.getFloat("stuck_pitch"));
        this.pickupDelay = tag.getInt("pickup_delay");
        if (this.xpWeapon.isEmpty()) this.xpWeapon = this.getItem().copy();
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
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            Vec3 motion = this.getDeltaMovement();
            double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            float yaw = horizontal > 1.0E-5 ? (float) (Math.atan2(motion.z, motion.x) * 180.0 / Math.PI) - 90.0f : this.getYRot();
            float pitch = horizontal > 1.0E-5 ? (float) (-(Math.atan2(motion.y, horizontal) * 180.0 / Math.PI)) : this.getXRot();
            this.getEntityData().set(DATA_STUCK_YAW, yaw);
            this.getEntityData().set(DATA_STUCK_PITCH, pitch);
            this.getEntityData().set(DATA_IN_GROUND, true);
            this.pickupDelay = 10;
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
            this.setOldPosAndRot();
            this.xRotO = this.getXRot();
            this.yRotO = this.getYRot();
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
        if (this.level().isClientSide()) return;
        if (result.getType() == HitResult.Type.BLOCK) {
            this.level().broadcastEntityEvent(this, (byte) 3);
            return;
        }
        if (this.dropItem) {
            ItemStack stack = this.getItem();
            if (!stack.isEmpty()) {
                ItemEntity entity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack.copy());
                entity.setDefaultPickUpDelay();
                if (RangedUpgrades.hasReclaim(stack) || RangedUpgrades.hasReclaim(this.xpWeapon)) entity.setUnlimitedLifetime();
                this.level().addFreshEntity(entity);
            }
        }
        this.level().broadcastEntityEvent(this, (byte) 3);
        this.discard();
    }

    @Override
    public void playerTouch(Player player) {
        if (this.level().isClientSide() || !this.isInGround() || this.pickupDelay > 0 || player.isSpectator()) return;
        ItemStack stack = this.getItem().copy();
        if (stack.isEmpty()) return;
        if (player.getInventory().add(stack)) {
            player.take(this, stack.getCount());
            this.discard();
        }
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
}
