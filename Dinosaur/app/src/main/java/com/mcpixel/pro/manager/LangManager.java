package com.mcpixel.pro.manager;

import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Language manager — stores the current language preference and provides
 * translations for supported UI strings.
 *
 * <p>Module feature headers are intentionally NOT translated per the design
 * spec — only setting labels and general UI text are translated.
 */
public final class LangManager {

    private static final LangManager INSTANCE = new LangManager();

    public static final List<String> LANGUAGES = Arrays.asList("中文", "English", "日本語", "한국어");

    private int currentLangIndex = 0; // default: 中文
    private final List<Runnable> listeners = new ArrayList<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // ---- translation map (key → {zh, en, ja, ko}) ----
    private final Map<String, String[]> translations = new HashMap<>();

    private LangManager() {
        // Setting labels
        add("反机器人", "AntiBot", "アンチボット", "안티봇");
        add("刷屏器", "Spammer", "スパマー", "스패머");
        add("音乐播放器", "MusicPlayer", "ミュージック", "뮤직플레이어");
        add("禁用器", "Disabler", "ディセーブラー", "디세이블러");
        add("反作弊禁用", "AntiCheat", "アンチチート", "안티치트");
        add("数据包延迟", "PacketDelay", "パケット遅延", "패킷지연");
        add("防挂机", "AntiAFK", "アンチAFK", "안티AFK");
        add("语言", "Language", "言語", "언어");
        // Combat module features
        add("杀戮光环", "KillAura", "キルオーラ", "킬오라");
        add("无限光环", "InfiniteAura", "無限オーラ", "무한오라");
        add("准星自瞄", "TriggerBot", "トリガーボット", "트리거봇");
        add("自动连点", "AutoClicker", "自動連打", "오토클리커");
        add("静默瞄准", "SilentAim", "サイレントエイム", "사일런트에임");
        add("暴击辅助", "Criticals", "クリティカル", "크리티컬");
        add("攻击距离", "Reach", "リーチ", "리치");
        add("碰撞箱扩大", "HitBox", "ヒットボックス", "히트박스");
        add("击退修改", "Velocity", "ベロシティ", "벨로시티");
        add("防击退", "AntiKnockback", "ノックバック無効", "안티넉백");
        add("自动攻击", "AutoAttack", "自動攻撃", "자동공격");
        add("目标环绕", "TargetStrafe", "ターゲット周回", "타겟선회");
        // World module features
        add("范围破坏", "Nuker", "ヌーカー", "누커");
        add("自动挖矿", "AutoMine", "自動採掘", "자동채굴");
        add("自动工具", "AutoTool", "自動ツール", "자동도구");
        add("工具选择", "Tool Select", "ツール選択", "도구선택");
        add("最佳工具", "Best Tool", "最適ツール", "최적도구");
        add("剑", "Sword", "剣", "검");
        add("镐", "Pickaxe", "ツルハシ", "곡괭이");
        add("斧", "Axe", "斧", "도끼");
        add("铲", "Shovel", "シャベル", "삽");
        add("切换速度", "Switch Spd", "切替速度", "전환속도");
        add("自动切换回", "Switch Back", "自動切戻し", "자동복귀");
        add("搭路", "Scaffold", "スキャフォルド", "스캐폴드");
        add("快速放置", "FastPlace", "高速設置", "빠른설치");
        add("箱子光环", "ChestAura", "チェストオーラ", "상자오라");
        add("上帝模式", "GodMode", "ゴッドモード", "갓모드");
        add("自动重生", "AutoRespawn", "自動リスポーン", "자동리스폰");
        add("自动金苹果", "AutoGapple", "自動金リンゴ", "자동황금사과");
        add("自动穿甲", "AutoArmor", "自動防具", "자동방어구");
        add("无减速", "NoSlow", "減速無効", "노슬로우");
        add("无视蜘蛛网", "NoWeb", "クモの巣無効", "거미줄무시");
        add("防虚空", "AntiVoid", "アンチボイド", "안티보이드");
        add("背包整理", "InventoryCleaner", "インベントリ整理", "인벤정리");
        // Motion module features
        add("速度", "Speed", "速度", "속도");
        add("飞行", "Fly", "飛行", "플라이");
        add("连跳", "BunnyHop", "バニーホップ", "버니합");
        add("自动疾跑", "Sprint", "自動ダッシュ", "자동질주");
        add("高跳", "HighJump", "ハイジャンプ", "하이점프");
        add("蜘蛛爬墙", "Spider", "スパイダー", "스파이더");
        add("水上行走", "Jesus", "ジーザス", "지저스");
        add("无摔伤", "NoFall", "落下ダメージ無効", "낙하뎀무시");
        add("快速上梯", "FastLadder", "高速梯子", "빠른사다리");
        add("冰上滑行", "IceSpeed", "氷上加速", "얼음가속");
        add("鞘翅加速", "ElytraBoost", "エリトラ加速", "겉날개부스트");
        add("台阶边缘", "Step", "ステップ", "스텝");
        // Render module features
        add("透视", "ESP", "ESP", "ESP");
        add("箱子透视", "ChestESP", "チェストESP", "상자ESP");
        add("追踪线", "Tracers", "トレーサー", "트레이서");
        add("物品显示", "ItemESP", "アイテムESP", "아이템ESP");
        add("名称标签", "NameTags", "ネームタグ", "이름표");
        add("HUD", "HUD", "HUD", "HUD");
        add("全亮", "FullBright", "フルブライト", "풀브라이트");
        add("无天气", "NoWeather", "天候無効", "날씨제거");
        add("防混淆", "AntiDebuff", "アンチデバフ", "안티디버프");
        add("命中粒子", "HitParticles", "命中パーティクル", "타격파티클");
        add("爆炸粒子", "ExplosionParticles", "爆発パーティクル", "폭발파티클");
        // Common setting labels
        add("延迟", "Delay", "遅延", "지연");
        add("随机化消息顺序", "Random Order", "メッセージ順序", "메시지 순서");
        add("反作弊系统", "AntiCheat Sys", "アンチチート", "안티치트");
        add("绕过范围", "Bypass Scope", "バイパス範囲", "우회 범위");
        add("全部", "All", "全部", "전체");
        // Misc UI
        add("Misc", "Misc", "その他", "기타");
        add("模式", "Mode", "モード", "모드");
        add("范围", "Range", "範囲", "범위");
        add("速度", "Speed", "速度", "속도");
        add("目标", "Target", "ターゲット", "타겟");
        add("按键绑定", "Key Bind", "キー", "키");
        add("触发模式", "Mode", "モード", "모드");
        add("跳跃时", "On Jump", "ジャンプ時", "점프시");
        add("下落时", "On Fall", "落下時", "낙하시");
        add("距离", "Distance", "距離", "거리");
        add("扩大", "Expand", "拡大", "확대");
        add("水平", "Horizontal", "水平", "수평");
        add("垂直", "Vertical", "垂直", "수직");
        add("水平抵抗", "H Resist", "水平抵抗", "수평저항");
        add("垂直抵抗", "V Resist", "垂直抵抗", "수직저항");
        add("攻击间隔", "Interval", "攻撃間隔", "공격간격");
        add("血量阈值", "HP Thresh", "HP閾値", "체력임계값");
        add("环绕速度", "Circle Spd", "周回速度", "선회속도");
        add("切换按键", "Switch Key", "切替キー", "전환키");
        add("延迟时间", "Delay Time", "遅延時間", "지연시간");
        add("半径", "Radius", "半径", "반경");
        add("破坏速度", "Break Spd", "破壊速度", "파괴속도");
        add("目标方块", "Target Block", "対象ブロック", "대상블록");
        add("全部方块", "All Blocks", "全ブロック", "전체블록");
        add("仅矿物", "Ores Only", "鉱石のみ", "광물만");
        add("挖掘范围", "Mine Range", "採掘範囲", "채굴범위");
        add("全部矿物", "All Ores", "全鉱石", "전체광물");
        add("稀有矿物", "Rare Ores", "希少鉱石", "희귀광물");
        add("放置延迟", "Place Delay", "設置遅延", "설치지연");
        add("扩展方向", "Direction", "拡張方向", "확장방향");
        add("前方", "Forward", "前方", "전방");
        add("四周", "Around", "周囲", "주변");
        add("悬空自动搭路", "Auto Bridge", "自動橋", "자동다리");
        add("放置间隔", "Place Intv", "設置間隔", "설치간격");
        add("交互范围", "Interact Rng", "インタラクト範囲", "상호작용범위");
        add("交互速度", "Interact Spd", "インタラクト速度", "상호작용속도");
        add("重生延迟", "Respawn Dly", "リスポーン遅延", "리스폰지연");
        add("血量", "HP", "HP", "체력");
        add("装备优先级", "Armor Prio", "装備優先度", "장비우선순위");
        add("品质", "Quality", "品質", "품질");
        add("防御力", "Defense", "防御力", "방어력");
        add("替换损坏装备", "Replace Broken", "破損装備交換", "손상장비교체");
        add("触发高度", "Trig Height", "トリガー高さ", "트리거높이");
        add("绑定按键", "Bind Key", "バインドキー", "바인드키");
        add("自动丢弃垃圾", "Auto Drop", "自動破棄", "자동폐기");
        add("目标选择", "Target", "ターゲット", "타겟");
        add("目标类型", "Target Type", "対象タイプ", "대상유형");
        add("攻击模式", "Attack Mode", "攻撃モード", "공격모드");
        add("单目标", "Single", "単体", "단일");
        add("多目标", "Multi", "複数", "다중");
        add("旋转速度", "Rot Speed", "回転速度", "회전속도");
        add("穿透方块", "Thru Walls", "壁透過", "벽관통");
        add("最大攻击距离", "Max Atk Dist", "最大攻撃距離", "최대공격거리");
        add("触发延迟", "Trig Delay", "トリガー遅延", "트리거지연");
        add("瞄准速度", "Aim Speed", "照準速度", "조준속도");
        add("最大转向角度", "Max Angle", "最大回転角", "최대회전각도");
        add("同步方式", "Sync Mode", "同期方式", "동기방식");
        add("全部目标", "All Targets", "全対象", "전체대상");
        add("玩家", "Players", "プレイヤー", "플레이어");
        add("实体", "Entities", "エンティティ", "엔티티");
        add("生物", "Mobs", "Mob", "몹");
        add("平滑度", "Smoothness", "平滑度", "부드러움");
        add("FOV范围", "FOV Range", "FOV範囲", "FOV범위");
        add("水平速度", "H Speed", "水平速度", "수평속도");
        add("垂直速度", "V Speed", "垂直速度", "수직속도");
        add("目标优先级", "Priority", "優先順位", "우선순위");
        add("角度", "Angle", "角度", "각도");
        add("客户端", "Client", "クライアント", "클라이언트");
        add("服务器", "Server", "サーバー", "서버");
        // Motion labels
        add("空中跳跃", "AirJump", "エアジャンプ", "에어점프");
        add("兔子跳", "BunnyHop", "バニーホップ", "버니합");
        add("加速", "Speed", "加速", "가속");
        add("强制疾跑", "Sprint", "ダッシュ", "질주");
        add("快速停止", "FastStop", "急停止", "빠른정지");
        add("蜘蛛爬墙", "Spider", "スパイダー", "스파이더");
        add("无摔落伤害", "NoFall", "落下無効", "낙하무효");
        add("安全行走", "SafeWalk", "安全歩行", "안전보행");
        add("穿墙", "Phase", "フェーズ", "페이즈");
        add("点击传送", "ClickTP", "クリックTP", "클릭TP");
        add("普通", "Normal", "通常", "일반");
        add("创造", "Creative", "クリエイティブ", "크리");
        add("悬停", "Hover", "ホバー", "호버");
        add("跳跃速度", "Jump Spd", "ジャンプ速度", "점프속도");
        add("跳跃高度", "Jump H", "ジャンプ高さ", "점프높이");
        add("自动跳跃", "Auto Jump", "自動ジャンプ", "자동점프");
        add("爬墙速度", "Climb Spd", "壁登り速度", "벽타기속도");
        add("完全免疫", "Full Immune", "完全免疫", "완전면역");
        add("部分减免", "Partial", "部分軽減", "부분경감");
        add("减免比例", "Reduce %", "軽減率", "경감률");
        add("边缘检测距离", "Edge Dist", "エッジ距離", "엣지거리");
        add("穿墙速度", "Phase Spd", "フェーズ速度", "페이즈속도");
        // Render labels
        add("透视", "ESP/Xray", "X線", "엑스레이");
        add("轨迹线", "Tracer", "トレーサー", "트레이서");
        add("名字标签", "NameTags", "ネームタグ", "이름표");
        add("路径点", "Waypoints", "ウェイポイント", "웨이포인트");
        add("伽马值", "Gamma", "ガンマ", "감마");
        add("无受伤抖动", "NoHurtCam", "ノーハート", "노허트캠");
        add("线框", "Wireframe", "ワイヤー", "와이어프레임");
        add("伤害粒子", "DmgParticle", "ダメージ粒子", "데미지파티클");
        add("跳跃圈", "JumpCircle", "ジャンプ円", "점프서클");
        add("挥动动画", "SwingAnim", "スイング", "스윙애니메이션");
        add("HUD显示", "HUD", "HUD表示", "HUD표시");
        add("显示方块", "Show Blocks", "表示ブロック", "블록표시");
        add("透视亮度", "Brightness", "透過輝度", "투과밝기");
        add("线条颜色", "Line Color", "線色", "선색상");
        add("线条宽度", "Line Width", "線幅", "선굵기");
        add("显示目标", "Show Target", "表示対象", "표시대상");
        add("显示内容", "Content", "表示内容", "표시내용");
        add("字体大小", "Font Size", "フォントサイズ", "글자크기");
        add("颜色", "Color", "色", "색상");
        add("线框颜色", "WF Color", "ワイヤ色", "와이어색상");
        add("透明度", "Opacity", "透明度", "투명도");
        add("粒子颜色", "Particle Clr", "粒子色", "파티클색상");
        add("持续时间", "Duration", "持続時間", "지속시간");
        add("圆圈颜色", "Circle Clr", "円色", "원색상");
        add("挥动模式", "Swing Mode", "スイングモード", "스윙모드");
        add("名称", "Name", "名前", "이름");
        add("名称+距离", "Name+Dist", "名前+距離", "이름+거리");
        add("1.7风格", "1.7 Style", "1.7スタイル", "1.7스타일");
        add("1.8风格", "1.8 Style", "1.8スタイル", "1.8스타일");
        // Search UI
        add("搜索模块", "Search modules", "モジュール検索", "모듈 검색");
        add("搜索结果", "Results", "検索結果", "검색 결과");
        add("未找到匹配模块", "No matching module", "一致するモジュールがありません", "일치하는 모듈 없음");
    }

    private void add(String zh, String en, String ja, String ko) {
        translations.put(zh, new String[]{zh, en, ja, ko});
    }

    public static LangManager getInstance() { return INSTANCE; }

    public String getCurrentLangName() { return LANGUAGES.get(currentLangIndex); }

    public void setLanguage(int index) {
        if (index < 0 || index >= LANGUAGES.size()) return;
        if (index == currentLangIndex) return;
        currentLangIndex = index;
        notifyListeners();
    }

    public static String tr(String chineseText) {
        LangManager mgr = getInstance();
        String[] entry = mgr.translations.get(chineseText);
        if (entry != null && mgr.currentLangIndex < entry.length) {
            return entry[mgr.currentLangIndex];
        }
        return chineseText; // fallback: return original
    }

    /**
     * 返回某个 key 的全部语言名称（中文原文 + 英 / 日 / 韩），
     * 供全局搜索跨语言匹配与模块行定位使用。
     */
    public static List<String> namesOf(String chineseText) {
        if (chineseText == null || chineseText.isEmpty()) {
            return Collections.emptyList();
        }
        String[] entry = getInstance().translations.get(chineseText);
        if (entry == null) {
            return Collections.singletonList(chineseText);
        }
        List<String> names = new ArrayList<>(entry.length + 1);
        names.add(chineseText);
        for (String name : entry) {
            if (name != null && !name.isEmpty() && !names.contains(name)) {
                names.add(name);
            }
        }
        return names;
    }

    public void addLanguageChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    private void notifyListeners() {
        for (Runnable r : listeners) {
            mainHandler.post(r);
        }
    }
}
