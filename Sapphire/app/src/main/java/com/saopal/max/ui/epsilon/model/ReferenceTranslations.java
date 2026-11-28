/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** ClickGUI 稳定英文键对应的简体中文显示文本。 */
public final class ReferenceTranslations {
    private static final Map<String, String> ZH_CN;
    private static final Map<String, String> OPTION_ZH_CN;
    private static final Map<String, String> SETTING_ZH_CN;

    static {
        Map<String, String> values = new HashMap<>();

        put(values,
                "Combat", "战斗", "Movement", "移动", "World", "世界",
                "Render", "渲染", "Player", "玩家", "Misc", "杂项",
                "Modules", "功能", "Search ...", "搜索…", "Client Settings", "客户端设置",
                "Search Modules", "搜索功能", "Search", "搜索", "Clear", "清空",
                "Search Chinese or English module names", "搜索中文或英文功能名称",
                "No matching modules", "没有匹配的功能",
                "No Module", "未选择功能", "Toggle", "切换", "Hold", "按住",
                "Visible", "显示", "Hidden", "隐藏", "None", "无",
                "Cancel", "取消", "OK", "确定", "Run", "执行", "Tap to edit", "点击编辑",
                "General", "常规", "Friend", "好友", "Config", "配置", "Addon", "扩展",
                "Anti Cheat", "反作弊", "Appearance", "外观", "Notification", "通知",
                "Open HUD Editor", "打开HUD编辑器", "No Friends Added", "尚未添加好友",
                "No Configs Found", "未找到配置", "No Addons Found", "未找到扩展",
                "Gui Keybind", "GUI按键绑定", "Module Sort", "功能排序",
                "Render Scale", "渲染缩放", "I18n Fallback", "翻译回退",
                "Font Anti Aliasing", "字体抗锯齿", "Font", "字体",
                "Font Glyphs Per Frame", "每帧字体字形数", "Replace Minecraft Font", "替换游戏字体",
                "Rotation Mode", "旋转模式", "Modify Crosshair", "修改准星", "Hide Mode", "隐藏模式",
                "Theme Preset", "主题预设", "Custom Icon", "自定义图标", "Custom Title", "自定义标题",
                "Use MainMenu", "使用主菜单", "MainMenu Background", "主菜单背景",
                "Show Welcome Screen", "显示欢迎界面", "Sound Notify", "声音通知",
                "Chat Notify", "聊天通知", "Animated Chat Prefix", "动态聊天前缀",
                "Chat Prefix Color Start", "聊天前缀起始色", "Chat Prefix Color End", "聊天前缀结束色",
                "Chat Prefix Gradient Speed", "聊天前缀渐变速度",
                "Module Toggle Notification", "模块切换通知",
                "Join Notification", "加入时通知", "Limit Notifications", "限制通知数量",
                "Max Notifications", "最大通知数", "Monochrome", "黑白",
                "Shortcut", "快捷键");

        put(values,
                "KillAura", "杀戮光环", "AutoAim", "自动瞄准", "AutoClick", "自动点击",
                "Hitbox", "碰撞箱", "InfiniteAura", "无限光环", "AntiKnockback", "反击退",
                "HammerAura", "重锤光环", "Surround", "环绕", "BackTrack", "锁背",
                "Criticals", "刀刀暴击",
                "Fly", "飞行", "Step", "空中跳跃", "MoveJump", "移动跳跃",
                "Jumping", "跳跃运动", "NoSlow", "无减速", "Jesus", "水上行走",
                "ZoomFly", "缩放飞行", "AutoSprint", "自动疾跑",
                "VoidBounce", "虚空回弹", "NoFall", "无摔伤",
                "Scaffold", "自动搭路", "Crawler", "爬行者", "Phase", "穿墙",
                "ClickTP", "点击传送", "Glide", "滑翔");

        put(values,
                "AreaBreak", "范围破坏", "AutoBed", "自动挖床", "ChestAura", "箱子光环",
                "StealItems", "一键取物", "AntiBot", "反假人", "RemoteShop", "远程商店",
                "PotionEffects", "药水效果", "MotionCam", "运动相机", "SwingAnim", "挥手动画",
                "Gyro", "大陀螺", "ESP", "绘制ESP",
                "Tracers", "人物线条", "GameRender", "游戏渲染", "Halo", "光环", "ParticleFX", "粒子效果", "Trails", "拖尾", "Zoom", "变焦", "X-ray", "矿物透视", "Keystrokes", "按键显示");

        put(values,
                "InventorySort", "背包整理", "SmartTeam", "智能队友", "AutoTool", "自动工具", "NoHurtCam", "无受击晃动",
                "SuicideAura", "自杀光环",
                "BypassAntiCheat", "绕反作弊", "MovementBypass", "绕移动检测",
                "Login4399", "4399登录", "CookieLogin", "Cookie登录",
                "Chat", "聊天增强", "CoordDisplay", "显示坐标",
                "NameProtect", "昵称保护", "PacketDelay", "延迟发包", "PacketCancel", "停止发包",
                "PacketRepeat", "重复发包",
                "Language", "语言", "Watermark", "水印",
                "Theme", "主题",
                "BottomInfoBar", "底部信息栏", "ArrayList", "模块列表");

        put(values,
                "Range", "攻击范围", "CPS", "攻击速度(CPS)", "Priority", "目标优先级",
                "Target Players", "目标玩家", "Target Mobs", "目标生物", "Lock Range", "锁定范围",
                "Smooth Speed", "平滑速度", "Silent", "静默模式", "Aim Point", "目标锁定点",
                "Click CPS", "点击CPS", "Randomize", "随机化", "Click Type", "点击类型",
                "X Multiplier", "X轴扩展倍数", "Y Multiplier", "Y轴扩展倍数",
                "Z Multiplier", "Z轴扩展倍数", "Attack CPS", "攻击速度",
                "Through Walls", "穿墙", "Reduction", "击退减免强度", "Horizontal", "水平方向",
                "Vertical", "垂直方向", "Damage Multiplier", "伤害倍率", "Ground Only", "仅地面触发",
                "Distance", "环绕距离", "Auto Turn", "自动换向", "Backtrack Delay", "回溯延迟",
                "Teleport", "瞬移切换", "Mode", "模式", "Weapons Only", "仅武器触发",
                "Keep Distance", "保持距离", "Auto Strafe", "自动横移", "Rotation Speed", "旋转速度",
                "Random Direction", "随机方向", "Attack Distance", "攻击距离", "Tick Delay", "Tick延迟值",
                "Players Only", "仅玩家");

        put(values,
                "Fly Speed", "飞行速度", "Anti Kick", "防踢保护", "Jump Height", "跳跃高度",
                "Reverse", "反向模式", "Speed Multiplier", "速度加成倍率", "Jump Distance", "跳跃距离",
                "Motion Mode", "运动模式", "Eating", "进食减速", "Blocking", "格挡减速",
                "Aiming", "瞄准减速", "Cobweb", "蜘蛛网减速", "Blocks", "方块减速",
                "Walk Mode", "行走模式", "Water Jump", "水上跳跃", "Zoom FOV", "缩放视角",
                "Omnidirectional", "全方向疾跑", "Keep Sprint", "保持冲刺", "Auto Switch", "自动切换",
                "Bounce Force", "回弹力度", "Auto Detect", "自动检测", "Auto Water Bucket", "自动水桶",
                "Move Speed", "移动速度", "Passenger Mode", "搭载模式", "Place Delay", "放置延迟",
                "Sprint Scaffold", "疾跑搭路", "Silent Place", "静默放置", "Crawl Speed", "爬行速度",
                "Phase Distance", "穿越距离", "Fall Speed", "下落速度");

        put(values,
                "Break Radius", "破坏半径", "Smart Block Filter", "智能方块过滤",
                "Instant Break", "瞬间破坏", "Break Delay", "挖掘延迟",
                "Disable When Done", "完成后自动关闭", "Health Threshold", "血量阈值",
                "Hotbar Only", "仅快捷栏", "Time Multiplier", "时间速度倍率",
                "Sync Server", "同步服务端", "Time Preset", "时间预设", "Freeze Time", "冻结时间",
                "Interact Range", "交互范围", "Auto Close", "自动关闭", "Steal Delay", "取物延迟",
                "Valuable Only", "贵重物品过滤", "Detect Mode", "检测模式", "Notify", "通知",
                "Target Player", "目标玩家", "Damage Immunity", "免疫伤害", "No Hunger", "免饥饿",
                "Void Immunity", "免虚空", "Auto Trade", "自动交易", "Attack Range", "攻击范围",
                "Self Destruct Mode", "自毁模式", "Method", "方式", "Intensity", "强度倍率",
                "Particle Count", "粒子数量", "Particle Type", "粒子类型");

        put(values,
                "Show Timer", "计时器显示", "Custom Label", "自定义标签", "Motion Strength", "动态强度",
                "View Sway", "视角摆动", "Style", "样式", "Animation Speed", "动画速度",
                "Screen Rotation Speed", "屏幕旋转速度", "Show Health", "显示血量",
                "Show Armor", "显示装备", "Show Effects", "显示状态效果", "Render Mode", "渲染模式",
                "Color", "颜色", "Line Width", "线条宽度", "Line Color", "线条颜色",
                "Target Type", "目标类型", "Full Bright", "全亮", "No Fog", "无雾",
                "No Weather", "无天气", "Gamma", "伽马值", "Halo Radius", "光环半径",
                "Landing Marker", "落点标记", "Particle Preset", "粒子预设", "Count", "数量",
                "Trail Length", "拖尾长度", "Duration", "持续时间", "Zoom Multiplier", "缩放倍率",
                "Smooth Zoom", "平滑缩放", "Block Count", "方块数量", "Filter Type", "过滤类型",
                "Display Mode", "显示模式", "Hit Color", "受击颜色", "Size", "大小",
                "Orientation", "方位", "Radar", "雷达");

        put(values,
                "Sort Mode", "整理模式", "Sort Sound", "整理音效", "Tag Text", "标签文字",
                "Accent Color", "强调色", "Friendly Fire Protection", "友伤保护", "Command", "执行指令",
                "Auto Execute", "自动执行", "Respawn Delay", "复活延迟", "Instant Respawn", "立即复活",
                "Pickaxe", "镐", "Axe", "斧", "Shovel", "铲", "Sword", "剑",
                "Silent Mode", "静默模式", "Break Multiplier", "挖掘倍率", "Helmet", "头盔",
                "Chestplate", "胸甲", "Leggings", "护腿", "Boots", "靴子",
                "Main Hand", "主手", "Off Hand", "副手", "Read Chat", "读取聊天",
                "Read Console", "读取控制台", "Read Whisper", "读取私聊",
                "Test Target", "测试目标", "Account", "账号", "Password", "密码", "Cookie", "Cookie值",
                "Auto Login", "自动登录", "Disguise", "伪装", "Verify Mode", "验证模式",
                "Message Prefix", "消息前缀", "Spam", "刷屏", "Send Interval", "发送间隔",
                "Show Biome", "显示生物群系", "Reload Config", "配置热加载",
                "Reload Scripts", "脚本热加载", "Visible To Friends", "好友可见",
                "Delay Time", "延迟时间", "Packet Filter", "数据包过滤", "Inventory", "背包",
                "Repeat Count", "重复次数", "File Path", "文件路径", "Auto Place", "自动放置",
                "Save Path", "保存路径", "Export Range", "导出范围");

        put(values,
                "Sorting Mode", "排序模式", "Show Hidden", "显示隐藏", "Bind Only", "仅绑定",
                "Rainbow", "彩虹", "Rainbow Length", "彩虹长度", "Indexed Hue", "索引色相",
                "Saturation", "饱和度", "Brightness", "亮度", "Scale", "缩放",
                "Text Color", "文本颜色", "Background Color", "背景颜色", "Info Color", "信息颜色",
                "Bracket Color", "括号颜色", "Show Category", "显示分类", "Show Icon", "显示图标",
                "Text Scale Offset", "文本缩放偏移", "Corner Radius", "圆角半径",
                "Drop Shadow", "投影", "Shadow Blur", "阴影模糊", "Shadow Color", "阴影颜色",
                "Background Blur", "背景模糊", "Blur Strength", "模糊强度");

        put(values,
                "Head", "头部", "Chest", "胸部", "Feet", "脚部", "Health", "血量", "Angle", "角度",
                "Left", "左键", "Right", "右键", "Both", "双键", "Jump", "跳跃", "Ground", "地面",
                "Packet", "数据包", "Normal", "普通", "Legit", "Legit", "FakeLag", "假延迟",
                "Burst", "爆发", "Continuous", "持续", "Charge", "蓄力", "Solid", "固体",
                "Hover", "悬浮", "Glide", "滑翔", "AntiCheat", "反作弊", "Solo", "单人",
                "Carry", "搭载", "Pullback", "拉回", "Day", "白天", "Night", "夜晚",
                "Sunset", "日落", "Sunrise", "日出", "Smart", "智能", "Strict", "严格",
                "Relaxed", "宽松", "Instant", "瞬间", "Position", "位置", "Entity", "实体",
                "Lag", "卡顿", "Crash", "崩溃", "Kick", "踢出", "Default", "默认",
                "Smooth", "平滑", "Fast", "快速", "Slow", "慢速", "Box", "方框", "Fill", "填充",
                "Outline", "轮廓", "Glow", "发光", "Players", "玩家", "Mobs", "生物", "All", "全部",
                "Meteor", "流星", "Heart", "爱心", "Note", "音符", "Flame", "火焰", "Star", "星星",
                "Explosion", "爆炸", "Firework", "烟花", "Redstone", "红石", "Ores", "矿石",
                "Terrain", "地形", "Chests", "箱子", "Critical", "暴击", "Sharpness", "锋利",
                "Cross", "十字", "Dot", "圆点", "T Shape", "T形", "Custom", "自定义",
                "North", "北向", "Compact", "紧凑", "Balanced", "平衡", "Spread", "宽散",
                "Auto", "自动", "Name", "名称", "Creative", "创造", "Survival", "生存",
                "Adventure", "冒险", "Spectator", "旁观", "Server", "服务端", "Client", "客户端",
                "Simulate", "模拟", "Skip", "跳过", "Intercept", "拦截", "Native", "Native",
                "Apple", "Apple", "English", "English", "中文", "中文", "Dark", "深色",
                "Light", "亮色", "Panel Theme", "面板主题",
                "Shake", "摇一摇", "Open", "展开", "LEFT_TAG", "左标签",
                "RIGHT_TAG", "右标签", "FRAME", "框架", "LENGTH", "长度",
                "ALPHABET", "字母", "CATEGORY", "分类");

        ZH_CN = Collections.unmodifiableMap(values);

        Map<String, String> options = new HashMap<>();
        put(options,
                "Distance", "距离", "Teleport", "瞬移", "Chat", "聊天",
                "Player", "玩家朝向", "Movement", "移动", "Combat", "战斗");
        OPTION_ZH_CN = Collections.unmodifiableMap(options);

        Map<String, String> settings = new HashMap<>();
        put(settings,
                "Criticals.Mode", "触发模式",
                "MoveJump.Speed Multiplier", "速度加成倍率", "Gyro.Reverse", "反转开关",
                "SwingAnim.Style", "动画风格");
        SETTING_ZH_CN = Collections.unmodifiableMap(settings);
    }

    private ReferenceTranslations() {
    }

    public static String translate(String key, boolean chinese) {
        if (key == null || !chinese) return key == null ? "" : key;
        String value = ZH_CN.get(key);
        return value == null ? key : value;
    }

    public static String translateOption(String key, boolean chinese) {
        if (key == null || !chinese) return key == null ? "" : key;
        String value = OPTION_ZH_CN.get(key);
        return value == null ? translate(key, true) : value;
    }

    public static String translateSetting(String module, String setting, boolean chinese) {
        if (!chinese) return setting == null ? "" : setting;
        String value = SETTING_ZH_CN.get(module + "." + setting);
        return value == null ? translate(setting, true) : value;
    }

    public static boolean matches(String key, String query) {
        if (key == null || query == null) return false;
        String normalized = query.toLowerCase(Locale.ROOT);
        return key.toLowerCase(Locale.ROOT).contains(normalized)
                || translate(key, true).toLowerCase(Locale.ROOT).contains(normalized);
    }

    private static void put(Map<String, String> map, String... entries) {
        if (entries.length % 2 != 0) throw new IllegalArgumentException("Translation pairs required");
        for (int index = 0; index < entries.length; index += 2) {
            map.put(entries[index], entries[index + 1]);
        }
    }
}
