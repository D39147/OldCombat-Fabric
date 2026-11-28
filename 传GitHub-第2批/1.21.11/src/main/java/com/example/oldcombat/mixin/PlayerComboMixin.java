package com.example.oldcombat.mixin;

import com.example.oldcombat.OldCombatHud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 连击计数：只在客户端生效（配置在 oldcombat.mixins.json 的 client 段），
 * 仅统计本地玩家发起的攻击。
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerComboMixin {

    @Inject(method = "attack", at = @At("HEAD"))
    private void oldcombat$countCombo(Entity target, CallbackInfo ci) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            OldCombatHud.onPlayerAttack();
        }
    }
}
