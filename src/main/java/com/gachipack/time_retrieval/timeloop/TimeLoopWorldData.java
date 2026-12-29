package com.gachipack.time_retrieval.timeloop;

import com.gachipack.time_retrieval.Config;
import com.gachipack.time_retrieval.dungeon.DungeonSite;
import com.gachipack.time_retrieval.sync.LoopLimits;
import com.gachipack.time_retrieval.sync.VaultScope;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Separate SavedData ('time_retrieval_loop') isolated from salolib's 'salolib_timeloop'.
 * Stores loop timer state, locked run settings, persistent vaults, active-player roster,
 * door coordinates, and victory voting state.
 */
public final class TimeLoopWorldData extends SavedData {
    public static final String FILE_NAME = "time_retrieval_loop";
    public static final SavedData.Factory<TimeLoopWorldData> FACTORY =
            new SavedData.Factory<>(TimeLoopWorldData::new, TimeLoopWorldData::load);

    public LoopPhase phase = LoopPhase.IDLE;
    public boolean paused = false;
    public double initialBudgetMinutes = LoopLimits.DEFAULT_INITIAL_MINUTES;
    public double shiftMinutes = LoopLimits.DEFAULT_SHIFT_MINUTES;
    public int voteSeconds = LoopLimits.DEFAULT_VOTE_SECONDS;
    public int vaultSlots = LoopLimits.DEFAULT_VAULT_SLOTS;
    public VaultScope vaultScope = VaultScope.PER_PLAYER;
    public boolean settingsLockedForRun = false;

    public long currentBudgetTicks = 0L;
    public long remainingTicks = 0L;
    public int loopCount = 0;

    public int gameOverWaitTicks = 0;
    public int transferWaitTicks = 0;
    public boolean shutdownWillRegenerate = false;

    public boolean victoryReached = false;
    public String lastError = "";

    // Players who entered GAME and have not yet returned via NPC / GAME_OVER / vote.
    public final Set<UUID> activePlayers = new HashSet<>();

    // Vote state (only usable after VICTORY).
    public boolean voteActive = false;
    public int voteTicksRemaining = 0;
    public final Set<UUID> votes = new HashSet<>();

    // Starting door coordinates so victory tree and NPCs know where to spawn.
    public @Nullable BlockPos doorOrigin = null;
    public @Nullable ResourceLocation doorDimension = null;
    public Direction doorFacing = Direction.SOUTH;

    // Persistent vaults outside salolib player snapshots and safe from player death.
    public final Map<UUID, NonNullList<ItemStack>> playerVaults = new HashMap<>();
    public NonNullList<ItemStack> sharedVault = NonNullList.withSize(1, ItemStack.EMPTY);

    // The 5 festive dungeons (3 key dungeons + 2 Grinch summon dungeons).
    public final List<DungeonSite> dungeons = new ArrayList<>();

    public static TimeLoopWorldData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(FACTORY, FILE_NAME);
    }

    public NonNullList<ItemStack> getVaultFor(UUID playerId) {
        int size = Math.max(1, this.vaultSlots);
        if (this.vaultScope == VaultScope.SHARED) {
            this.sharedVault = resize(this.sharedVault, size);
            return this.sharedVault;
        }
        NonNullList<ItemStack> list =
                this.playerVaults.computeIfAbsent(playerId, id -> NonNullList.withSize(size, ItemStack.EMPTY));
        if (list.size() != size) {
            list = resize(list, size);
            this.playerVaults.put(playerId, list);
        }
        return list;
    }

    public void setVaultFor(UUID playerId, NonNullList<ItemStack> items) {
        if (this.vaultScope == VaultScope.SHARED) {
            this.sharedVault = items;
        } else {
            this.playerVaults.put(playerId, items);
        }
        this.setDirty();
    }

    private static NonNullList<ItemStack> resize(NonNullList<ItemStack> oldList, int newSize) {
        if (oldList.size() == newSize) {
            return oldList;
        }
        NonNullList<ItemStack> resized = NonNullList.withSize(newSize, ItemStack.EMPTY);
        int copyCount = Math.min(oldList.size(), newSize);
        for (int i = 0; i < copyCount; i++) {
            resized.set(i, oldList.get(i));
        }
        return resized;
    }

    public void resetRunState() {
        this.phase = LoopPhase.IDLE;
        this.paused = false;
        this.settingsLockedForRun = false;
        this.currentBudgetTicks = 0L;
        this.remainingTicks = 0L;
        this.loopCount = 0;
        this.gameOverWaitTicks = 0;
        this.transferWaitTicks = 0;
        this.shutdownWillRegenerate = false;
        this.victoryReached = false;
        this.lastError = "";
        this.voteActive = false;
        this.voteTicksRemaining = 0;
        this.votes.clear();
        this.playerVaults.clear();
        this.sharedVault = NonNullList.withSize(Math.max(1, this.vaultSlots), ItemStack.EMPTY);
        this.dungeons.clear();
        this.setDirty();
    }

    public void clearVote() {
        this.voteActive = false;
        this.voteTicksRemaining = 0;
        this.votes.clear();
        this.setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putString("Phase", this.phase.name());
        tag.putBoolean("Paused", this.paused);
        tag.putDouble("initialBudgetMinutes", this.initialBudgetMinutes);
        tag.putDouble("shiftMinutes", this.shiftMinutes);
        tag.putInt("VoteSeconds", this.voteSeconds);
        tag.putInt("VaultSlots", this.vaultSlots);
        tag.putString("VaultScope", this.vaultScope.name());
        tag.putBoolean("SettingsLockedForRun", this.settingsLockedForRun);
        tag.putLong("CurrentBudgetTicks", this.currentBudgetTicks);
        tag.putLong("RemainingTicks", this.remainingTicks);
        tag.putInt("LoopCount", this.loopCount);
        tag.putInt("GameOverWaitTicks", this.gameOverWaitTicks);
        tag.putInt("TransferWaitTicks", this.transferWaitTicks);
        tag.putBoolean("ShutdownWillRegenerate", this.shutdownWillRegenerate);
        tag.putBoolean("VictoryReached", this.victoryReached);
        tag.putString("LastError", this.lastError);

        tag.put("ActivePlayers", writeUuidList(this.activePlayers));

        tag.putBoolean("VoteActive", this.voteActive);
        tag.putInt("VoteTicksRemaining", this.voteTicksRemaining);
        tag.put("Votes", writeUuidList(this.votes));

        if (this.doorOrigin != null) {
            tag.putLong("DoorOrigin", this.doorOrigin.asLong());
        }
        if (this.doorDimension != null) {
            tag.putString("DoorDimension", this.doorDimension.toString());
        }
        tag.putString("DoorFacing", this.doorFacing.getName());

        ListTag playerVaultList = new ListTag();
        for (Map.Entry<UUID, NonNullList<ItemStack>> entry : this.playerVaults.entrySet()) {
            CompoundTag pvTag = new CompoundTag();
            pvTag.putUUID("Owner", entry.getKey());
            pvTag.put("Items", saveItemList(entry.getValue(), registries));
            playerVaultList.add(pvTag);
        }
        tag.put("PlayerVaults", playerVaultList);
        tag.put("SharedVault", saveItemList(this.sharedVault, registries));

        ListTag dungeonList = new ListTag();
        for (DungeonSite site : this.dungeons) {
            dungeonList.add(site.save());
        }
        tag.put("Dungeons", dungeonList);

        return tag;
    }

    public static TimeLoopWorldData load(CompoundTag tag, HolderLookup.Provider registries) {
        TimeLoopWorldData data = new TimeLoopWorldData();
        String phaseName = tag.getString("Phase");
        try {
            data.phase = phaseName.isEmpty() ? LoopPhase.IDLE : LoopPhase.valueOf(phaseName);
        } catch (IllegalArgumentException ex) {
            data.phase = LoopPhase.IDLE;
        }
        data.paused = tag.getBoolean("Paused");
        data.initialBudgetMinutes = LoopLimits.clampMinutes(
                tag.contains("initialBudgetMinutes")
                        ? tag.getDouble("initialBudgetMinutes")
                        : LoopLimits.DEFAULT_INITIAL_MINUTES,
                LoopLimits.DEFAULT_INITIAL_MINUTES);
        data.shiftMinutes = LoopLimits.clampMinutes(
                tag.contains("shiftMinutes") ? tag.getDouble("shiftMinutes") : LoopLimits.DEFAULT_SHIFT_MINUTES,
                LoopLimits.DEFAULT_SHIFT_MINUTES);
        data.voteSeconds = LoopLimits.clampVoteSeconds(
                tag.contains("VoteSeconds") ? tag.getInt("VoteSeconds") : LoopLimits.DEFAULT_VOTE_SECONDS);
        data.vaultSlots = LoopLimits.clampVaultSlots(
                tag.contains("VaultSlots") ? tag.getInt("VaultSlots") : LoopLimits.DEFAULT_VAULT_SLOTS,
                Config.MAX_VAULT_SLOTS.get());
        data.vaultScope = VaultScope.fromName(tag.getString("VaultScope"));
        data.settingsLockedForRun = tag.getBoolean("SettingsLockedForRun");
        data.currentBudgetTicks = Math.max(0L, tag.getLong("CurrentBudgetTicks"));
        data.remainingTicks = Math.max(0L, tag.getLong("RemainingTicks"));
        data.loopCount = Math.max(0, tag.getInt("LoopCount"));
        data.gameOverWaitTicks = Math.max(0, tag.getInt("GameOverWaitTicks"));
        data.transferWaitTicks = Math.max(0, tag.getInt("TransferWaitTicks"));
        data.shutdownWillRegenerate = tag.getBoolean("ShutdownWillRegenerate");
        data.victoryReached = tag.getBoolean("VictoryReached");
        data.lastError = tag.getString("LastError");

        readUuidList(tag.getList("ActivePlayers", Tag.TAG_INT_ARRAY), data.activePlayers);

        data.voteActive = tag.getBoolean("VoteActive");
        data.voteTicksRemaining = Math.max(0, tag.getInt("VoteTicksRemaining"));
        readUuidList(tag.getList("Votes", Tag.TAG_INT_ARRAY), data.votes);

        if (tag.contains("DoorOrigin", Tag.TAG_LONG)) {
            data.doorOrigin = BlockPos.of(tag.getLong("DoorOrigin"));
        }
        if (tag.contains("DoorDimension", Tag.TAG_STRING)) {
            data.doorDimension = ResourceLocation.tryParse(tag.getString("DoorDimension"));
        }
        Direction facing = Direction.byName(tag.getString("DoorFacing"));
        data.doorFacing = (facing != null && facing.getAxis().isHorizontal()) ? facing : Direction.SOUTH;

        ListTag playerVaultList = tag.getList("PlayerVaults", Tag.TAG_COMPOUND);
        for (Tag raw : playerVaultList) {
            CompoundTag pvTag = (CompoundTag) raw;
            if (pvTag.hasUUID("Owner")) {
                UUID owner = pvTag.getUUID("Owner");
                data.playerVaults.put(
                        owner, loadItemList(pvTag.getList("Items", Tag.TAG_COMPOUND), data.vaultSlots, registries));
            }
        }
        data.sharedVault = loadItemList(tag.getList("SharedVault", Tag.TAG_COMPOUND), data.vaultSlots, registries);

        ListTag dungeonList = tag.getList("Dungeons", Tag.TAG_COMPOUND);
        for (Tag raw : dungeonList) {
            data.dungeons.add(DungeonSite.load((CompoundTag) raw));
        }

        return data;
    }

    private static ListTag writeUuidList(Set<UUID> uuids) {
        ListTag list = new ListTag();
        for (UUID uuid : uuids) {
            list.add(NbtUtils.createUUID(uuid));
        }
        return list;
    }

    private static void readUuidList(ListTag list, Set<UUID> out) {
        for (Tag t : list) {
            out.add(NbtUtils.loadUUID(t));
        }
    }

    private static ListTag saveItemList(NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putInt("Slot", i);
                itemTag.put("Stack", stack.save(registries));
                list.add(itemTag);
            }
        }
        return list;
    }

    private static NonNullList<ItemStack> loadItemList(ListTag list, int size, HolderLookup.Provider registries) {
        NonNullList<ItemStack> result = NonNullList.withSize(Math.max(1, size), ItemStack.EMPTY);
        for (Tag raw : list) {
            CompoundTag itemTag = (CompoundTag) raw;
            int slot = itemTag.getInt("Slot");
            if (slot >= 0 && slot < result.size() && itemTag.contains("Stack", Tag.TAG_COMPOUND)) {
                ItemStack stack = ItemStack.parse(registries, itemTag.getCompound("Stack"))
                        .orElse(ItemStack.EMPTY);
                result.set(slot, stack);
            }
        }
        return result;
    }
}
