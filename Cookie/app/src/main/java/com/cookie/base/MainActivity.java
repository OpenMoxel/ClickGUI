package com.cookie.base;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Permission gate and launch point for the system overlay. */
public final class MainActivity extends AppCompatActivity {
    private static final int REQUEST_NOTIFICATIONS = 710;
    private boolean waitingForOverlayPermission;
    private TextView action;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(buildContent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (waitingForOverlayPermission && Settings.canDrawOverlays(this)) {
            waitingForOverlayPermission = false;
            startOverlay();
        }
        updateLaunchState();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATIONS) {
            updateLaunchState();
        }
    }

    private View buildContent() {
        GlassPalette palette = GlassPalette.resolve(this, GlassPalette.ThemeMode.ADAPTIVE);
        FrameLayout root = new FrameLayout(this);
        root.addView(new LaunchBackdrop(this, palette), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(28), dp(30), dp(28), dp(28));
        card.setElevation(dp(14));
        card.setBackground(glassShape(
                GlassPalette.withAlpha(palette.glassTop, 236),
                GlassPalette.withAlpha(palette.glassBottom, 212),
                dp(28), GlassPalette.withAlpha(palette.glassStroke, 126)
        ));

        TextView title = text("Cookie", 32, palette.textPrimary, LiquidTypography.semibold(this));
        title.setIncludeFontPadding(false);
        card.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(42)
        ));
        TextView subtitle = text("Liquid Glass Control Panel", 15, palette.textSecondary,
                LiquidTypography.medium(this));
        subtitle.setIncludeFontPadding(false);
        card.addView(subtitle, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(25)
        ));

        View spacer = new View(this);
        card.addView(spacer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(30)
        ));
        status = text("", 14, palette.textPrimary, LiquidTypography.medium(this));
        status.setLineSpacing(dp(3), 1f);
        card.addView(status, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        TextView detail = text("The panel remains above your current screen and can be reopened from its movable glass orb.",
                13, palette.textSecondary, LiquidTypography.regular(this));
        detail.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        detailParams.topMargin = dp(10);
        card.addView(detail, detailParams);

        action = text("", 14, Color.WHITE, LiquidTypography.semibold(this));
        action.setGravity(Gravity.CENTER);
        action.setClickable(true);
        action.setFocusable(true);
        action.setContentDescription("Open floating control panel");
        action.setBackground(glassShape(palette.accent, GlassPalette.blend(palette.accent, palette.glassTop, .18f),
                dp(16), GlassPalette.withAlpha(Color.WHITE, 112)));
        action.setOnClickListener(v -> beginLaunch());
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54));
        actionParams.topMargin = dp(26);
        card.addView(action, actionParams);

        int cardWidth = Math.min(getResources().getDisplayMetrics().widthPixels - dp(40), dp(430));
        FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(cardWidth,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        cardParams.setMargins(dp(20), dp(20), dp(20), dp(20));
        root.addView(card, cardParams);

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            cardParams.topMargin = Math.max(dp(20), systemBars.top + dp(14));
            cardParams.bottomMargin = Math.max(dp(20), systemBars.bottom + dp(14));
            card.setLayoutParams(cardParams);
            return insets;
        });
        root.post(this::updateLaunchState);
        return root;
    }

    private void beginLaunch() {
        if (!Settings.canDrawOverlays(this)) {
            waitingForOverlayPermission = true;
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
            return;
        }
        startOverlay();
    }

    private void startOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        }
        GlassOverlayService.show(this);
        updateLaunchState();
    }

    private void updateLaunchState() {
        if (action == null || status == null) {
            return;
        }
        if (Settings.canDrawOverlays(this)) {
            status.setText(R.string.launch_status_enabled);
            action.setText(R.string.launch_action_open);
        } else {
            status.setText(R.string.launch_status_permission);
            action.setText(R.string.launch_action_permission);
        }
    }

    private TextView text(String value, float size, int color, android.graphics.Typeface typeface) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(typeface);
        return view;
    }

    private android.graphics.drawable.GradientDrawable glassShape(
            int topColor, int bottomColor, int radius, int strokeColor
    ) {
        android.graphics.drawable.GradientDrawable drawable =
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                        new int[]{topColor, bottomColor}
                );
        drawable.setCornerRadius(radius);
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class LaunchBackdrop extends View {
        private final GlassPalette palette;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private LinearGradient backgroundGradient;

        LaunchBackdrop(MainActivity activity, GlassPalette palette) {
            super(activity);
            this.palette = palette;
        }

        @Override
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            super.onSizeChanged(width, height, oldWidth, oldHeight);
            backgroundGradient = new LinearGradient(0f, 0f, width, height,
                    palette.canvasTop, palette.canvasBottom, Shader.TileMode.CLAMP);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            paint.setShader(backgroundGradient);
            canvas.drawRect(0f, 0f, getWidth(), getHeight(), paint);
            paint.setShader(null);
            paint.setColor(GlassPalette.withAlpha(palette.ambientOne, 88));
            canvas.drawCircle(getWidth() * .84f, getHeight() * .16f, getWidth() * .32f, paint);
            paint.setColor(GlassPalette.withAlpha(palette.ambientTwo, 70));
            canvas.drawCircle(getWidth() * .12f, getHeight() * .88f, getWidth() * .36f, paint);
        }
    }
}
