package io.github.thesmoothrere.combattell.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

@Environment(EnvType.CLIENT)
public class TextParticle extends Particle {
    private final FormattedCharSequence formattedText;
    private final float textWidth;
    private final float initialScale;
    private final int color;
    private final double riseSpeed;
    private final float distanceFactor;
    private final float maxCeiling;

    private TextParticle(ClientLevel clientLevel, Vec3 pos, Vec3 velocity, Builder builder) {
        super(clientLevel, pos.x, pos.y, pos.z, velocity.x, velocity.y, velocity.z);

        Font font = Minecraft.getInstance().font;
        this.formattedText = Component.literal(builder.text).getVisualOrderText();
        this.textWidth = font.width(this.formattedText);

        this.initialScale = builder.initialScale;
        this.color = builder.color;
        this.gravity = 0.0F;
        this.lifetime = builder.lifetimeTicks;
        this.riseSpeed = builder.riseSpeed;
        this.distanceFactor = builder.distanceFactor;
        this.maxCeiling = builder.maxCeiling;
    }

    public void extract(TextParticleRenderState state, Camera camera, float partialTickTime) {
        Vec3 cameraPos = camera.position();

        float x = (float) (Mth.lerp(partialTickTime, this.xo, this.x) - cameraPos.x());
        float y = (float) (Mth.lerp(partialTickTime, this.yo, this.y) - cameraPos.y());
        float z = (float) (Mth.lerp(partialTickTime, this.zo, this.z) - cameraPos.z());

        float currentAlpha = 1.0f - ((float) this.age / (float) this.lifetime);
        currentAlpha = Math.clamp(currentAlpha, 0.0f, 1.0f);

        int packedAlpha = (int) (currentAlpha * 255.0f) << 24;
        int rgb = this.color & 0x00FFFFFF;
        int argbWithAlpha = packedAlpha | rgb;

        state.distanceFactor(this.distanceFactor)
                .maxCeiling(this.maxCeiling)
                .add(this.formattedText, this.textWidth, x, y, z, argbWithAlpha, this.initialScale);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        this.y += this.riseSpeed;
    }

    @Override
    public @NonNull ParticleRenderType getGroup() {
        return TextParticleRenderType.TEXT;
    }

    public double getX() { return this.x; }
    public double getY() { return this.y; }
    public double getZ() { return this.z; }

    // --- Static Builder Class with no-arg constructor ---
    public static class Builder {
        private ClientLevel level;
        private Vec3 pos;
        private Vec3 velocity;
        private String text;
        private Integer color; // Using wrapper to easily check if it was set

        // Defaults for optional properties
        private float initialScale = 1.0F;
        private int lifetimeTicks = 30;
        private double riseSpeed = 0.02D;
        private float distanceFactor = 0.15F;
        private float maxCeiling = 5.0F;

        public Builder() {
            // empty, use builder pattern
        }

        public Builder level(ClientLevel level) {
            this.level = level;
            return this;
        }

        public Builder position(Vec3 pos) {
            this.pos = pos;
            return this;
        }

        public Builder velocity(Vec3 velocity) {
            this.velocity = velocity;
            return this;
        }

        public Builder text(String text) {
            this.text = text;
            return this;
        }

        public Builder color(int color) {
            this.color = color;
            return this;
        }

        public Builder initialScale(float initialScale) {
            this.initialScale = initialScale;
            return this;
        }

        public Builder lifetimeTicks(int lifetimeTicks) {
            this.lifetimeTicks = lifetimeTicks;
            return this;
        }

        public Builder riseSpeed(double riseSpeed) {
            this.riseSpeed = riseSpeed;
            return this;
        }

        public Builder distanceFactor(float distanceFactor) {
            this.distanceFactor = distanceFactor;
            return this;
        }

        public Builder maxCeiling(float maxCeiling) {
            this.maxCeiling = maxCeiling;
            return this;
        }

        public TextParticle build() {
            // Fail fast if required engine properties are missing
            Objects.requireNonNull(level, "ClientLevel cannot be null");
            Objects.requireNonNull(pos, "Position Vec3 cannot be null");
            Objects.requireNonNull(velocity, "Velocity Vec3 cannot be null");
            Objects.requireNonNull(text, "Text content cannot be null");
            Objects.requireNonNull(color, "Text color must be declared");

            return new TextParticle(this.level, this.pos, this.velocity, this);
        }
    }
}
