package com.mcpixel.pro.library;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.res.Resources;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;

public class local {
    /*颜色库*/
    //算法来自于Answer
    public static GradientDrawable roundBG(Object hex,Object round, String f, Object s) {
        if (isArray(hex)) {
            String[] hex2=(String[])hex;
            return  roundRect(new int[]{hexColor(hex2[0]),hexColor(hex2[1])},round,f,0);
        } else {
            return  roundRect(hexColor((String)(hex)), round, f, s);
        }
    }
    public static GradientDrawable roundBGS(Object hex, Object round, String f, Object s) {
        return roundRect(hex,round,f,s);
    }
    public static GradientDrawable roundRect(Object arr, Object arr2, String f, Object s) {

        int[] arrs;
        float[] arrs2;
        GradientDrawable.Orientation jb = null;
        int type = 0;
        GradientDrawable background =new GradientDrawable();
        if (!isArray(arr)) {
            arrs = new int[]{(int)arr,(int)arr,(int)arr};
            background.setColors(arrs);
        } else {
            background.setColors((int[])(arr));
        }
        if (arr2 == null) {
            float[] arr2s=new float[]{10,10,10,10,10,10,10,10};
            background.setCornerRadii(arr2s);
        } else if (!isArray(arr2)) {
            arrs2 = new float[]{Float.parseFloat(arr2 + ""),Float.parseFloat(arr2 + ""),Float.parseFloat(arr2 + ""),Float.parseFloat(arr2 + ""),Float.parseFloat(arr2 + ""),Float.parseFloat(arr2 + ""),Float.parseFloat(arr2 + ""),Float.parseFloat(arr2 + "")};
            background.setCornerRadii(arrs2);
        } else {
            int[] arr2s=(int[])(arr2);
            arrs2 = new float[]{Float.parseFloat(arr2s[0] + ""),Float.parseFloat(arr2s[0] + ""),Float.parseFloat(arr2s[1] + ""),Float.parseFloat(arr2s[1] + ""),Float.parseFloat(arr2s[2] + ""),Float.parseFloat(arr2s[2] + ""),Float.parseFloat(arr2s[3] + ""),Float.parseFloat(arr2s[3] + "")};
            background.setCornerRadii(arrs2);
        }
        if (f != null && f.equals("TB")) {
            jb = GradientDrawable.Orientation.TOP_BOTTOM;//左右
        } else if (f.equals("LR")) {
            jb = GradientDrawable.Orientation.LEFT_RIGHT;//右上
        } else if (f.equals("RT")) {
            jb = GradientDrawable.Orientation.BL_TR;//右下
        } else if (f.equals("RB")) {
            jb = GradientDrawable.Orientation.TL_BR;
        }
        if ((int) s == 0) {
            type = GradientDrawable.LINEAR_GRADIENT;
        } else if ((int)s == 1) {
            type = GradientDrawable.RADIAL_GRADIENT;
        } else if ((int)s == 2) {
            type = GradientDrawable.SWEEP_GRADIENT;
        }
        background.setShape(GradientDrawable.RECTANGLE);
        background.setGradientType(type);
        background.setOrientation(jb);
        return background;}


    public static int hexColor(String c) {
        return android.graphics.Color.parseColor(c);
    }

    public static boolean isArray(Object obj) {
        if (obj == null) {
            return false;
        }
        return obj.getClass().isArray();
    }
    /*获取屏幕大小*/
    public static int W() {
        return (int)(Resources.getSystem().getDisplayMetrics().widthPixels);
    }
    public static int H() {
        return (int)(Resources.getSystem().getDisplayMetrics().heightPixels);
    }
    public static int dip2px(int value){
       return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,Resources.getSystem().getDisplayMetrics());
    }
    /*关闭状态栏*/
    public static void hideStatusBar(Activity activity) {
        if (activity == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                        WindowManager.LayoutParams.FLAG_FULLSCREEN);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        WindowManager.LayoutParams lp = window.getAttributes();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        window.setAttributes(lp);
    }

    /*移动*/
    public static TranslateAnimation UIMove(final View view, Object type, int x1, int x2, int y1, int y2, int time) {
        int tp = Animation.RELATIVE_TO_SELF;
        TranslateAnimation translateAnimation = new TranslateAnimation(tp, (int)(x1 * 0.01), tp, (int)(x2 * 0.01), tp, (int)(y1 * 0.01), tp, (int)(y2 * 0.01));
        if (type == "FS" || type == null) {
            tp = Animation.RELATIVE_TO_SELF;
        } else
        if (type == "TP") {
            tp = Animation.RELATIVE_TO_PARENT;
        } else
        if (type == "EA") {
            tp = Animation.ABSOLUTE;
        }
        translateAnimation.setDuration(time);
        translateAnimation.setRepeatCount(0);
        //translateAnimation.setRepeatMode(Animation.REVERSE);
        //translateAnimation.setZAdjustment(Animation.ZORDER_TOP);//设置永远在最顶端，不被其他控件遮挡
        if (view != null) {
            view.startAnimation(translateAnimation);
        }
        return translateAnimation;
    }
    //收缩
    public static ScaleAnimation UIShrink(final View view, Object type, float x1, float x2, float y1, float y2, float x, float y, int time) {
        int tp = Animation.RELATIVE_TO_PARENT;
        if (type == "FS" || type == null) {
            tp = Animation.RELATIVE_TO_SELF;
        } else if (type == "TP") {
            tp = Animation.RELATIVE_TO_PARENT;
        } else if (type == "EA") {
            tp = Animation.ABSOLUTE;
        }
        ScaleAnimation scaleAnimation = new ScaleAnimation(x1, x2, y1, y2, tp, x, tp, y);
        scaleAnimation.setDuration(time);
        scaleAnimation.setRepeatCount(0);
        scaleAnimation.setFillAfter(true);
        scaleAnimation.setRepeatMode(Animation.REVERSE);
        scaleAnimation.setZAdjustment(Animation.ZORDER_TOP);//设置永远在最顶端，不被其他控件遮挡
        if (view != null) {
            view.startAnimation(scaleAnimation);
        }
        return scaleAnimation;
        }
    //淡化
    public static AlphaAnimation UIFadein(final View view, int A, int B, int time) {
        AlphaAnimation alphaAnimation = new AlphaAnimation((int)(A * 0.01), (int)(B * 0.01));
        alphaAnimation.setDuration(time);
        alphaAnimation.setRepeatCount(0);
        alphaAnimation.setRepeatMode(Animation.REVERSE);//设置相反运行模式
        alphaAnimation.setFillAfter(true);//设置是否显示动画运行完成后状态
        //启动动画
        view.startAnimation(alphaAnimation);
        return alphaAnimation;
    }
    //缩放
    public static ScaleAnimation UIZoom(final View view, String type, float In, float out, int time) {
        return UIShrink(view, type, In, out, In, out, 0.5f, 0.5f, time);
    };
    //垂直
    public static TranslateAnimation UIPlumb(View view, final int In, int out, int time) {
        return UIMove(view, "TP", 0, 0, In, out, time);
    };
    public static ValueAnimator ValueAnimatorAGB(final View view, Object value1, Object value2, int time, int frequency, final Object fillet, final String f) {
        ValueAnimator valueAnimator = ValueAnimator.ofInt((int)value1, (int)value2);
        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    int values = (int) animation.getAnimatedValue();
                    view.setBackgroundDrawable(local.roundBGS(values, fillet, f, 0));
                }
            });
        valueAnimator.setDuration(time);
        valueAnimator.setRepeatCount(frequency);
        valueAnimator.setEvaluator(new ArgbEvaluator());
        valueAnimator.start();
        return valueAnimator;
    }
}
