/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.data;

import com.tros.hack.model.BooleanSetting;
import com.tros.hack.model.CategoryModel;
import com.tros.hack.model.ColorSetting;
import com.tros.hack.model.AdvancedThemeSetting;
import com.tros.hack.model.ModeSetting;
import com.tros.hack.model.ModuleModel;
import com.tros.hack.model.MultiSelectSetting;
import com.tros.hack.model.NumberSetting;
import com.tros.hack.model.StringSetting;

import java.util.ArrayList;
import java.util.List;

public final class DemoModuleRepository {
    private DemoModuleRepository() {}

    public static List<CategoryModel> create() {
        List<CategoryModel> categories = new ArrayList<>();

        categories.add(combat());
        categories.add(movement());
        categories.add(world());
        categories.add(misc());
        categories.add(player());
        categories.add(render());

        return categories;
    }

    // ------- COMBAT (15 modules) -------

    private static CategoryModel combat() {
        CategoryModel cat = new CategoryModel("Combat");

        ModuleModel killAura = mod("Combat", "KillAura");
        killAura.add(new ModeSetting("mode", "Mode", "Single", false, false,
                "Single", "Switch", "Multi"));
        killAura.add(new NumberSetting("cps", "CPS", 0.0f, 100.0f, 70.0f, 0));
        killAura.add(new NumberSetting("range", "RANGE", 0.0f, 8.0f, 4.8f, 1));
        killAura.add(new MultiSelectSetting("target", "Target",
                new String[]{"Player", "Biology", "NPC", "Dummy"}, "Player", "Biology"));
        cat.add(killAura);

        ModuleModel autoAim = mod("Combat", "AutoFim");
        autoAim.add(new NumberSetting("range", "范围", 1.0f, 10.0f, 5.0f, 1));
        autoAim.add(new NumberSetting("speed", "速度", 0.1f, 5.0f, 1.5f, 1));
        autoAim.add(new BooleanSetting("silent", "静默", false));
        autoAim.add(new ModeSetting("target", "目标位置", "头部", false,
                "头部", "胸部", "脚部"));
        cat.add(autoAim);

        ModuleModel autoClick = mod("Combat", "AutoClick");
        autoClick.add(new NumberSetting("cps", "CPS", 1.0f, 25.0f, 14.0f, 0));
        autoClick.add(new BooleanSetting("randomize", "随机化", true));
        autoClick.add(new ModeSetting("clickType", "点击类型", "左键", false,
                "左键", "右键", "双键"));
        cat.add(autoClick);

        ModuleModel hitbox = mod("Combat", "Hitbox");
        hitbox.add(new NumberSetting("expandX", "X", 0.0f, 1.0f, 0.3f, 2));
        hitbox.add(new NumberSetting("expandY", "Y", 0.0f, 1.0f, 0.3f, 2));
        hitbox.add(new NumberSetting("expandZ", "Z", 0.0f, 1.0f, 0.3f, 2));
        hitbox.add(new BooleanSetting("players", "玩家", true));
        hitbox.add(new BooleanSetting("mobs", "生物", true));
        cat.add(hitbox);

        ModuleModel infiniteAura = mod("Combat", "InfiniteFura");
        infiniteAura.add(new NumberSetting("range", "范围", 1.0f, 16.0f, 8.0f, 1));
        infiniteAura.add(new NumberSetting("speed", "速度", 0.1f, 3.0f, 1.0f, 1));
        infiniteAura.add(new BooleanSetting("throughWalls", "穿墙", false));
        cat.add(infiniteAura);

        ModuleModel antiKnockback = mod("Combat", "AntiKnockback");
        antiKnockback.add(new NumberSetting("reduction", "减免", 0.0f, 1.0f, 1.0f, 2));
        antiKnockback.add(new BooleanSetting("horizontal", "水平", true));
        antiKnockback.add(new BooleanSetting("vertical", "垂直", true));
        cat.add(antiKnockback);

        ModuleModel hammerAura = mod("Combat", "HammerFura");
        hammerAura.add(new NumberSetting("damage", "伤害倍率", 1.0f, 5.0f, 2.0f, 1));
        hammerAura.add(new BooleanSetting("onlyOnGround", "仅地面", true));
        cat.add(hammerAura);

        ModuleModel surround = mod("Combat", "Surround");
        surround.add(new NumberSetting("blocks", "距离", 1.0f, 6.0f, 3.0f, 1));
        surround.add(new BooleanSetting("autoSwitch", "自动换向", true));
        cat.add(surround);

        ModuleModel backTrack = mod("Combat", "BackTrack");
        backTrack.add(new NumberSetting("delay", "延迟", 50, 500, 200, 0));
        backTrack.add(new BooleanSetting("snap", "瞬移", false));
        cat.add(backTrack);

        ModuleModel criticals = mod("Combat", "Criticals");
        criticals.add(new ModeSetting("mode", "模式", "跳跃", false,
                "跳跃", "地面", "数据包"));
        criticals.add(new BooleanSetting("onlyWeapon", "仅武器", true));
        cat.add(criticals);

        ModuleModel autoDistance = mod("Combat", "AutoDistance");
        autoDistance.add(new NumberSetting("distance", "距离", 1.0f, 6.0f, 3.5f, 1));
        autoDistance.add(new BooleanSetting("strafing", "横移", true));
        cat.add(autoDistance);

        ModuleModel rotateAttack = mod("Combat", "RotateAttack");
        rotateAttack.add(new NumberSetting("speed", "旋转速度", 0.5f, 10.0f, 2.0f, 1));
        rotateAttack.add(new BooleanSetting("randomDirection", "随机方向", true));
        cat.add(rotateAttack);

        ModuleModel blink = mod("Combat", "Blink");
        blink.add(new ModeSetting("mode", "模式", "Legit", true,
                "Normal", "Legit", "Teleport", "FakeLag"));
        blink.add(new NumberSetting("ticks", "Ticks", 1.0f, 20.0f, 1.5f, 1));
        cat.add(blink);

        ModuleModel lagBackTrack = mod("Combat", "LagBackTrack");
        lagBackTrack.add(new NumberSetting("latency", "回溯延迟", 50, 1000, 200, 0));
        lagBackTrack.add(new BooleanSetting("players", "仅玩家", true));
        cat.add(lagBackTrack);

        cat.add(mod("Combat", "NoHurtCam"));

        cat.setExpanded(true);
        return cat;
    }

    // ------- MOVEMENT (15 modules) -------

    private static CategoryModel movement() {
        CategoryModel cat = new CategoryModel("Movement");

        ModuleModel fly = mod("Movement", "Fly");
        fly.add(new ModeSetting("mode", "Mode", "Authority", true,
                "Authority", "Mandatory", "Smooth", "Dummy"));
        fly.add(new NumberSetting("speed", "SPEED", 0.0f, 10.0f, 0.7f, 1));
        fly.add(new MultiSelectSetting("transport", "transport",
                new String[]{"X", "Y", "Z"}));
        cat.add(fly);

        ModuleModel moveJump = mod("Movement", "MoveJump");
        moveJump.add(new NumberSetting("height", "高度", 0.1f, 3.0f, 1.0f, 1));
        moveJump.add(new NumberSetting("speed", "速度加成", 0.5f, 3.0f, 1.2f, 1));
        cat.add(moveJump);

        ModuleModel noSlow = mod("Movement", "NoSlow");
        noSlow.add(new BooleanSetting("eating", "进食", true));
        noSlow.add(new BooleanSetting("blocking", "格挡", true));
        noSlow.add(new BooleanSetting("aiming", "瞄准", true));
        noSlow.add(new BooleanSetting("cobweb", "蜘蛛网", true));
        noSlow.add(new BooleanSetting("blocks", "方块", true));
        cat.add(noSlow);

        ModuleModel jesus = mod("Movement", "Jesus");
        jesus.add(new ModeSetting("mode", "模式", "固体", false,
                "固体", "跳跃", "悬浮"));
        jesus.add(new BooleanSetting("jumpOnWater", "水上跳跃", false));
        cat.add(jesus);

        ModuleModel zoomFly = mod("Movement", "ZoomFly");
        zoomFly.add(new NumberSetting("speed", "速度", 0.1f, 8.0f, 3.0f, 1));
        zoomFly.add(new BooleanSetting("zoom", "缩放视角", true));
        cat.add(zoomFly);

        ModuleModel autoSprint = mod("Movement", "AutoSprint");
        autoSprint.add(new BooleanSetting("allDirections", "全方向", false));
        autoSprint.add(new BooleanSetting("keepSprint", "保持冲刺", true));
        cat.add(autoSprint);

        ModuleModel sprintBackpack = mod("Movement", "SprintBackpack");
        sprintBackpack.add(new NumberSetting("speed", "速度", 0.5f, 5.0f, 1.8f, 1));
        sprintBackpack.add(new BooleanSetting("autoToggle", "自动切换", true));
        cat.add(sprintBackpack);

        ModuleModel voidBounce = mod("Movement", "VoidBounce");
        voidBounce.add(new NumberSetting("bounceStrength", "回弹力度", 0.1f, 3.0f, 1.0f, 1));
        voidBounce.add(new BooleanSetting("autoDetect", "自动检测", true));
        cat.add(voidBounce);

        ModuleModel noFall = mod("Movement", "NoFall");
        noFall.add(new ModeSetting("mode", "模式", "数据包", false,
                "数据包", "地面", "反作弊"));
        noFall.add(new BooleanSetting("mlg", "自动水桶", false));
        cat.add(noFall);

        ModuleModel scaffold = mod("Movement", "Scaffold");
        scaffold.add(new NumberSetting("placeDelay", "放置延迟", 0, 200, 50, 0));
        scaffold.add(new BooleanSetting("sprint", "疾跑搭路", true));
        scaffold.add(new BooleanSetting("silent", "静默", true));
        cat.add(scaffold);

        ModuleModel crawler = mod("Movement", "Crayler");
        crawler.add(new NumberSetting("speed", "速度", 0.1f, 4.0f, 1.5f, 1));
        crawler.add(new BooleanSetting("autoToggle", "自动切换", true));
        cat.add(crawler);

        ModuleModel phase = mod("Movement", "Phase");
        phase.add(new ModeSetting("mode", "模式", "数据包", false,
                "数据包", "拉回", "瞬移"));
        phase.add(new NumberSetting("distance", "距离", 1.0f, 10.0f, 3.0f, 1));
        cat.add(phase);

        ModuleModel clickTP = mod("Movement", "ClickTF");
        clickTP.add(new BooleanSetting("throughWalls", "穿墙", false));
        cat.add(clickTP);

        ModuleModel timer = mod("Movement", "Tiner");
        timer.add(new NumberSetting("speed", "速度倍率", 0.1f, 10.0f, 1.0f, 1));
        cat.add(timer);

        cat.add(mod("Movement", "SafeWalk"));

        cat.setExpanded(true);
        return cat;
    }

    // ------- WORLD (12 modules) -------

    private static CategoryModel world() {
        CategoryModel cat = new CategoryModel("World");

        ModuleModel freebreak = mod("World", "Freebreak");
        freebreak.add(new NumberSetting("radius", "半径", 1.0f, 10.0f, 3.0f, 0));
        freebreak.add(new BooleanSetting("filter", "智能过滤", true));
        freebreak.add(new BooleanSetting("instant", "瞬间", true));
        cat.add(freebreak);

        ModuleModel worldSpeed = mod("World", "WorldSpeed");
        worldSpeed.add(new NumberSetting("speed", "速度倍率", 0.1f, 10.0f, 2.0f, 1));
        worldSpeed.add(new BooleanSetting("sync", "同步服务端", false));
        cat.add(worldSpeed);

        ModuleModel gameTime = mod("World", "GameTime");
        gameTime.add(new ModeSetting("time", "时间", "白天", false,
                "白天", "夜晚", "日落", "日出"));
        gameTime.add(new BooleanSetting("freeze", "冻结", false));
        cat.add(gameTime);

        ModuleModel chestAura = mod("World", "ChestFura");
        chestAura.add(new NumberSetting("range", "范围", 1.0f, 10.0f, 5.0f, 1));
        chestAura.add(new BooleanSetting("autoClose", "自动关闭", true));
        cat.add(chestAura);

        ModuleModel antiBot = mod("World", "AntiBot");
        antiBot.add(new ModeSetting("mode", "模式", "智能", false,
                "智能", "严格", "宽松"));
        antiBot.add(new BooleanSetting("notify", "通知", true));
        cat.add(antiBot);

        ModuleModel playerTP = mod("World", "PlayerTP");
        playerTP.add(new StringSetting("target", "目标玩家", "", 16));
        cat.add(playerTP);

        ModuleModel coordTP = mod("World", "CoordTF");
        coordTP.add(new NumberSetting("x", "X坐标", -10000, 10000, 0, 0));
        coordTP.add(new NumberSetting("y", "Y坐标", 0, 256, 64, 0));
        coordTP.add(new NumberSetting("z", "Z坐标", -10000, 10000, 0, 0));
        cat.add(coordTP);

        ModuleModel godMode = mod("World", "GodMode");
        godMode.add(new BooleanSetting("damage", "免疫伤害", true));
        godMode.add(new BooleanSetting("hunger", "免饥饿", true));
        godMode.add(new BooleanSetting("void_", "免虚空", true));
        cat.add(godMode);

        ModuleModel remoteShop = mod("World", "RemoteShop");
        remoteShop.add(new BooleanSetting("autoTrade", "自动交易", false));
        cat.add(remoteShop);

        ModuleModel suicideAura = mod("World", "SuicideFura");
        suicideAura.add(new NumberSetting("range", "范围", 1.0f, 10.0f, 5.0f, 1));
        suicideAura.add(new BooleanSetting("self", "自毁模式", true));
        cat.add(suicideAura);

        ModuleModel crashServer = mod("World", "CrashServer");
        crashServer.add(new ModeSetting("method", "方式", "数据包", false,
                "数据包", "位置", "实体", "聊天"));
        crashServer.add(new NumberSetting("power", "强度", 0.1f, 5.0f, 1.0f, 1));
        cat.add(crashServer);

        ModuleModel particleCrash = mod("World", "ParticleCrash");
        particleCrash.add(new NumberSetting("amount", "数量", 100, 10000, 1000, 0));
        particleCrash.add(new ModeSetting("particle", "粒子效果", "爆炸", false,
                "爆炸", "火焰", "烟花", "红石"));
        cat.add(particleCrash);

        cat.setExpanded(true);
        return cat;
    }

    // ------- MISC (11 modules) -------

    private static CategoryModel misc() {
        CategoryModel cat = new CategoryModel("Misc");

        ModuleModel antiKick = mod("Misc", "AntiKick");
        antiKick.add(new BooleanSetting("timeout", "超时保护", true));
        antiKick.add(new BooleanSetting("packet", "数据包保护", true));
        cat.add(antiKick);

        ModuleModel bypassAntiCheat = mod("Misc", "BypassAntiCheat");
        bypassAntiCheat.add(new ModeSetting("target", "目标", "服务端", false,
                "服务端", "客户端"));
        bypassAntiCheat.add(new BooleanSetting("autoDetect", "自动识别", true));
        cat.add(bypassAntiCheat);

        ModuleModel login4399 = mod("Misc", "Login4399");
        login4399.add(new StringSetting("account", "账号", "", 32));
        login4399.add(new StringSetting("password", "密码", "", 32));
        cat.add(login4399);

        ModuleModel cookieLogin = mod("Misc", "CookieLogin");
        cookieLogin.add(new StringSetting("cookie", "Cookie值", "", 256));
        cookieLogin.add(new BooleanSetting("autoLogin", "自动登陆", false));
        cat.add(cookieLogin);

        ModuleModel coordDisplay = mod("Misc", "CoordDisplay");
        coordDisplay.add(new BooleanSetting("biome", "生物群系", true));
        cat.add(coordDisplay);

        ModuleModel nameProtect = mod("Misc", "NameProtect");
        nameProtect.add(new BooleanSetting("friends", "好友可见", false));
        cat.add(nameProtect);

        ModuleModel antiFIK = mod("Misc", "AntiFIK");
        antiFIK.add(new BooleanSetting("enabled", "启用", true));
        antiFIK.add(new ModeSetting("mode", "模式", "安全", false,
                "安全", "严格", "自定义"));
        cat.add(antiFIK);

        ModuleModel packetDelay = mod("Misc", "PacketDelay");
        packetDelay.add(new NumberSetting("delay", "延迟ms", 0, 2000, 200, 0));
        packetDelay.add(new BooleanSetting("random", "随机化", true));
        cat.add(packetDelay);

        ModuleModel language = mod("Misc", "Language");
        language.add(new ModeSetting("lang", "语言", "中文", true,
                "中文", "English", "日本語", "한국어",
                "français", "español"));
        cat.add(language);

        ModuleModel theme = mod("Misc", "Theme");
        theme.add(new ModeSetting("preset", "预设主题", "默认", true,
                "默认", "海洋", "日落", "森林", "黑白", "星空"));
        theme.add(new AdvancedThemeSetting());
        cat.add(theme);

        ModuleModel watermark = mod("Misc", "Watermark");
        watermark.add(new StringSetting("text", "文字", "Solar", 32));
        watermark.add(new NumberSetting("fontSize", "字体大小", 10, 40, 25, 0));
        watermark.add(new NumberSetting("opacity", "不透明度", 0.0f, 1.0f, 0.5f, 2));
        watermark.add(new ColorSetting("color", "颜色", 0xFFD0BCFF));
        cat.add(watermark);

        cat.setExpanded(true);
        return cat;
    }

    // ------- PLAYER (11 modules) -------

    private static CategoryModel player() {
        CategoryModel cat = new CategoryModel("Player");
        cat.setExpanded(true);

        ModuleModel commandBlock = mod("Player", "CommandBlock");
        commandBlock.add(new StringSetting("command", "指令", "/help", 256));
        commandBlock.add(new BooleanSetting("autoExec", "自动执行", false));
        cat.add(commandBlock);

        ModuleModel autoRespawn = mod("Player", "AutoRespawn");
        autoRespawn.add(new NumberSetting("delay", "复活延迟", 0, 5000, 500, 0));
        autoRespawn.add(new BooleanSetting("instant", "立即", true));
        cat.add(autoRespawn);

        ModuleModel gameMode = mod("Player", "GameMode");
        gameMode.add(new ModeSetting("mode", "模式", "创造", false,
                "创造", "生存", "冒险", "旁观"));
        cat.add(gameMode);

        ModuleModel freeCam = mod("Player", "FreeCam");
        freeCam.add(new NumberSetting("speed", "飞行速度", 0.1f, 10.0f, 2.0f, 1));
        freeCam.add(new BooleanSetting("clip", "穿墙", true));
        cat.add(freeCam);

        ModuleModel autoBlock = mod("Player", "AutoBlock");
        autoBlock.add(new NumberSetting("threshold", "触发阈值", 0.0f, 10.0f, 3.0f, 1));
        autoBlock.add(new BooleanSetting("autoUnequip", "自动取消", true));
        cat.add(autoBlock);

        ModuleModel autoTool = mod("Player", "AutoTool");
        autoTool.add(new BooleanSetting("pickaxe", "镐子", true));
        autoTool.add(new BooleanSetting("axe", "斧头", true));
        autoTool.add(new BooleanSetting("shovel", "铲子", true));
        autoTool.add(new BooleanSetting("sword", "剑", true));
        cat.add(autoTool);

        ModuleModel autoTotem = mod("Player", "AutoTotem");
        autoTotem.add(new NumberSetting("health", "血量阈值", 0.0f, 20.0f, 4.0f, 1));
        cat.add(autoTotem);

        ModuleModel autoArmor = mod("Player", "AutoArmor");
        autoArmor.add(new BooleanSetting("totem", "Silent", true));
        cat.add(autoArmor);

        ModuleModel autoMine = mod("Player", "AutoMine");
        autoMine.add(new NumberSetting("speed", "挖掘速度", 0.1f, 5.0f, 1.0f, 1));
        autoMine.add(new BooleanSetting("silent", "静默", true));
        cat.add(autoMine);

        ModuleModel fastBreak = mod("Player", "FastBreak");
        fastBreak.add(new NumberSetting("speed", "速度倍率", 1.0f, 5.0f, 1.5f, 1));
        cat.add(fastBreak);

        ModuleModel armorHud = mod("Player", "ArmorHud");
        armorHud.add(new BooleanSetting("helmet", "头盔", true));
        armorHud.add(new BooleanSetting("chestplate", "胸甲", true));
        armorHud.add(new BooleanSetting("leggings", "护腿", true));
        armorHud.add(new BooleanSetting("boots", "靴子", true));
        armorHud.add(new BooleanSetting("mainhand", "主手", true));
        armorHud.add(new BooleanSetting("offhand", "副手", true));
        cat.add(armorHud);

        return cat;
    }

    // ------- RENDER (15 modules) -------

    private static CategoryModel render() {
        CategoryModel cat = new CategoryModel("Render");
        cat.setExpanded(true);

        ModuleModel potionEffects = mod("Render", "PotionEffects");
        potionEffects.add(new BooleanSetting("timer", "计时器", true));
        potionEffects.add(new StringSetting("label", "标签", "夜视", 18));
        cat.add(potionEffects);

        ModuleModel motionCam = mod("Render", "MotionCam");
        motionCam.add(new NumberSetting("intensity", "强度", 0.0f, 3.0f, 1.0f, 1));
        motionCam.add(new BooleanSetting("bobbing", "摆动", true));
        cat.add(motionCam);

        ModuleModel swingAnim = mod("Render", "SwingFirm");
        swingAnim.add(new ModeSetting("style", "风格", "默认", false,
                "默认", "平滑", "快速", "慢速"));
        swingAnim.add(new NumberSetting("speed", "速度", 0.1f, 3.0f, 1.0f, 1));
        cat.add(swingAnim);

        ModuleModel gyro = mod("Render", "Gyro");
        gyro.add(new NumberSetting("speed", "转速", 0.1f, 10.0f, 2.0f, 1));
        gyro.add(new BooleanSetting("invert", "反转", false));
        cat.add(gyro);

        ModuleModel playerPanel = mod("Render", "PlayerPanel");
        playerPanel.add(new BooleanSetting("health", "血量", true));
        playerPanel.add(new BooleanSetting("armor", "装备", true));
        playerPanel.add(new BooleanSetting("effects", "效果", true));
        cat.add(playerPanel);

        ModuleModel esp = mod("Render", "ESP");
        esp.add(new ModeSetting("mode", "模式", "方框", false,
                "方框", "填充", "轮廓", "发光"));
        esp.add(new BooleanSetting("players", "玩家", true));
        esp.add(new BooleanSetting("mobs", "生物", false));
        esp.add(new ColorSetting("color", "颜色", 0xFFFF6464));
        cat.add(esp);

        ModuleModel tracers = mod("Render", "Tracers");
        tracers.add(new NumberSetting("width", "线宽", 0.5f, 5.0f, 1.5f, 1));
        tracers.add(new ColorSetting("color", "颜色", 0xFF64C8FF));
        tracers.add(new BooleanSetting("players", "玩家", true));
        cat.add(tracers);

        ModuleModel halo = mod("Render", "Halo");
        halo.add(new NumberSetting("radius", "半径", 0.5f, 5.0f, 1.5f, 1));
        halo.add(new ColorSetting("color", "颜色", 0xFFFFC864));
        cat.add(halo);

        ModuleModel trajectory = mod("Render", "Trajectory");
        trajectory.add(new NumberSetting("width", "线宽", 0.5f, 5.0f, 2.0f, 1));
        trajectory.add(new ColorSetting("color", "颜色", 0xFF64FF64));
        trajectory.add(new BooleanSetting("landing", "落点标记", true));
        cat.add(trajectory);

        ModuleModel particleFX = mod("Render", "ParticleFX");
        particleFX.add(new ModeSetting("preset", "预设", "流星", false,
                "流星", "爱心", "音符", "火焰", "星星"));
        particleFX.add(new NumberSetting("amount", "数量", 1, 500, 50, 0));
        cat.add(particleFX);

        ModuleModel trails = mod("Render", "Trails");
        trails.add(new NumberSetting("length", "长度", 5, 60, 20, 0));
        trails.add(new ColorSetting("color", "颜色", 0xFFB496FF));
        trails.add(new NumberSetting("duration", "持续时间", 0.1f, 5.0f, 1.0f, 1));
        cat.add(trails);

        ModuleModel projectile2D = mod("Render", "Projectile2D");
        projectile2D.add(new NumberSetting("lineWidth", "线宽", 0.5f, 4.0f, 1.0f, 1));
        cat.add(projectile2D);

        ModuleModel zoom = mod("Render", "Zoom");
        zoom.add(new NumberSetting("zoomLevel", "缩放倍率", 1.0f, 30.0f, 4.0f, 1));
        zoom.add(new BooleanSetting("smooth", "平滑", true));
        cat.add(zoom);

        ModuleModel xray = mod("Render", "X-ray");
        xray.add(new NumberSetting("blocks", "方块数量", 1.0f, 64.0f, 4.0f, 0));
        xray.add(new BooleanSetting("ores", "矿石", true));
        xray.add(new BooleanSetting("ground", "地形基础方块", true));
        xray.add(new BooleanSetting("chest", "箱子", true));
        cat.add(xray);

        ModuleModel hitColor = mod("Render", "HitColor");
        hitColor.add(new ColorSetting("color", "颜色", 0xFFFF5050));
        hitColor.add(new NumberSetting("duration", "持续时间", 0.1f, 1.0f, 0.3f, 1));
        cat.add(hitColor);

        return cat;
    }

    // ------- Helpers -------

    private static ModuleModel mod(String category, String name) {
        return new ModuleModel(category, name);
    }

    private static ModuleModel find(CategoryModel category, String name) {
        for (ModuleModel module : category.getModules()) {
            if (name.equals(module.getName())) return module;
        }
        throw new IllegalArgumentException("Unknown module " + name);
    }
}
