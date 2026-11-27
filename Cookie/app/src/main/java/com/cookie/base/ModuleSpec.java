package com.cookie.base;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Mutable view state for the in-panel modular control surface. */
public final class ModuleSpec {
    public final String title;
    public boolean enabled;
    public boolean expanded;
    public final String sliderLabel;
    public final int minimum;
    public final int maximum;
    public int value;
    public int delayValue;
    public final String menuLabel;
    public String selectedOption;
    public final List<String> options;
    public final boolean appearanceControl;

    public ModuleSpec(
            String title,
            boolean enabled,
            String sliderLabel,
            int minimum,
            int maximum,
            int value,
            String menuLabel,
            String selectedOption,
            boolean appearanceControl,
            String... options
    ) {
        this.title = title;
        this.enabled = enabled;
        this.sliderLabel = sliderLabel;
        this.minimum = minimum;
        this.maximum = maximum;
        this.value = value;
        this.delayValue = Math.max(0, Math.min(100, value * 10));
        this.menuLabel = menuLabel;
        this.selectedOption = selectedOption;
        this.appearanceControl = appearanceControl;
        this.options = new ArrayList<>(Arrays.asList(options));
    }

    public static Map<String, List<ModuleSpec>> createCatalog() {
        Map<String, List<ModuleSpec>> catalog = new LinkedHashMap<>();
        catalog.put("Combat", Arrays.asList(
                initiallyExpanded(new ModuleSpec("KillAura", false, "Range", 1, 6, 4,
                        "Mode", "Legit", false, "Legit", "Balanced", "Focused")),
                new ModuleSpec("Target Assist", true, "Radius", 1, 8, 3,
                        "Priority", "Distance", false, "Distance", "Health", "Angle"),
                new ModuleSpec("Velocity", false, "Strength", 0, 100, 65,
                        "Profile", "Soft", false, "Soft", "Balanced", "Full")
        ));
        catalog.put("Movement", Arrays.asList(
                initiallyExpanded(new ModuleSpec("Sprint", true, "Delay", 0, 350, 80,
                        "Mode", "Smart", false, "Smart", "Hold", "Always")),
                new ModuleSpec("Step", false, "Height", 1, 3, 1,
                        "Mode", "Smooth", false, "Smooth", "Instant"),
                new ModuleSpec("Glide", false, "Speed", 1, 10, 5,
                        "Profile", "Subtle", false, "Subtle", "Balanced", "Free")
        ));
        catalog.put("Render", Arrays.asList(
                initiallyExpanded(new ModuleSpec("Full Bright", true, "Intensity", 0, 100, 84,
                        "Tone", "Natural", false, "Natural", "Warm", "Cool")),
                new ModuleSpec("Name Tags", false, "Distance", 8, 160, 48,
                        "Detail", "Minimal", false, "Minimal", "Standard", "Extended"),
                new ModuleSpec("HUD Layout", true, "Scale", 70, 130, 100,
                        "Alignment", "Balanced", false, "Balanced", "Compact", "Wide")
        ));
        catalog.put("Player", Arrays.asList(
                initiallyExpanded(new ModuleSpec("Auto Tool", true, "Delay", 0, 400, 120,
                        "Preference", "Smart", false, "Smart", "Fast", "Safe")),
                new ModuleSpec("Inventory Sort", false, "Interval", 1, 12, 4,
                        "Order", "Utility", false, "Utility", "Value", "Type"),
                new ModuleSpec("Safe Walk", false, "Threshold", 1, 5, 2,
                        "Mode", "Edge", false, "Edge", "Cautious")
        ));
        catalog.put("World", Arrays.asList(
                initiallyExpanded(new ModuleSpec("Scaffold", false, "Reach", 1, 6, 3,
                        "Mode", "Assist", false, "Assist", "Precision", "Stable")),
                new ModuleSpec("Fast Place", false, "Rate", 1, 20, 8,
                        "Profile", "Measured", false, "Measured", "Quick", "Careful"),
                new ModuleSpec("Auto Mine", false, "Range", 1, 8, 4,
                        "Strategy", "Nearest", false, "Nearest", "Priority", "Route")
        ));
        ModuleSpec appearance = new ModuleSpec("Appearance", true, "Glass", 0, 100, 86,
                "Theme", "System", true, "Light", "Dark", "System");
        appearance.expanded = true;
        catalog.put("Misc", Arrays.asList(
                appearance,
                new ModuleSpec("Touch Feedback", true, "Response", 0, 100, 72,
                        "Haptics", "Soft", false, "Off", "Soft", "Defined"),
                new ModuleSpec("Compact Labels", false, "Density", 0, 100, 45,
                        "Spacing", "Comfortable", false, "Compact", "Comfortable", "Open")
        ));
        return catalog;
    }

    private static ModuleSpec initiallyExpanded(ModuleSpec module) {
        module.expanded = true;
        return module;
    }
}
