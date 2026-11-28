package com.example.oldcombat;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 连击计数器 + CPS（每秒攻击次数）统计。
 * 纯逻辑，不依赖任何 Minecraft 类，方便跨版本移植。
 *
 * 规则：
 *  - 每次玩家攻击（attack 调用）连击数 +1；
 *  - 被打掉血（由客户端检测生命值下降）或超过 3 秒没出手 → 连击清零；
 *  - CPS = 最近 1 秒内的攻击次数。
 */
public final class OldCombatHud {

    private static final long COMBO_TIMEOUT_MS = 3000;
    private static final long CPS_WINDOW_MS = 1000;

    private static int combo = 0;
    private static long lastHitTime = 0;
    private static float lastHealth = -1.0F;
    private static final Deque<Long> hits = new ArrayDeque<>();

    private OldCombatHud() {
    }

    /** 玩家发起了攻击（客户端本地玩家才会调用） */
    public static void onPlayerAttack() {
        long now = System.currentTimeMillis();
        combo++;
        lastHitTime = now;
        hits.addLast(now);
        while (!hits.isEmpty() && now - hits.peekFirst() > CPS_WINDOW_MS) {
            hits.pollFirst();
        }
    }

    /** 每个渲染帧调用：处理超时清连击、以及被打掉血清连击 */
    public static void tick(float currentHealth) {
        long now = System.currentTimeMillis();
        if (now - lastHitTime > COMBO_TIMEOUT_MS) {
            combo = 0;
        }
        if (lastHealth >= 0.0F && currentHealth < lastHealth - 0.001F) {
            combo = 0; // 受到伤害 → 连击中断
        }
        lastHealth = currentHealth;
    }

    public static int getCombo() {
        return combo;
    }

    public static int getCps() {
        return hits.size();
    }
}
