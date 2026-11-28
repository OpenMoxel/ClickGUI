/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.ScrollView;
import android.widget.TextView;

import com.tros.hack.util.UiUtils;

/** Reusable synchronized RGB/HSV/alpha picker with live preview and cancel rollback. */
public final class ColorPickerDialog {
    public interface Listener { void onColorChanged(int color); }

    private ColorPickerDialog() {}

    public static void show(Context context, String title, int initialColor, Listener listener,
                            Runnable onCancelled) {
        float[] initialHsv = new float[3];
        Color.colorToHSV(initialColor, initialHsv);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = UiUtils.dp(context, 18);
        content.setPadding(padding, UiUtils.dp(context, 10), padding, 0);
        ColorSwatchView preview = new ColorSwatchView(context, initialColor);
        content.addView(preview, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dp(context, 44)));

        SeekBar red = slider(context, 255, Color.red(initialColor));
        SeekBar green = slider(context, 255, Color.green(initialColor));
        SeekBar blue = slider(context, 255, Color.blue(initialColor));
        SeekBar hue = slider(context, 360, Math.round(initialHsv[0]));
        SeekBar saturation = slider(context, 100, Math.round(initialHsv[1] * 100f));
        SeekBar brightness = slider(context, 100, Math.round(initialHsv[2] * 100f));
        SeekBar alpha = slider(context, 255, Color.alpha(initialColor));
        TextView redLabel = addSlider(content, "Red", red);
        TextView greenLabel = addSlider(content, "Green", green);
        TextView blueLabel = addSlider(content, "Blue", blue);
        TextView hueLabel = addSlider(content, "Hue", hue);
        TextView saturationLabel = addSlider(content, "Saturation", saturation);
        TextView brightnessLabel = addSlider(content, "Brightness", brightness);
        TextView alphaLabel = addSlider(content, "Alpha", alpha);

        final boolean[] syncing = {false};
        SeekBar.OnSeekBarChangeListener changeListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar source, int progress, boolean fromUser) {
                if (syncing[0]) return;
                syncing[0] = true;
                int rgb;
                if (source == red || source == green || source == blue) {
                    rgb = Color.rgb(red.getProgress(), green.getProgress(), blue.getProgress());
                    float[] hsv = new float[3];
                    Color.colorToHSV(rgb, hsv);
                    hue.setProgress(Math.round(hsv[0]));
                    saturation.setProgress(Math.round(hsv[1] * 100f));
                    brightness.setProgress(Math.round(hsv[2] * 100f));
                } else {
                    float[] hsv = {hue.getProgress(), saturation.getProgress() / 100f,
                            brightness.getProgress() / 100f};
                    rgb = Color.HSVToColor(hsv);
                    red.setProgress(Color.red(rgb));
                    green.setProgress(Color.green(rgb));
                    blue.setProgress(Color.blue(rgb));
                }
                int color = (alpha.getProgress() << 24) | (rgb & 0x00FFFFFF);
                preview.setColor(color);
                updateLabels(redLabel, greenLabel, blueLabel, hueLabel, saturationLabel,
                        brightnessLabel, alphaLabel, red, green, blue, hue, saturation,
                        brightness, alpha);
                syncing[0] = false;
                if (fromUser) listener.onColorChanged(color);
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        };
        red.setOnSeekBarChangeListener(changeListener);
        green.setOnSeekBarChangeListener(changeListener);
        blue.setOnSeekBarChangeListener(changeListener);
        hue.setOnSeekBarChangeListener(changeListener);
        saturation.setOnSeekBarChangeListener(changeListener);
        brightness.setOnSeekBarChangeListener(changeListener);
        alpha.setOnSeekBarChangeListener(changeListener);
        changeListener.onProgressChanged(red, red.getProgress(), false);

        final boolean[] cancelled = {false};
        ScrollView scrollView = new ScrollView(context);
        scrollView.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(scrollView)
                .setPositiveButton("确定", null)
                .setNegativeButton("取消", (valueDialog, which) -> {
                    cancelled[0] = true;
                    listener.onColorChanged(initialColor);
                    onCancelled.run();
                })
                .create();
        dialog.setOnCancelListener(valueDialog -> {
            if (!cancelled[0]) {
                listener.onColorChanged(initialColor);
                onCancelled.run();
            }
        });
        dialog.show();
    }

    private static void updateLabels(TextView redLabel, TextView greenLabel, TextView blueLabel,
                                     TextView hueLabel, TextView saturationLabel,
                                     TextView brightnessLabel, TextView alphaLabel,
                                     SeekBar red, SeekBar green, SeekBar blue, SeekBar hue,
                                     SeekBar saturation, SeekBar brightness, SeekBar alpha) {
        redLabel.setText("Red: " + red.getProgress());
        greenLabel.setText("Green: " + green.getProgress());
        blueLabel.setText("Blue: " + blue.getProgress());
        hueLabel.setText("Hue: " + hue.getProgress() + "°");
        saturationLabel.setText("Saturation: " + saturation.getProgress() + "%");
        brightnessLabel.setText("Brightness: " + brightness.getProgress() + "%");
        alphaLabel.setText("Alpha: " + alpha.getProgress());
    }

    private static SeekBar slider(Context context, int max, int value) {
        SeekBar slider = new SeekBar(context);
        slider.setMax(max);
        slider.setProgress(value);
        return slider;
    }

    private static TextView addSlider(LinearLayout content, String title, SeekBar slider) {
        TextView label = new TextView(content.getContext());
        label.setText(title);
        label.setTextColor(Color.WHITE);
        label.setGravity(Gravity.CENTER_VERTICAL);
        label.setTextSize(14f);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dp(content.getContext(), 26));
        labelParams.topMargin = UiUtils.dp(content.getContext(), 2);
        content.addView(label, labelParams);
        content.addView(slider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dp(content.getContext(), 32)));
        return label;
    }
}
