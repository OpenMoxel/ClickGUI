package com.fabric.air;

/** Accepts local UI module definitions without coupling page catalogs to persistence. */
interface ModuleRegistrar {

    void add(String id, String name, ClickGuiState.Category category, boolean defaultEnabled);
}
