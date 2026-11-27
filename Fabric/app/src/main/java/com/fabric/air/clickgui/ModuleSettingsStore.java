package com.fabric.air;

import android.content.SharedPreferences;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Owns UI-only module setting definitions and their local persisted values. */
final class ModuleSettingsStore {

    private static final String STORAGE_PREFIX = "module_setting_";
    static final String SHORTCUT_VISIBILITY_KEY = "show_shortcut";
    private static final String RESET_KEY = "__reset__";
    private static final int COLOR_AQUA = Color.rgb(103, 198, 228);
    private static final int COLOR_VIOLET = Color.rgb(157, 131, 242);
    private static final int COLOR_GREEN = Color.rgb(109, 205, 153);
    private static final int COLOR_AMBER = Color.rgb(238, 184, 84);
    private static final int COLOR_ROSE = Color.rgb(231, 116, 141);
    private final SharedPreferences preferences;
    private final Map<String, List<ModuleSetting>> settingsByModule = new LinkedHashMap<>();
    private final Map<ModuleSetting, String> storageKeys = new IdentityHashMap<>();
    private final Map<ModuleSetting, String> moduleIds = new IdentityHashMap<>();

    ModuleSettingsStore(SharedPreferences preferences) {
        this.preferences = preferences;
        registerCombat();
        registerMotion();
        registerWorld();
        registerRender();
        registerPlayer();
        registerMisc();
        registerHud();
    }

    List<ModuleSetting> getSettings(ModuleItem module) {
        if (module == null) {
            return Collections.emptyList();
        }
        List<ModuleSetting> settings = settingsByModule.get(module.id);
        if (settings == null) {
            // A few modules intentionally have no feature-specific controls. They still receive
            // the common shortcut visibility control without needing a bespoke settings panel.
            register(module.id);
            settings = settingsByModule.get(module.id);
        }
        return settings == null ? Collections.emptyList() : settings;
    }

    ModuleSetting findSetting(ModuleItem module, String key) {
        if (key == null) {
            return null;
        }
        for (ModuleSetting setting : getSettings(module)) {
            if (key.equals(setting.getKey())) {
                return setting;
            }
        }
        return null;
    }

    void toggle(ModuleSetting setting) {
        setting.toggleBoolean();
        persist(setting);
    }

    void setSlider(ModuleSetting setting, float value) {
        setting.setSliderValue(value);
    }

    void selectOption(ModuleSetting setting, int option) {
        setting.setSelectedOption(option);
        persist(setting);
    }

    void setColor(ModuleSetting setting, int color) {
        setting.setColorValue(color);
        persist(setting);
    }

    void setText(ModuleSetting setting, String value) {
        setting.setTextValue(value);
    }

    /** Persists a drag or text-edit session once it has settled. */
    void commit(ModuleSetting setting) {
        persist(setting);
    }

    void trigger(ModuleSetting setting) {
        if (setting == null) {
            return;
        }
        if (RESET_KEY.equals(setting.getKey())) {
            resetSettings(moduleIds.get(setting));
        }
        setting.triggerAction();
    }

    /** Restores every persisted value of one module to its authored default. */
    private void resetSettings(String moduleId) {
        List<ModuleSetting> settings = moduleId == null ? null : settingsByModule.get(moduleId);
        if (settings == null) {
            return;
        }
        SharedPreferences.Editor editor = preferences.edit();
        for (ModuleSetting setting : settings) {
            if (setting.getType() == ModuleSetting.Type.ACTION) {
                continue;
            }
            setting.resetToDefault();
            String storageKey = storageKeys.get(setting);
            if (storageKey != null) {
                setting.persist(editor, storageKey);
            }
        }
        editor.apply();
    }

    /** Re-applies all persisted values after an external change such as a config import. */
    void reload() {
        for (List<ModuleSetting> settings : settingsByModule.values()) {
            for (ModuleSetting setting : settings) {
                setting.resetToDefault();
                String storageKey = storageKeys.get(setting);
                if (storageKey != null) {
                    setting.restore(preferences, storageKey);
                }
            }
        }
    }

    private void persist(ModuleSetting setting) {
        String storageKey = storageKeys.get(setting);
        if (storageKey == null) {
            return;
        }
        SharedPreferences.Editor editor = preferences.edit();
        setting.persist(editor, storageKey);
        editor.apply();
    }

    private void register(String moduleId, ModuleSetting... values) {
        ArrayList<ModuleSetting> settings = new ArrayList<>();
        // This is a common presentation control, so keep it at the top of every module panel.
        restoreAndAdd(moduleId, settings,
                ModuleSetting.bool(SHORTCUT_VISIBILITY_KEY, "显示快捷按钮", false));
        for (ModuleSetting value : values) {
            restoreAndAdd(moduleId, settings, value);
        }
        // Bottom-of-panel action that restores the module's values to their defaults.
        restoreAndAdd(moduleId, settings, ModuleSetting.action(RESET_KEY, "恢复默认"));
        settingsByModule.put(moduleId, Collections.unmodifiableList(settings));
    }

    private void restoreAndAdd(String moduleId, List<ModuleSetting> settings, ModuleSetting value) {
        String storageKey = STORAGE_PREFIX + moduleId + "_" + value.getKey();
        value.restore(preferences, storageKey);
        settings.add(value);
        storageKeys.put(value, storageKey);
        moduleIds.put(value, moduleId);
    }

    private void registerCombat() {
        register("kill_aura",
                ModuleSetting.slider("range", "攻击范围", 1f, 6f, 0.1f, 3.2f),
                ModuleSetting.slider("cps", "攻击速度 (CPS)", 1f, 20f, 1f, 10f),
                ModuleSetting.choice("priority", "目标优先级", 0, "距离", "血量", "角度"),
                ModuleSetting.bool("players", "目标玩家", true),
                ModuleSetting.bool("mobs", "目标生物", false));
        register("auto_aim",
                ModuleSetting.slider("range", "锁定范围", 1f, 12f, 0.5f, 5f),
                ModuleSetting.slider("smooth", "平滑速度", 1f, 100f, 1f, 65f),
                ModuleSetting.bool("silent", "静默模式", false),
                ModuleSetting.choice("point", "目标锁定点", 1, "头部", "胸部", "脚部"));
        register("auto_click",
                ModuleSetting.slider("cps", "点击 CPS", 1f, 30f, 1f, 12f),
                ModuleSetting.bool("random", "随机化", true),
                ModuleSetting.choice("click", "点击类型", 0, "左键", "右键", "双键"));
        register("hitbox",
                ModuleSetting.slider("x", "X 轴扩展", 0f, 2f, 0.1f, 0.3f),
                ModuleSetting.slider("y", "Y 轴扩展", 0f, 2f, 0.1f, 0.2f),
                ModuleSetting.slider("z", "Z 轴扩展", 0f, 2f, 0.1f, 0.3f),
                ModuleSetting.bool("players", "目标玩家", true),
                ModuleSetting.bool("mobs", "目标生物", false));
        register("infinite_aura",
                ModuleSetting.slider("range", "攻击范围", 2f, 32f, 1f, 12f),
                ModuleSetting.slider("cps", "攻击速度", 1f, 20f, 1f, 8f),
                ModuleSetting.bool("walls", "穿墙攻击", false));
        register("anti_knockback",
                ModuleSetting.slider("strength", "击退减免", 0f, 100f, 1f, 100f),
                ModuleSetting.bool("horizontal", "水平方向", true),
                ModuleSetting.bool("vertical", "垂直方向", true));
        register("surround",
                ModuleSetting.slider("distance", "环绕距离", 1f, 8f, 0.5f, 3f),
                ModuleSetting.bool("direction", "自动换向", true));
        register("back_track",
                ModuleSetting.slider("delay", "回溯延迟", 0f, 1000f, 25f, 250f),
                ModuleSetting.bool("teleport", "瞬移切换", false));
        register("criticals",
                ModuleSetting.choice("mode", "触发模式", 0, "跳跃", "地面", "数据包"),
                ModuleSetting.bool("weapon", "仅武器触发", true));
        register("blink",
                ModuleSetting.choice("mode", "模式", 0, "Normal", "Legit", "Teleport", "FakeLag"),
                ModuleSetting.slider("ticks", "Tick 延迟", 1f, 40f, 1f, 8f));
    }

    private void registerMotion() {
        register("fly",
                ModuleSetting.slider("speed", "飞行速度", 0.1f, 5f, 0.1f, 1.2f),
                ModuleSetting.choice("mode", "模式", 0, "普通", "瞬移", "滑翔"),
                ModuleSetting.bool("anti_kick", "防踢保护", true));
        register("step",
                ModuleSetting.slider("height", "跳跃高度", 0.5f, 4f, 0.5f, 1f),
                ModuleSetting.bool("reverse", "反向模式", false));
        register("move_jump",
                ModuleSetting.slider("height", "跳跃高度", 0.5f, 3f, 0.1f, 1f),
                ModuleSetting.slider("boost", "速度加成倍率", 1f, 3f, 0.1f, 1.2f));
        register("jumping",
                ModuleSetting.slider("distance", "跳跃距离", 1f, 10f, 0.5f, 3f),
                ModuleSetting.slider("height", "跳跃高度", 0.5f, 5f, 0.5f, 1f),
                ModuleSetting.choice("mode", "运动模式", 0, "爆发", "持续", "蓄力"));
        register("no_slow",
                ModuleSetting.bool("eat", "进食无减速", true),
                ModuleSetting.bool("block", "格挡无减速", true),
                ModuleSetting.bool("aim", "瞄准无减速", true),
                ModuleSetting.bool("web", "蜘蛛网无减速", true),
                ModuleSetting.bool("block_slow", "方块无减速", false));
        register("jesus",
                ModuleSetting.choice("mode", "行走模式", 0, "固体", "跳跃", "悬浮"),
                ModuleSetting.bool("jump", "水上跳跃", false));
        register("zoom_fly",
                ModuleSetting.slider("speed", "飞行速度", 0.1f, 5f, 0.1f, 1f),
                ModuleSetting.slider("zoom", "缩放视角", 1f, 8f, 0.5f, 2f));
        register("auto_sprint",
                ModuleSetting.bool("all_direction", "全方向疾跑", true),
                ModuleSetting.bool("keep", "保持冲刺", true));
        register("void_bounce",
                ModuleSetting.slider("strength", "回弹力度", 0.1f, 4f, 0.1f, 1f),
                ModuleSetting.bool("detect", "自动检测", true));
        register("no_fall",
                ModuleSetting.choice("mode", "模式", 0, "数据包", "地面", "反作弊"),
                ModuleSetting.bool("water", "自动水桶", false));
        register("scaffold",
                ModuleSetting.slider("delay", "放置延迟", 0f, 500f, 25f, 75f),
                ModuleSetting.bool("sprint", "疾跑搭路", true),
                ModuleSetting.bool("silent", "静默放置", false));
        register("crawler",
                ModuleSetting.slider("speed", "爬行速度", 0.1f, 3f, 0.1f, 1f),
                ModuleSetting.bool("switch", "自动切换", true));
        register("phase",
                ModuleSetting.choice("mode", "模式", 0, "数据包", "拉回", "瞬移"),
                ModuleSetting.slider("distance", "穿越距离", 0.1f, 5f, 0.1f, 1f));
        register("click_tp", ModuleSetting.bool("walls", "穿墙开关", false));
    }

    private void registerWorld() {
        register("area_break",
                ModuleSetting.slider("radius", "破坏半径", 1f, 8f, 1f, 2f),
                ModuleSetting.bool("filter", "智能方块过滤", true),
                ModuleSetting.bool("instant", "瞬间破坏", false));
        register("auto_bed",
                ModuleSetting.slider("delay", "挖掘延迟", 0f, 500f, 25f, 100f),
                ModuleSetting.bool("close", "完成后自动关闭", true));
        register("game_time",
                ModuleSetting.choice("preset", "时间预设", 0, "白天", "夜晚", "日落", "日出"),
                ModuleSetting.bool("freeze", "冻结时间", false));
        register("chest_aura",
                ModuleSetting.slider("range", "交互范围", 1f, 8f, 0.5f, 4f),
                ModuleSetting.bool("close", "自动关闭", true));
        register("steal_items",
                ModuleSetting.slider("delay", "取物延迟", 0f, 500f, 25f, 80f),
                ModuleSetting.bool("valuable", "贵重物品过滤", true));
        register("anti_bot",
                ModuleSetting.choice("mode", "检测模式", 0, "智能", "严格", "宽松"),
                ModuleSetting.bool("notify", "通知", true));
        register("remote_shop", ModuleSetting.bool("trade", "自动交易", false));
        register("suicide_aura",
                ModuleSetting.slider("range", "攻击范围", 1f, 8f, 0.5f, 3f),
                ModuleSetting.choice("mode", "自毁模式", 0, "普通", "延迟", "静默"));
    }

    private void registerRender() {
        register("potion_effects",
                ModuleSetting.bool("timer", "计时器显示", true),
                ModuleSetting.text("label", "自定义标签", ""));
        register("motion_cam",
                ModuleSetting.slider("strength", "动态强度", 0f, 2f, 0.1f, 0.7f),
                ModuleSetting.slider("sway", "视角摆动", 0f, 2f, 0.1f, 0.5f));
        register("swing_anim",
                ModuleSetting.choice("style", "动画风格", 0, "默认", "平滑", "快速", "慢速"),
                ModuleSetting.slider("speed", "动画速度", 0.2f, 3f, 0.1f, 1f));
        register("gyro",
                ModuleSetting.slider("speed", "屏幕旋转速度", 0f, 5f, 0.1f, 1f),
                ModuleSetting.bool("reverse", "反转开关", false));
        register("player_panel",
                ModuleSetting.choice("content", "显示内容", 0, "血量", "装备", "状态效果"));
        register("esp",
                ModuleSetting.choice("mode", "渲染模式", 0, "方框", "填充", "轮廓", "发光"),
                ModuleSetting.choice("target", "目标过滤", 0, "玩家", "生物", "全部"),
                ModuleSetting.color("color", "颜色", COLOR_AQUA,
                        COLOR_AQUA, COLOR_VIOLET, COLOR_GREEN, COLOR_AMBER, COLOR_ROSE));
        register("tracers",
                ModuleSetting.slider("width", "线条宽度", 1f, 6f, 0.5f, 2f),
                ModuleSetting.color("color", "线条颜色", COLOR_AQUA,
                        COLOR_AQUA, COLOR_VIOLET, COLOR_GREEN, COLOR_AMBER, COLOR_ROSE),
                ModuleSetting.choice("target", "目标类型", 0, "玩家", "生物", "全部"));
        register("game_render",
                ModuleSetting.bool("bright", "全亮", true),
                ModuleSetting.bool("fog", "无雾", true),
                ModuleSetting.bool("weather", "无天气", false),
                ModuleSetting.slider("gamma", "伽马值", 0f, 10f, 0.5f, 2f));
        register("halo",
                ModuleSetting.slider("radius", "光环半径", 1f, 12f, 0.5f, 4f),
                ModuleSetting.color("color", "颜色", COLOR_VIOLET,
                        COLOR_AQUA, COLOR_VIOLET, COLOR_GREEN, COLOR_AMBER, COLOR_ROSE));
        register("trajectory",
                ModuleSetting.slider("width", "线条宽度", 1f, 6f, 0.5f, 2f),
                ModuleSetting.color("color", "颜色", COLOR_GREEN,
                        COLOR_AQUA, COLOR_VIOLET, COLOR_GREEN, COLOR_AMBER, COLOR_ROSE),
                ModuleSetting.bool("landing", "落点标记", true));
        register("particle_fx",
                ModuleSetting.choice("preset", "粒子预设", 0, "流星", "爱心", "音符", "火焰", "星星"),
                ModuleSetting.slider("count", "数量", 1f, 150f, 1f, 32f));
        register("trails",
                ModuleSetting.slider("length", "拖尾长度", 1f, 20f, 1f, 8f),
                ModuleSetting.color("color", "颜色", COLOR_AQUA,
                        COLOR_AQUA, COLOR_VIOLET, COLOR_GREEN, COLOR_AMBER, COLOR_ROSE),
                ModuleSetting.slider("duration", "持续时间", 100f, 5000f, 100f, 1200f));
        register("zoom",
                ModuleSetting.slider("scale", "缩放倍率", 1f, 10f, 0.5f, 3f),
                ModuleSetting.bool("smooth", "平滑缩放", true));
        register("xray",
                ModuleSetting.slider("count", "方块数量", 1f, 256f, 1f, 32f),
                ModuleSetting.choice("filter", "过滤类型", 0, "矿石", "地形", "箱子"));
        register("damage_particles",
                ModuleSetting.choice("mode", "显示模式", 0, "默认", "暴击", "Sharpness"),
                ModuleSetting.slider("count", "粒子数量", 1f, 100f, 1f, 20f));
    }

    private void registerPlayer() {
        register("inventory_sort",
                ModuleSetting.choice("mode", "整理模式", 0, "紧凑", "平衡", "宽散"),
                ModuleSetting.bool("sound", "整理音效", true));
        register("smart_team",
                ModuleSetting.choice("mode", "识别模式", 0, "自动", "颜色", "名称"),
                ModuleSetting.bool("protect", "友伤保护", true));
        register("free_cam",
                ModuleSetting.slider("speed", "飞行速度", 0.1f, 5f, 0.1f, 1f),
                ModuleSetting.bool("walls", "穿墙开关", true));
        register("auto_tool", ModuleSetting.choice("filter", "工具类型过滤", 0,
                "镐", "斧", "铲", "剑"));
        register("auto_armor", ModuleSetting.bool("silent", "静默模式", true));
        register("armor_hud", ModuleSetting.choice("parts", "显示部位", 0,
                "头盔", "胸甲", "护腿", "靴子", "主手", "副手"));
    }

    private void registerMisc() {
        register("bypass_anti_cheat",
                ModuleSetting.choice("target", "测试目标", 0, "服务端", "客户端"),
                ModuleSetting.bool("detect", "自动检测", true));
        register("movement_bypass",
                ModuleSetting.bool("strict", "严格模式", false),
                ModuleSetting.bool("notify", "检测通知", true));
        register("login_4399",
                ModuleSetting.text("account", "账号", ""),
                ModuleSetting.sensitiveText("password", "密码"));
        register("cookie_login", ModuleSetting.sensitiveText("cookie", "Cookie 值"));
        register("face_bypass",
                ModuleSetting.bool("disguise", "伪装", true),
                ModuleSetting.choice("mode", "验证模式", 0, "模拟", "跳过", "拦截"));
        register("chat",
                ModuleSetting.text("prefix", "消息前缀", ""),
                ModuleSetting.bool("spam", "刷屏开关", false),
                ModuleSetting.slider("interval", "发送间隔", 100f, 5000f, 100f, 800f));
        register("coord_display", ModuleSetting.bool("biome", "生物群系显示", true));
        register("hot_reload",
                ModuleSetting.bool("config", "配置热加载", true),
                ModuleSetting.bool("script", "脚本热加载", false));
        register("name_protect", ModuleSetting.bool("friends", "好友可见", true));
        register("packet_delay",
                ModuleSetting.slider("delay", "延迟时间", 0f, 3000f, 50f, 250f),
                ModuleSetting.bool("random", "随机化", false));
        register("packet_cancel",
                ModuleSetting.choice("filter", "数据包过滤", 0, "移动", "战斗", "全部"),
                ModuleSetting.bool("inventory", "背包", false));
        register("packet_repeat",
                ModuleSetting.slider("count", "重复次数", 1f, 20f, 1f, 2f),
                ModuleSetting.slider("interval", "发送间隔", 0f, 2000f, 50f, 200f));
        register("import_build",
                ModuleSetting.text("path", "文件路径", ""),
                ModuleSetting.bool("place", "自动放置", false));
        register("export_build",
                ModuleSetting.text("path", "保存路径", ""),
                ModuleSetting.slider("range", "导出范围", 1f, 128f, 1f, 32f));
    }

    private void registerHud() {
        register("click_gui", ModuleSetting.choice("invoke", "唤起方式", 0, "FAB", "Shake"));
        register("music_player",
                ModuleSetting.text("path", "音乐路径", ""),
                ModuleSetting.slider("volume", "音量", 0f, 1f, 0.05f, 0.8f));
    }
}
