package com.example.oldcombat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * 客户端入口：
 * 1) 把"老版武器贴图"注册为模组内置资源包 —— 玩家可在 选项→资源包 界面自由开关（默认开启）；
 * 2) 渲染"连击计数器 + CPS"HUD（v1.3.0 独有功能）；
 * 3) 快捷键（默认 Y）打开"老PVP 控制面板"（v1.4.0），所有功能一键开关。
 */
public class OldCombatClient implements ClientModInitializer {

    public static final KeyBinding OPEN_PANEL = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "key.oldcombat.panel",
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_Y,
                    "key.categories.misc"
            )
    );

    private static final Identifier TEXTURES_PACK_ID = Identifier.of("oldcombat", "oldcombat_textures");

    @Override
    public void onInitializeClient() {
        ResourceManagerHelper.registerBuiltinResourcePack(
                TEXTURES_PACK_ID,
                FabricLoader.getInstance().getModContainer("oldcombat").orElseThrow(),
                Text.literal("Old Combat 老版武器贴图（1.8 经典）"),
                ResourcePackActivationType.DEFAULT_ENABLED
        );

        // 连击计数器 + CPS HUD（右下角）
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) {
                return;
            }
            OldCombatHud.tick(mc.player.getHealth());
            if (!OldCombatConfig.get().showComboHud) {
                return;
            }
            int x = context.getScaledWindowWidth() - 124;
            int y = context.getScaledWindowHeight() - 46;
            int combo = OldCombatHud.getCombo();
            int cps = OldCombatHud.getCps();
            int color = combo >= 5 ? 0xFFFF55 : 0xFFFFFF; // 连击≥5 变金色
            // v1.5.0：半透明背景条，文字更清晰
            context.fill(x - 4, y - 2, x + 122, y + 11, 0x80000000);
            context.drawTextWithShadow(
                    mc.textRenderer,
                    "连击 " + combo + "  |  CPS " + cps,
                    x, y, color
            );
        });

        // 按快捷键打开控制面板（v1.4.0）
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_PANEL.wasPressed()) {
                client.setScreen(new OldCombatScreen());
            }
        });
    }

    /** 老版武器贴图资源包当前是否启用 */
    public static boolean isTexturesEnabled() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ResourcePackManager rpm = mc.getResourcePackManager();
        return rpm.getEnabledNames().contains(TEXTURES_PACK_ID.toString());
    }

    /** 程序化开关老版武器贴图资源包（改完自动重载资源） */
    public static void toggleTextures() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ResourcePackManager rpm = mc.getResourcePackManager();
        String id = TEXTURES_PACK_ID.toString();
        if (rpm.getEnabledNames().contains(id)) {
            rpm.disable(id);
        } else {
            rpm.enable(id);
        }
        mc.reloadResources();
    }
}
