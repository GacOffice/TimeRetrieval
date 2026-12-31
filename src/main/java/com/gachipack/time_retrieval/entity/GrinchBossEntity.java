package com.gachipack.time_retrieval.entity;

import com.gachipack.time_retrieval.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Festive boss entity summoned via either the Grinch Lure (Cinder Hearth Crypt)
 * or the Cursed Sleigh Altar (Tainted Workshop). Drops the Grinch Victory Key.
 */
public class GrinchBossEntity extends Monster {
    public static final double PLAYER_SCALE_RADIUS = 48.0;
    public static final String MINION_OWNER_TAG = "GrinchBossOwner";

    public static final byte EVENT_SIMPLE_ATTACK = 70;
    public static final byte EVENT_SLAM = 71;
    public static final byte EVENT_ROAR = 72;
    public static final byte EVENT_THROW_BOMB = 73;

    private static final int SIMPLE_ATTACK_ANIM_TICKS = 40;
    private static final int SLAM_ANIM_TICKS = 60;
    private static final int ROAR_ANIM_TICKS = 60;
    private static final int THROW_BOMB_ANIM_TICKS = 45;

    private static final int SIMPLE_ATTACK_HIT_TICK = 23; // ~1.17s
    private static final int SIMPLE_ATTACK_END_TICK = 40; // 2.0s

    private static final int SLAM_JUMP_TICK = 35; // 1.75s
    private static final int SLAM_HIT_TICK = 40; // 2.0s
    private static final int SLAM_END_TICK = 60; // 3.0s

    private static final int ROAR_CHARGE_TICK = 20; // 1.0s
    private static final int ROAR_START_TICK = 25; // 1.25s
    private static final int ROAR_END_TICK = 60; // 3.0s

    private static final int THROW_BOMB_RELEASE_TICK = 25; // 1.25s
    private static final int THROW_BOMB_END_TICK = 45; // 2.25s

    private static final int SIMPLE_ATTACK_COOLDOWN = 20;
    private static final int SIMPLE_ATTACK_COOLDOWN_PHASE2 = 14;

    private static final int RED_ARMOR_COLOR = 0xB02E26;
    private static final int GREEN_ARMOR_COLOR = 0x2E7D32;

    public final AnimationState simpleAttackAnimationState = new AnimationState();
    public final AnimationState slamAnimationState = new AnimationState();
    public final AnimationState roarAnimationState = new AnimationState();
    public final AnimationState throwBombAnimationState = new AnimationState();

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.time_retrieval.grinch_boss"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10);

    private enum ActionType {
        NONE,
        SIMPLE_ATTACK,
        SLAM,
        LEAP_SLAM,
        THROW_BOMB,
        ROAR
    }

    private ActionType currentAction = ActionType.NONE;
    private int actionTimer = 0;
    private int simpleAttackCooldown = 0;
    private int slamCooldown = 70;
    private int leapCooldown = 100;
    private int bombCooldown = 60;
    private boolean actionJumpDone = false;
    private boolean actionImpactDone = false;

    private boolean statsScaled = false;
    private boolean phaseTwoTriggered = false;
    private int clientActionTicksLeft = 0;

    public GrinchBossEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.xpReward = 150;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 140.0)
                .add(Attributes.MOVEMENT_SPEED, 0.30)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.55)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            if (this.clientActionTicksLeft > 0) {
                this.clientActionTicksLeft--;
                if (this.clientActionTicksLeft <= 0) {
                    this.stopActionAnimations();
                }
            }
            return;
        }

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!this.statsScaled) {
            this.scaleStatsAndAnnounceSpawn(serverLevel);
        }

        this.bossEvent.setProgress(this.getMaxHealth() > 0.0F ? this.getHealth() / this.getMaxHealth() : 0.0F);

        if (this.simpleAttackCooldown > 0) {
            this.simpleAttackCooldown--;
        }
        if (this.slamCooldown > 0) {
            this.slamCooldown--;
        }
        if (this.leapCooldown > 0) {
            this.leapCooldown--;
        }
        if (this.bombCooldown > 0) {
            this.bombCooldown--;
        }

        // Trigger phase 2 once at 50% HP without invulnerability.
        if (!this.phaseTwoTriggered && this.isAlive() && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.startPhaseTwo(serverLevel);
            return;
        }

        if (this.currentAction != ActionType.NONE) {
            this.tickActiveAction(serverLevel);
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        double distSq = this.distanceToSqr(target);
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);

        // Choose attack based on range and cooldowns.
        if (distSq <= 10.24 && this.simpleAttackCooldown <= 0) {
            this.startSimpleAttack();
        } else if (distSq <= 22.0 && this.slamCooldown <= 0) {
            this.startSlam();
        } else if (distSq >= 20.0 && distSq <= 121.0 && this.leapCooldown <= 0 && this.onGround()) {
            this.startLeapSlam();
        } else if (distSq >= 16.0 && distSq <= 400.0 && this.bombCooldown <= 0) {
            this.startThrowBomb();
        } else {
            double moveSpeed = this.phaseTwoTriggered ? 1.25 : 1.15;
            this.getNavigation().moveTo(target, moveSpeed);
        }
    }

    private void scaleStatsAndAnnounceSpawn(ServerLevel serverLevel) {
        this.statsScaled = true;

        int players = 0;
        AABB area = new AABB(this.blockPosition()).inflate(PLAYER_SCALE_RADIUS);
        for (ServerPlayer player : serverLevel.getEntitiesOfClass(ServerPlayer.class, area)) {
            if (!player.isAlive()) {
                continue;
            }
            GameType mode = player.gameMode.getGameModeForPlayer();
            if (mode == GameType.SURVIVAL || mode == GameType.ADVENTURE) {
                players++;
            }
        }
        players = Math.max(1, players);

        double maxHp = 140.0 + 80.0 * (players - 1);
        AttributeInstance maxHealthAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(maxHp);
        }
        AttributeInstance armorAttr = this.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.setBaseValue(4.0);
        }
        this.setHealth((float) maxHp);
        this.bossEvent.setProgress(1.0F);

        this.spawnRoarEffects(serverLevel);
    }

    private void spawnRoarEffects(ServerLevel serverLevel) {
        serverLevel.sendParticles(
                ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 1.2, this.getZ(), 32, 1.4, 1.0, 1.4, 0.12);
        serverLevel.sendParticles(
                ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.1, this.getZ(), 18, 1.1, 0.8, 1.1, 0.05);
        serverLevel.sendParticles(
                ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 1.8, this.getZ(), 12, 0.8, 0.5, 0.8, 0.04);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.95F, 0.7F);
    }

    private void startPhaseTwo(ServerLevel serverLevel) {
        this.phaseTwoTriggered = true;
        this.currentAction = ActionType.ROAR;
        this.actionTimer = 0;
        this.actionJumpDone = false;
        this.actionImpactDone = false;
        this.getNavigation().stop();

        this.level().broadcastEntityEvent(this, EVENT_ROAR);

        // Shorten pending cooldowns for phase 2 aggression.
        this.simpleAttackCooldown = Math.min(this.simpleAttackCooldown, 10);
        this.slamCooldown = Math.min(this.slamCooldown, 40);
        this.leapCooldown = Math.min(this.leapCooldown, 50);
        this.bombCooldown = Math.min(this.bombCooldown, 35);
    }

    private void spawnMinions(ServerLevel serverLevel) {
        UUID bossId = this.getUUID();
        for (int i = 0; i < 2; i++) {
            Zombie minion = EntityType.ZOMBIE.create(serverLevel);
            if (minion == null) {
                continue;
            }
            double angle = this.getYRot() * Math.PI / 180.0 + (i == 0 ? -1.1 : 1.1);
            double spawnX = this.getX() + Math.cos(angle) * 2.0;
            double spawnZ = this.getZ() + Math.sin(angle) * 2.0;
            minion.moveTo(spawnX, this.getY(), spawnZ, this.getYRot(), 0.0F);
            minion.setBaby(true);
            minion.setPersistenceRequired();

            AttributeInstance hpAttr = minion.getAttribute(Attributes.MAX_HEALTH);
            if (hpAttr != null) {
                hpAttr.setBaseValue(14.0);
            }
            minion.setHealth(14.0F);

            // Red and green dyed leather armor.
            minion.setItemSlot(EquipmentSlot.HEAD, createDyedArmor(Items.LEATHER_HELMET, RED_ARMOR_COLOR));
            minion.setItemSlot(EquipmentSlot.CHEST, createDyedArmor(Items.LEATHER_CHESTPLATE, GREEN_ARMOR_COLOR));
            minion.setItemSlot(EquipmentSlot.LEGS, createDyedArmor(Items.LEATHER_LEGGINGS, RED_ARMOR_COLOR));
            minion.setItemSlot(EquipmentSlot.FEET, createDyedArmor(Items.LEATHER_BOOTS, GREEN_ARMOR_COLOR));
            for (EquipmentSlot slot :
                    new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
                    }) {
                minion.setDropChance(slot, 0.0F);
            }

            minion.getPersistentData().putUUID(MINION_OWNER_TAG, bossId);
            if (this.getTarget() != null) {
                minion.setTarget(this.getTarget());
            }
            serverLevel.addFreshEntity(minion);
        }
    }

    private static ItemStack createDyedArmor(Item item, int color) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color, false));
        return stack;
    }

    private void startSimpleAttack() {
        this.currentAction = ActionType.SIMPLE_ATTACK;
        this.actionTimer = 0;
        this.actionJumpDone = false;
        this.actionImpactDone = false;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, EVENT_SIMPLE_ATTACK);
    }

    private void startSlam() {
        this.currentAction = ActionType.SLAM;
        this.actionTimer = 0;
        this.actionJumpDone = false;
        this.actionImpactDone = false;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, EVENT_SLAM);
    }

    private void startLeapSlam() {
        this.currentAction = ActionType.LEAP_SLAM;
        this.actionTimer = 0;
        this.actionJumpDone = false;
        this.actionImpactDone = false;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, EVENT_SLAM);
    }

    private void startThrowBomb() {
        this.currentAction = ActionType.THROW_BOMB;
        this.actionTimer = 0;
        this.actionJumpDone = false;
        this.actionImpactDone = false;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, EVENT_THROW_BOMB);
    }

    private void tickActiveAction(ServerLevel serverLevel) {
        this.actionTimer++;
        this.getNavigation().stop();
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        switch (this.currentAction) {
            case SIMPLE_ATTACK -> {
                if (!this.actionImpactDone && this.actionTimer >= SIMPLE_ATTACK_HIT_TICK) {
                    this.actionImpactDone = true;
                    this.performSimpleAttackAoE(serverLevel);
                }
                if (this.actionTimer >= SIMPLE_ATTACK_END_TICK) {
                    this.simpleAttackCooldown =
                            this.phaseTwoTriggered ? SIMPLE_ATTACK_COOLDOWN_PHASE2 : SIMPLE_ATTACK_COOLDOWN;
                    this.currentAction = ActionType.NONE;
                }
            }
            case SLAM -> {
                if (!this.actionImpactDone && this.actionTimer >= SLAM_HIT_TICK) {
                    this.actionImpactDone = true;
                    this.performGroundSlam(serverLevel);
                }
                if (this.actionTimer >= SLAM_END_TICK) {
                    this.slamCooldown = this.phaseTwoTriggered ? 85 : 130;
                    this.currentAction = ActionType.NONE;
                }
            }
            case LEAP_SLAM -> {
                if (!this.actionJumpDone && this.actionTimer >= SLAM_JUMP_TICK) {
                    this.actionJumpDone = true;
                    this.launchSlamLeap(target);
                }
                if (!this.actionImpactDone && this.actionTimer >= SLAM_HIT_TICK) {
                    this.actionImpactDone = true;
                    this.performGroundSlam(serverLevel);
                }
                if (this.actionTimer >= SLAM_END_TICK) {
                    this.leapCooldown = this.phaseTwoTriggered ? 95 : 145;
                    this.currentAction = ActionType.NONE;
                }
            }
            case THROW_BOMB -> {
                if (!this.actionImpactDone && this.actionTimer >= THROW_BOMB_RELEASE_TICK) {
                    this.actionImpactDone = true;
                    if (target != null && target.isAlive()) {
                        this.throwGiftBomb(serverLevel, target);
                    }
                }
                if (this.actionTimer >= THROW_BOMB_END_TICK) {
                    this.bombCooldown = this.phaseTwoTriggered ? 55 : 90;
                    this.currentAction = ActionType.NONE;
                }
            }
            case ROAR -> {
                if (!this.actionJumpDone && this.actionTimer <= ROAR_CHARGE_TICK && this.actionTimer % 5 == 0) {
                    serverLevel.sendParticles(
                            ParticleTypes.SNOWFLAKE,
                            this.getX(),
                            this.getY() + 1.2,
                            this.getZ(),
                            6,
                            0.8,
                            0.6,
                            0.8,
                            0.04);
                }
                if (!this.actionImpactDone && this.actionTimer >= ROAR_START_TICK) {
                    this.actionImpactDone = true;
                    this.spawnRoarEffects(serverLevel);
                    this.spawnMinions(serverLevel);
                }
                if (this.actionTimer >= ROAR_END_TICK) {
                    this.currentAction = ActionType.NONE;
                }
            }
            case NONE -> {}
        }
    }

    private void launchSlamLeap(LivingEntity target) {
        Vec3 forward;
        double horizSpeed = 0.75;
        if (target != null && target.isAlive()) {
            Vec3 toTarget = target.position().subtract(this.position());
            Vec3 horiz = new Vec3(toTarget.x, 0.0, toTarget.z);
            if (horiz.lengthSqr() > 1.0E-4) {
                forward = horiz.normalize();
                // Aim to cover distance in ~5 ticks between 1.75s and 2.0s.
                horizSpeed = Math.min(1.35, Math.max(0.55, horiz.length() * 0.2));
            } else {
                forward = Vec3.directionFromRotation(0.0F, this.getYRot());
            }
        } else {
            forward = Vec3.directionFromRotation(0.0F, this.getYRot());
        }
        this.setDeltaMovement(forward.x * horizSpeed, 0.36, forward.z * horizSpeed);
        this.hasImpulse = true;
    }

    private void performSimpleAttackAoE(ServerLevel level) {
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.getYRot()).normalize();
        Vec3 center = this.position().add(forward.scale(1.6)).add(0.0, 1.0, 0.0);
        AABB hitBox = new AABB(center, center).inflate(1.65, 1.3, 1.65);

        level.playSound(null, this.blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 0.85F, 1.05F);
        level.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z, 10, 0.7, 0.4, 0.7, 0.06);

        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (this.phaseTwoTriggered) {
            damage += 2.0F;
        }
        for (Player player : level.getEntitiesOfClass(Player.class, hitBox)) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (player.hurt(this.damageSources().mobAttack(this), damage)) {
                player.push(forward.x * 0.55, 0.22, forward.z * 0.55);
                player.hurtMarked = true;
            }
        }
    }

    private void performGroundSlam(ServerLevel level) {
        level.playSound(null, this.blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.2F, 0.75F);
        level.playSound(
                null, this.blockPosition(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 1.1F, 0.65F);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 28, 2.2, 0.25, 2.2, 0.08);
        level.sendParticles(
                ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.5, this.getZ(), 36, 2.4, 0.5, 2.4, 0.12);

        AABB area = this.getBoundingBox().inflate(4.5, 2.0, 4.5);
        for (Player player : level.getEntitiesOfClass(Player.class, area)) {
            Vec3 push = player.position().subtract(this.position());
            Vec3 horiz = new Vec3(push.x, 0.0, push.z);
            if (horiz.lengthSqr() < 1.0E-4) {
                horiz = new Vec3(0.0, 0.0, 1.0);
            } else {
                horiz = horiz.normalize();
            }
            player.push(horiz.x * 1.1, 0.45, horiz.z * 1.1);
            player.hurtMarked = true;
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            player.hurt(this.damageSources().mobAttack(this), this.phaseTwoTriggered ? 8.0F : 6.0F);
        }
    }

    private void throwGiftBomb(ServerLevel level, LivingEntity target) {
        GiftBombProjectile bomb = new GiftBombProjectile(level, this);
        double startX = this.getX();
        double startY = this.getEyeY() - 0.1;
        double startZ = this.getZ();
        bomb.setPos(startX, startY, startZ);

        double dx = target.getX() - startX;
        double dy = target.getY() + target.getBbHeight() * 0.5 - startY;
        double dz = target.getZ() - startZ;
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        // Compute flight time and arc compensating for gravity and target elevation.
        double flightTicks = Math.max(12.0, Math.min(34.0, horizDist * 1.35 + Math.max(0.0, dy) * 0.8));
        double gravity = 0.03;
        double vx = dx / flightTicks;
        double vz = dz / flightTicks;
        double vy = (dy + 0.5 * gravity * flightTicks * flightTicks) / flightTicks;

        bomb.setDeltaMovement(vx, vy, vz);
        level.addFreshEntity(bomb);
        level.playSound(null, this.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 0.9F, 1.0F);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SIMPLE_ATTACK) {
            this.stopActionAnimations();
            this.simpleAttackAnimationState.start(this.tickCount);
            this.clientActionTicksLeft = SIMPLE_ATTACK_ANIM_TICKS;
        } else if (id == EVENT_SLAM) {
            this.stopActionAnimations();
            this.slamAnimationState.start(this.tickCount);
            this.clientActionTicksLeft = SLAM_ANIM_TICKS;
        } else if (id == EVENT_ROAR) {
            this.stopActionAnimations();
            this.roarAnimationState.start(this.tickCount);
            this.clientActionTicksLeft = ROAR_ANIM_TICKS;
        } else if (id == EVENT_THROW_BOMB) {
            this.stopActionAnimations();
            this.throwBombAnimationState.start(this.tickCount);
            this.clientActionTicksLeft = THROW_BOMB_ANIM_TICKS;
        } else {
            super.handleEntityEvent(id);
        }
    }

    private void stopActionAnimations() {
        this.simpleAttackAnimationState.stop();
        this.slamAnimationState.stop();
        this.roarAnimationState.stop();
        this.throwBombAnimationState.stop();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        this.awardVictoryKey(level, source);
        this.spawnAtLocation(new ItemStack(Items.EMERALD, 6 + this.random.nextInt(5)));
        this.spawnAtLocation(new ItemStack(Items.GOLDEN_APPLE, 1 + this.random.nextInt(2)));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.grinch_defeated"));
        }
    }

    private void awardVictoryKey(ServerLevel level, DamageSource source) {
        ServerPlayer recipient = null;
        if (source.getEntity() instanceof ServerPlayer attacker && attacker.isAlive()) {
            recipient = attacker;
        } else if (this.getKillCredit() instanceof ServerPlayer credit && credit.isAlive()) {
            recipient = credit;
        } else if (this.lastHurtByPlayer instanceof ServerPlayer last && last.isAlive()) {
            recipient = last;
        }

        if (recipient == null) {
            double bestDistSq = PLAYER_SCALE_RADIUS * PLAYER_SCALE_RADIUS;
            for (ServerPlayer candidate : level.players()) {
                if (!candidate.isAlive() || candidate.isSpectator()) {
                    continue;
                }
                double d = this.distanceToSqr(candidate);
                if (d <= bestDistSq) {
                    bestDistSq = d;
                    recipient = candidate;
                }
            }
        }

        ItemStack keyStack = new ItemStack(ModItems.GRINCH_VICTORY_KEY.get());
        if (recipient == null) {
            ItemEntity drop = new ItemEntity(level, this.getX(), this.getY() + 0.5, this.getZ(), keyStack);
            drop.setInvulnerable(true);
            drop.setUnlimitedLifetime();
            level.addFreshEntity(drop);
            return;
        }

        if (!recipient.getInventory().add(keyStack)) {
            ItemEntity drop =
                    new ItemEntity(level, recipient.getX(), recipient.getY() + 0.5, recipient.getZ(), keyStack);
            drop.setInvulnerable(true);
            drop.setUnlimitedLifetime();
            level.addFreshEntity(drop);
        }
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            this.discardLinkedMinions(serverLevel);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && reason.shouldDestroy() && this.level() instanceof ServerLevel serverLevel) {
            this.discardLinkedMinions(serverLevel);
        }
        super.remove(reason);
    }

    private void discardLinkedMinions(ServerLevel serverLevel) {
        UUID bossId = this.getUUID();
        List<Entity> toDiscard = new ArrayList<>();
        for (Entity entity : serverLevel.getAllEntities()) {
            if (entity instanceof Zombie zombie) {
                CompoundTag data = zombie.getPersistentData();
                if (data.hasUUID(MINION_OWNER_TAG) && bossId.equals(data.getUUID(MINION_OWNER_TAG))) {
                    toDiscard.add(zombie);
                }
            }
        }
        for (Entity minion : toDiscard) {
            minion.discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("StatsScaled", this.statsScaled);
        tag.putBoolean("PhaseTwoTriggered", this.phaseTwoTriggered);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.statsScaled = tag.getBoolean("StatsScaled");
        this.phaseTwoTriggered = tag.getBoolean("PhaseTwoTriggered");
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
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    /**
     * Checks all loaded GrinchBossEntity instances in the given ServerLevel without a radius limit.
     */
    public static boolean isGrinchNearby(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof GrinchBossEntity grinch && grinch.isAlive()) {
                return true;
            }
        }
        return false;
    }
}
