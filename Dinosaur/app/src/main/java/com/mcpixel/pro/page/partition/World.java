package com.mcpixel.pro.page.partition;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.mcpixel.pro.manager.FeatureDisplay;
import com.mcpixel.pro.manager.FeatureToggle;
import com.mcpixel.pro.manager.LangManager;
import com.mcpixel.pro.library.TView;
import com.mcpixel.pro.library.Ttext;
import com.mcpixel.pro.library.local;
import com.mcpixel.pro.model.BoolSetting;
import com.mcpixel.pro.model.ModeSetting;
import com.mcpixel.pro.model.SliderSetting;
import com.mcpixel.pro.page.Picture;
import com.mcpixel.pro.page.search.ModulePage;
import com.mcpixel.pro.page.search.ModuleSearch;
import com.mcpixel.pro.ui.clickgui.component.BoolSettingView;
import com.mcpixel.pro.ui.clickgui.component.ModeSettingView;
import com.mcpixel.pro.ui.clickgui.component.SettingSliderView;
import com.mcpixel.pro.vapelibrary.NewButton;

import java.util.Arrays;

public class World implements ModulePage {
    private boolean cb=false;
    private TView on;
    private TView w;
    private TView w1;
    private TView header;
    private ImageView icon3, icon4;
    public World(Context context, View view){
        icon4 = Picture.f(context);
        icon3 = Picture.t(context);

        w=new TView(context).WH(local.dip2px(160),-2).setBgD("#00000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(view);
        w1 = new TView(context).WH(local.dip2px(150),-2).setBgD("#000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(w);
        w1.setElevation(10);
        final TView w2=new TView(context).WH(local.dip2px(150),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(w1);
        w2.addView(Picture.world(context));
        new Ttext(context).Text("World").gravity("CC").Color("#ffffff").Size(13).children(w2);
        new TView(context).WH(local.dip2px(75),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(w2);
        w2.addView(icon4);
        header = w2;
        header.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!cb) expand(); else collapse();
            }
        });
        // 注册模块目录，供顶部搜索框跨语言检索
        ModuleSearch.register("World", 2, "范围破坏", "自动工具", "搭路", "快速放置", "箱子光环", "上帝模式", "自动重生", "自动金苹果", "自动穿甲", "无减速", "无视蜘蛛网", "防虚空", "背包整理");

        LangManager.getInstance().addLanguageChangeListener(new Runnable() {
            @Override
            public void run() {
                if (cb && on != null && on.getParent() != null) {
                    ViewGroup parent = (ViewGroup) on.getParent();
                    parent.removeView(on);
                    parent.addView(on());
                }
            }
        });
    }
    private final SliderSetting nkRadiusSetting=new SliderSetting("nukerRadius",LangManager.tr("半径"),3,0,10,1);
    private final SliderSetting nkSpeedSetting=new SliderSetting("nukerSpeed",LangManager.tr("破坏速度"),5,1,10,1);
    private final ModeSetting nkFilterSetting=new ModeSetting("nukerFilter",LangManager.tr("目标方块"),LangManager.tr("全部方块"),Arrays.asList(LangManager.tr("全部方块"),LangManager.tr("仅矿物")));
    private final FeatureDisplay nkDisplay=new FeatureDisplay("Nuker", nkRadiusSetting, nkSpeedSetting, nkFilterSetting);
    private final SliderSetting scDelaySetting=new SliderSetting("scaffoldDelay",LangManager.tr("放置延迟"),100,0,500,1);
    private final ModeSetting scDirectionSetting=new ModeSetting("scaffoldDirection",LangManager.tr("扩展方向"),LangManager.tr("前方"),Arrays.asList(LangManager.tr("前方"),LangManager.tr("四周")));
    private final BoolSetting scAutoBridgeSetting=new BoolSetting("scaffoldAutoBridge",LangManager.tr("悬空自动搭路"),false);
    private final FeatureDisplay scDisplay=new FeatureDisplay("Scaffold", scDelaySetting, scDirectionSetting, scAutoBridgeSetting);
    private final SliderSetting fpIntervalSetting=new SliderSetting("fastPlaceInterval",LangManager.tr("放置间隔"),100,0,500,1);
    private final FeatureDisplay fpDisplay=new FeatureDisplay("FastPlace", fpIntervalSetting);
    private final SliderSetting caRangeSetting=new SliderSetting("chestAuraRange",LangManager.tr("交互范围"),3,1,6,1);
    private final SliderSetting caSpeedSetting=new SliderSetting("chestAuraSpeed",LangManager.tr("交互速度"),5,1,10,1);
    private final FeatureDisplay caDisplay=new FeatureDisplay("ChestAura", caRangeSetting, caSpeedSetting);
    private final ModeSetting atToolSetting=new ModeSetting("autoToolSelect",LangManager.tr("工具选择"),LangManager.tr("最佳工具"),Arrays.asList(LangManager.tr("最佳工具"),LangManager.tr("剑"),LangManager.tr("镐"),LangManager.tr("斧"),LangManager.tr("铲")));
    private final SliderSetting atSpeedSetting=new SliderSetting("autoToolSpeed",LangManager.tr("切换速度"),5,1,10,1);
    private final BoolSetting atSwitchBackSetting=new BoolSetting("autoToolSwitchBack",LangManager.tr("自动切换回"),false);
    private final FeatureDisplay atDisplay=new FeatureDisplay("AutoTool", atToolSetting, atSpeedSetting, atSwitchBackSetting);
    private final SliderSetting arDelaySetting=new SliderSetting("autoRespawnDelay",LangManager.tr("重生延迟"),1.0f,0.0f,5.0f,0.1f);
    private final FeatureDisplay arDisplay=new FeatureDisplay("AutoRespawn", arDelaySetting);
    private final SliderSetting agSetting=new SliderSetting("gappleHealth",LangManager.tr("血量"),3,0,20,1);
    private final FeatureDisplay agDisplay=new FeatureDisplay("AutoGapple", agSetting);
    private final ModeSetting armPrioritySetting=new ModeSetting("autoArmorPriority",LangManager.tr("装备优先级"),LangManager.tr("品质"),Arrays.asList(LangManager.tr("品质"),LangManager.tr("防御力")));
    private final BoolSetting armReplaceSetting=new BoolSetting("autoArmorReplace",LangManager.tr("替换损坏装备"),false);
    private final FeatureDisplay armDisplay=new FeatureDisplay("AutoArmor", armPrioritySetting, armReplaceSetting);
    private final SliderSetting avHeightSetting=new SliderSetting("antiVoidHeight",LangManager.tr("触发高度"),10,5,50,1);
    private final FeatureDisplay avDisplay=new FeatureDisplay("AntiVoid", avHeightSetting);
    private final SliderSetting icKeySetting=new SliderSetting("inventoryCleanerKey",LangManager.tr("绑定按键"),0,0,255,1);
    private final BoolSetting icDropSetting=new BoolSetting("inventoryCleanerDropTrash",LangManager.tr("自动丢弃垃圾"),false);
    private final FeatureDisplay icDisplay=new FeatureDisplay("InventoryCleaner", icKeySetting, icDropSetting);
    private final FeatureToggle nukerToggle = new FeatureToggle("Nuker", nkDisplay);
    private final FeatureToggle autoToolToggle = new FeatureToggle("AutoTool", atDisplay);
    private final FeatureToggle scaffoldToggle = new FeatureToggle("Scaffold", scDisplay);
    private final FeatureToggle fastPlaceToggle = new FeatureToggle("FastPlace", fpDisplay);
    private final FeatureToggle chestAuraToggle = new FeatureToggle("ChestAura", caDisplay);
    private final FeatureToggle godModeToggle = new FeatureToggle("GodMode", null);
    private final FeatureToggle autoRespawnToggle = new FeatureToggle("AutoRespawn", arDisplay);
    private final FeatureToggle autoGappleToggle = new FeatureToggle("AutoGapple", agDisplay);
    private final FeatureToggle autoArmorToggle = new FeatureToggle("AutoArmor", armDisplay);
    private final FeatureToggle noSlowToggle = new FeatureToggle("NoSlow", null);
    private final FeatureToggle noWebToggle = new FeatureToggle("NoWeb", null);
    private final FeatureToggle antiVoidToggle = new FeatureToggle("AntiVoid", avDisplay);
    private final FeatureToggle inventoryCleanerToggle = new FeatureToggle("InventoryCleaner", icDisplay);

    private TView on() {
        on = new TView(w.getContext()).WH(local.dip2px(150), -2).setBgD("#00000000", local.dip2px(2), "TB", 0).ori(1).gravity("CT");

        // 范围破坏 Nuker
        TView nk=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(101)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        nk.addView(new SettingSliderView(w.getContext(), nkRadiusSetting));
        nk.addView(new SettingSliderView(w.getContext(), nkSpeedSetting));
        nk.addView(new ModeSettingView(w.getContext(), nkFilterSetting));
        new NewButton(w.getContext(), LangManager.tr("范围破坏"), on, nukerToggle.isEnabled(), nukerToggle, nk, 0);

        // 自动工具 AutoTool
        TView at=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(92)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        at.addView(new ModeSettingView(w.getContext(), atToolSetting));
        at.addView(new SettingSliderView(w.getContext(), atSpeedSetting));
        at.addView(new BoolSettingView(w.getContext(), atSwitchBackSetting));
        new NewButton(w.getContext(), LangManager.tr("自动工具"), on, autoToolToggle.isEnabled(), autoToolToggle, at, 0);

        // 搭路 Scaffold
        TView sc=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(95)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        sc.addView(new SettingSliderView(w.getContext(), scDelaySetting));
        sc.addView(new ModeSettingView(w.getContext(), scDirectionSetting));
        sc.addView(new BoolSettingView(w.getContext(), scAutoBridgeSetting));
        new NewButton(w.getContext(), LangManager.tr("搭路"), on, scaffoldToggle.isEnabled(), scaffoldToggle, sc, 0);

        // 快速放置 FastPlace
        TView fp=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        fp.addView(new SettingSliderView(w.getContext(), fpIntervalSetting));
        new NewButton(w.getContext(), LangManager.tr("快速放置"), on, fastPlaceToggle.isEnabled(), fastPlaceToggle, fp, 0);

        // 箱子光环 ChestAura
        TView ca=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(60)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ca.addView(new SettingSliderView(w.getContext(), caRangeSetting));
        ca.addView(new SettingSliderView(w.getContext(), caSpeedSetting));
        new NewButton(w.getContext(), LangManager.tr("箱子光环"), on, chestAuraToggle.isEnabled(), chestAuraToggle, ca, 0);

        // 上帝模式 GodMode
        new NewButton(w.getContext(), LangManager.tr("上帝模式"), on, godModeToggle.isEnabled(), godModeToggle, null, 0);

        // 自动重生 AutoRespawn
        TView ar=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ar.addView(new SettingSliderView(w.getContext(), arDelaySetting));
        new NewButton(w.getContext(), LangManager.tr("自动重生"), on, autoRespawnToggle.isEnabled(), autoRespawnToggle, ar, 0);

        // 自动金苹果 AutoGapple
        TView ag=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ag.addView(new SettingSliderView(w.getContext(), agSetting));
        new NewButton(w.getContext(), LangManager.tr("自动金苹果"), on, autoGappleToggle.isEnabled(), autoGappleToggle, ag, 0);

        // 自动穿甲 AutoArmor
        TView arm=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(65)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        arm.addView(new ModeSettingView(w.getContext(), armPrioritySetting));
        arm.addView(new BoolSettingView(w.getContext(), armReplaceSetting));
        new NewButton(w.getContext(), LangManager.tr("自动穿甲"), on, autoArmorToggle.isEnabled(), autoArmorToggle, arm, 0);

        // 无减速 NoSlow
        new NewButton(w.getContext(), LangManager.tr("无减速"), on, noSlowToggle.isEnabled(), noSlowToggle, null, 0);

        // 无视蜘蛛网 NoWeb
        new NewButton(w.getContext(), LangManager.tr("无视蜘蛛网"), on, noWebToggle.isEnabled(), noWebToggle, null, 0);

        // 防虚空 AntiVoid
        TView av=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        av.addView(new SettingSliderView(w.getContext(), avHeightSetting));
        new NewButton(w.getContext(), LangManager.tr("防虚空"), on, antiVoidToggle.isEnabled(), antiVoidToggle, av, 0);

        // 背包整理 InventoryCleaner
        TView ic=new TView(w.getContext()).WH(local.dip2px(150),local.dip2px(54)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ic.addView(new SettingSliderView(w.getContext(), icKeySetting));
        ic.addView(new BoolSettingView(w.getContext(), icDropSetting));
        new NewButton(w.getContext(), LangManager.tr("背包整理"), on, inventoryCleanerToggle.isEnabled(), inventoryCleanerToggle, ic, 0);

        return on; }

    @Override
    public String category() {
        return "World";
    }

    @Override
    public int pageIndex() {
        return 2;
    }

    @Override
    public void expand() {
        if (cb) return;
        cb = true;
        header.removeView(icon4);
        header.addView(icon3);
        w1.addView(on());
    }

    private void collapse() {
        if (!cb) return;
        cb = false;
        header.removeView(icon3);
        header.addView(icon4);
        w1.removeView(on);
    }

    @Override
    public View content() {
        return cb ? on : null;
    }
}
