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

public class Combat implements ModulePage {
    private boolean cb=false;
    private TView on;
    private TView c;
    private TView c1;
    private TView header;
    private ImageView icon3, icon4;
    public Combat(Context context, View view){
        icon4 = Picture.f(context);
        icon3 = Picture.t(context);

        c=new TView(context).WH(local.dip2px(160),-2).setBgD("#00000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(view);
        c1 = new TView(context).WH(local.dip2px(150),-2).setBgD("#000000",local.dip2px(2),"TB",0).ori(1).gravity("CT").Blur(1).children(c);
        c1.setElevation(10);
        final TView c2=new TView(context).WH(local.dip2px(150),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(c1);
        c2.addView(Picture.combat(context));
        new Ttext(context).Text("Combat").gravity("CC").Color("#ffffff").Size(13).children(c2);
        new TView(context).WH(local.dip2px(75),local.dip2px(27)).setBgD("#000000",local.dip2px(2),"TB",0).ori(0).gravity("CC").children(c2);
        c2.addView(icon4);
        header = c2;
        header.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!cb) expand(); else collapse();
            }
        });
        // 注册模块目录，供顶部搜索框跨语言检索
        ModuleSearch.register("Combat", 0, "杀戮光环", "无限光环", "准星自瞄", "自动连点", "静默瞄准", "暴击辅助", "攻击距离", "碰撞箱扩大", "击退修改", "防击退", "自动攻击", "目标环绕", "延迟");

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
    private final SliderSetting kaCpsSetting=new SliderSetting("killAuraCps","CPS",5,0,50,1);
    private final SliderSetting kaRangeSetting=new SliderSetting("killAuraRange",LangManager.tr("范围"),5,0,50,1);
    private final ModeSetting kaModeSetting=new ModeSetting("killAuraMode",LangManager.tr("模式"),LangManager.tr("全部目标"),Arrays.asList(LangManager.tr("全部目标"),LangManager.tr("玩家"),LangManager.tr("实体")));
    private final ModeSetting kaAttackModeSetting=new ModeSetting("killAuraAttackMode",LangManager.tr("攻击模式"),LangManager.tr("单目标"),Arrays.asList(LangManager.tr("单目标"),LangManager.tr("多目标")));
    private final SliderSetting kaRotationSetting=new SliderSetting("killAuraRotationSpeed",LangManager.tr("旋转速度"),5.0f,1.0f,10.0f,0.1f);
    private final SliderSetting kaFovSetting=new SliderSetting("killAuraFov","FOV",180,30,180,1);
    private final BoolSetting kaThroughWallsSetting=new BoolSetting("killAuraThroughWalls",LangManager.tr("穿透方块"),false);
    private final FeatureDisplay kaDisplay=new FeatureDisplay("KillAura", kaCpsSetting, kaRangeSetting, kaModeSetting, kaAttackModeSetting, kaRotationSetting, kaFovSetting, kaThroughWallsSetting);
    private final SliderSetting iaRangeSetting=new SliderSetting("infiniteAuraRange",LangManager.tr("最大攻击距离"),6.0f,1.0f,12.0f,0.1f);
    private final ModeSetting iaTargetSetting=new ModeSetting("infiniteAuraTarget",LangManager.tr("目标选择"),LangManager.tr("全部目标"),Arrays.asList(LangManager.tr("全部目标"),LangManager.tr("玩家"),LangManager.tr("实体")));
    private final FeatureDisplay iaDisplay=new FeatureDisplay("InfiniteAura", iaRangeSetting, iaTargetSetting);
    private final SliderSetting tbDelaySetting=new SliderSetting("triggerBotDelay",LangManager.tr("触发延迟"),100,0,1000,1);
    private final SliderSetting tbKeySetting=new SliderSetting("triggerBotKey",LangManager.tr("按键绑定"),0,0,255,1);
    private final ModeSetting tbTargetSetting=new ModeSetting("triggerBotTarget",LangManager.tr("目标类型"),LangManager.tr("玩家"),Arrays.asList(LangManager.tr("玩家"),LangManager.tr("生物")));
    private final FeatureDisplay tbDisplay=new FeatureDisplay("TriggerBot", tbDelaySetting, tbKeySetting, tbTargetSetting);
    private final SliderSetting acCpsSetting=new SliderSetting("autoClickerCps","CPS",10,0,50,1);
    private final SliderSetting acDelaySetting=new SliderSetting("autoClickerDelay",LangManager.tr("点击延迟"),100,0,1000,1);
    private final FeatureDisplay acDisplay=new FeatureDisplay("AutoClicker", acCpsSetting, acDelaySetting);
    private final SliderSetting saSpeedSetting=new SliderSetting("silentAimSpeed",LangManager.tr("瞄准速度"),5.0f,1.0f,10.0f,0.1f);
    private final SliderSetting saAngleSetting=new SliderSetting("silentAimMaxAngle",LangManager.tr("最大转向角度"),180,30,180,1);
    private final ModeSetting saSyncSetting=new ModeSetting("silentAimSync",LangManager.tr("同步方式"),LangManager.tr("客户端"),Arrays.asList(LangManager.tr("客户端"),LangManager.tr("服务器")));
    private final FeatureDisplay saDisplay=new FeatureDisplay("SilentAim", saSpeedSetting, saAngleSetting, saSyncSetting);
    private final ModeSetting crModeSetting=new ModeSetting("criticalsMode",LangManager.tr("触发模式"),LangManager.tr("跳跃时"),Arrays.asList(LangManager.tr("跳跃时"),LangManager.tr("下落时")));
    private final FeatureDisplay crDisplay=new FeatureDisplay("Criticals", crModeSetting);
    private final SliderSetting rcSetting=new SliderSetting("reachDistance",LangManager.tr("距离"),3.0f,0.0f,6.0f,0.1f);
    private final FeatureDisplay rcDisplay=new FeatureDisplay("Reach", rcSetting);
    private final SliderSetting hbSetting=new SliderSetting("hitBoxExpand",LangManager.tr("扩大"),0.3f,0.0f,2.0f,0.1f);
    private final FeatureDisplay hbDisplay=new FeatureDisplay("HitBox", hbSetting);
    private final SliderSetting vlHorizontalSetting=new SliderSetting("velocityHorizontal",LangManager.tr("水平"),0,0,100,1);
    private final SliderSetting vlVerticalSetting=new SliderSetting("velocityVertical",LangManager.tr("垂直"),0,0,100,1);
    private final FeatureDisplay vlDisplay=new FeatureDisplay("Velocity", vlHorizontalSetting, vlVerticalSetting);
    private final SliderSetting akHorizontalSetting=new SliderSetting("antiKnockbackHorizontal",LangManager.tr("水平抵抗"),100,0,100,1);
    private final SliderSetting akVerticalSetting=new SliderSetting("antiKnockbackVertical",LangManager.tr("垂直抵抗"),100,0,100,1);
    private final FeatureDisplay akDisplay=new FeatureDisplay("AntiKnockback", akHorizontalSetting, akVerticalSetting);
    private final SliderSetting atIntervalSetting=new SliderSetting("autoAttackInterval",LangManager.tr("攻击间隔"),1.0f,0.1f,5.0f,0.1f);
    private final ModeSetting atTargetSetting=new ModeSetting("autoAttackTarget",LangManager.tr("目标选择"),LangManager.tr("全部目标"),Arrays.asList(LangManager.tr("全部目标"),LangManager.tr("玩家"),LangManager.tr("生物")));
    private final SliderSetting atHealthSetting=new SliderSetting("autoAttackHealthThreshold",LangManager.tr("血量阈值"),10,0,20,1);
    private final FeatureDisplay atDisplay=new FeatureDisplay("AutoAttack", atIntervalSetting, atTargetSetting, atHealthSetting);
    private final SliderSetting tsDistanceSetting=new SliderSetting("targetStrafeDistance",LangManager.tr("距离"),2.0f,0.0f,5.0f,0.1f);
    private final SliderSetting tsSpeedSetting=new SliderSetting("targetStrafeSpeed",LangManager.tr("环绕速度"),0.5f,0.1f,1.0f,0.01f);
    private final SliderSetting tsKeySetting=new SliderSetting("targetStrafeKey",LangManager.tr("切换按键"),0,0,255,1);
    private final FeatureDisplay tsDisplay=new FeatureDisplay("TargetStrafe", tsDistanceSetting, tsSpeedSetting, tsKeySetting);
    private final SliderSetting blDelaySetting=new SliderSetting("blinkDelay",LangManager.tr("延迟时间"),5,1,20,1);
    private final FeatureDisplay blDisplay=new FeatureDisplay("Blink", blDelaySetting);
    private final FeatureToggle killAuraToggle = new FeatureToggle("KillAura", kaDisplay);
    private final FeatureToggle infiniteAuraToggle = new FeatureToggle("InfiniteAura", iaDisplay);
    private final FeatureToggle triggerBotToggle = new FeatureToggle("TriggerBot", tbDisplay);
    private final FeatureToggle autoClickerToggle = new FeatureToggle("AutoClicker", acDisplay);
    private final FeatureToggle silentAimToggle = new FeatureToggle("SilentAim", saDisplay);
    private final FeatureToggle criticalsToggle = new FeatureToggle("Criticals", crDisplay);
    private final FeatureToggle reachToggle = new FeatureToggle("Reach", rcDisplay);
    private final FeatureToggle hitBoxToggle = new FeatureToggle("HitBox", hbDisplay);
    private final FeatureToggle velocityToggle = new FeatureToggle("Velocity", vlDisplay);
    private final FeatureToggle antiKnockbackToggle = new FeatureToggle("AntiKnockback", akDisplay);
    private final FeatureToggle autoAttackToggle = new FeatureToggle("AutoAttack", atDisplay);
    private final FeatureToggle targetStrafeToggle = new FeatureToggle("TargetStrafe", tsDisplay);
    private final FeatureToggle blinkToggle = new FeatureToggle("Blink", blDisplay);

    private TView on(){
        on=new TView(c.getContext()).WH(local.dip2px(150),-2).setBgD("#00000000",local.dip2px(2),"TB",0).ori(1).gravity("CT");

        // 杀戮光环 KillAura
        TView ka=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(226)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ka.addView(new SettingSliderView(c.getContext(), kaCpsSetting));
        ka.addView(new SettingSliderView(c.getContext(), kaRangeSetting));
        ka.addView(new ModeSettingView(c.getContext(), kaModeSetting));
        ka.addView(new ModeSettingView(c.getContext(), kaAttackModeSetting));
        ka.addView(new SettingSliderView(c.getContext(), kaRotationSetting));
        ka.addView(new SettingSliderView(c.getContext(), kaFovSetting));
        ka.addView(new BoolSettingView(c.getContext(), kaThroughWallsSetting));
        new NewButton(c.getContext(), LangManager.tr("杀戮光环"), on, killAuraToggle.isEnabled(), killAuraToggle,ka,0);

        // 无限光环 InfiniteAura
        TView ia=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(71)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ia.addView(new SettingSliderView(c.getContext(), iaRangeSetting));
        ia.addView(new ModeSettingView(c.getContext(), iaTargetSetting));
        new NewButton(c.getContext(), LangManager.tr("无限光环"), on, infiniteAuraToggle.isEnabled(), infiniteAuraToggle,ia,0);

        // 准星自瞄 TriggerBot
        TView tb=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(101)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        tb.addView(new SettingSliderView(c.getContext(), tbDelaySetting));
        tb.addView(new SettingSliderView(c.getContext(), tbKeySetting));
        tb.addView(new ModeSettingView(c.getContext(), tbTargetSetting));
        new NewButton(c.getContext(), LangManager.tr("准星自瞄"), on, triggerBotToggle.isEnabled(), triggerBotToggle,tb,0);

        // 自动连点 AutoClicker
        TView ac=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(60)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ac.addView(new SettingSliderView(c.getContext(), acCpsSetting));
        ac.addView(new SettingSliderView(c.getContext(), acDelaySetting));
        new NewButton(c.getContext(), LangManager.tr("自动连点"), on, autoClickerToggle.isEnabled(), autoClickerToggle,ac,0);

        // 静默瞄准 SilentAim
        TView sa=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(101)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        sa.addView(new SettingSliderView(c.getContext(), saSpeedSetting));
        sa.addView(new SettingSliderView(c.getContext(), saAngleSetting));
        sa.addView(new ModeSettingView(c.getContext(), saSyncSetting));
        new NewButton(c.getContext(), LangManager.tr("静默瞄准"), on, silentAimToggle.isEnabled(), silentAimToggle,sa,0);

        // 暴击辅助 Criticals
        TView cr=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(41)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        cr.addView(new ModeSettingView(c.getContext(), crModeSetting));
        new NewButton(c.getContext(), LangManager.tr("暴击辅助"), on, criticalsToggle.isEnabled(), criticalsToggle,cr,0);

        // 攻击距离 Reach
        TView rc=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        rc.addView(new SettingSliderView(c.getContext(), rcSetting));
        new NewButton(c.getContext(), LangManager.tr("攻击距离"), on, reachToggle.isEnabled(), reachToggle,rc,0);

        // 碰撞箱扩大 HitBox
        TView hb=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        hb.addView(new SettingSliderView(c.getContext(), hbSetting));
        new NewButton(c.getContext(), LangManager.tr("碰撞箱扩大"), on, hitBoxToggle.isEnabled(), hitBoxToggle,hb,0);

        // 击退修改 Velocity
        TView vl=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(60)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        vl.addView(new SettingSliderView(c.getContext(), vlHorizontalSetting));
        vl.addView(new SettingSliderView(c.getContext(), vlVerticalSetting));
        new NewButton(c.getContext(), LangManager.tr("击退修改"), on, velocityToggle.isEnabled(), velocityToggle,vl,0);

        // 防击退 AntiKnockback
        TView ak=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(60)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ak.addView(new SettingSliderView(c.getContext(), akHorizontalSetting));
        ak.addView(new SettingSliderView(c.getContext(), akVerticalSetting));
        new NewButton(c.getContext(), LangManager.tr("防击退"), on, antiKnockbackToggle.isEnabled(), antiKnockbackToggle,ak,0);

        // 自动攻击 AutoAttack
        TView at=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(101)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        at.addView(new SettingSliderView(c.getContext(), atIntervalSetting));
        at.addView(new ModeSettingView(c.getContext(), atTargetSetting));
        at.addView(new SettingSliderView(c.getContext(), atHealthSetting));
        new NewButton(c.getContext(), LangManager.tr("自动攻击"), on, autoAttackToggle.isEnabled(), autoAttackToggle,at,0);

        // 目标环绕 TargetStrafe
        TView ts=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(90)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        ts.addView(new SettingSliderView(c.getContext(), tsDistanceSetting));
        ts.addView(new SettingSliderView(c.getContext(), tsSpeedSetting));
        ts.addView(new SettingSliderView(c.getContext(), tsKeySetting));
        new NewButton(c.getContext(), LangManager.tr("目标环绕"), on, targetStrafeToggle.isEnabled(), targetStrafeToggle,ts,0);

        // 延迟 Blink
        TView bl=new TView(c.getContext()).WH(local.dip2px(150),local.dip2px(30)).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC");
        bl.addView(new SettingSliderView(c.getContext(), blDelaySetting));
        new NewButton(c.getContext(), LangManager.tr("延迟"), on, blinkToggle.isEnabled(), blinkToggle, bl, new int[]{0,0,local.dip2px(2),local.dip2px(2)});

        return on; }

    @Override
    public String category() {
        return "Combat";
    }

    @Override
    public int pageIndex() {
        return 0;
    }

    @Override
    public void expand() {
        if (cb) return;
        cb = true;
        header.removeView(icon4);
        header.addView(icon3);
        c1.addView(on());
    }

    private void collapse() {
        if (!cb) return;
        cb = false;
        header.removeView(icon3);
        header.addView(icon4);
        c1.removeView(on);
    }

    @Override
    public View content() {
        return cb ? on : null;
    }
}
