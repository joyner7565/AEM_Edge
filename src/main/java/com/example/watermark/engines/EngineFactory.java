package com.example.watermark.engines;

import com.example.watermark.core.WatermarkEngine;
import java.util.ServiceLoader;

public final class EngineFactory {
    private EngineFactory() {}

    public static WatermarkEngine create(String engineClassName) {
        if (engineClassName != null && !engineClassName.isBlank()) {
            try {
                Class<?> clazz = Class.forName(engineClassName);
                if (!WatermarkEngine.class.isAssignableFrom(clazz)) {
                    throw new IllegalArgumentException("Class does not implement WatermarkEngine: " + engineClassName);
                }
                return (WatermarkEngine) clazz.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new IllegalArgumentException("Failed to instantiate engine class: " + engineClassName + ", " + e.getMessage(), e);
            }
        }

        // Try default vendor adapter if present on classpath
        try {
            return new VendorWatermarkEngine();
        } catch (Throwable ignored) {
            // Fall through to fallback engine
        }

        // Try ServiceLoader-based discovery
        try {
            ServiceLoader<WatermarkEngine> loader = ServiceLoader.load(WatermarkEngine.class);
            for (WatermarkEngine engine : loader) {
                return engine;
            }
        } catch (Throwable ignored) {
            // Fall through to fallback
        }

        // Fallback no-op engine that throws with guidance
        return new FallbackWatermarkEngine();
    }
}
