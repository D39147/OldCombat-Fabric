package com.example.oldcombat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

/**
 * 游戏内设置面板：/oldcombat
 * 不用改配置文件、不用重启，改完自动保存回 config/oldcombat.properties。
 *
 * 用法：
 *   /oldcombat help                   查看所有子指令
 *   /oldcombat status                 查看当前设置
 *   /oldcombat cooldown true|false    无冷却开关（true=刀刀满伤害）
 *   /oldcombat knockback <0.0-3.0>    击退强度倍数（1.0=原版）
 *   /oldcombat reach <2.0-6.0>        攻击距离（格），启用即开启"长距离"选项
 *   /oldcombat combo true|false       连击计数 HUD 开关（默认开）
 *   /oldcombat reload                 从配置文件重新读取
 */
public final class OldCombatCommand {

    private OldCombatCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("oldcombat")
                        .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                        .then(CommandManager.literal("help").executes(OldCombatCommand::help))
                        .then(CommandManager.literal("status").executes(OldCombatCommand::status))
                        .then(CommandManager.literal("cooldown")
                                .then(CommandManager.argument("on", BoolArgumentType.bool())
                                        .executes(OldCombatCommand::setCooldown)))
                        .then(CommandManager.literal("knockback")
                                .then(CommandManager.argument("value", FloatArgumentType.floatArg(0.0F, 3.0F))
                                        .executes(OldCombatCommand::setKnockback)))
                        .then(CommandManager.literal("reach")
                                .then(CommandManager.argument("value", FloatArgumentType.floatArg(2.0F, 6.0F))
                                        .executes(OldCombatCommand::setReach)))
                        .then(CommandManager.literal("combo")
                                .then(CommandManager.argument("on", BoolArgumentType.bool())
                                        .executes(OldCombatCommand::setComboHud)))
                        .then(CommandManager.literal("sweep")
                                .then(CommandManager.argument("on", BoolArgumentType.bool())
                                        .executes(OldCombatCommand::setSweep)))
                        .then(CommandManager.literal("block")
                                .then(CommandManager.argument("on", BoolArgumentType.bool())
                                        .executes(OldCombatCommand::setBlock)))
                        .then(CommandManager.literal("reload").executes(OldCombatCommand::reload))
        );
    }

    private static int help(CommandContext<ServerCommandSource> ctx) {
        send(ctx, "[老PVP] 可调指令：");
        send(ctx, "  /oldcombat status            查看当前设置");
        send(ctx, "  /oldcombat cooldown true     开启无冷却（true）或恢复原版（false）");
        send(ctx, "  /oldcombat knockback 1.0     击退强度倍数（0.0~3.0，1.0=原版）");
        send(ctx, "  /oldcombat reach 4.0         攻击距离格数（2.0~6.0）");
        send(ctx, "  /oldcombat combo true       连击计数器 HUD 开关");
        send(ctx, "  /oldcombat sweep true       横扫攻击开关（true=保留横扫）");
        send(ctx, "  /oldcombat block true       剑格挡开关（右键举剑格挡）");
        send(ctx, "  /oldcombat reload            从配置文件重新读取");
        return 1;
    }

    private static int status(CommandContext<ServerCommandSource> ctx) {
        OldCombatConfig cfg = OldCombatConfig.get();
        send(ctx, "[老PVP] 当前设置：");
        send(ctx, "  · 无冷却模式：" + (cfg.disableAttackCooldown ? "开（刀刀满伤害）" : "关（原版冷却）"));
        send(ctx, "  · 击退强度倍数：" + cfg.knockbackMultiplier + "x");
        send(ctx, "  · 攻击距离：" + (cfg.restoreAttackReach ? cfg.attackReach + " 格（已启用）" : "原版（可用 /oldcombat reach 开启）"));
        send(ctx, "  · 连击计数 HUD：" + (cfg.showComboHud ? "开" : "关"));
        send(ctx, "  · 横扫攻击：" + (cfg.enableSweepAttack ? "开（原版横扫）" : "关"));
        return 1;
    }

    private static int setCooldown(CommandContext<ServerCommandSource> ctx) {
        boolean on = BoolArgumentType.getBool(ctx, "on");
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.disableAttackCooldown = on;
        cfg.save();
        send(ctx, "[老PVP] 无冷却模式：" + (on ? "已开启，刀刀满伤害！" : "已关闭，恢复原版攻击冷却"));
        return 1;
    }

    private static int setKnockback(CommandContext<ServerCommandSource> ctx) {
        float value = FloatArgumentType.getFloat(ctx, "value");
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.knockbackMultiplier = value;
        cfg.save();
        send(ctx, "[老PVP] 击退强度倍数已设为 " + value + "x" + (value == 0.0F ? "（完全不击退）" : value == 1.0F ? "（原版强度）" : ""));
        return 1;
    }

    private static int setReach(CommandContext<ServerCommandSource> ctx) {
        float value = FloatArgumentType.getFloat(ctx, "value");
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.attackReach = value;
        cfg.restoreAttackReach = true;
        cfg.save();
        send(ctx, "[老PVP] 攻击距离已设为 " + value + " 格（已启用长距离）");
        return 1;
    }

    private static int setComboHud(CommandContext<ServerCommandSource> ctx) {
        boolean on = BoolArgumentType.getBool(ctx, "on");
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.showComboHud = on;
        cfg.save();
        send(ctx, "[老PVP] 连击计数 HUD：" + (on ? "已开启" : "已关闭"));
        return 1;
    }

    private static int setSweep(CommandContext<ServerCommandSource> ctx) {
        boolean on = BoolArgumentType.getBool(ctx, "on");
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.enableSweepAttack = on;
        cfg.save();
        send(ctx, "[老PVP] 横扫攻击：" + (on ? "已开启（原版横扫）" : "已关闭（不再横扫）"));
        return 1;
    }

    private static int setBlock(CommandContext<ServerCommandSource> ctx) {
        boolean on = BoolArgumentType.getBool(ctx, "on");
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.enableSwordBlocking = on;
        cfg.save();
        send(ctx, "[老PVP] 剑格挡：" + (on ? "已开启（副手无盾时右键举剑格挡）" : "已关闭"));
        return 1;
    }

    private static int reload(CommandContext<ServerCommandSource> ctx) {
        OldCombatConfig.get().load();
        send(ctx, "[老PVP] 已从配置文件重新读取设置");
        return 1;
    }

    private static void send(CommandContext<ServerCommandSource> ctx, String message) {
        ctx.getSource().sendFeedback(() -> Text.literal(message), false);
    }
}
