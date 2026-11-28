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

public class Misc implements ModulePage {
    private boolean cb=false;
    private TView on;
    private TView i;
    private TView i1;
    private TView header;
    private ImageView icon3, icon4;
    public Misc(Context context, View view){
        icon4 = Picture.f(context);
        icon3 = Picture.t(context);

        i = new TView(context).WH(local.dip2px(160),-2).setBgD("#00000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(view);
        i1 = new TView(context).WH(local.dip2px(150),-2).setBgD("#000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(i);
        i1.setElevation(10);
        final TView i2=new TView(context).WH(local.dip2px(150),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(i1);
        i2.addView(Picture.misc(context));
        new Ttext(context).Text("Misc").gravity("CC").Color("#ffffff").Size(13).children(i2);
        new TView(context).WH(local.dip2px(75),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(i2);
        i2.addView(icon4);
        header = i2;
        header.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!cb) expand(); else collapse();
            }
        });
        // 注册模块目录，供顶部搜索框跨语言检索
        ModuleSearch.register("Misc", 4, "反机器人", "刷屏器", "音乐播放器", "禁用器", "反作弊禁用", "数据包延迟", "防挂机", "语言");

        // 注册语言切换监听：面板展开时自动刷新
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
    // 页面级 Setting：只创建一次，跨菜单开合保留数值；FeatureDisplay 负责悬浮完整显示
    private final SliderSetting spDelaySetting=new SliderSetting("spamDelay",LangManager.tr("延迟"),3000,0,10000,1);
    private final BoolSetting spRandomSetting=new BoolSetting("spammerRandomOrder",LangManager.tr("随机化消息顺序"),false);
    private final FeatureDisplay spDisplay=new FeatureDisplay("Spammer", spDelaySetting, spRandomSetting);
    private final ModeSetting disTargetSetting=new ModeSetting("disablerTarget",LangManager.tr("反作弊系统"),"AAC",Arrays.asList("AAC","NCP","Verus"));
    private final FeatureDisplay disDisplay=new FeatureDisplay("Disabler", disTargetSetting);
    private final ModeSetting acdScopeSetting=new ModeSetting("antiCheatDisablerScope",LangManager.tr("绕过范围"),"全部",Arrays.asList("全部","AAC","NCP"));
    private final FeatureDisplay acdDisplay=new FeatureDisplay("AntiCheatDisabler", acdScopeSetting);
    private final SliderSetting pdDelaySetting=new SliderSetting("packetDelay",LangManager.tr("延迟"),200,0,1000,1);
    private final FeatureDisplay pdDisplay=new FeatureDisplay("PacketDelay", pdDelaySetting);
    private final FeatureToggle antiBotToggle = new FeatureToggle("AntiBot", null);
    private final FeatureToggle spammerToggle = new FeatureToggle("Spammer", spDisplay);
    private final FeatureToggle musicPlayerToggle = new FeatureToggle("MusicPlayer", null);
    private final FeatureToggle disablerToggle = new FeatureToggle("Disabler", disDisplay);
    private final FeatureToggle antiCheatDisablerToggle = new FeatureToggle("AntiCheatDisabler", acdDisplay);
    private final FeatureToggle packetDelayToggle = new FeatureToggle("PacketDelay", pdDisplay);
    private final FeatureToggle antiAFKToggle = new FeatureToggle("AntiAFK", null);

    private TView on(){
        on=new TView(i.getContext()).WH(local.dip2px(150),-2).setBgD("#00000000",local.dip2px(2),"TB",0).ori(1).gravity("CT");

        // 反机器人 AntiBot
        new NewButton(i.getContext(), LangManager.tr("反机器人"), on, antiBotToggle.isEnabled(), antiBotToggle, null, 0);

        // 刷屏器 Spammer
        TView sp=new TView(i.getContext()).WH(local.dip2px(150),local.dip2px(54)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        sp.addView(new SettingSliderView(i.getContext(), spDelaySetting));
        sp.addView(new BoolSettingView(i.getContext(), spRandomSetting));
        new NewButton(i.getContext(), LangManager.tr("刷屏器"), on, spammerToggle.isEnabled(), spammerToggle, sp, 0);

        // 音乐播放器 MusicPlayer
        new NewButton(i.getContext(), LangManager.tr("音乐播放器"), on, musicPlayerToggle.isEnabled(), musicPlayerToggle, null, 0);

        // 禁用器 Disabler
        TView dis=new TView(i.getContext()).WH(local.dip2px(150),local.dip2px(41)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        dis.addView(new ModeSettingView(i.getContext(), disTargetSetting));
        new NewButton(i.getContext(), LangManager.tr("禁用器"), on, disablerToggle.isEnabled(), disablerToggle, dis, 0);

        // 反作弊禁用 AntiCheatDisabler
        TView acd=new TView(i.getContext()).WH(local.dip2px(150),local.dip2px(41)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        acd.addView(new ModeSettingView(i.getContext(), acdScopeSetting));
        new NewButton(i.getContext(), LangManager.tr("反作弊禁用"), on, antiCheatDisablerToggle.isEnabled(), antiCheatDisablerToggle, acd, 0);

        // 数据包延迟 PacketDelay
        TView pd=new TView(i.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        pd.addView(new SettingSliderView(i.getContext(), pdDelaySetting));
        new NewButton(i.getContext(), LangManager.tr("数据包延迟"), on, packetDelayToggle.isEnabled(), packetDelayToggle, pd, 0);

        // 防挂机 AntiAFK
        new NewButton(i.getContext(), LangManager.tr("防挂机"), on, antiAFKToggle.isEnabled(), antiAFKToggle, null, new int[]{0,0,local.dip2px(2),local.dip2px(2)});

        // 语言 Language — 二级菜单: 中文/English/日本語/한국어
        final ModeSetting langSetting = new ModeSetting("language", LangManager.tr("语言"),
                LangManager.getInstance().getCurrentLangName(), LangManager.LANGUAGES);
        TView langPanel = new TView(i.getContext()).WH(local.dip2px(150), local.dip2px(41)).setBgD("#1e1e1e", local.dip2px(2), "TB", 0).ori(1).gravity("CC");
        langPanel.addView(new ModeSettingView(i.getContext(), langSetting));
        langSetting.setChangeListener(new com.mcpixel.pro.model.Setting.ChangeListener<String>() {
            @Override
            public void onValueChanged(com.mcpixel.pro.model.Setting<String> setting, String oldValue, String newValue) {
                int idx = LangManager.LANGUAGES.indexOf(newValue);
                if (idx >= 0) {
                    LangManager.getInstance().setLanguage(idx);
                }
            }
        });
        new NewButton(i.getContext(), LangManager.tr("语言"), on, false, null, langPanel, new int[]{0,0,local.dip2px(2),local.dip2px(2)});

        return on; }

    @Override
    public String category() {
        return "Misc";
    }

    @Override
    public int pageIndex() {
        return 4;
    }

    @Override
    public void expand() {
        if (cb) return;
        cb = true;
        header.removeView(icon4);
        header.addView(icon3);
        i1.addView(on());
    }

    private void collapse() {
        if (!cb) return;
        cb = false;
        header.removeView(icon3);
        header.addView(icon4);
        i1.removeView(on);
    }

    @Override
    public View content() {
        return cb ? on : null;
    }
}
