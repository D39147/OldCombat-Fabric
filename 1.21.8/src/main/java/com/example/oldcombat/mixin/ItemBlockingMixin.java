package com.example.oldcombat.mixin;

import com.example.oldcombat.OldCombatConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * v1.5.0 剑格挡（1.21.8 / 1.21.11 版）。
 *
 * 1.21.x 里剑是"数据驱动"的普通 Item（没有 SwordItem 类），
 * 所以统一在 Item 上注入，用 ItemTags.SWORDS 识别剑：
 *  - use：主手拿剑 + 副手没盾 → 进入"使用"状态（举起剑格挡）；
 *    副手有盾 → 不拦截，原版盾牌优先格挡，两者互不冲突。
 *  - getUseAction：剑的"使用动画"标记为 BLOCK（举起姿势）。
 *  - getMaxUseTime：格挡持续时间拉满（按住不放就一直挡）。
 */
@Mixin(Item.class)
public abstract class ItemBlockingMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void oldcombat$use(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        OldCombatConfig cfg = OldCombatConfig.get();
        if (!cfg.enableSwordBlocking || hand != Hand.MAIN_HAND) {
            return;
        }
        ItemStack stack = user.getStackInHand(hand);
        if (!stack.isIn(ItemTags.SWORDS)) {
            return;
        }
        // 副手有盾 → 交给盾牌（互不冲突）
        if (user.getOffHandStack().isOf(Items.SHIELD)) {
            return;
        }
        user.setCurrentHand(hand);
        cir.setReturnValue(ActionResult.CONSUME);
    }

    @Inject(method = "getUseAction", at = @At("HEAD"), cancellable = true)
    private void oldcombat$useAction(ItemStack stack, CallbackInfoReturnable<UseAction> cir) {
        if (OldCombatConfig.get().enableSwordBlocking && stack.isIn(ItemTags.SWORDS)) {
            cir.setReturnValue(UseAction.BLOCK);
        }
    }

    @Inject(method = "getMaxUseTime", at = @At("HEAD"), cancellable = true)
    private void oldcombat$maxUseTime(ItemStack stack, LivingEntity user, CallbackInfoReturnable<Integer> cir) {
        if (OldCombatConfig.get().enableSwordBlocking && stack.isIn(ItemTags.SWORDS)) {
            cir.setReturnValue(72000);
        }
    }
}
