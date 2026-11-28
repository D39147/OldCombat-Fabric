package com.example.oldcombat.mixin;

import com.example.oldcombat.OldCombatCommand;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在没有 Fabric API 的情况下注册 /oldcombat 指令：
 * CommandManager 构造方法会逐个调用所有指令的 register(...)，
 * 我们在构造末尾把 /oldcombat 也注册进 dispatcher。
 * 单机（内置服务端）和专用服务器都会走这个构造方法。
 */
@Mixin(CommandManager.class)
public abstract class CommandManagerMixin {

    @Shadow
    @Final
    private CommandDispatcher<ServerCommandSource> dispatcher;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void oldcombat$registerCommand(CallbackInfo ci) {
        OldCombatCommand.register(this.dispatcher);
    }
}
