package com.example.oldcombat.mixin;

import com.example.oldcombat.OldCombatConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * v1.5.0 剑格挡（1.20.1 经典版）。
 *
 * 1.20.1 的格挡走"UseAction.BLOCK"老机制：
 *  - use：主手拿剑 + 副手没盾 → 进入使用状态（举起剑格挡）；副手有盾 → 让位给盾牌。
 *  - getUseAction：剑的使用动画 = BLOCK（1.8 举剑姿势）。
 *  - getMaxUseTime：按住右键一直格挡。
 * 之后原版 isBlocking() 会自动判定格挡并减免伤害。
 */
@Mixin(Item.class)
public abstract class ItemBlockingMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void oldcombat$use(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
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
        cir.setReturnValue(TypedActionResult.success(stack));
    }

    @Inject(method = "getUseAction", at = @At("HEAD"), cancellable = true)
    private void oldcombat$useAction(ItemStack stack, CallbackInfoReturnable<UseAction> cir) {
        if (OldCombatConfig.get().enableSwordBlocking && stack.isIn(ItemTags.SWORDS)) {
            cir.setReturnValue(UseAction.BLOCK);
        }
    }

    @Inject(method = "getMaxUseTime", at = @At("HEAD"), cancellable = true)
    private void oldcombat$maxUseTime(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (OldCombatConfig.get().enableSwordBlocking && stack.isIn(ItemTags.SWORDS)) {
            cir.setReturnValue(72000);
        }
    }
}
