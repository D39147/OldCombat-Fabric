package com.example.oldcombat;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 模组入口。仅负责加载配置并打印启动日志。
 * 真正的“去冷却”逻辑在 PlayerEntityMixin 中，对服务端和客户端都生效。
 */
public class OldCombatMod implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("oldcombat");

    @Override
    public void onInitialize() {
        OldCombatConfig config = OldCombatConfig.get();
        LOGGER.info(
                "Old Combat (pre-1.9 PvP) 已加载 | 关闭攻击冷却={} | 还原攻击距离={} ({} 格)",
                config.disableAttackCooldown,
                config.restoreAttackReach,
                config.attackReach
        );
    }
}
