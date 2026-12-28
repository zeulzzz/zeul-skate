package com.zeul.skate.entity;

import com.zeul.skate.ZeulSkateMod;
import net.minecraft.util.Identifier;

public enum SkateboardVariant {
    ZEUL("zeul", 0.44, 0.145, 0.57, 0.962, false),
    HAWK_SKULL("hawk_skull", 0.45, 0.15, 0.59, 0.962, false),
    HAWK_FALCON("hawk_falcon", 0.46, 0.155, 0.59, 0.964, false),
    HAWK_POWELL("hawk_powell", 0.43, 0.145, 0.58, 0.962, false),
    HAWK_PRO_GOLD("hawk_pro_gold", 0.48, 0.165, 0.63, 0.966, false),
    MOTORIZED("motorized", 0.50, 0.16, 0.56, 0.945, true);

    private final String id;
    private final double maxSpeed;
    private final double pushStrength;
    private final double olliePower;
    private final double friction;
    private final boolean motorized;
    private final Identifier texture;

    SkateboardVariant(String id, double maxSpeed, double pushStrength, double olliePower, double friction, boolean motorized) {
        this.id = id;
        this.maxSpeed = maxSpeed;
        this.pushStrength = pushStrength;
        this.olliePower = olliePower;
        this.friction = friction;
        this.motorized = motorized;
        this.texture = ZeulSkateMod.id("textures/entity/skateboard_" + id + ".png");
    }

    public String getId() {
        return id;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getPushStrength() {
        return pushStrength;
    }

    public double getOlliePower() {
        return olliePower;
    }

    public double getFriction() {
        return friction;
    }

    public boolean isMotorized() {
        return motorized;
    }

    public Identifier getTexture() {
        return texture;
    }

    public static SkateboardVariant byOrdinal(int ordinal) {
        SkateboardVariant[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return ZEUL;
        }
        return values[ordinal];
    }

    public static SkateboardVariant byId(String id) {
        for (SkateboardVariant v : values()) {
            if (v.id.equals(id)) {
                return v;
            }
        }
        return ZEUL;
    }
}
