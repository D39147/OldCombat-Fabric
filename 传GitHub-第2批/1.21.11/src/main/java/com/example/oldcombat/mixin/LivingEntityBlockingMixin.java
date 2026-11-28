package com.example.oldcombat.mixin;

import com.example.oldcombat.OldCombatConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * v1.5.0 剑格挡的伤害判定（1.21.8 / 1.21.11 版）。
 *
 * 1.21.x 的格挡判定是"组件制"（BLOCKS_ATTACKS 组件），剑没有该组件，
 * 所以这里直接接管两个判定点：
 *  - getBlockingItem：使用中的剑也算"格挡物"（盾牌逻辑才会生效）；
 *  - getDamageBlockedAmount：剑格挡减免 50% 伤害（1.8 老手感）。
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityBlockingMixin {

    @Inject(method = "getBlockingItem", at = @At("HEAD"), cancellable = true)
    private void oldcombat$blockingItem(CallbackInfoReturnable<ItemStack> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!OldCombatConfig.get().enableSwordBlocking || !self.isUsingItem()) {
            return;
        }
        ItemStack active = self.getActiveItem();
        if (!active.isEmpty() && active.isIn(ItemTags.SWORDS)) {
            cir.setReturnValue(active);
        }
    }

    @Inject(method = "getDamageBlockedAmount", at = @At("HEAD"), cancellable = true)
    private void oldcombat$blockedAmount(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!OldCombatConfig.get().enableSwordBlocking) {
            return;
        }
        ItemStack blocking = self.getBlockingItem();
        if (blocking == null || blocking.isEmpty() || !blocking.isIn(ItemTags.SWORDS)) {
            cir.setReturnValue(amount * 0.5F); // 1.8 风格：格挡掉一半
        }
    }
}
