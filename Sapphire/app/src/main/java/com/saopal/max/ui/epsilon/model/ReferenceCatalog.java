/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.model;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** ModuleHolder 的 UI 目录副本；开关状态接到 Android 本地配置，不包含游戏业务实现。 */
public final class ReferenceCatalog {
    static final String DEFAULT_ARRAY_LIST_STYLE = "Compact";
    static final String DEFAULT_PANEL_THEME = "Dark";
    public static final String SHORTCUT_SETTING_KEY = "shortcut";
    private static final String SHORTCUT_SETTING_NAME = "Shortcut";

    public interface Listener {
        void onCatalogChanged();
    }

    public enum Category {
        COMBAT("Combat", "\uf889"),
        MOVEMENT("Movement", "\ue566"),
        WORLD("World", "\ue80b"),
        RENDER("Render", "\ue3ae"),
        PLAYER("Player", "\uf0d3"),
        MISC("Misc", "\ue869");

        public final String label;
        public final String icon;

        Category(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
    }

    private static final String[] COMBAT = {
            "KillAura", "AutoAim", "AutoClick", "Hitbox", "InfiniteAura",
            "AntiKnockback", "HammerAura", "Surround", "BackTrack", "Criticals"
    };
    private static final String[] MOVEMENT = {
            "Fly", "Step", "MoveJump", "Jumping", "NoSlow", "Jesus", "ZoomFly",
            "AutoSprint", "VoidBounce", "NoFall", "Scaffold",
            "Crawler", "Phase", "ClickTP"
    };
    private static final String[] WORLD = {
            "AreaBreak", "AutoBed", "ChestAura",
            "StealItems", "AntiBot", "RemoteShop",
            "CoordDisplay", "BypassAntiCheat", "MovementBypass",
            "PacketDelay", "PacketCancel", "PacketRepeat"
    };
    private static final String[] RENDER = {
            "PotionEffects", "MotionCam", "SwingAnim", "Gyro", "ESP",
            "Tracers", "GameRender", "Halo", "ParticleFX", "Trails",
            "Zoom", "X-ray", "Keystrokes"
    };
    private static final String[] PLAYER = {
            "InventorySort", "SmartTeam", "AutoTool", "NoHurtCam", "SuicideAura",
            "Login4399", "CookieLogin", "NameProtect", "Chat"
    };
    private static final String[] MISC = {
            "Language", "Watermark", "Theme", "BottomInfoBar", "Notification", "ArrayList"
    };

    private final SharedPreferences preferences;
    private final FeedbackSoundPlayer feedbackSounds;
    private final EnumMap<Category, List<ReferenceModule>> modules = new EnumMap<>(Category.class);
    private final Set<Listener> listeners = new LinkedHashSet<>();
    private boolean chinese = true;

    private static volatile ReferenceCatalog shared;

    public static ReferenceCatalog getShared(Context context) {
        ReferenceCatalog result = shared;
        if (result != null) return result;
        synchronized (ReferenceCatalog.class) {
            if (shared == null) shared = new ReferenceCatalog(context.getApplicationContext());
            return shared;
        }
    }

    public ReferenceCatalog(Context context) {
        Context applicationContext = context.getApplicationContext();
        preferences = applicationContext.getSharedPreferences("epsilon_reference_ui", Context.MODE_PRIVATE);
        feedbackSounds = new FeedbackSoundPlayer(applicationContext);
        for (Category category : Category.values()) addAll(category, moduleNames(category));
        addCombatSettings();
        addMovementSettings();
        addWorldSettings();
        addRenderSettings();
        addPlayerSettings();
        addMiscSettings();
        addInterfaceSettings();
        restoreSettingValues();
        syncLanguage();
        updateConditionalVisibility();
    }

    public List<ReferenceModule> modules(Category category, String query) {
        List<ReferenceModule> source = modules.get(category);
        if (source == null) return Collections.emptyList();
        if (query == null || query.trim().isEmpty()) return source;
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        List<ReferenceModule> result = new ArrayList<>();
        for (ReferenceModule module : source) {
            if (ReferenceTranslations.matches(module.name, normalized)
                    || module.addonId.toLowerCase(Locale.ROOT).contains(normalized)) {
                result.add(module);
            }
        }
        return result;
    }

    public void save(ReferenceModule module) {
        preferences.edit()
                .putBoolean(key(module, "enabled"), module.enabled)
                .putBoolean(key(module, "hidden"), module.hidden)
                .putBoolean(key(module, "hold"), module.holdBind)
                .putString(key(module, "key"), module.keybind)
                .apply();
        notifyChanged();
    }

    /** Changes the canonical module state used by the panel, floating shortcuts, and HUDs. */
    public void setModuleEnabled(ReferenceModule module, boolean enabled) {
        setModuleEnabled(module, enabled, false);
    }

    /** Toggles a module from its floating shortcut button. */
    public void toggleModuleFromShortcut(ReferenceModule module) {
        if (module != null) setModuleEnabled(module, !module.enabled, true);
    }

    private void setModuleEnabled(ReferenceModule module, boolean enabled, boolean shortcutAction) {
        if (module == null || module.enabled == enabled) return;
        module.enabled = enabled;
        save(module);
        if (shortcutAction) {
            feedbackSounds.playShortcutState(enabled);
        } else {
            feedbackSounds.playModuleState(enabled);
        }
    }

    public void toggleModule(ReferenceModule module) {
        if (module != null) setModuleEnabled(module, !module.enabled);
    }

    public boolean isShortcutEnabled(ReferenceModule module) {
        if (module == null) return false;
        for (ReferenceSetting setting : module.settings) {
            if (SHORTCUT_SETTING_KEY.equals(setting.key)) {
                return Boolean.TRUE.equals(setting.value);
            }
        }
        return false;
    }

    /** Sensitive text values are intentionally kept in memory and are never persisted here. */
    public void saveSetting(ReferenceModule module, ReferenceSetting setting) {
        String preferenceKey = settingKey(module, setting);
        SharedPreferences.Editor editor = preferences.edit();
        switch (setting.type) {
            case BOOL:
                editor.putBoolean(preferenceKey, Boolean.TRUE.equals(setting.value));
                break;
            case INT:
                editor.putInt(preferenceKey, ((Number) setting.value).intValue());
                break;
            case DOUBLE:
                editor.putFloat(preferenceKey, ((Number) setting.value).floatValue());
                break;
            case ENUM:
                editor.putString(preferenceKey, String.valueOf(setting.value));
                break;
            case COLOR:
                editor.putInt(preferenceKey, (Integer) setting.value);
                break;
            case STRING:
            case KEYBIND:
            default:
                return;
        }
        editor.apply();
        if (module.name.equals("Language") && setting.name.equals("Language")) syncLanguage();
        updateConditionalVisibility();
        notifyChanged();
    }

    /**
     * Clears every persisted setting and restores all modules/settings to the values declared by
     * this catalog. Module and setting objects are updated in place so existing UI references stay
     * valid.
     */
    public void resetAllToDefaults() {
        preferences.edit().clear().commit();
        for (List<ReferenceModule> list : modules.values()) {
            for (ReferenceModule module : list) module.resetToDefaults();
        }
        syncLanguage();
        updateConditionalVisibility();
        notifyChanged();
    }

    public List<ReferenceModule> allModules() {
        List<ReferenceModule> result = new ArrayList<>();
        for (Category category : Category.values()) {
            List<ReferenceModule> categoryModules = modules.get(category);
            if (categoryModules != null) result.addAll(categoryModules);
        }
        return Collections.unmodifiableList(result);
    }

    public ReferenceModule module(Category category, String name) {
        return find(category, name);
    }

    public ReferenceSetting setting(String moduleName, String settingName) {
        for (ReferenceModule module : allModules()) {
            if (!module.name.equals(moduleName)) continue;
            for (ReferenceSetting setting : module.settings) {
                if (setting.name.equals(settingName)) return setting;
            }
        }
        return null;
    }

    public ReferenceSetting settingByKey(String moduleName, String settingKey) {
        for (ReferenceModule module : allModules()) {
            if (!module.name.equals(moduleName)) continue;
            for (ReferenceSetting setting : module.settings) {
                if (setting.key.equals(settingKey)) return setting;
            }
        }
        return null;
    }

    public String text(String key) {
        return ReferenceTranslations.translate(key, chinese);
    }

    public String moduleName(ReferenceModule module) {
        return text(module.name);
    }

    public String categoryName(Category category) {
        return text(category.label);
    }

    public String settingName(ReferenceSetting setting) {
        return text(setting.name);
    }

    public String settingName(ReferenceModule module, ReferenceSetting setting) {
        return ReferenceTranslations.translateSetting(module.name, setting.name, chinese);
    }

    public String optionName(String option) {
        return ReferenceTranslations.translateOption(option, chinese);
    }

    public boolean isChinese() {
        return chinese;
    }

    public void addListener(Listener listener) {
        if (listener != null) listeners.add(listener);
    }

    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    static String[] moduleNames(Category category) {
        switch (category) {
            case COMBAT: return COMBAT.clone();
            case MOVEMENT: return MOVEMENT.clone();
            case WORLD: return WORLD.clone();
            case RENDER: return RENDER.clone();
            case PLAYER: return PLAYER.clone();
            case MISC: return MISC.clone();
            default: return new String[0];
        }
    }

    static String[] arrayListStyles() {
        return new String[] {"Compact", "Open"};
    }

    static String[] panelThemes() {
        return new String[] {"Dark", "Light"};
    }

    private void addAll(Category category, String[] names) {
        List<ReferenceModule> list = new ArrayList<>();
        for (String name : names) {
            ReferenceModule module = new ReferenceModule(category, name);
            module.add(shortcutSetting());
            module.enabled = preferences.getBoolean(key(module, "enabled"), defaultEnabled(name));
            module.hidden = preferences.getBoolean(key(module, "hidden"), false);
            module.holdBind = preferences.getBoolean(key(module, "hold"), false);
            module.keybind = preferences.getString(key(module, "key"), "NONE");
            module.defaultEnabled = defaultEnabled(name);
            module.defaultHidden = false;
            module.defaultHoldBind = false;
            module.defaultKeybind = "NONE";
            list.add(module);
        }
        modules.put(category, list);
    }

    static boolean defaultEnabled(String name) {
        return "Watermark".equals(name)
                || "BottomInfoBar".equals(name)
                || "Notification".equals(name)
                || "ArrayList".equals(name);
    }

    private void addCombatSettings() {
        configure(Category.COMBAT, "KillAura", d("Range", 4.0, 1, 8, .1), i("CPS", 12, 1, 20, 1), e("Priority", "Distance", "Distance", "Health", "Angle"), b("Target Players", true), b("Target Mobs", false));
        configure(Category.COMBAT, "AutoAim", d("Lock Range", 6, 1, 16, .5), i("Smooth Speed", 45, 1, 100, 1), b("Silent", false), e("Aim Point", "Head", "Head", "Chest", "Feet"));
        configure(Category.COMBAT, "AutoClick", i("Click CPS", 12, 1, 20, 1), b("Randomize", true), e("Click Type", "Left", "Left", "Right", "Both"));
        configure(Category.COMBAT, "Hitbox", d("X Multiplier", 1, 1, 5, .1), d("Y Multiplier", 1, 1, 5, .1), d("Z Multiplier", 1, 1, 5, .1), b("Target Players", true), b("Target Mobs", false));
        configure(Category.COMBAT, "InfiniteAura", d("Range", 24, 4, 100, 1), i("Attack CPS", 8, 1, 20, 1), b("Through Walls", false));
        configure(Category.COMBAT, "AntiKnockback", i("Reduction", 100, 0, 100, 5), b("Horizontal", true), b("Vertical", true));
        configure(Category.COMBAT, "HammerAura", d("Damage Multiplier", 1.5, 1, 5, .1), b("Ground Only", true));
        configure(Category.COMBAT, "Surround", d("Distance", 2, 1, 6, .1), b("Auto Turn", true));
        configure(Category.COMBAT, "BackTrack", i("Backtrack Delay", 200, 0, 1000, 25), b("Teleport", false));
        configure(Category.COMBAT, "Criticals", e("Mode", "Jump", "Jump", "Ground", "Packet"), b("Weapons Only", true));
    }

    private void addMovementSettings() {
        configure(Category.MOVEMENT, "Fly", d("Fly Speed", 1, .1, 10, .1), e("Mode", "Normal", "Normal", "Teleport", "Glide"), b("Anti Kick", true));
        configure(Category.MOVEMENT, "Step", d("Jump Height", 1, .5, 5, .1), b("Reverse", false));
        configure(Category.MOVEMENT, "MoveJump", d("Jump Height", 1, .5, 5, .1), d("Speed Multiplier", 1.5, 1, 5, .1));
        configure(Category.MOVEMENT, "Jumping", d("Jump Distance", 3, 1, 12, .5), d("Jump Height", 1, .5, 5, .1), e("Motion Mode", "Burst", "Burst", "Continuous", "Charge"));
        configure(Category.MOVEMENT, "NoSlow", b("Eating", true), b("Blocking", true), b("Aiming", true), b("Cobweb", true), b("Blocks", true));
        configure(Category.MOVEMENT, "Jesus", e("Walk Mode", "Solid", "Solid", "Jump", "Hover"), b("Water Jump", false));
        configure(Category.MOVEMENT, "ZoomFly", d("Fly Speed", 1, .1, 10, .1), d("Zoom FOV", 2, 1, 8, .1));
        configure(Category.MOVEMENT, "AutoSprint", b("Omnidirectional", true), b("Keep Sprint", true));
        configure(Category.MOVEMENT, "VoidBounce", d("Bounce Force", 1, .1, 5, .1), b("Auto Detect", true));
        configure(Category.MOVEMENT, "NoFall", e("Mode", "Packet", "Packet", "Ground", "AntiCheat"), b("Auto Water Bucket", false));
        configure(Category.MOVEMENT, "Scaffold", i("Place Delay", 50, 0, 500, 10), b("Sprint Scaffold", true), b("Silent Place", true));
        configure(Category.MOVEMENT, "Crawler", d("Crawl Speed", 1, .1, 5, .1), b("Auto Switch", true));
        configure(Category.MOVEMENT, "Phase", e("Mode", "Packet", "Packet", "Pullback", "Teleport"), d("Phase Distance", 1, .1, 5, .1));
        configure(Category.MOVEMENT, "ClickTP", b("Through Walls", false));
    }

    private void addWorldSettings() {
        configure(Category.WORLD, "AreaBreak", i("Break Radius", 3, 1, 12, 1), b("Smart Block Filter", true), b("Instant Break", false));
        configure(Category.WORLD, "AutoBed", i("Break Delay", 100, 0, 1000, 25), b("Disable When Done", true));
        configure(Category.WORLD, "ChestAura", d("Interact Range", 5, 1, 12, .5), b("Auto Close", true));
        configure(Category.WORLD, "StealItems", i("Steal Delay", 50, 0, 1000, 25), b("Valuable Only", false));
        configure(Category.WORLD, "AntiBot", e("Detect Mode", "Smart", "Smart", "Strict", "Relaxed"), b("Notify", true));
        configure(Category.WORLD, "RemoteShop", b("Auto Trade", false));
        configure(Category.PLAYER, "SuicideAura", d("Attack Range", 4, 1, 12, .5), e("Self Destruct Mode", "Normal", "Normal", "Instant"));
    }

    private void addRenderSettings() {
        configure(Category.RENDER, "PotionEffects", b("Show Timer", true), s("Custom Label", "Effects"));
        configure(Category.RENDER, "MotionCam", d("Motion Strength", 1, 0, 5, .1), d("View Sway", 1, 0, 5, .1));
        configure(Category.RENDER, "SwingAnim", e("Style", "Default", "Default", "Smooth", "Fast", "Slow"), d("Animation Speed", 1, .1, 5, .1));
        configure(Category.RENDER, "Gyro", i("Screen Rotation Speed", 90, 0, 360, 5), b("Reverse", false));
        configure(Category.RENDER, "ESP", e("Render Mode", "Box", "Box", "Fill", "Outline", "Glow"), b("Target Players", true), b("Target Mobs", false), c("Color", 0xffffffff));
        configure(Category.RENDER, "Tracers", d("Line Width", 1, .5, 8, .5), c("Line Color", 0xffd0d0d0), e("Target Type", "Players", "Players", "Mobs", "All"));
        configure(Category.RENDER, "GameRender", b("Full Bright", true), b("No Fog", false), b("No Weather", false), d("Gamma", 1, 0, 10, .1));
        configure(Category.RENDER, "Halo", d("Halo Radius", 1, .1, 5, .1), c("Color", 0xffffffff));
        configure(Category.RENDER, "ParticleFX", e("Particle Preset", "Meteor", "Meteor", "Heart", "Note", "Flame", "Star"), i("Count", 40, 1, 500, 1));
        configure(Category.RENDER, "Trails", i("Trail Length", 40, 1, 200, 1), c("Color", 0xffffffff), d("Duration", 1, .1, 10, .1));
        configure(Category.RENDER, "Zoom", d("Zoom Multiplier", 2, 1, 10, .1), b("Smooth Zoom", true));
        configure(Category.RENDER, "X-ray", i("Block Count", 64, 1, 512, 1), e("Filter Type", "Ores", "Ores", "Terrain", "Chests"));
    }

    private void addPlayerSettings() {
        configure(Category.PLAYER, "InventorySort", e("Sort Mode", "Compact", "Compact", "Balanced", "Spread"), b("Sort Sound", true));
        configure(Category.PLAYER, "SmartTeam", e("Detect Mode", "Auto", "Auto", "Color", "Name"), b("Friendly Fire Protection", true));
        configure(Category.PLAYER, "AutoTool", b("Pickaxe", true), b("Axe", true), b("Shovel", true), b("Sword", true));
    }

    private void addMiscSettings() {
        configure(Category.MISC, "BypassAntiCheat", e("Test Target", "Server", "Server", "Client"), b("Auto Detect", true));
        configure(Category.MISC, "Login4399", s("Account", ""), s("Password", ""));
        configure(Category.MISC, "CookieLogin", s("Cookie", ""), b("Auto Login", false));
        configure(Category.MISC, "Chat", s("Message Prefix", "[Sapphire]"), b("Spam", false), i("Send Interval", 1000, 100, 10000, 100));
        configure(Category.MISC, "CoordDisplay", b("Show Biome", true));
        configure(Category.MISC, "NameProtect", b("Visible To Friends", true));
        configure(Category.MISC, "PacketDelay", i("Delay Time", 100, 0, 5000, 25), b("Randomize", false));
        configure(Category.MISC, "PacketCancel", e("Packet Filter", "Movement", "Movement", "Combat", "All"), b("Inventory", false));
        configure(Category.MISC, "PacketRepeat", i("Repeat Count", 2, 1, 100, 1), i("Send Interval", 100, 0, 5000, 25));
    }

    private void addInterfaceSettings() {
        configure(Category.MISC, "Language", e("Language", "中文", "中文", "English"));
        configure(Category.MISC, "Theme", e("Panel Theme", DEFAULT_PANEL_THEME,
                panelThemes()).withKey("panel_theme"));
        configure(Category.MISC, "Notification",
                b("Module Toggle Notification", true).withKey("show_on_toggle"),
                b("Join Notification", true).withKey("show_on_join"),
                b("Limit Notifications", false).withKey("limit_notifications"),
                i("Max Notifications", 6, 1, 25, 1).withKey("max_notifications"));
        configure(Category.MISC, "ArrayList",
                e("Style", DEFAULT_ARRAY_LIST_STYLE, arrayListStyles()).withKey("style"),
                e("Mode", "LEFT_TAG", "LEFT_TAG", "RIGHT_TAG", "FRAME"),
                e("Sorting Mode", "LENGTH", "LENGTH", "ALPHABET", "CATEGORY"),
                b("Show Hidden", false), b("Bind Only", false), b("Rainbow", true),
                d("Rainbow Length", 10, 1, 20, .5), d("Indexed Hue", .5, 0, 1, .05),
                d("Saturation", .5, 0, 1, .01), d("Brightness", 1, 0, 1, .01),
                d("Scale", 1, .5, 2.5, .05), c("Text Color", 0xffd0bcff),
                c("Background Color", 0x910f0f0f), c("Info Color", 0xebffffff),
                c("Bracket Color", 0xe1a5a5a5), b("Show Category", false),
                b("Show Icon", true), d("Text Scale Offset", -.2, -.5, .5, .05),
                d("Corner Radius", 4, 0, 14, .5), b("Drop Shadow", true),
                d("Shadow Blur", 10, 2, 32, 1), c("Shadow Color", 0x6e000000),
                b("Background Blur", false), i("Blur Strength", 5, 1, 16, 1));
    }

    private void syncLanguage() {
        ReferenceSetting setting = setting("Language", "Language");
        chinese = setting == null || !"English".equals(String.valueOf(setting.value));
    }

    private void updateConditionalVisibility() {
        String style = stringValue("ArrayList", "Style", DEFAULT_ARRAY_LIST_STYLE);
        boolean showHidden = boolValue("ArrayList", "Show Hidden", false);
        boolean rainbow = boolValue("ArrayList", "Rainbow", true);
        boolean dropShadow = boolValue("ArrayList", "Drop Shadow", true);
        boolean backgroundBlur = boolValue("ArrayList", "Background Blur", false);
        ReferenceModule arrayList = find(Category.MISC, "ArrayList");
        if (arrayList != null) {
            for (ReferenceSetting setting : arrayList.settings) {
                setting.visible = isArrayListSettingVisible(style, setting.key,
                        showHidden, rainbow, dropShadow, backgroundBlur);
            }
        }
    }

    static boolean isArrayListSettingVisible(String style, String key,
                                             boolean showHidden, boolean rainbow,
                                             boolean dropShadow, boolean backgroundBlur) {
        if (SHORTCUT_SETTING_KEY.equals(key)) return true;
        if ("style".equals(key)) return true;
        boolean compact = "Compact".equals(style);
        boolean open = "Open".equals(style);
        if (!compact && !open) return false;
        switch (key) {
            case "Mode":
                return compact;
            case "Sorting Mode":
            case "Show Hidden":
            case "Rainbow":
            case "Scale":
            case "Text Color":
            case "Background Color":
            case "Info Color":
            case "Bracket Color":
                return true;
            case "Bind Only":
                return !showHidden;
            case "Rainbow Length":
            case "Indexed Hue":
            case "Saturation":
            case "Brightness":
                return rainbow;
            case "Show Category":
            case "Show Icon":
            case "Text Scale Offset":
            case "Corner Radius":
            case "Drop Shadow":
            case "Background Blur":
                return open;
            case "Shadow Blur":
            case "Shadow Color":
                return open && dropShadow;
            case "Blur Strength":
                return open && backgroundBlur;
            default:
                return false;
        }
    }

    private boolean boolValue(String moduleName, String settingName, boolean fallback) {
        ReferenceSetting setting = setting(moduleName, settingName);
        return setting == null ? fallback : Boolean.TRUE.equals(setting.value);
    }

    private String stringValue(String moduleName, String settingName, String fallback) {
        ReferenceSetting setting = setting(moduleName, settingName);
        return setting == null ? fallback : String.valueOf(setting.value);
    }

    private void notifyChanged() {
        for (Listener listener : new ArrayList<>(listeners)) listener.onCatalogChanged();
    }

    private void configure(Category category, String name, ReferenceSetting... settings) {
        ReferenceModule module = find(category, name);
        if (module == null) return;
        for (ReferenceSetting setting : settings) module.add(setting);
    }

    private void restoreSettingValues() {
        for (List<ReferenceModule> list : modules.values()) {
            for (ReferenceModule module : list) {
                for (ReferenceSetting setting : module.settings) {
                    String preferenceKey = settingKey(module, setting);
                    if (!preferences.contains(preferenceKey)) continue;
                    switch (setting.type) {
                        case BOOL:
                            setting.value = preferences.getBoolean(preferenceKey,
                                    Boolean.TRUE.equals(setting.value));
                            break;
                        case INT:
                            setting.value = preferences.getInt(preferenceKey,
                                    ((Number) setting.value).intValue());
                            break;
                        case DOUBLE:
                            setting.value = (double) preferences.getFloat(preferenceKey,
                                    ((Number) setting.value).floatValue());
                            break;
                        case ENUM:
                            String value = preferences.getString(preferenceKey,
                                    String.valueOf(setting.value));
                            if (setting.options.contains(value)) {
                                setting.value = value;
                            }
                            break;
                        case COLOR:
                            setting.value = preferences.getInt(preferenceKey,
                                    (Integer) setting.value);
                            break;
                        case STRING:
                        case KEYBIND:
                        default:
                            break;
                    }
                }
            }
        }
    }

    private ReferenceModule find(Category category, String name) {
        List<ReferenceModule> list = modules.get(category);
        if (list == null) return null;
        for (ReferenceModule module : list) if (module.name.equals(name)) return module;
        return null;
    }

    private static ReferenceSetting b(String name, boolean value) {
        return ReferenceSetting.bool(name, value);
    }

    static ReferenceSetting shortcutSetting() {
        return b(SHORTCUT_SETTING_NAME, false).withKey(SHORTCUT_SETTING_KEY);
    }

    private static ReferenceSetting i(String name, int value, int min, int max, int step) {
        return ReferenceSetting.integer(name, value, min, max, step);
    }

    private static ReferenceSetting d(String name, double value, double min, double max, double step) {
        return ReferenceSetting.decimal(name, value, min, max, step);
    }

    private static ReferenceSetting e(String name, String value, String... options) {
        return ReferenceSetting.enumeration(name, value, options);
    }

    private static ReferenceSetting c(String name, int value) {
        return ReferenceSetting.color(name, value);
    }

    private static ReferenceSetting s(String name, String value) {
        return ReferenceSetting.string(name, value);
    }

    private static String key(ReferenceModule module, String suffix) {
        return module.category.name().toLowerCase(Locale.ROOT) + "."
                + module.name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_") + "." + suffix;
    }

    private static String settingKey(ReferenceModule module, ReferenceSetting setting) {
        return key(module, "setting_" + setting.key.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_"));
    }
}
