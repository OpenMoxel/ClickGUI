package com.mcpixel.pro.manager;

import android.view.View;

/**
 * 功能模块开关：保存单个模块的启用状态，点击时同步到 ArrayList HUD。
 *
 * <p>实例由各分区页面持有（页面只构建一次），因此切换语言重建模块列表后
 * 状态仍然保留，与 {@code NewButton} 的初始选中态保持一致。</p>
 */
public final class FeatureToggle implements View.OnClickListener {

    private final String featureName;
    private final FeatureDisplay display;
    private boolean enabled;

    public FeatureToggle(String featureName, FeatureDisplay display) {
        this.featureName = featureName;
        this.display = display;
    }

    public FeatureToggle(String featureName) {
        this(featureName, null);
    }

    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void onClick(View view) {
        enabled = !enabled;
        if (enabled) {
            ArrayListManager.getInstance().addFeature(featureName);
            if (display != null) display.push();
        } else {
            ArrayListManager.getInstance().removeFeature(featureName);
        }
    }
}
