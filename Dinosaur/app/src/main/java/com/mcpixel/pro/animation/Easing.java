package com.mcpixel.pro.animation;

public enum Easing {
    LINEAR {
        @Override
        public float transform(float progress) { return progress; }
    },
    EASE_OUT_CUBIC {
        @Override
        public float transform(float progress) {
            float inverse = 1.0f - progress;
            return 1.0f - inverse * inverse * inverse;
        }
    },
    EASE_OUT_EXPO {
        @Override
        public float transform(float progress) {
            if (progress >= 1.0f) return 1.0f;
            return (float) (1.0d - Math.pow(2.0d, -10.0d * progress));
        }
    },
    EASE_OUT_ELASTIC {
        @Override
        public float transform(float progress) {
            if (progress == 0.0f || progress == 1.0f) return progress;
            double period = (2.0d * Math.PI) / 3.0d;
            return (float) (Math.pow(2.0d, -10.0f * progress)
                    * Math.sin((progress * 10.0f - 0.75f) * period) + 1.0d);
        }
    };

    public abstract float transform(float progress);

    public float apply(float progress) {
        return transform(clamp(progress));
    }

    private static float clamp(float value) {
        if (value < 0.0f) return 0.0f;
        if (value > 1.0f) return 1.0f;
        return value;
    }
}
