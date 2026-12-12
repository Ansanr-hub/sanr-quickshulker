package com.ansanr.quickshulker.mixin;

import com.ansanr.quickshulker.OpenShulkerPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 背包里右键潜影盒 → 直接打开。
 * 只在「右键盘 + 拾取 + 玩家背包格 + 光标为空」时拦截，避免影响正常取放。
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true, require = 1)
    private void sanr$rightClickOpen(Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        if (button != 1 || input != ContainerInput.PICKUP || slot == null) {
            return;
        }
        if (!(slot.container instanceof Inventory)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.isSpectator()) {
            return;
        }
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        if (!self.getMenu().getCarried().isEmpty()) {
            return;
        }
        ItemStack stack = slot.getItem();
        boolean shulker = stack.has(DataComponents.CONTAINER)
                || (stack.getItem() instanceof BlockItem blockItem
                    && blockItem.getBlock() instanceof ShulkerBoxBlock);
        if (!shulker) {
            return;
        }
        ClientPlayNetworking.send(new OpenShulkerPayload(slot.getContainerSlot()));
        ci.cancel();
    }
}
