package com.fabric.air;

/** Owns the Misc module catalog and its dedicated category page. */
final class MiscPage extends ModuleCategoryPage {

    MiscPage() {
        super(ClickGuiState.Category.MISC);
    }

    @Override
    void registerModules(ModuleRegistrar registrar) {
        registrar.add("bypass_anti_cheat", "绕反作弊", getCategory(), false);
        registrar.add("movement_bypass", "绕移动检测", getCategory(), false);
        registrar.add("login_4399", "4399登陆", getCategory(), false);
        registrar.add("cookie_login", "Cookie登录", getCategory(), false);
        registrar.add("face_bypass", "人脸绕过", getCategory(), false);
        registrar.add("chat", "聊天增强", getCategory(), false);
        registrar.add("coord_display", "显示坐标", getCategory(), false);
        registrar.add("hot_reload", "热加载", getCategory(), false);
        registrar.add("name_protect", "昵称保护", getCategory(), false);
        registrar.add("packet_delay", "延迟发包", getCategory(), false);
        registrar.add("packet_cancel", "停止发包", getCategory(), false);
        registrar.add("packet_repeat", "重复发包", getCategory(), false);
        registrar.add("import_build", "导入建筑", getCategory(), false);
        registrar.add("export_build", "导出建筑", getCategory(), false);
    }
}
