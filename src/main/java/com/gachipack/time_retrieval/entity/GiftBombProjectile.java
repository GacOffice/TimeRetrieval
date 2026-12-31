package com.gachipack.time_retrieval.entity;

import com.gachipack.time_retrieval.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Thrown gift bomb projectile that rests with a 25-tick fuse after impact
 * and explodes without destroying blocks.
 */
public class GiftBombProjectile extends ThrowableItemProjectile {
    public static final int FUSE_TICKS = 25;
    private static final float EXPLOSION_RADIUS = 2.5F;
    private static final float EXPLOSION_DAMAGE = 8.0F;
    private static final EntityDataAccessor<Boolean> DATA_PRIMED =
            SynchedEntityData.defineId(GiftBombProjectile.class, EntityDataSerializers.BOOLEAN);

    private int fuseTicks = FUSE_TICKS;

    public GiftBombProjectile(EntityType<? extends GiftBombProjectile> type, Level level) {
        super(type, level);
    }

    public GiftBombProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.GIFT_BOMB.get(), shooter, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PRIMED, false);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.TNT;
    }

    public boolean isPrimed() {
        return this.entityData.get(DATA_PRIMED);
    }

    private void startFuse(Vec3 restPos) {
        if (this.isPrimed()) {
            return;
        }
        this.entityData.set(DATA_PRIMED, true);
        this.fuseTicks = FUSE_TICKS;
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
        this.setPos(restPos.x, restPos.y, restPos.z);

        if (!this.level().isClientSide) {
            this.level().playSound(null, this.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (result.getEntity() == this.getOwner() || result.getEntity() instanceof GrinchBossEntity) {
            return;
        }
        super.onHitEntity(result);
        this.startFuse(result.getLocation());
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.startFuse(result.getLocation().add(0.0, 0.15, 0.0));
    }

    @Override
    public void tick() {
        if (this.isPrimed()) {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.level().isClientSide) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.35, this.getZ(), 0, 0.04, 0);
            } else {
                if (this.level() instanceof ServerLevel serverLevel && this.fuseTicks % 4 == 0) {
                    serverLevel.sendParticles(
                            ParticleTypes.SMOKE, this.getX(), this.getY() + 0.35, this.getZ(), 2, 0.1, 0.1, 0.1, 0.02);
                }
                if (--this.fuseTicks <= 0) {
                    this.explode();
                }
            }
            return;
        }
        super.tick();
        if (this.tickCount > 160 && !this.level().isClientSide) {
            this.explode();
        }
    }

    private void explode() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(
                    null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.1F, 1.1F);
            serverLevel.sendParticles(
                    ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.25, this.getZ(), 6, 0.6, 0.3, 0.6, 0.05);
            serverLevel.sendParticles(
                    ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.3, this.getZ(), 24, 1.2, 0.5, 1.2, 0.12);
            serverLevel.sendParticles(
                    ParticleTypes.SMOKE, this.getX(), this.getY() + 0.3, this.getZ(), 14, 0.8, 0.4, 0.8, 0.05);

            AABB area = new AABB(this.blockPosition()).inflate(EXPLOSION_RADIUS);
            Entity owner = this.getOwner();
            for (LivingEntity entity : serverLevel.getEntitiesOfClass(LivingEntity.class, area)) {
                if (entity == owner || entity instanceof GrinchBossEntity) {
                    continue;
                }
                double dist = entity.position().distanceTo(this.position());
                if (dist > EXPLOSION_RADIUS + 0.5) {
                    continue;
                }
                Vec3 dir = entity.position().subtract(this.position());
                if (dir.lengthSqr() < 1.0E-4) {
                    dir = new Vec3(0.0, 0.0, 1.0);
                } else {
                    dir = dir.normalize();
                }
                double strength = 1.0 - Math.min(dist / (EXPLOSION_RADIUS + 0.5), 0.7);
                entity.push(dir.x * 0.9 * strength, 0.42 * strength, dir.z * 0.9 * strength);
                entity.hurtMarked = true;

                float dmg = (float) Math.max(3.0, EXPLOSION_DAMAGE * strength);
                if (owner instanceof LivingEntity livingOwner) {
                    entity.hurt(this.damageSources().indirectMagic(this, livingOwner), dmg);
                } else {
                    entity.hurt(this.damageSources().explosion(this, owner), dmg);
                }
            }
        }
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Primed", this.isPrimed());
        tag.putInt("FuseTicks", this.fuseTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        boolean primed = tag.getBoolean("Primed");
        this.entityData.set(DATA_PRIMED, primed);
        this.setNoGravity(primed);
        if (tag.contains("FuseTicks")) {
            this.fuseTicks = tag.getInt("FuseTicks");
        }
    }
}
