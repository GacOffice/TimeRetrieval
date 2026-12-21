package com.gachipack.time_retrieval.menu;

import com.gachipack.time_retrieval.registry.ModMenus;
import com.gachipack.time_retrieval.sync.VaultScope;
import com.gachipack.time_retrieval.timeloop.TimeLoopWorldData;
import java.util.UUID;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TimeVaultMenu extends AbstractContainerMenu {
    private final Container vaultContainer;
    private final int slotCount;
    private final int rows;
    private final boolean shared;

    public static TimeVaultMenu createServer(
            int containerId, Inventory playerInventory, TimeLoopWorldData data, UUID playerId) {
        int slotCount = Math.max(1, data.vaultSlots);
        boolean shared = data.vaultScope == VaultScope.SHARED;
        Container backing = new SavedDataVaultContainer(data, playerId, slotCount);
        return new TimeVaultMenu(containerId, playerInventory, backing, slotCount, shared);
    }

    public static TimeVaultMenu createClient(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        int slotCount = Math.max(1, buf.readVarInt());
        boolean shared = buf.readBoolean();
        return new TimeVaultMenu(containerId, playerInventory, new SimpleContainer(slotCount), slotCount, shared);
    }

    public TimeVaultMenu(
            int containerId, Inventory playerInventory, Container vaultContainer, int slotCount, boolean shared) {
        super(ModMenus.TIME_VAULT.get(), containerId);
        this.vaultContainer = vaultContainer;
        this.slotCount = slotCount;
        this.rows = (int) Math.ceil(slotCount / 9.0);
        this.shared = shared;

        int index = 0;
        for (int row = 0; row < this.rows; row++) {
            int colsInRow = Math.min(9, slotCount - row * 9);
            int startX = 8 + ((9 - colsInRow) * 18) / 2;
            int y = 18 + row * 18;
            for (int col = 0; col < colsInRow; col++) {
                this.addSlot(new Slot(vaultContainer, index++, startX + col * 18, y));
            }
        }

        int playerInvY = 32 + this.rows * 18;
        // Player inventory (3 rows)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, playerInvY + row * 18));
            }
        }
        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, playerInvY + 58));
        }
    }

    public int getSlotCount() {
        return this.slotCount;
    }

    public int getRows() {
        return this.rows;
    }

    public boolean isShared() {
        return this.shared;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < this.slotCount) {
                if (!this.moveItemStackTo(stack, this.slotCount, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, this.slotCount, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    private static final class SavedDataVaultContainer implements Container {
        private final TimeLoopWorldData data;
        private final UUID playerId;
        private final int size;

        private SavedDataVaultContainer(TimeLoopWorldData data, UUID playerId, int size) {
            this.data = data;
            this.playerId = playerId;
            this.size = size;
        }

        private NonNullList<ItemStack> list() {
            return this.data.getVaultFor(this.playerId);
        }

        @Override
        public int getContainerSize() {
            return this.size;
        }

        @Override
        public boolean isEmpty() {
            for (ItemStack stack : list()) {
                if (!stack.isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            NonNullList<ItemStack> items = list();
            return (slot >= 0 && slot < items.size()) ? items.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            NonNullList<ItemStack> items = list();
            if (slot < 0 || slot >= items.size()) {
                return ItemStack.EMPTY;
            }
            ItemStack current = items.get(slot);
            if (current.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack split = current.split(amount);
            if (!split.isEmpty()) {
                setChanged();
            }
            return split;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            NonNullList<ItemStack> items = list();
            if (slot < 0 || slot >= items.size()) {
                return ItemStack.EMPTY;
            }
            ItemStack old = items.get(slot);
            items.set(slot, ItemStack.EMPTY);
            return old;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            NonNullList<ItemStack> items = list();
            if (slot >= 0 && slot < items.size()) {
                items.set(slot, stack);
                if (stack.getCount() > getMaxStackSize()) {
                    stack.setCount(getMaxStackSize());
                }
                setChanged();
            }
        }

        @Override
        public void setChanged() {
            this.data.setDirty();
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            NonNullList<ItemStack> items = list();
            for (int i = 0; i < items.size(); i++) {
                items.set(i, ItemStack.EMPTY);
            }
            setChanged();
        }
    }
}
