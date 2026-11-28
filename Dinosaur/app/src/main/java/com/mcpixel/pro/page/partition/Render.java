package com.mcpixel.pro.page.partition;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.mcpixel.pro.manager.ArrayListManager;
import com.mcpixel.pro.manager.FeatureDisplay;
import com.mcpixel.pro.manager.FeatureToggle;
import com.mcpixel.pro.manager.LangManager;
import com.mcpixel.pro.library.TView;
import com.mcpixel.pro.library.Ttext;
import com.mcpixel.pro.library.local;
import com.mcpixel.pro.model.ModeSetting;
import com.mcpixel.pro.model.SliderSetting;
import com.mcpixel.pro.page.Picture;
import com.mcpixel.pro.page.search.ModulePage;
import com.mcpixel.pro.page.search.ModuleSearch;
import com.mcpixel.pro.ui.clickgui.component.ModeSettingView;
import com.mcpixel.pro.ui.clickgui.component.SettingSliderView;
import com.mcpixel.pro.vapelibrary.NewButton;

import java.util.Arrays;

public class Render implements ModulePage {
    private boolean cb=false;
    private TView on;
    private TView r;
    private TView r1;
    private TView header;
    private ImageView icon3, icon4;
    public Render(Context context, View view){
        icon4 = Picture.f(context);
        icon3 = Picture.t(context);

        r=new TView(context).WH(local.dip2px(160),-2).setBgD("#00000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(view);
        r1 = new TView(context).WH(local.dip2px(150),-2).setBgD("#000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(r);
        r1.setElevation(10);
        final TView r2=new TView(context).WH(local.dip2px(150),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(r1);
        r2.addView(Picture.render(context));
        new Ttext(context).Text("Render").gravity("CC").Color("#ffffff").Size(13).children(r2);
        new TView(context).WH(local.dip2px(75),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(r2);
        r2.addView(icon4);
        header = r2;
        header.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!cb) expand(); else collapse();
            }
        });
        // 注册模块目录，供顶部搜索框跨语言检索
        ModuleSearch.register("Render", 3, "透视", "轨迹线", "名字标签", "路径点", "伽马值", "无受伤抖动", "线框", "伤害粒子", "跳跃圈", "挥动动画", "HUD显示");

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
    private final ModeSetting xrBlocksSetting=new ModeSetting("xrayBlocks",LangManager.tr("显示方块"),LangManager.tr("全部矿物"),Arrays.asList(LangManager.tr("全部矿物"),LangManager.tr("稀有矿物")));
    private final SliderSetting xrBrightnessSetting=new SliderSetting("xrayBrightness",LangManager.tr("透视亮度"),100,0,100,1);
    private final FeatureDisplay xrDisplay=new FeatureDisplay("Xray", xrBlocksSetting, xrBrightnessSetting);
    private final ModeSetting trColorSetting=new ModeSetting("tracerColor",LangManager.tr("线条颜色"),LangManager.tr("白色"),Arrays.asList(LangManager.tr("白色"),LangManager.tr("红色"),LangManager.tr("绿色"),LangManager.tr("蓝色")));
    private final SliderSetting trWidthSetting=new SliderSetting("tracerWidth",LangManager.tr("线条宽度"),2,1,5,1);
    private final ModeSetting trTargetSetting=new ModeSetting("tracerTarget",LangManager.tr("显示目标"),LangManager.tr("全部"),Arrays.asList(LangManager.tr("全部"),LangManager.tr("玩家"),LangManager.tr("生物")));
    private final FeatureDisplay trDisplay=new FeatureDisplay("Tracer", trColorSetting, trWidthSetting, trTargetSetting);
    private final ModeSetting ntContentSetting=new ModeSetting("nameTagsContent",LangManager.tr("显示内容"),LangManager.tr("名称"),Arrays.asList(LangManager.tr("名称"),LangManager.tr("名称+距离")));
    private final SliderSetting ntFontSetting=new SliderSetting("nameTagsFontSize",LangManager.tr("字体大小"),25,10,40,1);
    private final ModeSetting ntColorSetting=new ModeSetting("nameTagsColor",LangManager.tr("颜色"),LangManager.tr("白色"),Arrays.asList(LangManager.tr("白色"),LangManager.tr("红色"),LangManager.tr("绿色"),LangManager.tr("蓝色")));
    private final FeatureDisplay ntDisplay=new FeatureDisplay("NameTags", ntContentSetting, ntFontSetting, ntColorSetting);
    private final SliderSetting gmSetting=new SliderSetting("gamma",LangManager.tr("伽马"),100,0,500,1);
    private final FeatureDisplay gmDisplay=new FeatureDisplay("Gamma", gmSetting);
    private final ModeSetting wfColorSetting=new ModeSetting("wireframeColor",LangManager.tr("线框颜色"),LangManager.tr("白色"),Arrays.asList(LangManager.tr("白色"),LangManager.tr("红色"),LangManager.tr("绿色"),LangManager.tr("蓝色")));
    private final SliderSetting wfOpacitySetting=new SliderSetting("wireframeOpacity",LangManager.tr("透明度"),100,0,100,1);
    private final FeatureDisplay wfDisplay=new FeatureDisplay("Wireframe", wfColorSetting, wfOpacitySetting);
    private final ModeSetting dmgColorSetting=new ModeSetting("damageParticleColor",LangManager.tr("粒子颜色"),LangManager.tr("红色"),Arrays.asList(LangManager.tr("红色"),LangManager.tr("白色"),LangManager.tr("黄色"),LangManager.tr("蓝色")));
    private final SliderSetting dmgDurationSetting=new SliderSetting("damageParticleDuration",LangManager.tr("持续时间"),1.0f,0.1f,3.0f,0.1f);
    private final FeatureDisplay dmgDisplay=new FeatureDisplay("DamageParticle", dmgColorSetting, dmgDurationSetting);
    private final ModeSetting jcColorSetting=new ModeSetting("jumpCircleColor",LangManager.tr("圆圈颜色"),LangManager.tr("白色"),Arrays.asList(LangManager.tr("白色"),LangManager.tr("红色"),LangManager.tr("绿色"),LangManager.tr("蓝色")));
    private final SliderSetting jcDurationSetting=new SliderSetting("jumpCircleDuration",LangManager.tr("持续时间"),1.0f,0.1f,3.0f,0.1f);
    private final FeatureDisplay jcDisplay=new FeatureDisplay("JumpCircle", jcColorSetting, jcDurationSetting);
    private final ModeSetting swaModeSetting=new ModeSetting("swingAnimationMode",LangManager.tr("挥动模式"),LangManager.tr("1.7风格"),Arrays.asList(LangManager.tr("1.7风格"),LangManager.tr("1.8风格")));
    private final FeatureDisplay swaDisplay=new FeatureDisplay("SwingAnimation", swaModeSetting);
    private boolean hudEnabled = false;
    private final View.OnClickListener hudToggle = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            hudEnabled = !hudEnabled;
            ArrayListManager.getInstance().setEnabled(hudEnabled);
        }
    };

    private final FeatureToggle xrayToggle = new FeatureToggle("Xray", xrDisplay);
    private final FeatureToggle tracerToggle = new FeatureToggle("Tracer", trDisplay);
    private final FeatureToggle nameTagsToggle = new FeatureToggle("NameTags", ntDisplay);
    private final FeatureToggle waypointsToggle = new FeatureToggle("Waypoints", null);
    private final FeatureToggle gammaToggle = new FeatureToggle("Gamma", gmDisplay);
    private final FeatureToggle noHurtCamToggle = new FeatureToggle("NoHurtCam", null);
    private final FeatureToggle wireframeToggle = new FeatureToggle("Wireframe", wfDisplay);
    private final FeatureToggle damageParticleToggle = new FeatureToggle("DamageParticle", dmgDisplay);
    private final FeatureToggle jumpCircleToggle = new FeatureToggle("JumpCircle", jcDisplay);
    private final FeatureToggle swingAnimationToggle = new FeatureToggle("SwingAnimation", swaDisplay);

    private TView on() {
        on = new TView(r.getContext()).WH(local.dip2px(150), -2).setBgD("#00000000", local.dip2px(2), "TB", 0).ori(1).gravity("CT");

        // 透视 X-ray
        TView xr=new TView(r.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        xr.addView(new ModeSettingView(r.getContext(), xrBlocksSetting));
        xr.addView(new SettingSliderView(r.getContext(), xrBrightnessSetting));
        new NewButton(r.getContext(), LangManager.tr("透视"), on, xrayToggle.isEnabled(), xrayToggle, xr, 0);

        // 轨迹线 Tracer
        TView tr=new TView(r.getContext()).WH(local.dip2px(150),local.dip2px(112)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        tr.addView(new ModeSettingView(r.getContext(), trColorSetting));
        tr.addView(new SettingSliderView(r.getContext(), trWidthSetting));
        tr.addView(new ModeSettingView(r.getContext(), trTargetSetting));
        new NewButton(r.getContext(), LangManager.tr("轨迹线"), on, tracerToggle.isEnabled(), tracerToggle, tr, 0);

        // 名字标签 NameTags
        TView nt=new TView(r.getContext()).WH(local.dip2px(150),local.dip2px(112)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        nt.addView(new ModeSettingView(r.getContext(), ntContentSetting));
        nt.addView(new SettingSliderView(r.getContext(), ntFontSetting));
        nt.addView(new ModeSettingView(r.getContext(), ntColorSetting));
        new NewButton(r.getContext(), LangManager.tr("名字标签"), on, nameTagsToggle.isEnabled(), nameTagsToggle, nt, 0);

        // 路径点 Waypoints
        new NewButton(r.getContext(), LangManager.tr("路径点"), on, waypointsToggle.isEnabled(), waypointsToggle, null, 0);

        // 伽马值 Gamma
        TView gm=new TView(r.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        gm.addView(new SettingSliderView(r.getContext(), gmSetting));
        new NewButton(r.getContext(), LangManager.tr("伽马值"), on, gammaToggle.isEnabled(), gammaToggle, gm, 0);

        // 无受伤抖动 NoHurtCam
        new NewButton(r.getContext(), LangManager.tr("无受伤抖动"), on, noHurtCamToggle.isEnabled(), noHurtCamToggle, null, 0);

        // 线框 Wireframe
        TView wf=new TView(r.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        wf.addView(new ModeSettingView(r.getContext(), wfColorSetting));
        wf.addView(new SettingSliderView(r.getContext(), wfOpacitySetting));
        new NewButton(r.getContext(), LangManager.tr("线框"), on, wireframeToggle.isEnabled(), wireframeToggle, wf, 0);

        // 伤害粒子 DamageParticle
        TView dmg=new TView(r.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        dmg.addView(new ModeSettingView(r.getContext(), dmgColorSetting));
        dmg.addView(new SettingSliderView(r.getContext(), dmgDurationSetting));
        new NewButton(r.getContext(), LangManager.tr("伤害粒子"), on, damageParticleToggle.isEnabled(), damageParticleToggle, dmg, 0);

        // 跳跃圈 JumpCircle
        TView jc=new TView(r.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        jc.addView(new ModeSettingView(r.getContext(), jcColorSetting));
        jc.addView(new SettingSliderView(r.getContext(), jcDurationSetting));
        new NewButton(r.getContext(), LangManager.tr("跳跃圈"), on, jumpCircleToggle.isEnabled(), jumpCircleToggle, jc, 0);

        // 挥动动画 SwingAnimation
        TView swa=new TView(r.getContext()).WH(local.dip2px(150),local.dip2px(41)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        swa.addView(new ModeSettingView(r.getContext(), swaModeSetting));
        new NewButton(r.getContext(), LangManager.tr("挥动动画"), on, swingAnimationToggle.isEnabled(), swingAnimationToggle, swa, 0);

        // HUD显示 ArrayList
        new NewButton(r.getContext(), LangManager.tr("HUD显示"), on, hudEnabled, hudToggle, null, new int[]{0,0,local.dip2px(2),local.dip2px(2)});

        return on; }

    @Override
    public String category() {
        return "Render";
    }

    @Override
    public int pageIndex() {
        return 3;
    }

    @Override
    public void expand() {
        if (cb) return;
        cb = true;
        header.removeView(icon4);
        header.addView(icon3);
        r1.addView(on());
    }

    private void collapse() {
        if (!cb) return;
        cb = false;
        header.removeView(icon3);
        header.addView(icon4);
        r1.removeView(on);
    }

    @Override
    public View content() {
        return cb ? on : null;
    }
}
