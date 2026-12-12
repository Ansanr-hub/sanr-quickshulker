package com.ansanr.quickshulker;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 把真实容器包成「菜单槽位数」大小的视图：
 * - 真实槽位以内读写都转发给目标容器（改完即生效）
 * - 菜单多出来的空位拒绝写入，避免物品被吞
 */
public final class MenuSizedView implements Container {

    private final Container target;
    private final int realSize;
    private final int menuSize;

    public MenuSizedView(Container target, int realSize, int menuSize) {
        this.target = target;
        this.realSize = realSize;
        this.menuSize = menuSize;
    }

    @Override
    public int getContainerSize() {
        return this.menuSize;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < this.realSize; i++) {
            if (!this.target.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.realSize ? this.target.getItem(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return slot >= 0 && slot < this.realSize ? this.target.removeItem(slot, amount) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return slot >= 0 && slot < this.realSize ? this.target.removeItemNoUpdate(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < this.realSize) {
            this.target.setItem(slot, stack);
        }
    }

    @Override
    public void setChanged() {
        this.target.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < this.realSize; i++) {
            this.target.setItem(i, ItemStack.EMPTY);
        }
    }
}
