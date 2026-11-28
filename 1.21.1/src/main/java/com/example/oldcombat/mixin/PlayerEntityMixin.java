package com.example.oldcombat.mixin;

import com.example.oldcombat.OldCombatConfig;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.20.1 版：去冷却 + 击退强度调节。
 * 1.20.1 没有 getEntityInteractionRange，攻击距离功能不支持。
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Inject(method = "getAttackCooldownProgress", at = @At("HEAD"), cancellable = true)
    private void oldcombat$noCooldown(float adjust, CallbackInfoReturnable<Float> cir) {
        if (OldCombatConfig.get().disableAttackCooldown) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "getAttackCooldownProgressPerTick", at = @At("HEAD"), cancellable = true)
    private void oldcombat$noCooldownPerTick(CallbackInfoReturnable<Float> cir) {
        if (OldCombatConfig.get().disableAttackCooldown) {
            cir.setReturnValue(1.0F);
        }
    }

    // 击退强度调节：1.20.1 的 attack() 里对目标调用 LivingEntity.takeKnockback(DDD) 两次，
    // 这里把强度参数（第 0 个，double）乘上配置倍数。
    @ModifyArg(
            method = "attack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;takeKnockback(DDD)V"),
            index = 0
    )
    private double oldcombat$knockback(double strength) {
        float multiplier = OldCombatConfig.get().knockbackMultiplier;
        return multiplier != 1.0F ? strength * multiplier : strength;
    }
}
