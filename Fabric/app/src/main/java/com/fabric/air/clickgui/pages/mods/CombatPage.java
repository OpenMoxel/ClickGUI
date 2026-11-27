package com.fabric.air;

/** Owns the Combat module catalog used by Mods. */
final class CombatPage extends ModuleCategoryPage {

    CombatPage() {
        super(ClickGuiState.Category.COMBAT);
    }

    @Override
    void registerModules(ModuleRegistrar registrar) {
        registrar.add("kill_aura", "杀戮光环", getCategory(), false);
        registrar.add("auto_aim", "自动瞄准", getCategory(), false);
        registrar.add("auto_click", "自动点击", getCategory(), false);
        registrar.add("hitbox", "碰撞箱", getCategory(), false);
        registrar.add("infinite_aura", "无限光环", getCategory(), false);
        registrar.add("anti_knockback", "反击退", getCategory(), false);
        registrar.add("surround", "环绕", getCategory(), false);
        registrar.add("back_track", "锁背", getCategory(), false);
        registrar.add("criticals", "刀刀暴击", getCategory(), false);
        registrar.add("blink", "假延迟", getCategory(), false);
    }
}
