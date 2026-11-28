package com.example.oldcombat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * v1.5.0：老PVP 控制面板（UI 优化版）。
 * 按快捷键（默认 Y）打开；每个功能一个开关按钮，开=绿色✓ 关=灰色✗；
 * 支持一键恢复默认设置；改完自动保存。
 */
public class OldCombatScreen extends Screen {

    private static final float[] KNOCKBACK_STEPS = {0.0F, 0.5F, 1.0F, 1.5F, 2.0F, 3.0F};
    private static final float[] REACH_STEPS = {0.0F, 3.0F, 4.0F, 5.0F, 6.0F}; // 0 = 原版(关闭)

    private ButtonWidget cooldownBtn;
    private ButtonWidget sweepBtn;
    private ButtonWidget blockBtn;
    private ButtonWidget texturesBtn;
    private ButtonWidget comboBtn;
    private ButtonWidget knockbackBtn;
    private ButtonWidget reachBtn;
    private ButtonWidget resetBtn;

    public OldCombatScreen() {
        super(Text.literal("老PVP 控制面板"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = 52;
        int w = 200;
        int h = 20;

        cooldownBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> toggleCooldown()).dimensions(x, y, w, h).build());
        y += 24;
        sweepBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> toggleSweep()).dimensions(x, y, w, h).build());
        y += 24;
        blockBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> toggleBlock()).dimensions(x, y, w, h).build());
        y += 24;
        texturesBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> toggleTextures()).dimensions(x, y, w, h).build());
        y += 24;
        comboBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> toggleCombo()).dimensions(x, y, w, h).build());
        y += 24;
        knockbackBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> cycleKnockback()).dimensions(x, y, w, h).build());
        y += 24;
        reachBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> cycleReach()).dimensions(x, y, w, h).build());
        y += 28;
        resetBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> resetAll()).dimensions(x, y, w, h).build());
        y += 26;
        addDrawableChild(ButtonWidget.builder(Text.literal("关闭"), b -> this.close()).dimensions(x, y, w, h).build());

        updateLabels();
    }

    private static Text onOff(boolean on) {
        return on
                ? Text.literal("开 ✓").formatted(Formatting.GREEN)
                : Text.literal("关 ✗").formatted(Formatting.GRAY);
    }

    private void toggleCooldown() {
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.disableAttackCooldown = !cfg.disableAttackCooldown;
        cfg.save();
        updateLabels();
    }

    private void toggleSweep() {
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.enableSweepAttack = !cfg.enableSweepAttack;
        cfg.save();
        updateLabels();
    }

    private void toggleBlock() {
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.enableSwordBlocking = !cfg.enableSwordBlocking;
        cfg.save();
        updateLabels();
    }

    private void toggleTextures() {
        OldCombatClient.toggleTextures();
        updateLabels();
    }

    private void toggleCombo() {
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.showComboHud = !cfg.showComboHud;
        cfg.save();
        updateLabels();
    }

    private void cycleKnockback() {
        OldCombatConfig cfg = OldCombatConfig.get();
        float current = cfg.knockbackMultiplier;
        int next = 0;
        for (int i = 0; i < KNOCKBACK_STEPS.length; i++) {
            if (KNOCKBACK_STEPS[i] > current) {
                next = i;
                break;
            }
        }
        cfg.knockbackMultiplier = KNOCKBACK_STEPS[next];
        cfg.save();
        updateLabels();
    }

    private void cycleReach() {
        OldCombatConfig cfg = OldCombatConfig.get();
        float current = cfg.restoreAttackReach ? cfg.attackReach : 0.0F;
        int next = 0;
        for (int i = 0; i < REACH_STEPS.length; i++) {
            if (REACH_STEPS[i] > current) {
                next = i;
                break;
            }
        }
        if (next == 0) {
            cfg.restoreAttackReach = false;
            cfg.attackReach = 4.0F;
        } else {
            cfg.restoreAttackReach = true;
            cfg.attackReach = REACH_STEPS[next];
        }
        cfg.save();
        updateLabels();
    }

    private void resetAll() {
        OldCombatConfig cfg = OldCombatConfig.get();
        cfg.disableAttackCooldown = true;
        cfg.enableSweepAttack = true;
        cfg.enableSwordBlocking = true;
        cfg.restoreAttackReach = false;
        cfg.attackReach = 4.0F;
        cfg.knockbackMultiplier = 1.0F;
        cfg.showComboHud = true;
        cfg.save();
        updateLabels();
    }

    private void updateLabels() {
        OldCombatConfig cfg = OldCombatConfig.get();
        cooldownBtn.setMessage(Text.literal("无攻击冷却  ").append(onOff(cfg.disableAttackCooldown)));
        sweepBtn.setMessage(Text.literal("横扫攻击  ").append(onOff(cfg.enableSweepAttack)));
        blockBtn.setMessage(Text.literal("剑格挡（右键举剑）  ").append(onOff(cfg.enableSwordBlocking)));
        texturesBtn.setMessage(Text.literal("老版武器贴图  ").append(onOff(OldCombatClient.isTexturesEnabled())));
        comboBtn.setMessage(Text.literal("连击计数 HUD  ").append(onOff(cfg.showComboHud)));
        knockbackBtn.setMessage(Text.literal("击退强度  ").append(Text.literal(cfg.knockbackMultiplier + "x").formatted(Formatting.YELLOW)));
        reachBtn.setMessage(Text.literal("攻击距离  ").append(Text.literal(cfg.restoreAttackReach ? cfg.attackReach + " 格" : "原版").formatted(Formatting.YELLOW)));
        resetBtn.setMessage(Text.literal("恢复默认设置").formatted(Formatting.RED));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta); // 背景（含模糊）由 super 画，只能画一次
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 22, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("v1.5.1 · 设置自动保存 · 快捷键可在 选项→控制 修改"), this.width / 2, 38, 0xAAAAAA);
    }
}
