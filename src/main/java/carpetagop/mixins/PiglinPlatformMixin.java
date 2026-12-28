package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.mob.AbstractPiglinEntity;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.Optional;

@Mixin(PiglinEntity.class)
public abstract class PiglinPlatformMixin extends AbstractPiglinEntity {
    @Unique private static final int NEIGHBORS = 9;
    @Unique private boolean carpetAgop$platform;

    protected PiglinPlatformMixin(EntityType<? extends AbstractPiglinEntity> type, World world) {
        super(type, world);
    }

    @Unique private ArrayList<PiglinEntity> carpetAgop$nearby;
    @Unique private Predicate<PiglinEntity> carpetAgop$matches;
    @Unique private Vec3d carpetAgop$center;
    @Unique private Box carpetAgop$bounds;

    @Unique
    private boolean carpetAgop$inCluster() {
        if (!CarpetAgopSettings.piglinBarteringPlatform || !isAdult() || !isAlive()) return false;
        if (carpetAgop$nearby == null) {
            carpetAgop$nearby = new ArrayList<>(NEIGHBORS);
            carpetAgop$matches = p -> p != (Object) this && p.isAlive() && p.isAdult() && squaredDistanceTo(p) <= 1.0;
        }
        // Only reuse the immutable query box. Membership must be checked every tick.
        Vec3d center = getPos();
        if (center != carpetAgop$center) {
            carpetAgop$center = center;
            carpetAgop$bounds = Box.of(center, 2.000002, 2.000002, 2.000002);
        }
        try {
            getWorld().collectEntitiesByType(EntityType.PIGLIN, carpetAgop$bounds,
                    carpetAgop$matches, carpetAgop$nearby, NEIGHBORS);
            return carpetAgop$nearby.size() == NEIGHBORS;
        } finally {
            carpetAgop$nearby.clear();
        }
    }

    @Unique
    private boolean carpetAgop$skipPhysics() {
        return carpetAgop$platform && CarpetAgopSettings.piglinBarteringPlatform
                && isAlive() && isAdult() && !hasVehicle();
    }

    @Override
    public void travel(Vec3d input) {
        // Let gravity, fluids and external impulses continue to move the piglin.
        if (carpetAgop$skipPhysics() && isOnGround() && !isTouchingWater() && !isInLava()
                && getVelocity().horizontalLengthSquared() == 0.0 && getVelocity().y <= 0.0
                && getY() == getBlockY() && getWorld().getBlockState(getBlockPos().down())
                        .isFullCube(getWorld(), getBlockPos().down())) {
            return;
        }
        super.travel(input);
    }

    @Override
    protected void tickCramming() {
        if (!carpetAgop$skipPhysics()) super.tickCramming();
    }

    @Inject(method = "mobTick", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$tradeOnly(CallbackInfo ci) {
        if (!carpetAgop$inCluster()) {
            carpetAgop$platform = false;
            return;
        }
        PiglinEntity piglin = (PiglinEntity) (Object) this;
        Brain<PiglinEntity> brain = piglin.getBrain();
        if (!carpetAgop$platform) {
            carpetAgop$platform = true;
            brain.stopAllTasks((ServerWorld) getWorld(), piglin);
            brain.forget(MemoryModuleType.WALK_TARGET);
            brain.forget(MemoryModuleType.ATTACK_TARGET);
            brain.forget(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
            getNavigation().stop();
            setAttacking(false);
            piglin.setCharging(false);
            piglin.setDancing(false);
        }
        setForwardSpeed(0);
        setSidewaysSpeed(0);
        setUpwardSpeed(0);
        setJumping(false);

        // Expire vanilla admiration and cooldowns even while sensors and tasks are paused.
        ((BarterBrainAccess) brain).carpetAgop$tickMemories();
        ItemStack stack = getOffHandStack();
        if (!stack.isEmpty() && !stack.isOf(Items.SHIELD) && !brain.hasMemoryModule(MemoryModuleType.ADMIRING_ITEM)) {
            if (stack.isOf(Items.GOLD_INGOT)) {
                PlayerEntity closest = null;
                double best = 256.0;
                for (PlayerEntity player : getWorld().getPlayers()) {
                    double distance = squaredDistanceTo(player);
                    if (!player.isSpectator() && distance < best && Sensor.testTargetPredicate(this, player)) {
                        closest = player;
                        best = distance;
                    }
                }
                brain.remember(MemoryModuleType.NEAREST_VISIBLE_PLAYER, Optional.ofNullable(closest));
            }
            PiglinBarterAccess.carpetAgop$finishBarter(piglin, true);
        }
        super.mobTick();
        ci.cancel();
    }

    @Inject(method = "canGather", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$goldOnly(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (carpetAgop$platform && CarpetAgopSettings.piglinBarteringPlatform && !stack.isOf(Items.GOLD_INGOT)) {
            cir.setReturnValue(false);
        }
    }
}
