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

public class Motion implements ModulePage {
    private boolean cb=false;
    private TView on;
    private TView m;
    private TView m1;
    private TView header;
    private ImageView icon3, icon4;
    public Motion(Context context, View view){
        icon4 = Picture.f(context);
        icon3 = Picture.t(context);

        m=new TView(context).WH(local.dip2px(160),-2).setBgD("#00000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(view);
        m1 = new TView(context).WH(local.dip2px(150),-2).setBgD("#000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(m);
        m1.setElevation(10);
        final TView m2=new TView(context).WH(local.dip2px(150),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(m1);
        m2.addView(Picture.motion(context));
        new Ttext(context).Text("Motion").gravity("CC").Color("#ffffff").Size(13).children(m2);
        new TView(context).WH(local.dip2px(75),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(m2);
        m2.addView(icon4);
        header = m2;
        header.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!cb) expand(); else collapse();
            }
        });
        // 注册模块目录，供顶部搜索框跨语言检索
        ModuleSearch.register("Motion", 1, "飞行", "空中跳跃", "兔子跳", "加速", "强制疾跑", "快速停止", "蜘蛛爬墙", "无摔落伤害", "安全行走", "穿墙", "点击传送", "缩放飞行");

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
    private final SliderSetting flySetting=new SliderSetting("flySpeed",LangManager.tr("速度"),5,0,50,1);
    private final ModeSetting flyModeSetting=new ModeSetting("flyMode",LangManager.tr("模式"),LangManager.tr("普通"),Arrays.asList(LangManager.tr("普通"),LangManager.tr("创造"),LangManager.tr("悬停")));
    private final FeatureDisplay flyDisplay=new FeatureDisplay("Fly", flySetting, flyModeSetting);
    private final SliderSetting bhJumpSpeedSetting=new SliderSetting("bunnyHopJumpSpeed",LangManager.tr("跳跃速度"),0.1f,0.01f,0.5f,0.01f);
    private final SliderSetting bhJumpHeightSetting=new SliderSetting("bunnyHopJumpHeight",LangManager.tr("跳跃高度"),0.2f,0.01f,1.0f,0.01f);
    private final BoolSetting bhAutoSetting=new BoolSetting("bunnyHopAuto",LangManager.tr("自动跳跃"),false);
    private final FeatureDisplay bhDisplay=new FeatureDisplay("BunnyHop", bhJumpSpeedSetting, bhJumpHeightSetting, bhAutoSetting);
    private final SliderSetting spdSetting=new SliderSetting("speed",LangManager.tr("速度"),5,0,50,1);
    private final ModeSetting spdModeSetting=new ModeSetting("speedMode",LangManager.tr("模式"),"Strafe",Arrays.asList("Strafe","OnGround"));
    private final FeatureDisplay spdDisplay=new FeatureDisplay("Speed", spdSetting, spdModeSetting);
    private final SliderSetting spiSetting=new SliderSetting("spiderSpeed",LangManager.tr("爬墙速度"),0.5f,0.1f,1.0f,0.1f);
    private final FeatureDisplay spiDisplay=new FeatureDisplay("Spider", spiSetting);
    private final ModeSetting nfModeSetting=new ModeSetting("noFallMode",LangManager.tr("模式"),LangManager.tr("完全免疫"),Arrays.asList(LangManager.tr("完全免疫"),LangManager.tr("部分减免")));
    private final SliderSetting nfReductionSetting=new SliderSetting("noFallReduction",LangManager.tr("减免比例"),50,0,100,1);
    private final FeatureDisplay nfDisplay=new FeatureDisplay("NoFall", nfModeSetting, nfReductionSetting);
    private final SliderSetting swkSetting=new SliderSetting("safeWalkEdgeDistance",LangManager.tr("边缘检测距离"),0.5f,0.1f,1.0f,0.1f);
    private final FeatureDisplay swkDisplay=new FeatureDisplay("SafeWalk", swkSetting);
    private final ModeSetting phModeSetting=new ModeSetting("phaseMode",LangManager.tr("模式"),LangManager.tr("普通"),Arrays.asList(LangManager.tr("普通"),"NCP"));
    private final SliderSetting phSpeedSetting=new SliderSetting("phaseSpeed",LangManager.tr("穿墙速度"),0.5f,0.1f,1.0f,0.1f);
    private final FeatureDisplay phDisplay=new FeatureDisplay("Phase", phModeSetting, phSpeedSetting);
    private final SliderSetting zfSetting=new SliderSetting("zoomFlySpeed",LangManager.tr("速度"),3,0,20,1);
    private final FeatureDisplay zfDisplay=new FeatureDisplay("ZoomFly", zfSetting);
    private final FeatureToggle flyToggle = new FeatureToggle("Fly", flyDisplay);
    private final FeatureToggle airJumpToggle = new FeatureToggle("AirJump", null);
    private final FeatureToggle bunnyHopToggle = new FeatureToggle("BunnyHop", bhDisplay);
    private final FeatureToggle speedToggle = new FeatureToggle("Speed", spdDisplay);
    private final FeatureToggle sprintToggle = new FeatureToggle("Sprint", null);
    private final FeatureToggle fastStopToggle = new FeatureToggle("FastStop", null);
    private final FeatureToggle spiderToggle = new FeatureToggle("Spider", spiDisplay);
    private final FeatureToggle noFallToggle = new FeatureToggle("NoFall", nfDisplay);
    private final FeatureToggle safeWalkToggle = new FeatureToggle("SafeWalk", swkDisplay);
    private final FeatureToggle phaseToggle = new FeatureToggle("Phase", phDisplay);
    private final FeatureToggle clickTeleportToggle = new FeatureToggle("ClickTeleport", null);
    private final FeatureToggle zoomFlyToggle = new FeatureToggle("ZoomFly", zfDisplay);

    private TView on() {
        on = new TView(m.getContext()).WH(local.dip2px(150), -2).setBgD("#00000000", local.dip2px(2), "TB", 0).ori(1).gravity("CT");

        // 飞行 Fly
        TView fly=new TView(m.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        fly.addView(new SettingSliderView(m.getContext(), flySetting));
        fly.addView(new ModeSettingView(m.getContext(), flyModeSetting));
        new NewButton(m.getContext(), LangManager.tr("飞行"), on, flyToggle.isEnabled(), flyToggle, fly, 0);

        // 空中跳跃 AirJump
        new NewButton(m.getContext(), LangManager.tr("空中跳跃"), on, airJumpToggle.isEnabled(), airJumpToggle, null, 0);

        // 兔子跳 BunnyHop
        TView bh=new TView(m.getContext()).WH(local.dip2px(150),local.dip2px(84)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        bh.addView(new SettingSliderView(m.getContext(), bhJumpSpeedSetting));
        bh.addView(new SettingSliderView(m.getContext(), bhJumpHeightSetting));
        bh.addView(new BoolSettingView(m.getContext(), bhAutoSetting));
        new NewButton(m.getContext(), LangManager.tr("兔子跳"), on, bunnyHopToggle.isEnabled(), bunnyHopToggle, bh, 0);

        // 加速 Speed
        TView spd=new TView(m.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        spd.addView(new SettingSliderView(m.getContext(), spdSetting));
        spd.addView(new ModeSettingView(m.getContext(), spdModeSetting));
        new NewButton(m.getContext(), LangManager.tr("加速"), on, speedToggle.isEnabled(), speedToggle, spd, 0);

        // 强制疾跑 Sprint
        new NewButton(m.getContext(), LangManager.tr("强制疾跑"), on, sprintToggle.isEnabled(), sprintToggle, null, 0);

        // 快速停止 FastStop
        new NewButton(m.getContext(), LangManager.tr("快速停止"), on, fastStopToggle.isEnabled(), fastStopToggle, null, 0);

        // 蜘蛛爬墙 Spider
        TView spi=new TView(m.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        spi.addView(new SettingSliderView(m.getContext(), spiSetting));
        new NewButton(m.getContext(), LangManager.tr("蜘蛛爬墙"), on, spiderToggle.isEnabled(), spiderToggle, spi, 0);

        // 无摔落伤害 NoFall
        TView nf=new TView(m.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        nf.addView(new ModeSettingView(m.getContext(), nfModeSetting));
        nf.addView(new SettingSliderView(m.getContext(), nfReductionSetting));
        new NewButton(m.getContext(), LangManager.tr("无摔落伤害"), on, noFallToggle.isEnabled(), noFallToggle, nf, 0);

        // 安全行走 SafeWalk
        TView swk=new TView(m.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        swk.addView(new SettingSliderView(m.getContext(), swkSetting));
        new NewButton(m.getContext(), LangManager.tr("安全行走"), on, safeWalkToggle.isEnabled(), safeWalkToggle, swk, 0);

        // 穿墙 Phase
        TView ph=new TView(m.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ph.addView(new ModeSettingView(m.getContext(), phModeSetting));
        ph.addView(new SettingSliderView(m.getContext(), phSpeedSetting));
        new NewButton(m.getContext(), LangManager.tr("穿墙"), on, phaseToggle.isEnabled(), phaseToggle, ph, 0);

        // 点击传送 ClickTeleport
        new NewButton(m.getContext(), LangManager.tr("点击传送"), on, clickTeleportToggle.isEnabled(), clickTeleportToggle, null, 0);

        // 缩放飞行 ZoomFly
        TView zf=new TView(m.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        zf.addView(new SettingSliderView(m.getContext(), zfSetting));
        new NewButton(m.getContext(), LangManager.tr("缩放飞行"), on, zoomFlyToggle.isEnabled(), zoomFlyToggle, zf, new int[]{0,0,local.dip2px(2),local.dip2px(2)});

        return on; }

    @Override
    public String category() {
        return "Motion";
    }

    @Override
    public int pageIndex() {
        return 1;
    }

    @Override
    public void expand() {
        if (cb) return;
        cb = true;
        header.removeView(icon4);
        header.addView(icon3);
        m1.addView(on());
    }

    private void collapse() {
        if (!cb) return;
        cb = false;
        header.removeView(icon3);
        header.addView(icon4);
        m1.removeView(on);
    }

    @Override
    public View content() {
        return cb ? on : null;
    }
}
