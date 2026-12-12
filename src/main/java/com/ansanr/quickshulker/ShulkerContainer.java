package com.ansanr.quickshulker;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 只暴露真实槽位，菜单多出来的空位拒绝放入，避免物品被吞。 */
public final class ShulkerContainer implements Container {

    private final NonNullList<ItemStack> items;
    private final int realSize;
    private final int menuSize;

    public ShulkerContainer(int realSize, int menuSize) {
        this.realSize = realSize;
        this.menuSize = menuSize;
        this.items = NonNullList.withSize(realSize, ItemStack.EMPTY);
    }

    public int realSize() {
        return this.realSize;
    }

    public NonNullList<ItemStack> items() {
        return this.items;
    }

    @Override
    public int getContainerSize() {
        return this.menuSize;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.realSize ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot < 0 || slot >= this.realSize) {
            return ItemStack.EMPTY;
        }
        ItemStack current = this.items.get(slot);
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = current.split(amount);
        if (!taken.isEmpty()) {
            this.setChanged();
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot < 0 || slot >= this.realSize) {
            return ItemStack.EMPTY;
        }
        ItemStack current = this.items.get(slot);
        this.items.set(slot, ItemStack.EMPTY);
        return current;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.realSize) {
            return;
        }
        this.items.set(slot, stack);
        this.setChanged();
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < this.realSize; i++) {
            this.items.set(i, ItemStack.EMPTY);
        }
    }
}
