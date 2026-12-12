package com.ansanr.quickshulker;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** 关界面时把内容写回物品。 */
public final class ShulkerMenu extends ChestMenu {

    private final ItemStack stack;
    private final ShulkerContainer contents;

    public ShulkerMenu(MenuType<?> type, int syncId, Inventory playerInventory,
                       ShulkerContainer container, int rows, ItemStack stack) {
        super(type, syncId, playerInventory, container, rows);
        this.stack = stack;
        this.contents = container;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        ShulkerOpener.writeBack(this.stack, this.contents);
    }
}
