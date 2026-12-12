package com.ansanr.quickshulker;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 快捷潜影盒：蹲下右键空气打开 / 背包右键打开。 */
public final class SanrQuickShulker implements ModInitializer {

    public static final String MOD_ID = "sanr_quickshulker";
    public static final Logger LOG = LoggerFactory.getLogger("sanrqs");

    @Override
    public void onInitialize() {
        LOG.info("[sanrqs] loaded — hand guard active");
        OpenShulkerPayload.registerServer();

        ServerPlayNetworking.registerGlobalReceiver(OpenShulkerPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            var inv = player.getInventory();
            int slot = payload.slot();
            if (slot < 0 || slot >= inv.getContainerSize()) {
                return;
            }
            ItemStack stack = inv.getItem(slot);
            ShulkerOpener.open(player, stack);
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide() || !player.isShiftKeyDown()) {
                return InteractionResult.PASS;
            }
            ItemStack stack = player.getItemInHand(hand);
            if (!ShulkerOpener.canOpen(stack) && !ShulkerOpener.isEnderChestItem(stack)) {
                return InteractionResult.PASS;
            }
            // 准星对着方块时保持原版行为（放置），只有对空气才打开
            if (player.pick(player.blockInteractionRange(), 0.0F, false).getType() == HitResult.Type.BLOCK) {
                return InteractionResult.PASS;
            }
            LOG.info("[sanrqs] own handler fires: item={} sneak={}", stack.getItem(), player.isShiftKeyDown());
            if (player instanceof ServerPlayer serverPlayer) {
                if (ShulkerOpener.isEnderChestItem(stack)) {
                    ShulkerOpener.openEnderChest(serverPlayer);
                } else {
                    ShulkerOpener.open(serverPlayer, stack);
                }
            }
            return InteractionResult.SUCCESS;
        });
    }
}
