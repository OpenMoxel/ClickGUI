/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max;

import android.app.Application;

/** Process entry point for the one-time UI session reset. */
public final class SapphireApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        UiSessionReset.onProcessStart(this);
    }
}
