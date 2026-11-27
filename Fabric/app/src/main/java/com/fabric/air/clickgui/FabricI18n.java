package com.fabric.air;

import java.util.Locale;

/**
 * Canvas-localized copy for the ClickGUI. The app intentionally keeps presentation strings out of
 * module state so language changes can redraw immediately without changing saved module settings.
 */
final class FabricI18n {

    private FabricI18n() {
    }

    static String text(ClickGuiState.Language language, String source) {
        if (source == null || source.isEmpty()) {
            return source == null ? "" : source;
        }
        return language == ClickGuiState.Language.CHINESE ? toChinese(source) : toEnglish(source);
    }

    static String navigationLabel(ClickGuiState.Language language, ClickGuiState.NavItem item) {
        return item == null ? "" : text(language, item.label);
    }

    static String categoryLabel(ClickGuiState.Language language, ClickGuiState.Category category) {
        return category == null ? "" : text(language, category.label);
    }

    static String moduleLabel(ClickGuiState.Language language, ModuleItem module) {
        if (module == null) {
            return "";
        }
        if (language == ClickGuiState.Language.CHINESE) {
            return module.name;
        }
        switch (module.id) {
            case "kill_aura": return "Kill Aura";
            case "auto_aim": return "Auto Aim";
            case "auto_click": return "Auto Click";
            case "hitbox": return "Hitbox";
            case "infinite_aura": return "Infinite Aura";
            case "anti_knockback": return "Anti Knockback";
            case "surround": return "Surround";
            case "back_track": return "Back Track";
            case "criticals": return "Criticals";
            case "blink": return "Blink";
            case "fly": return "Fly";
            case "step": return "Step";
            case "move_jump": return "Move Jump";
            case "jumping": return "Jumping";
            case "no_slow": return "No Slow";
            case "jesus": return "Jesus";
            case "zoom_fly": return "Zoom Fly";
            case "auto_sprint": return "Auto Sprint";
            case "void_bounce": return "Void Bounce";
            case "no_fall": return "No Fall";
            case "scaffold": return "Scaffold";
            case "crawler": return "Crawler";
            case "phase": return "Phase";
            case "click_tp": return "Click TP";
            case "area_break": return "Area Break";
            case "auto_bed": return "Auto Bed";
            case "game_time": return "Game Time";
            case "chest_aura": return "Chest Aura";
            case "steal_items": return "Steal Items";
            case "anti_bot": return "Anti Bot";
            case "remote_shop": return "Remote Shop";
            case "suicide_aura": return "Suicide Aura";
            case "potion_effects": return "Potion Effects";
            case "motion_cam": return "Motion Cam";
            case "swing_anim": return "Swing Animation";
            case "gyro": return "Gyro";
            case "player_panel": return "Player Panel";
            case "esp": return "ESP";
            case "tracers": return "Tracers";
            case "game_render": return "Game Render";
            case "halo": return "Halo";
            case "trajectory": return "Trajectory";
            case "particle_fx": return "Particle FX";
            case "trails": return "Trails";
            case "zoom": return "Zoom";
            case "xray": return "X-Ray";
            case "damage_particles": return "Damage Particles";
            case "inventory_sort": return "Inventory Sort";
            case "smart_team": return "Smart Team";
            case "free_cam": return "Free Cam";
            case "auto_tool": return "Auto Tool";
            case "auto_armor": return "Auto Armor";
            case "armor_hud": return "Armor HUD";
            case "bypass_anti_cheat": return "Bypass Anti Cheat";
            case "movement_bypass": return "Movement Bypass";
            case "login_4399": return "4399 Login";
            case "cookie_login": return "Cookie Login";
            case "face_bypass": return "Face Bypass";
            case "chat": return "Chat";
            case "coord_display": return "Coordinate Display";
            case "hot_reload": return "Hot Reload";
            case "name_protect": return "Name Protect";
            case "packet_delay": return "Packet Delay";
            case "packet_cancel": return "Packet Cancel";
            case "packet_repeat": return "Packet Repeat";
            case "import_build": return "Import Build";
            case "export_build": return "Export Build";
            case "click_gui": return "ClickGUI";
            case "music_player": return "Music Player";
            default: return humanizeIdentifier(module.id);
        }
    }

    static String settingLabel(ClickGuiState.Language language, ModuleSetting setting) {
        if (setting == null || language == ClickGuiState.Language.CHINESE) {
            return setting == null ? "" : setting.getLabel();
        }
        switch (setting.getKey()) {
            case "cps": return "CPS";
            case "x": return "X Axis";
            case "y": return "Y Axis";
            case "z": return "Z Axis";
            case "all_direction": return "All Directions";
            case "anti_kick": return "Anti Kick";
            case "block_slow": return "Block Slowdown";
            case "click": return "Click Type";
            case "point": return "Aim Point";
            case "mount": return "Mount Mode";
            case "preset": return "Preset";
            case "parts": return "Visible Parts";
            case "source": return "Read Source";
            case "__reset__": return "Reset to default";
            default: return humanizeIdentifier(setting.getKey());
        }
    }

    static String moduleDescription(ClickGuiState.Language language, ModuleItem module) {
        if (module == null) {
            return "";
        }
        if (language == ClickGuiState.Language.CHINESE) {
            switch (module.id) {
                case "kill_aura": return "Combat · 自动攻击范围内的选择目标";
                case "auto_aim": return "Combat · 自动将视角锁定至目标身上";
                case "auto_click": return "Combat · 模拟鼠标左/右键自动连点";
                case "hitbox": return "Combat · 扩大目标碰撞箱体积以增加命中率";
                case "infinite_aura": return "Combat · 无视墙壁阻挡攻击范围内目标";
                case "anti_knockback": return "Combat · 减免受到攻击时的击退效果";
                case "surround": return "Combat · 自动绕目标旋转并持续攻击";
                case "back_track": return "Combat · 利用延迟攻击目标的历史位置";
                case "criticals": return "Combat · 每次攻击均触发暴击效果";
                case "blink": return "Combat · 延迟数据包发送以模拟瞬移或卡顿";
                case "fly": return "Movement · 在空中自由移动，可调速度";
                case "step": return "Movement · 在跳跃后额外再跳一次";
                case "move_jump": return "Movement · 跳跃时附带速度加成";
                case "jumping": return "Movement · 控制跳跃距离与高度（爆发/持续/蓄力）";
                case "no_slow": return "Movement · 消除进食、格挡、蜘蛛网等减速效果";
                case "jesus": return "Movement · 在水面或岩浆上行走如履平地";
                case "zoom_fly": return "Movement · 飞行时自动缩放视角";
                case "auto_sprint": return "Movement · 始终保持疾跑状态";
                case "void_bounce": return "Movement · 掉入虚空时自动弹回地面";
                case "no_fall": return "Movement · 免疫所有摔落伤害";
                case "scaffold": return "Movement · 边移动边在脚下自动放置方块";
                case "crawler": return "Movement · 贴地爬行缩小体型";
                case "phase": return "Movement · 直接穿过方块或墙体";
                case "click_tp": return "Movement · 点击任意位置瞬间传送";
                case "area_break": return "World · 一次性破坏半径内所有可破坏方块";
                case "auto_bed": return "World · 在起床战争中自动挖掘敌方床";
                case "game_time": return "World · 锁定时间为白天/夜晚等预设值";
                case "chest_aura": return "World · 自动与附近箱子交互（取/放物品）";
                case "steal_items": return "World · 快速从箱子中取走所有物品";
                case "anti_bot": return "World · 识别并忽略反作弊生成的假玩家";
                case "remote_shop": return "World · 自动与村民或商店方块交易";
                case "suicide_aura": return "World · 自动攻击自身或环境直至死亡";
                case "potion_effects": return "Render · 在屏幕上显示药水状态及剩余时间";
                case "motion_cam": return "Render · 视角产生轻微动态晃动";
                case "swing_anim": return "Render · 改变挥臂动画的风格与速度";
                case "gyro": return "Render · 屏幕持续旋转";
                case "player_panel": return "Render · 显示目标玩家的血量、装备与状态";
                case "esp": return "Render · 用方框/填充/轮廓高亮目标";
                case "tracers": return "Render · 从屏幕中心向目标绘制彩色连线";
                case "game_render": return "Render · 全亮、去雾、去天气、调节伽马值";
                case "halo": return "Render · 在目标脚下显示彩色光圈";
                case "trajectory": return "Render · 绘制投掷物的飞行轨迹预瞄线";
                case "particle_fx": return "Render · 在自身周围生成自定义粒子特效";
                case "trails": return "Render · 移动时留下彩色残影轨迹";
                case "zoom": return "Render · 拉近视角，放大远处景物";
                case "xray": return "Render · 透视显示地下的矿石、箱子或地形";
                case "damage_particles": return "Render · 攻击时爆出暴击或锋利特效";
                case "inventory_sort": return "Player · 按紧凑/平衡/宽散模式一键整理背包";
                case "smart_team": return "Player · 自动识别队友并防止误伤";
                case "free_cam": return "Player · 视角脱离身体自由飞行";
                case "auto_tool": return "Player · 挖掘时自动切换最合适的工具";
                case "auto_armor": return "Player · 捡到更好装备时自动换上";
                case "armor_hud": return "Player · 在屏幕上显示当前穿戴的装备";
                case "no_hurt_cam": return "Player · 受到攻击时屏幕不抖动";
                case "bypass_anti_cheat": return "Misc · 自动检测并尝试绕过服务端反作弊";
                case "movement_bypass": return "Misc · 专门绕过移动相关的检测";
                case "login_4399": return "Misc · 自动填入账号密码登录特定服务器";
                case "cookie_login": return "Misc · 使用Cookie值快速登录";
                case "face_bypass": return "Misc · 模拟或跳过人脸验证环节";
                case "chat": return "Misc · 自定义消息前缀、防刷屏、设置发送间隔";
                case "coord_display": return "Misc · 显示当前坐标及所在生物群系";
                case "hot_reload": return "Misc · 修改配置或脚本后无需重启即可生效";
                case "name_protect": return "Misc · 仅好友可见真实昵称";
                case "packet_delay": return "Misc · 人为延迟数据包发送";
                case "packet_cancel": return "Misc · 过滤并停止发送特定数据包";
                case "packet_repeat": return "Misc · 重复发送同一数据包多次";
                case "import_build": return "Misc · 从文件导入建筑结构并自动放置";
                case "export_build": return "Misc · 将当前建筑保存为文件";
                case "click_gui": return "HUD · 按下特定按键打开图形化设置界面";
                case "music_player": return "HUD · 悬浮音乐按钮与播放卡片";
                default: return categoryDescription(module.category, true);
            }
        }
        switch (module.id) {
            case "kill_aura": return "Combat · Automatically attacks nearby targets";
            case "auto_aim": return "Combat · Assists with enemy aiming";
            case "auto_click": return "Combat · Performs clicks automatically";
            case "fly": return "Movement · Enables free flight";
            case "step": return "Movement · Raises step height";
            case "no_slow": return "Movement · Prevents movement slowdown";
            case "auto_sprint": return "Movement · Keeps sprinting automatically";
            case "no_fall": return "Movement · Reduces fall damage";
            case "scaffold": return "Movement · Places blocks underfoot";
            case "inventory_sort": return "Player · Sorts inventory items";
            case "free_cam": return "Player · Moves the camera freely";
            case "auto_armor": return "Player · Equips armor automatically";
            case "potion_effects": return "Render · Shows active potion effects";
            case "esp": return "Render · Highlights entity targets";
            case "tracers": return "Render · Draws lines to targets";
            case "trajectory": return "Render · Predicts projectile paths";
            case "area_break": return "World · Breaks several blocks at once";
            case "auto_bed": return "World · Mines target beds automatically";
            case "music_player": return "HUD · Floating music button and playback card";
            default: return categoryDescription(module.category, false);
        }
    }

    private static String categoryDescription(ClickGuiState.Category category, boolean chinese) {
        if (chinese) {
            switch (category) {
                case COMBAT: return "战斗辅助功能";
                case MOTION: return "移动辅助功能";
                case RENDER: return "视觉显示功能";
                case WORLD: return "世界交互功能";
                case PLAYER: return "玩家辅助功能";
                case HUD: return "界面显示功能";
                default: return "实用辅助功能";
            }
        }
        switch (category) {
                case COMBAT: return "Combat · Assistance feature";
                case MOTION: return "Movement · Assistance feature";
                case RENDER: return "Render · Display feature";
                case WORLD: return "World · Interaction feature";
                case PLAYER: return "Player · Assistance feature";
                case HUD: return "HUD · Display feature";
                default: return "Misc · Utility feature";
        }
    }

    static String settingOption(ClickGuiState.Language language, String option) {
        return text(language, option);
    }

    static String moduleCount(ClickGuiState.Language language, int count) {
        if (language == ClickGuiState.Language.CHINESE) {
            return "· " + count + " 个模块";
        }
        return "· " + count + (count == 1 ? " module" : " modules");
    }

    static String greeting(ClickGuiState.Language language, int hourOfDay) {
        if (language == ClickGuiState.Language.CHINESE) {
            if (hourOfDay < 12) {
                return "早上好";
            }
            if (hourOfDay < 18) {
                return "下午好";
            }
            return "晚上好";
        }
        if (hourOfDay < 12) {
            return "Good morning";
        }
        if (hourOfDay < 18) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    private static String toChinese(String source) {
        switch (source) {
            case "Home": return "主页";
            case "Mods": return "模组";
            case "Misc": return "杂项";
            case "Music": return "音乐";
            case "Setting": return "设置";
            case "Settings": return "设置";
            case "Mod Menu": return "模组菜单";
            case "All": return "全部";
            case "Combat": return "战斗";
            case "Motion": return "移动";
            case "Render": return "渲染";
            case "World": return "世界";
            case "Player": return "玩家";
            case "Search": return "搜索";
            case "Language": return "语言";
            case "Change interface language": return "切换界面显示语言";
            case "Module layout": return "模块展示样式";
            case "UI style": return "界面样式";
            case "Choose cards or a compact list": return "选择卡片或紧凑列表";
            case "Choose cards, list, or a two-column grid": return "选择卡片、列表或双列网格";
            case "Cards": return "卡片";
            case "List": return "列表";
            case "Grid": return "网格";
            case "Keybind": return "快捷键";
            case "Open the ClickGUI": return "打开 ClickGUI";
            case "Color": return "颜色";
            case "Changes enabled module strips and active controls": return "更改已启用模块条与活动控件";
            case "Dark mode": return "深色模式";
            case "Light mode": return "浅色模式";
            case "Use the low-luminance palette": return "使用低亮度配色";
            case "Blur Background": return "背景模糊";
            case "Blur only this app-owned demo backdrop": return "仅模糊本应用演示背景";
            case "Blur Intensity": return "模糊强度";
            case "Controls the app-owned background effect": return "控制本应用背景效果";
            case "Configure the visual interface": return "配置视觉界面";
            case "Appearance": return "外观";
            case "Theme values are applied immediately": return "主题值将立即生效";
            case "About": return "关于";
            case "Canvas-only local demonstration": return "仅本地 Canvas 演示";
            case "Config": return "配置";
            case "Back up or restore all settings": return "备份或恢复全部设置";
            case "Export config": return "导出配置";
            case "Save all settings to a file": return "将全部设置保存到文件";
            case "Import config": return "导入配置";
            case "Restore settings from a file": return "从文件恢复设置";
            case "Export": return "导出";
            case "Import": return "导入";
            case "Export failed": return "导出失败";
            case "Exported to": return "已导出到";
            case "Import failed": return "导入失败";
            case "Config imported": return "配置已导入";
            case "Config file not found": return "未找到配置文件";
            case "Local User": return "本地用户";
            case "Fabric User": return "Fabric用户";
            case "This device / no account connected": return "当前设备 / 未连接账号";
            case "Personal ClickGUI preferences are stored locally.": return "ClickGUI 偏好仅保存于本机。";
            case "Membership level": return "会员等级";
            case "Expiry date": return "会员到期";
            case "Member Lv. —": return "等级 —";
            case "Not synced": return "暂未同步";
            case "MEMBER": return "会员";
            case "LOCAL": return "本地";
            case "Enabled modules": return "已启用模块";
            case "Desktop blur": return "桌面模糊";
            case "Enabled": return "已开启";
            case "Disabled": return "已关闭";
            case "Local session": return "本地会话";
            case "Client IRC": return "客户端 IRC";
            case "Color Picker": return "拾色器";
            case "Close": return "关闭";
            case "Now Playing": return "正在播放";
            case "Nothing playing": return "未播放";
            case "Local-only chat UI · no clients connected": return "本机聊天界面 · 尚未连接客户端";
            case "Local-only chat": return "仅本机聊天";
            case "No clients connected": return "未连接客户端";
            case "No messages yet": return "暂时没有消息";
            case "Messages sent here stay on this device.": return "在这里发送的消息仅保留在本机。";
            case "Type a message": return "输入消息";
            case "Send": return "发送";
            case "Home reflects only this device's ClickGUI state.": return "主页仅反映此设备的 ClickGUI 状态。";
            case "No adjustable options": return "没有可调节设置";
            case "settings": return "设置";
            case "Tap to enter": return "点击输入";
            case "Run": return "执行";
            case "Applied": return "已应用";
            case "On": return "开启";
            case "Off": return "关闭";
            case "每日推荐": return "每日推荐";
            case "收藏": return "收藏";
            case "新歌": return "新歌";
            case "本地": return "本地";
            case "嗨，今日为你推荐": return "嗨，今日为你推荐";
            case "搜索音乐": return "搜索音乐";
            case "搜索结果": return "搜索结果";
            case "推荐歌单": return "推荐歌单";
            case "正在为你准备今日推荐": return "正在为你准备今日推荐";
            case "没有找到匹配的歌曲": return "没有找到匹配的歌曲";
            case "重试": return "重试";
            case "未选择歌曲": return "未选择歌曲";
            case "正在加载歌曲": return "正在加载歌曲";
            case "从上方推荐中选择一首开始播放": return "从上方推荐中选择一首开始播放";
            case "正在准备播放": return "正在准备播放";
            default: return source;
        }
    }

    private static String toEnglish(String source) {
        switch (source) {
            case "主页": return "Home";
            case "模组": return "Mods";
            case "杂项": return "Misc";
            case "设置": return "Settings";
            case "模组菜单": return "Mod Menu";
            case "全部": return "All";
            case "战斗": return "Combat";
            case "移动": return "Motion";
            case "渲染": return "Render";
            case "世界": return "World";
            case "玩家": return "Player";
            case "每日推荐": return "Daily picks";
            case "收藏": return "Favorites";
            case "新歌": return "New releases";
            case "本地": return "Local";
            case "嗨，今日为你推荐": return "Hi, picked for you today";
            case "搜索音乐": return "Search music";
            case "搜索结果": return "Search results";
            case "推荐歌单": return "Recommended playlist";
            case "正在为你准备今日推荐": return "Preparing today's recommendations";
            case "没有找到匹配的歌曲": return "No matching songs found";
            case "重试": return "Retry";
            case "未选择歌曲": return "No song selected";
            case "正在加载歌曲": return "Loading song";
            case "从上方推荐中选择一首开始播放": return "Choose a recommendation above to start playing";
            case "正在准备播放": return "Preparing playback";
            case "距离": return "Distance";
            case "血量": return "Health";
            case "角度": return "Angle";
            case "头部": return "Head";
            case "胸部": return "Chest";
            case "脚部": return "Feet";
            case "左键": return "Left";
            case "右键": return "Right";
            case "双键": return "Both";
            case "跳跃": return "Jump";
            case "地面": return "Ground";
            case "数据包": return "Packet";
            case "普通": return "Normal";
            case "瞬移": return "Teleport";
            case "滑翔": return "Glide";
            case "爆发": return "Burst";
            case "持续": return "Continuous";
            case "蓄力": return "Charge";
            case "固体": return "Solid";
            case "悬浮": return "Float";
            case "反作弊": return "Anti Cheat";
            case "平滑": return "Smooth";
            case "保持": return "Keep";
            case "拉回": return "Pull Back";
            case "白天": return "Day";
            case "夜晚": return "Night";
            case "日落": return "Sunset";
            case "日出": return "Sunrise";
            case "智能": return "Smart";
            case "严格": return "Strict";
            case "宽松": return "Lenient";
            case "位置": return "Position";
            case "实体": return "Entity";
            case "聊天": return "Chat";
            case "卡顿": return "Lag";
            case "崩溃": return "Crash";
            case "踢出": return "Kick";
            case "爆炸": return "Explosion";
            case "火焰": return "Flame";
            case "烟花": return "Firework";
            case "红石": return "Redstone";
            case "默认": return "Default";
            case "快速": return "Fast";
            case "慢速": return "Slow";
            case "装备": return "Equipment";
            case "状态效果": return "Status Effects";
            case "方框": return "Box";
            case "填充": return "Fill";
            case "轮廓": return "Outline";
            case "发光": return "Glow";
            case "生物": return "Mobs";
            case "流星": return "Meteor";
            case "爱心": return "Heart";
            case "音符": return "Notes";
            case "星星": return "Stars";
            case "矿石": return "Ore";
            case "地形": return "Terrain";
            case "十字": return "Cross";
            case "圆点": return "Dot";
            case "T 形": return "T Shape";
            case "自定义": return "Custom";
            case "紧凑": return "Compact";
            case "平衡": return "Balanced";
            case "宽散": return "Spacious";
            case "自动": return "Auto";
            case "颜色": return "Color";
            case "名称": return "Name";
            case "创造": return "Creative";
            case "生存": return "Survival";
            case "冒险": return "Adventure";
            case "旁观": return "Spectator";
            case "镐": return "Pickaxe";
            case "斧": return "Axe";
            case "铲": return "Shovel";
            case "剑": return "Sword";
            case "头盔": return "Helmet";
            case "胸甲": return "Chestplate";
            case "护腿": return "Leggings";
            case "靴子": return "Boots";
            case "主手": return "Main Hand";
            case "副手": return "Off Hand";
            case "控制台": return "Console";
            case "私聊": return "Direct Message";
            case "服务端": return "Server";
            case "客户端": return "Client";
            case "模拟": return "Simulate";
            case "跳过": return "Skip";
            case "拦截": return "Intercept";
            default: return source;
        }
    }

    private static String humanizeIdentifier(String identifier) {
        if (identifier == null || identifier.isEmpty()) {
            return "";
        }
        String[] words = identifier.split("_");
        StringBuilder result = new StringBuilder(identifier.length() + 8);
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (result.length() > 0) {
                result.append(' ');
            }
            if ("gui".equals(word)) {
                result.append("GUI");
            } else if ("hud".equals(word)) {
                result.append("HUD");
            } else if ("tp".equals(word)) {
                result.append("TP");
            } else if ("2d".equals(word)) {
                result.append("2D");
            } else if ("fx".equals(word)) {
                result.append("FX");
            } else if ("cps".equals(word)) {
                result.append("CPS");
            } else {
                result.append(word.substring(0, 1).toUpperCase(Locale.ROOT));
                result.append(word.substring(1));
            }
        }
        return result.toString();
    }
}
