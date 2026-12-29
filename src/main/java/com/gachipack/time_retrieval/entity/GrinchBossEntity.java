package com.gachipack.time_retrieval.entity;

import com.gachipack.time_retrieval.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Festive boss entity summoned via either the Grinch Lure (Cinder Hearth Crypt)
 * or the Cursed Sleigh Altar (Tainted Workshop). Drops the Grinch Victory Key.
 */
public class GrinchBossEntity extends Monster {
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.time_retrieval.grinch_boss"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10);

    private int snowballCooldown = 60;
    private int slamCooldown = 140;

    public GrinchBossEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.xpReward = 150;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 160.0)
                .add(Attributes.MOVEMENT_SPEED, 0.30)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.55)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                double distSq = this.distanceToSqr(target);

                // Ranged snowball barrage when target is mid-range
                if (--this.snowballCooldown <= 0 && distSq > 20.0 && distSq < 324.0) {
                    fireSnowballBarrage(serverLevel, target);
                    this.snowballCooldown = this.getHealth() < this.getMaxHealth() * 0.5F ? 45 : 75;
                }

                // Ground slam AoE below 50% HP when players are close
                if (this.getHealth() < this.getMaxHealth() * 0.5F && --this.slamCooldown <= 0 && distSq < 36.0) {
                    performFrostSlam(serverLevel);
                    this.slamCooldown = 140;
                }
            }
        }
    }

    private void fireSnowballBarrage(ServerLevel level, LivingEntity target) {
        for (int i = -1; i <= 1; i++) {
            Snowball snowball = new Snowball(level, this);
            double dx = target.getX() - this.getX();
            double dy = target.getEyeY() - 1.1 - snowball.getY();
            double dz = target.getZ() - this.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz) * 0.2;
            snowball.shoot(dx + i * 0.8, dy + horiz, dz - i * 0.4, 1.45F, 5.0F);
            level.addFreshEntity(snowball);
        }
        level.playSound(null, this.blockPosition(), SoundEvents.SNOW_GOLEM_SHOOT, SoundSource.HOSTILE, 1.2F, 0.7F);
    }

    private void performFrostSlam(ServerLevel level) {
        level.playSound(
                null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.1F, 1.3F);
        level.sendParticles(
                ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.5, this.getZ(), 40, 2.5, 0.6, 2.5, 0.12);
        level.sendParticles(
                ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0, this.getZ(), 20, 2.0, 0.8, 2.0, 0.1);

        AABB area = this.getBoundingBox().inflate(4.5, 2.0, 4.5);
        for (Player player : level.getEntitiesOfClass(Player.class, area)) {
            Vec3 push = player.position().subtract(this.position()).normalize().scale(1.1);
            player.push(push.x, 0.45, push.z);
            player.hurtMarked = true;
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            player.hurt(this.damageSources().mobAttack(this), 6.0F);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.GRINCH_VICTORY_KEY.get()));
        this.spawnAtLocation(new ItemStack(Items.EMERALD, 6 + this.random.nextInt(5)));
        this.spawnAtLocation(new ItemStack(Items.GOLDEN_APPLE, 1 + this.random.nextInt(2)));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.grinch_defeated"));
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        if (name != null) {
            this.bossEvent.setName(name);
        }
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }

    public static boolean isGrinchNearby(ServerLevel level, net.minecraft.core.BlockPos center, double radius) {
        AABB box = new AABB(center).inflate(radius);
        return !level.getEntitiesOfClass(GrinchBossEntity.class, box).isEmpty();
    }
}
