package com.example.oldcombat;

import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * 模组配置（无第三方依赖，使用 java.util.Properties）。
 * 配置文件位置：<游戏目录>/config/oldcombat.properties
 * 既可以在文件里改，也可以进游戏用 /oldcombat 指令实时改（会自动保存回文件）。
 */
public class OldCombatConfig {

    private static OldCombatConfig INSTANCE;

    /** 是否移除 1.9+ 攻击冷却（true=无冷却，刀刀满伤害） */
    public boolean disableAttackCooldown = true;

    /** 是否启用"还原更长的攻击距离" */
    public boolean restoreAttackReach = false;

    /** 还原后的攻击距离（格）。仅当 restoreAttackReach=true 时生效 */
    public float attackReach = 4.0F;

    /** 击退强度倍数：1.0=原版，2.0=两倍，0.0=完全不击退，最高 3.0 */
    public float knockbackMultiplier = 1.0F;

    /** 是否显示连击计数器 + CPS HUD（v1.3.0 独有功能） */
    public boolean showComboHud = true;

    /** 是否启用 1.9+ 剑的横扫攻击（true=原版横扫，false=关闭横扫） */
    public boolean enableSweepAttack = true;

    /** 是否启用 1.8 风格"剑格挡"（副手没盾时右键用剑格挡；副手有盾优先用盾） */
    public boolean enableSwordBlocking = true;

    private final File file;

    private OldCombatConfig() {
        this.file = FabricLoader.getInstance().getConfigDir().resolve("oldcombat.properties").toFile();
    }

    public static OldCombatConfig get() {
        if (INSTANCE == null) {
            INSTANCE = new OldCombatConfig();
            INSTANCE.load();
        }
        return INSTANCE;
    }

    /** 从配置文件读取（文件不存在则写入默认值） */
    public void load() {
        Properties props = new Properties();
        if (file.exists()) {
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
                this.disableAttackCooldown = Boolean.parseBoolean(props.getProperty("disableAttackCooldown", "true"));
                this.restoreAttackReach = Boolean.parseBoolean(props.getProperty("restoreAttackReach", "false"));
                this.attackReach = Float.parseFloat(props.getProperty("attackReach", "4.0"));
                this.knockbackMultiplier = Float.parseFloat(props.getProperty("knockbackMultiplier", "1.0"));
                this.showComboHud = Boolean.parseBoolean(props.getProperty("showComboHud", "true"));
                this.enableSweepAttack = Boolean.parseBoolean(props.getProperty("enableSweepAttack", "true"));
                this.enableSwordBlocking = Boolean.parseBoolean(props.getProperty("enableSwordBlocking", "true"));
                return;
            } catch (IOException | NumberFormatException ignored) {
                // 读取失败就按默认值重写
            }
        }
        save();
    }

    /** 把当前配置写回文件（/oldcombat 指令改完会自动调用） */
    public void save() {
        Properties props = new Properties();
        props.setProperty("disableAttackCooldown", String.valueOf(this.disableAttackCooldown));
        props.setProperty("restoreAttackReach", String.valueOf(this.restoreAttackReach));
        props.setProperty("attackReach", String.valueOf(this.attackReach));
        props.setProperty("knockbackMultiplier", String.valueOf(this.knockbackMultiplier));
        props.setProperty("showComboHud", String.valueOf(this.showComboHud));
        props.setProperty("enableSweepAttack", String.valueOf(this.enableSweepAttack));
        props.setProperty("enableSwordBlocking", String.valueOf(this.enableSwordBlocking));
        try {
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            try (FileOutputStream out = new FileOutputStream(file)) {
                props.store(out, "Old Combat mod config | 也可在游戏内用 /oldcombat 指令修改");
            }
        } catch (IOException ignored) {
            // 写不了配置不影响模组运行
        }
    }
}
