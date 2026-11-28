package com.mcpixel.pro.page;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.mcpixel.pro.library.Toasts;
import com.mcpixel.pro.library.local;

import java.io.IOException;

public class Picture {

    public static ImageView combat(Context context) {
        return icon(context, "picture/combat.png", 18, 10);
    }

    public static ImageView motion(Context context) {
        return icon(context, "picture/motion.png", 18, 13);
    }

    public static ImageView render(Context context) {
        return icon(context, "picture/render.png", 18, 13);
    }

    public static ImageView world(Context context) {
        return icon(context, "picture/world.png", 18, 13);
    }

    public static ImageView f(Context context) {
        return icon(context, "picture/f.png", 15, 20);
    }

    public static ImageView t(Context context) {
        return icon(context, "picture/t.png", 15, 20);
    }

    public static ImageView zk(Context context) {
        return icon(context, "picture/zk.png", 15, 20);
    }

    public static ImageView misc(Context context) {
        return icon(context, "picture/misc.png", 18, 10);
    }

    private static ImageView icon(Context context, String asset, int widthDp, int heightDp) {
        Bitmap bitmap = null;
        try {
            bitmap = BitmapFactory.decodeStream(context.getAssets().open(asset));
        } catch (IOException e) {
            Toasts.Toasts(context, "" + e, "T");
        }
        ImageView icon = new ImageView(context);
        icon.setImageBitmap(bitmap);
        icon.setLayoutParams(new LinearLayout.LayoutParams(
                local.dip2px(widthDp), local.dip2px(heightDp)));
        return icon;
    }
}
