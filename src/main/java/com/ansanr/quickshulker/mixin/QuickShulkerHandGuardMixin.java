package com.ansanr.quickshulker.mixin;

import com.ansanr.quickshulker.ShulkerOpener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 拦住原版 QuickShulker 的右键入口，不依赖它的配置（它的配置每次加载失败会重置成默认值）。
 *
 * - 潜影盒 / 末影箱：一律拦掉，交给本 mod（只在蹲下时开）
 * - 其他容器（工作台/铁砧等）：不蹲下就拦掉，蹲下交给原 mod
 *
 * require = 0：原 mod 版本变了、找不到这个 lambda 时静默跳过，不崩。
 */
@Mixin(targets = "net.kyrptonaught.quickshulker.QuickShulkerMod")
public abstract class QuickShulkerHandGuardMixin {

    private static final Logger LOG = LoggerFactory.getLogger("sanrqs");

    @Inject(method = "lambda$onInitialize$0", at = @At("HEAD"), cancellable = true, require = 0)
    private static void sanr$guardHandOpen(Player player, Level world, InteractionHand hand,
                                           CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = player.getItemInHand(hand);
        boolean ours = ShulkerOpener.canOpen(stack) || ShulkerOpener.isEnderChestItem(stack);
        boolean cancel = ours || !player.isShiftKeyDown();
        LOG.info("[sanrqs] guard fired: item={} sneak={} ours={} cancel={}",
                stack.getItem(), player.isShiftKeyDown(), ours, cancel);
        if (cancel) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
