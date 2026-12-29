package com.gachipack.time_retrieval.entity;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Simple static, invulnerable NPC entity for returning to the lobby,
 * starting/casting restart votes after victory, and opening lobby settings.
 */
public class LoopNpcEntity extends PathfinderMob {
    private static final EntityDataAccessor<String> DATA_ROLE =
            SynchedEntityData.defineId(LoopNpcEntity.class, EntityDataSerializers.STRING);

    public LoopNpcEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setInvulnerable(true);
        this.setNoGravity(true);
        this.setCustomNameVisible(true);
        this.setCustomName(Component.translatable(NpcRole.RETURN_TO_LOBBY.translationKey()));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ROLE, NpcRole.RETURN_TO_LOBBY.name());
    }

    public NpcRole getNpcRole() {
        return NpcRole.fromName(this.entityData.get(DATA_ROLE));
    }

    public void setNpcRole(NpcRole role) {
        this.entityData.set(DATA_ROLE, role.name());
        this.setCustomName(Component.translatable(role.translationKey()));
        this.setCustomNameVisible(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.setDeltaMovement(0, 0, 0);
            Player nearest = this.level().getNearestPlayer(this, 8.0);
            if (nearest != null) {
                this.getLookControl().setLookAt(nearest, 30.0F, 30.0F);
                this.yHeadRot = this.getYRot();
                this.yBodyRot = this.getYRot();
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            switch (getNpcRole()) {
                case RETURN_TO_LOBBY -> TimeRetrieval.controller().onReturnToLobbyRequested(serverPlayer);
                case RESTART_VOTE -> TimeRetrieval.controller().castOrStartRestartVote(serverPlayer);
                case LOBBY_SETTINGS -> ModNetwork.sendOpenSettingsIfAllowed(serverPlayer);
                case START_GAME -> TimeRetrieval.controller().onStartGameNpcInteract(serverPlayer);
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.getEntity() instanceof Player p && p.getAbilities().instabuild && p.isShiftKeyDown()) {
            return false;
        }
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {}

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("NpcRole", getNpcRole().name());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setNpcRole(NpcRole.fromName(tag.getString("NpcRole")));
    }
}
