package com.mcpixel.pro.load;

import android.content.Context;
import android.os.Handler;

import com.mcpixel.pro.manager.ArrayListManager;
import com.mcpixel.pro.page.UiCoordinator;

public class Loading {
    public Loading(final Context context){
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                ArrayListManager.getInstance().init(context);
                UiCoordinator.get().showLauncher(context);
            }
        },1000);
    }
}
