package com.fabric.air;

import android.graphics.Canvas;

/** Shared module-catalog behavior; direct sidebar destinations may also render through this page. */
abstract class ModuleCategoryPage {

    private final ClickGuiState.Category category;

    ModuleCategoryPage(ClickGuiState.Category category) {
        this.category = category;
    }

    final ClickGuiState.Category getCategory() {
        return category;
    }

    final void open(ClickGuiState state, ClickGuiState.NavItem navigationItem) {
        state.showModuleCategory(navigationItem, category);
    }

    final void draw(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        view.drawPageTitleAndSearch(canvas, view.getState().getCategoryLabel(category), palette);
        view.drawModuleContextHeader(canvas, palette);
        view.drawModuleGrid(canvas, palette, now);
    }

    abstract void registerModules(ModuleRegistrar registrar);
}
