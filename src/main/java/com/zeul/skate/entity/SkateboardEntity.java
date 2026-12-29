package com.zeul.skate.entity;

import com.zeul.skate.registry.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class SkateboardEntity extends Entity {
    private static final TrackedData<Integer> VARIANT =
            DataTracker.registerData(SkateboardEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> OLLIE_TICKS =
            DataTracker.registerData(SkateboardEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> PUSH_TICKS =
            DataTracker.registerData(SkateboardEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> STEER_ANGLE =
            DataTracker.registerData(SkateboardEntity.class, TrackedDataHandlerRegistry.FLOAT);

    private static final DustParticleEffect BLUE_SPARK = new DustParticleEffect(new Vector3f(0.18f, 0.65f, 1.0f), 0.7f);
    private static final DustParticleEffect VIOLET_SPARK = new DustParticleEffect(new Vector3f(0.66f, 0.25f, 1.0f), 0.7f);

    private boolean inputForward;
    private boolean inputBack;
    private boolean inputLeft;
    private boolean inputRight;

    private int pushCooldown;
    private int ollieCooldown;
    public float wheelSpin;
    public float prevWheelSpin;

        public SkateboardEntity(EntityType<? extends SkateboardEntity> type, World world) {
        super(type, world);
    }

    @Override
    public float getStepHeight() {
        return 1.0F;
    }


    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(VARIANT, SkateboardVariant.ZEUL.ordinal());
        builder.add(OLLIE_TICKS, 0);
        builder.add(PUSH_TICKS, 0);
        builder.add(STEER_ANGLE, 0.0F);
    }

    public SkateboardVariant getVariant() {
        return SkateboardVariant.byOrdinal(this.dataTracker.get(VARIANT));
    }

    public void setVariant(SkateboardVariant variant) {
        this.dataTracker.set(VARIANT, variant.ordinal());
    }

    public int getOllieTicks() {
        return this.dataTracker.get(OLLIE_TICKS);
    }

    public int getPushTicks() {
        return this.dataTracker.get(PUSH_TICKS);
    }

    public float getSteerAngle() {
        return this.dataTracker.get(STEER_ANGLE);
    }

    public void updateInput(boolean forward, boolean back, boolean left, boolean right) {
        this.inputForward = forward;
        this.inputBack = back;
        this.inputLeft = left;
        this.inputRight = right;
    }

    public void triggerOllie() {
        if (!this.hasPassengers() || !this.isOnGround() || this.ollieCooldown > 0) {
            return;
        }
        SkateboardVariant variant = getVariant();
        Vec3d vel = this.getVelocity();
        double rad = Math.toRadians(this.getYaw());
        double boostX = -Math.sin(rad) * 0.08;
        double boostZ = Math.cos(rad) * 0.08;

        this.setVelocity(vel.x + boostX, variant.getOlliePower(), vel.z + boostZ);
        this.velocityDirty = true;
        this.setOnGround(false);
        this.dataTracker.set(OLLIE_TICKS, 16);
        this.ollieCooldown = 14;

        World world = this.getWorld();
        world.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BLOCK_WOOD_HIT, SoundCategory.PLAYERS, 0.85F, 1.35F);
        world.addParticle(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1, this.getZ(), 0.0, 0.04, 0.0);
    }

    @Override
    public void tick() {
        super.tick();
        this.prevWheelSpin = this.wheelSpin;

        if (this.pushCooldown > 0) this.pushCooldown--;
        if (this.ollieCooldown > 0) this.ollieCooldown--;

        int ollie = getOllieTicks();
        if (ollie > 0) this.dataTracker.set(OLLIE_TICKS, ollie - 1);

        int push = getPushTicks();
        if (push > 0) this.dataTracker.set(PUSH_TICKS, push - 1);

        SkateboardVariant variant = getVariant();
        boolean hasRider = this.hasPassengers();

        if (!this.getWorld().isClient) {
            if (!hasRider) {
                this.inputForward = false;
                this.inputBack = false;
                this.inputLeft = false;
                this.inputRight = false;
                this.dataTracker.set(STEER_ANGLE, 0.0F);
            } else {
                handleSteering(variant);
                handlePropulsion(variant);
            }
        }

        // Apply gravity
        Vec3d vel = this.getVelocity();
        double vy = vel.y - 0.065;
        if (this.isTouchingWater()) {
            vy *= 0.85;
        }
        this.setVelocity(vel.x, vy, vel.z);

        // Move and resolve collisions
        this.move(MovementType.SELF, this.getVelocity());

        // Apply surface friction / rolling resistance
        double friction = getSurfaceFriction(variant);
        Vec3d afterMove = this.getVelocity();
        double vx = afterMove.x * friction;
        double vz = afterMove.z * friction;

        // Clamp max speed
        double horizSpeed = Math.hypot(vx, vz);
        double maxSpeed = variant.getMaxSpeed();
        if (horizSpeed > maxSpeed) {
            double scale = maxSpeed / horizSpeed;
            vx *= scale;
            vz *= scale;
            horizSpeed = maxSpeed;
        }
        if (horizSpeed < 0.004 && !this.inputForward && !(variant.isMotorized() && hasRider)) {
            vx = 0.0;
            vz = 0.0;
        }

        double nextVy = this.isOnGround() && afterMove.y < 0 ? 0.0 : afterMove.y;
        this.setVelocity(vx, nextVy, vz);

        // Wheel spin animation
        this.wheelSpin += (float) (horizSpeed * 18.0);

        // Motorized board particles
        if (variant.isMotorized() && hasRider && horizSpeed > 0.05 && this.getWorld().isClient) {
            double rad = Math.toRadians(this.getYaw());
            double backX = this.getX() + Math.sin(rad) * 0.65;
            double backZ = this.getZ() - Math.cos(rad) * 0.65;
            DustParticleEffect spark = (this.age % 2 == 0) ? BLUE_SPARK : VIOLET_SPARK;
            this.getWorld().addParticle(spark, backX, this.getY() + 0.14, backZ, 0.0, 0.02, 0.0);
        }
    }

    private void handleSteering(SkateboardVariant variant) {
        float turn = 0.0F;
        if (this.inputLeft) turn -= 4.2F;
        if (this.inputRight) turn += 4.2F;

        if (turn != 0.0F) {
            this.setYaw(this.getYaw() + turn);
        } else if (this.getFirstPassenger() instanceof PlayerEntity player && variant.isMotorized()) {
            // Subtle auto-align toward player camera yaw on the motorized board
            float diff = MathHelper.wrapDegrees(player.getYaw() - this.getYaw());
            this.setYaw(this.getYaw() + MathHelper.clamp(diff * 0.18F, -5.0F, 5.0F));
        }

        float targetLean = MathHelper.clamp(turn * 2.5F, -10.5F, 10.5F);
        float currentLean = getSteerAngle();
        this.dataTracker.set(STEER_ANGLE, MathHelper.lerp(0.25F, currentLean, targetLean));
    }

    private void handlePropulsion(SkateboardVariant variant) {
        double rad = Math.toRadians(this.getYaw());
        double dirX = -Math.sin(rad);
        double dirZ = Math.cos(rad);
        Vec3d vel = this.getVelocity();

        if (variant.isMotorized()) {
            // Motorized board rides AUTOMATICALLY when mounted!
            if (this.inputBack) {
                this.setVelocity(vel.x * 0.80, vel.y, vel.z * 0.80);
            } else {
                double targetSpeed = this.inputForward ? variant.getMaxSpeed() : variant.getMaxSpeed() * 0.72;
                double targetX = dirX * targetSpeed;
                double targetZ = dirZ * targetSpeed;
                double accel = this.isOnGround() ? 0.18 : 0.06;
                this.setVelocity(
                        MathHelper.lerp(accel, vel.x, targetX),
                        vel.y,
                        MathHelper.lerp(accel, vel.z, targetZ)
                );
            }
            return;
        }

        // Real-life pushing mechanic for normal skateboards:
        // Pressing forward gives periodic realistic foot pushes!
        if (this.inputForward && this.isOnGround() && this.pushCooldown <= 0) {
            double push = variant.getPushStrength();
            this.setVelocity(vel.x + dirX * push, vel.y, vel.z + dirZ * push);
            this.pushCooldown = 14;
            this.dataTracker.set(PUSH_TICKS, 10);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BLOCK_GRAVEL_STEP, SoundCategory.PLAYERS, 0.45F, 0.9F);
        } else if (this.inputBack && this.isOnGround()) {
            // Foot brake / gentle reverse
            this.setVelocity(vel.x * 0.82 - dirX * 0.02, vel.y, vel.z * 0.82 - dirZ * 0.02);
        }
    }

    private double getSurfaceFriction(SkateboardVariant variant) {
        if (!this.isOnGround()) {
            return 0.985;
        }
        BlockPos below = this.getBlockPos().down();
        BlockState state = this.getWorld().getBlockState(below);
        if (state.isOf(Blocks.ICE) || state.isOf(Blocks.PACKED_ICE) || state.isOf(Blocks.BLUE_ICE)) {
            return 0.99;
        }
        if (state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.DIRT) || state.isOf(Blocks.SAND)) {
            return variant.getFriction() - 0.065;
        }
        return variant.getFriction();
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.shouldCancelInteraction()) {
            if (!this.getWorld().isClient) {
                dropBoardItem();
                this.discard();
            }
            return ActionResult.SUCCESS;
        }
        if (!this.getWorld().isClient && !this.hasPassengers()) {
            this.setYaw(player.getYaw());
            player.startRiding(this);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || this.isRemoved()) {
            return false;
        }
        if (!this.getWorld().isClient) {
            boolean creative = source.getAttacker() instanceof PlayerEntity p && p.isCreative();
            if (!creative) {
                dropBoardItem();
            }
            this.discard();
        }
        return true;
    }

    private void dropBoardItem() {
        Item item = ModItems.getItemForVariant(getVariant());
        this.dropStack(new ItemStack(item));
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        return new Vec3d(0.0, 0.20, 0.0);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof LivingEntity living ? living : null;
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        // Skateboards absorb small ollie landings cleanly
        if (fallDistance <= 4.0F) {
            return false;
        }
        return super.handleFallDamage(fallDistance - 2.5F, damageMultiplier, damageSource);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.contains("Variant")) {
            setVariant(SkateboardVariant.byId(nbt.getString("Variant")));
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putString("Variant", getVariant().getId());
    }
}
