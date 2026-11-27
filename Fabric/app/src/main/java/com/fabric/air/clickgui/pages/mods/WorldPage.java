package com.fabric.air;

/** Owns the World module catalog used by Mods. */
final class WorldPage extends ModuleCategoryPage {

    WorldPage() {
        super(ClickGuiState.Category.WORLD);
    }

    @Override
    void registerModules(ModuleRegistrar registrar) {
        registrar.add("area_break", "范围破坏", getCategory(), false);
        registrar.add("auto_bed", "自动挖床", getCategory(), false);
        registrar.add("game_time", "游戏时间", getCategory(), false);
        registrar.add("chest_aura", "箱子光环", getCategory(), false);
        registrar.add("steal_items", "一键取物", getCategory(), false);
        registrar.add("anti_bot", "反假人", getCategory(), false);
        registrar.add("remote_shop", "远程商店", getCategory(), false);
        registrar.add("suicide_aura", "自杀光环", getCategory(), false);
    }
}
