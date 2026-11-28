package com.example.oldcombat.mixin;

import com.example.oldcombat.OldCombatConfig;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 核心：把“攻击冷却”这一套 1.9+ 机制抹掉。
 *
 * <p>原版 1.9+ 中，getAttackCooldownProgress() 取值在 0.0~1.0 之间，
 * 它同时决定：1) 实际造成的伤害（乘以冷却进度）；2) 击退强度；
 * 3) 是否触发“强攻击”（横扫 + 下落加成，要求进度 > 0.9）。
 * 把它永远钉在 1.0，等价于 1.9 之前：每次点击都是满伤害、满击退，
 * 于是“点击频率 = 每秒伤害”，这正是老 PVP 的手感。</p>
 *
 * <p>这个 Mixin 作用在 PlayerEntity 上，客户端与服务端都会生效：
 * 服务端决定真实伤害（权威），客户端让攻击指示标永远满格（视觉一致）。</p>
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Inject(method = "getAttackCooldownProgress", at = @At("HEAD"), cancellable = true)
    private void oldcombat$noCooldown(float adjust, CallbackInfoReturnable<Float> cir) {
        if (OldCombatConfig.get().disableAttackCooldown) {
            cir.setReturnValue(1.0F);
        }
    }

    // 攻击冷却“每 tick 进度”。原版客户端用它驱动攻击指示条的充能动画，
    // 一并钉死为 1.0，保证 UI 与伤害表现一致（指示条永远满格）。
    @Inject(method = "getAttackCooldownProgressPerTick", at = @At("HEAD"), cancellable = true)
    private void oldcombat$noCooldownPerTick(CallbackInfoReturnable<Float> cir) {
        if (OldCombatConfig.get().disableAttackCooldown) {
            cir.setReturnValue(1.0F);
        }
    }

    // 可选：还原 1.9 前更长的攻击距离（约 4.0 格）。
    // 注意：getEntityInteractionRange() 是 1.20.5+ 才有的方法。
    // 若把本模组移植到更早版本（如 1.20.1 / 1.19），请删除整个 oldcombat$reach 方法，
    // 否则启动会因找不到该方法而报错。默认目标 1.21.1 不受影响。
    // （require = 0 仅表示允许该方法的注入点为 0 个，不能屏蔽“方法不存在”的情况。）
    @Inject(method = "getEntityInteractionRange", at = @At("HEAD"), cancellable = true, require = 0)
    private void oldcombat$reach(CallbackInfoReturnable<Double> cir) {
        if (OldCombatConfig.get().restoreAttackReach) {
            cir.setReturnValue((double) OldCombatConfig.get().attackReach);
        }
    }

    // 击退强度调节：拦截 PlayerEntity.attack() 里施加击退的那一步，
    // 把传给目标实体的击退强度乘上配置里的倍数（0.0=不击退，1.0=原版，最高 3.0）。
    @ModifyArg(
            method = "attack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;knockbackTarget(Lnet/minecraft/entity/Entity;FLnet/minecraft/util/math/Vec3d;)V"),
            index = 1
    )
    private float oldcombat$knockback(float strength) {
        float multiplier = OldCombatConfig.get().knockbackMultiplier;
        return multiplier != 1.0F ? strength * multiplier : strength;
    }

    // v1.4.0：横扫攻击开关。原版 1.9+ 的剑横扫（AoE 群伤）很多老玩家不想要，
    // 关闭后 canUseSweepAttack 恒返回 false，横扫不再触发。
    @Inject(method = "canUseSweepAttack", at = @At("HEAD"), cancellable = true)
    private void oldcombat$sweep(boolean b1, boolean b2, boolean b3, CallbackInfoReturnable<Boolean> cir) {
        if (!OldCombatConfig.get().enableSweepAttack) {
            cir.setReturnValue(false);
        }
    }
}
