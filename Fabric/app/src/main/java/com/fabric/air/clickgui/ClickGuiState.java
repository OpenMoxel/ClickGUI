package com.fabric.air;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** All state belongs to this UI module; there is deliberately no game-client integration. */
public final class ClickGuiState {

    public enum Page {
        HOME,
        CLIENT_IRC,
        MODS,
        MODULE_CATEGORY,
        MUSIC,
        SETTINGS_OVERVIEW,
        SETTINGS_APPEARANCE,
        SETTINGS_CONFIG,
        MOD_MENU
    }

    public enum Category {
        ALL("All"),
        HUD("HUD"),
        COMBAT("Combat"),
        MOTION("Motion"),
        RENDER("Render"),
        WORLD("World"),
        PLAYER("Player"),
        MISC("Misc");

        public final String label;

        Category(String label) {
            this.label = label;
        }
    }

    public enum NavItem {
        HOME("Home"),
        MODS("Mods"),
        MISC("Misc"),
        HUD("HUD"),
        MUSIC("Music"),
        SETTINGS("Setting");

        public final String label;

        NavItem(String label) {
            this.label = label;
        }
    }

    /** Presentation language for the Canvas UI; module values remain language-neutral. */
    public enum Language {
        ENGLISH("en"),
        CHINESE("zh-CN");

        final String preferenceValue;

        Language(String preferenceValue) {
            this.preferenceValue = preferenceValue;
        }

        static Language fromPreference(String value) {
            return CHINESE.preferenceValue.equals(value) ? CHINESE : ENGLISH;
        }
    }

    /** Presentation preference for the Mods catalog; it does not affect module behavior. */
    public enum ModuleLayout {
        CARDS("cards"),
        LIST("list"),
        GRID("grid");

        final String preferenceValue;

        ModuleLayout(String preferenceValue) {
            this.preferenceValue = preferenceValue;
        }

        static ModuleLayout fromPreference(String value) {
            if (LIST.preferenceValue.equals(value)) {
                return LIST;
            }
            return GRID.preferenceValue.equals(value) ? GRID : CARDS;
        }
    }

    /**
     * Presentation preference owned by the Settings "Appearance" screen. Only {@link #CARDS} is
     * rendered today; {@link #LIST} is stored so a future list layout can be added without
     * disturbing the existing catalog.
     */
    public enum UiStyle {
        CARDS("cards"),
        LIST("list");

        final String preferenceValue;

        UiStyle(String preferenceValue) {
            this.preferenceValue = preferenceValue;
        }

        static UiStyle fromPreference(String value) {
            return LIST.preferenceValue.equals(value) ? LIST : CARDS;
        }
    }

    /** Ready-made coordinated palettes offered by the Mod Menu; each is a curated theme hue. */
    public enum ThemePreset {
        AQUA(190f),
        VIOLET(268f),
        EMERALD(150f),
        ROSE(336f),
        AMBER(42f),
        GRAPHITE(212f);

        public final float hue;

        ThemePreset(float hue) {
            this.hue = hue;
        }

        public boolean matches(float currentHue) {
            float difference = Math.abs(currentHue - hue) % 360f;
            float delta = Math.min(difference, 360f - difference);
            return delta < 0.75f;
        }
    }

    public static final String PREFS_NAME = "click_gui_ui";
    private static final String KEY_HUE = "theme_hue";
    private static final String KEY_DARK = "theme_dark";
    private static final String KEY_BLUR = "background_blur";
    private static final String KEY_BLUR_INTENSITY = "background_blur_intensity";
    private static final String KEY_LANGUAGE = "ui_language";
    private static final String KEY_MODULE_LAYOUT = "module_layout";
    private static final String KEY_UI_STYLE = "ui_style";
    private static final String KEY_MODULE_PREFIX = "module_";

    private final SharedPreferences preferences;
    private final ThemeState themeState;
    private final ClickGuiPages pages = new ClickGuiPages();
    private final ModuleSettingsStore moduleSettingsStore;
    private final ArrayList<ModuleItem> modules = new ArrayList<>();
    private final Map<String, Boolean> moduleDefaults = new LinkedHashMap<>();
    private final ArrayList<ModuleItem> filteredModules = new ArrayList<>();
    private final List<ModuleItem> readOnlyModules = Collections.unmodifiableList(modules);
    private final List<ModuleItem> readOnlyFilteredModules = Collections.unmodifiableList(filteredModules);
    private Page page = Page.MODS;
    private NavItem selectedNav = NavItem.MODS;
    private Category category = Category.ALL;
    private String searchQuery = "";
    private float scrollY;
    private Language language;
    private ModuleLayout moduleLayout;
    private UiStyle uiStyle;
    private UserProfile userProfile = UserProfile.defaultProfile();
    private UserProfileProvider userProfileProvider;

    public ClickGuiState(SharedPreferences preferences) {
        this.preferences = preferences;
        themeState = new ThemeState(
                preferences.getFloat(KEY_HUE, 190f),
                preferences.getBoolean(KEY_DARK, false),
                preferences.getBoolean(KEY_BLUR, true),
                preferences.getFloat(KEY_BLUR_INTENSITY, 0.46f));
        language = Language.fromPreference(preferences.getString(KEY_LANGUAGE,
                Language.ENGLISH.preferenceValue));
        moduleLayout = ModuleLayout.fromPreference(preferences.getString(KEY_MODULE_LAYOUT,
                ModuleLayout.CARDS.preferenceValue));
        uiStyle = UiStyle.fromPreference(preferences.getString(KEY_UI_STYLE,
                UiStyle.CARDS.preferenceValue));
        createModules();
        moduleSettingsStore = new ModuleSettingsStore(preferences);
        rebuildFilteredModules();
    }

    public ThemeState getThemeState() {
        return themeState;
    }

    ClickGuiPages getPages() {
        return pages;
    }

    public Page getPage() {
        return page;
    }

    public NavItem getSelectedNav() {
        return selectedNav;
    }

    public Category getCategory() {
        return category;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public float getScrollY() {
        return scrollY;
    }

    public Language getLanguage() {
        return language;
    }

    public ModuleLayout getModuleLayout() {
        return moduleLayout;
    }

    public UiStyle getUiStyle() {
        return uiStyle;
    }

    /** Profile data rendered by Home; it is not persisted because a future backend owns it. */
    public UserProfile getUserProfile() {
        return userProfile;
    }

    /** Safe entry point for a signed-in client or account refresh to update Home immediately. */
    public void setUserProfile(UserProfile profile) {
        userProfile = profile == null ? UserProfile.defaultProfile() : profile;
    }

    /** Optional account source. Calling refresh is a no-op until a backend is attached. */
    public void setUserProfileProvider(UserProfileProvider provider) {
        userProfileProvider = provider;
    }

    public void refreshUserProfile() {
        if (userProfileProvider != null) {
            userProfileProvider.requestProfile(this::setUserProfile);
        }
    }

    public List<ModuleItem> getFilteredModules() {
        return readOnlyFilteredModules;
    }

    List<ModuleItem> getAllModules() {
        return readOnlyModules;
    }

    ModuleItem findModule(String id) {
        if (id == null) {
            return null;
        }
        for (ModuleItem module : modules) {
            if (id.equals(module.id)) {
                return module;
            }
        }
        return null;
    }

    ModuleSettingsStore getModuleSettingsStore() {
        return moduleSettingsStore;
    }

    public void setScrollY(float scrollY) {
        this.scrollY = Math.max(0f, scrollY);
    }

    public void setPage(Page page) {
        this.page = page;
        if (page == Page.HOME || page == Page.CLIENT_IRC) {
            selectedNav = NavItem.HOME;
        } else if (page == Page.MODS) {
            selectedNav = NavItem.MODS;
        } else if (page == Page.MUSIC) {
            selectedNav = NavItem.MUSIC;
        } else if (page == Page.SETTINGS_OVERVIEW || page == Page.SETTINGS_APPEARANCE
                || page == Page.SETTINGS_CONFIG || page == Page.MOD_MENU) {
            selectedNav = NavItem.SETTINGS;
        }
        scrollY = 0f;
    }

    /** Returns to the Mods overview and resets its scope to all Mods-managed categories. */
    public void showMods() {
        page = Page.MODS;
        selectedNav = NavItem.MODS;
        if (category == Category.ALL) {
            rebuildFilteredModules();
        } else {
            setCategory(Category.ALL);
        }
        scrollY = 0f;
    }

    /** Local UI-only summary for the Home profile; no external account data is read. */
    public int getEnabledModuleCount() {
        int count = 0;
        for (ModuleItem module : modules) {
            if (module.isEnabled()) {
                count++;
            }
        }
        return count;
    }

    public int getModuleCount() {
        return modules.size();
    }

    public void setCategory(Category category) {
        if (this.category != category) {
            this.category = category;
            scrollY = 0f;
            rebuildFilteredModules();
        }
    }

    public void setSearchQuery(String value) {
        String next = value == null ? "" : value.trim();
        if (!next.equals(searchQuery)) {
            searchQuery = next;
            scrollY = 0f;
            rebuildFilteredModules();
        }
    }

    /** Applies the selected locale immediately and keeps its choice across process restarts. */
    public void setLanguage(Language language) {
        if (language == null || this.language == language) {
            return;
        }
        this.language = language;
        preferences.edit().putString(KEY_LANGUAGE, language.preferenceValue).apply();
        scrollY = 0f;
        rebuildFilteredModules();
    }

    /** Saves only the catalog presentation choice and leaves all module state untouched. */
    public void setModuleLayout(ModuleLayout moduleLayout) {
        if (moduleLayout == null || this.moduleLayout == moduleLayout) {
            return;
        }
        this.moduleLayout = moduleLayout;
        scrollY = 0f;
        preferences.edit().putString(KEY_MODULE_LAYOUT, moduleLayout.preferenceValue).apply();
    }

    /**
     * Records the Appearance screen's style choice. {@link UiStyle#CARDS} keeps the existing
     * catalog untouched; the reserved {@link UiStyle#LIST} value is persisted only.
     */
    public void setUiStyle(UiStyle uiStyle) {
        if (uiStyle == null || this.uiStyle == uiStyle) {
            return;
        }
        this.uiStyle = uiStyle;
        preferences.edit().putString(KEY_UI_STYLE, uiStyle.preferenceValue).apply();
    }

    public String text(String source) {
        return FabricI18n.text(language, source);
    }

    public String getNavigationLabel(NavItem item) {
        return FabricI18n.navigationLabel(language, item);
    }

    public String getCategoryLabel(Category category) {
        return FabricI18n.categoryLabel(language, category);
    }

    public String getModuleLabel(ModuleItem module) {
        String label = FabricI18n.moduleLabel(language, module);
        // English module labels are intentionally compact (for example, KillAura).
        return language == Language.ENGLISH ? label.replace(" ", "") : label;
    }

    public String getModuleDescription(ModuleItem module) {
        return FabricI18n.moduleDescription(language, module);
    }

    public String getSettingLabel(ModuleSetting setting) {
        return FabricI18n.settingLabel(language, setting);
    }

    public String getSettingOption(String option) {
        return FabricI18n.settingOption(language, option);
    }

    public String getModuleCountLabel(int count) {
        return FabricI18n.moduleCount(language, count);
    }

    public void setThemeHue(float hue, long nowMs, boolean animate) {
        themeState.setHue(hue, nowMs, animate);
    }

    public void setDark(boolean dark, long nowMs, boolean animate) {
        themeState.setDark(dark, nowMs, animate);
    }

    public void setBlurEnabled(boolean enabled) {
        themeState.setBlurEnabled(enabled);
    }

    public void setBlurIntensity(float intensity) {
        themeState.setBlurIntensity(intensity);
    }

    public void toggleModule(ModuleItem module, long nowMs, int currentColor, int targetColor, boolean animate) {
        if (module == null) {
            return;
        }
        boolean enabled = !module.isEnabled();
        module.setEnabled(enabled, nowMs, currentColor, targetColor, animate);
    }

    public boolean handleNav(NavItem item) {
        return pages.handleNavigation(item, this);
    }

    /** Presentation-only entry point for a playback controller owned outside the ClickGUI. */
    public MusicPanel getMusicPanel() {
        return pages.getMusicPage().getPanel();
    }

    void showModuleCategory(NavItem item, Category targetCategory) {
        page = Page.MODULE_CATEGORY;
        selectedNav = item;
        setCategory(targetCategory);
        scrollY = 0f;
    }

    public void persist() {
        SharedPreferences.Editor editor = preferences.edit()
                .putFloat(KEY_HUE, themeState.getHue())
                .putBoolean(KEY_DARK, themeState.isDark())
                .putBoolean(KEY_BLUR, themeState.isBlurEnabled())
                .putFloat(KEY_BLUR_INTENSITY, themeState.getBlurIntensity())
                .putString(KEY_LANGUAGE, language.preferenceValue)
                .putString(KEY_MODULE_LAYOUT, moduleLayout.preferenceValue)
                .putString(KEY_UI_STYLE, uiStyle.preferenceValue);
        for (ModuleItem item : modules) {
            editor.putBoolean(KEY_MODULE_PREFIX + item.id, item.isEnabled());
        }
        editor.apply();
    }

    private void createModules() {
        // Page-owned catalogs remain UI-only and never activate external behavior.
        pages.registerModules(this::add);
    }

    private void add(String id, String name, Category category, boolean defaultEnabled) {
        moduleDefaults.put(id, defaultEnabled);
        boolean enabled = preferences.getBoolean(KEY_MODULE_PREFIX + id, defaultEnabled);
        modules.add(new ModuleItem(id, name, category, enabled));
    }

    /** Re-reads every persisted value after an external change such as a config import. */
    public void reload(long nowMs) {
        themeState.reload(
                preferences.getFloat(KEY_HUE, themeState.getHue()),
                preferences.getBoolean(KEY_DARK, themeState.isDark()),
                preferences.getBoolean(KEY_BLUR, themeState.isBlurEnabled()),
                preferences.getFloat(KEY_BLUR_INTENSITY, themeState.getBlurIntensity()));
        language = Language.fromPreference(preferences.getString(KEY_LANGUAGE,
                language.preferenceValue));
        moduleLayout = ModuleLayout.fromPreference(preferences.getString(KEY_MODULE_LAYOUT,
                moduleLayout.preferenceValue));
        uiStyle = UiStyle.fromPreference(preferences.getString(KEY_UI_STYLE,
                uiStyle.preferenceValue));
        ThemePalette palette = themeState.paletteAt(nowMs);
        for (ModuleItem item : modules) {
            Boolean fallback = moduleDefaults.get(item.id);
            boolean enabled = preferences.getBoolean(KEY_MODULE_PREFIX + item.id,
                    fallback != null && fallback);
            int strip = enabled ? palette.accent : palette.disabledModuleStrip;
            item.setEnabled(enabled, nowMs, strip, strip, false);
        }
        moduleSettingsStore.reload();
        rebuildFilteredModules();
    }

    private void rebuildFilteredModules() {
        filteredModules.clear();
        String needle = searchQuery.toLowerCase(Locale.ROOT);
        String compactNeedle = language == Language.ENGLISH ? needle.replace(" ", "") : needle;
        for (ModuleItem item : modules) {
            boolean categoryMatches = category == Category.ALL
                    ? page != Page.MODS || pages.getModsPage().ownsCategory(item.category)
                    : category == item.category;
            String localizedName = getModuleLabel(item);
            boolean searchMatches = needle.isEmpty()
                    || item.name.toLowerCase(Locale.ROOT).contains(needle)
                    || localizedName.toLowerCase(Locale.ROOT).contains(compactNeedle);
            if (categoryMatches && searchMatches) {
                filteredModules.add(item);
            }
        }
    }
}
