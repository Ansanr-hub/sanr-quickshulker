package com.ansanr.quickshulker;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

import java.util.List;

/** 读取物品里的容器内容，打开对应大小的原版箱子界面。 */
public final class ShulkerOpener {

    private static final int DEFAULT_SIZE = 27;

    private ShulkerOpener() {
    }

    public static boolean canOpen(ItemStack stack) {
        // 只开单件的：装了堆叠类 mod 时避免一叠共用一个容器内容
        return !stack.isEmpty() && stack.getCount() == 1 && isShulkerLike(stack);
    }

    /** 空潜影盒没有 CONTAINER 组件，所以还要看方块类型。 */
    private static boolean isShulkerLike(ItemStack stack) {
        if (stack.has(DataComponents.CONTAINER)) {
            return true;
        }
        return stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof ShulkerBoxBlock;
    }

    public static void open(ServerPlayer player, ItemStack stack) {
        if (!canOpen(stack)) {
            return;
        }
        // 已经在别的界面里就不要再叠一层
        if (player.containerMenu != player.inventoryMenu) {
            return;
        }

        int size = sizeOf(stack);
        int rows = Math.max(1, Math.min(6, (size + 8) / 9));
        ShulkerContainer container = new ShulkerContainer(size, rows * 9);
        fill(container, stack, size);

        MenuType<?> type = switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };

        Component title = stack.getHoverName();
        player.openMenu(new SimpleMenuProvider(
                (syncId, inventory, p) -> new ShulkerMenu(type, syncId, inventory, container, rows, stack),
                title));
    }

    private static MenuType<?> typeFor(int rows) {
        return switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
    }

    /** 打开玩家自己的末影箱（容量由服务端/扩展 mod 决定）。 */
    public static void openEnderChest(ServerPlayer player) {
        if (player.containerMenu != player.inventoryMenu) {
            return;
        }
        Container ender = player.getEnderChestInventory();
        int size = Math.max(9, Math.min(54, ender.getContainerSize()));
        int rows = Math.max(1, Math.min(6, (size + 8) / 9));
        MenuSizedView view = new MenuSizedView(ender, size, rows * 9);
        player.openMenu(new SimpleMenuProvider(
                (syncId, inventory, p) -> new ChestMenu(typeFor(rows), syncId, inventory, view, rows),
                Component.translatable("container.enderchest")));
    }

    /** 手持的是末影箱方块物品吗。 */
    public static boolean isEnderChestItem(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() == net.minecraft.world.level.block.Blocks.ENDER_CHEST;
    }

    private static int sizeOf(ItemStack stack) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) {
            return DEFAULT_SIZE;
        }
        long count = contents.allItemsCopyStream().count();
        return count <= 0 ? DEFAULT_SIZE : (int) count;
    }

    private static void fill(ShulkerContainer container, ItemStack stack, int size) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) {
            return;
        }
        NonNullList<ItemStack> tmp = NonNullList.withSize(size, ItemStack.EMPTY);
        contents.copyInto(tmp);
        for (int i = 0; i < size; i++) {
            container.items().set(i, tmp.get(i));
        }
    }

    public static void writeBack(ItemStack stack, ShulkerContainer container) {
        if (stack.isEmpty()) {
            return;
        }
        List<ItemStack> list = container.items().stream().map(ItemStack::copy).toList();
        boolean empty = list.stream().allMatch(ItemStack::isEmpty);
        if (empty) {
            // 全空的盒子不要留一个空的容器组件，保持和原版空盒一致
            stack.remove(DataComponents.CONTAINER);
            return;
        }
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list));
    }
}
