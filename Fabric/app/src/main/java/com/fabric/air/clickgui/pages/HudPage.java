package com.fabric.air;

/** Owns HUD modules after HUD becomes a first-class left-side destination. */
final class HudPage extends ModuleCategoryPage {

    HudPage() {
        super(ClickGuiState.Category.HUD);
    }

    @Override
    void registerModules(ModuleRegistrar registrar) {
        registrar.add("click_gui", "ClickGUI", getCategory(), false);
        registrar.add("music_player", "音乐播放器", getCategory(), false);
    }
}
