package com.example.watermark.core;

import java.awt.Color;
import java.util.Objects;

public final class WatermarkOptions {
    public enum Position {
        TOP_LEFT, TOP_CENTER, TOP_RIGHT,
        CENTER_LEFT, CENTER, CENTER_RIGHT,
        BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT
    }

    private final float opacity; // 0.0 - 1.0
    private final float rotationDegrees; // rotation in degrees
    private final Position position;
    private final float scale; // relative scale; 1.0 means original size
    private final Color color;

    private WatermarkOptions(float opacity, float rotationDegrees, Position position, float scale, Color color) {
        this.opacity = opacity;
        this.rotationDegrees = rotationDegrees;
        this.position = Objects.requireNonNull(position, "position");
        this.scale = scale;
        this.color = color;
    }

    public float getOpacity() { return opacity; }
    public float getRotationDegrees() { return rotationDegrees; }
    public Position getPosition() { return position; }
    public float getScale() { return scale; }
    public Color getColor() { return color; }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private float opacity = 0.15f;
        private float rotationDegrees = 0f;
        private Position position = Position.CENTER;
        private float scale = 1.0f;
        private Color color = new Color(0, 0, 0);

        public Builder opacity(float opacity) { this.opacity = opacity; return this; }
        public Builder rotationDegrees(float rotationDegrees) { this.rotationDegrees = rotationDegrees; return this; }
        public Builder position(Position position) { this.position = position; return this; }
        public Builder scale(float scale) { this.scale = scale; return this; }
        public Builder color(Color color) { this.color = color; return this; }
        public WatermarkOptions build() { return new WatermarkOptions(opacity, rotationDegrees, position, scale, color); }
    }
}
