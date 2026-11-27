package com.fabric.air;

import android.graphics.Canvas;

/** Routes navigation and rendering to page-specific owners. */
final class ClickGuiPages {

    private final HomePage homePage = new HomePage();
    private final ClientIrcPage clientIrcPage = new ClientIrcPage();
    private final MiscPage miscPage = new MiscPage();
    private final HudPage hudPage = new HudPage();
    private final ModsPage modsPage = new ModsPage();
    private final MusicPage musicPage = new MusicPage();
    private final SettingPage settingPage = new SettingPage();

    void registerModules(ModuleRegistrar registrar) {
        modsPage.registerModules(registrar);
        miscPage.registerModules(registrar);
        hudPage.registerModules(registrar);
    }

    boolean handleNavigation(ClickGuiState.NavItem item, ClickGuiState state) {
        if (item != ClickGuiState.NavItem.MUSIC
                && state.getPage() == ClickGuiState.Page.MUSIC) {
            musicPage.onHidden();
        }
        if (item == ClickGuiState.NavItem.HOME) {
            homePage.open(state);
            return true;
        }
        if (item == ClickGuiState.NavItem.MODS) {
            modsPage.open(state);
            return true;
        }
        if (item == ClickGuiState.NavItem.MISC) {
            miscPage.open(state, item);
            return true;
        }
        if (item == ClickGuiState.NavItem.HUD) {
            hudPage.open(state, item);
            return true;
        }
        if (item == ClickGuiState.NavItem.SETTINGS) {
            settingPage.open(state);
            return true;
        }
        return item == ClickGuiState.NavItem.MUSIC && musicPage.open(state);
    }

    void drawCurrent(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        ClickGuiState.Page page = view.getState().getPage();
        if (page == ClickGuiState.Page.HOME) {
            homePage.draw(view, canvas, palette);
        } else if (page == ClickGuiState.Page.CLIENT_IRC) {
            clientIrcPage.draw(view, canvas, palette);
        } else if (page == ClickGuiState.Page.MODS) {
            modsPage.draw(view, canvas, palette, now);
        } else if (page == ClickGuiState.Page.MODULE_CATEGORY) {
            ModuleCategoryPage categoryPage = findCategoryPage(view.getState().getCategory());
            if (categoryPage != null) {
                categoryPage.draw(view, canvas, palette, now);
            }
        } else if (page == ClickGuiState.Page.MUSIC) {
            musicPage.draw(view, canvas, palette, now);
        } else if (page == ClickGuiState.Page.SETTINGS_OVERVIEW) {
            settingPage.drawOverview(view, canvas, palette);
        } else if (page == ClickGuiState.Page.SETTINGS_APPEARANCE) {
            settingPage.drawAppearance(view, canvas, palette);
        } else if (page == ClickGuiState.Page.SETTINGS_CONFIG) {
            settingPage.drawConfig(view, canvas, palette);
        } else {
            settingPage.drawModMenu(view, canvas, palette, now);
        }
    }

    ModsPage getModsPage() {
        return modsPage;
    }

    HomePage getHomePage() {
        return homePage;
    }

    ClientIrcPage getClientIrcPage() {
        return clientIrcPage;
    }

    SettingPage getSettingPage() {
        return settingPage;
    }

    MusicPage getMusicPage() {
        return musicPage;
    }

    boolean showsSearch(ClickGuiState state) {
        return state.getPage() != ClickGuiState.Page.HOME
                && state.getPage() != ClickGuiState.Page.MUSIC
                && state.getPage() != ClickGuiState.Page.CLIENT_IRC;
    }

    boolean isAnimating(long now) {
        return musicPage.isAnimating(now) || modsPage.isAnimating(now);
    }

    void onPanelVisibilityChanged(ClickGuiState state, boolean visible, long now) {
        if (state.getPage() == ClickGuiState.Page.MUSIC) {
            if (visible) {
                musicPage.onOpened(now);
            } else {
                musicPage.onHidden();
            }
        }
    }

    void onHostDetached() {
        musicPage.onHostDetached();
    }

    void release() {
        musicPage.release();
    }

    private ModuleCategoryPage findCategoryPage(ClickGuiState.Category category) {
        ModuleCategoryPage categoryPage = modsPage.findCategoryPage(category);
        if (categoryPage != null) {
            return categoryPage;
        }
        if (miscPage.getCategory() == category) {
            return miscPage;
        }
        return hudPage.getCategory() == category ? hudPage : null;
    }
}
