package carpetagop.mixins;

import carpetagop.GuardianOptimization;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuardianEntity.class)
public abstract class GuardianEntityMixin extends HostileEntity {
    @Unique private boolean carpetAgop$paused;
    @Shadow abstract void setBeamTarget(int id);
    @Shadow abstract void setSpikesRetracted(boolean retracted);

    protected GuardianEntityMixin(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Inject(method = "tickMovement", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$netherMovement(CallbackInfo ci) {
        if (!GuardianOptimization.applies(this)) {
            carpetAgop$paused = false;
            return;
        }
        // Death progression and removal run in baseTick, outside tickMovement.
        if (isDead() && deathTime > 0 && !hasVehicle() && !hasPassengers()) {
            ci.cancel();
            return;
        }
        if (!carpetAgop$paused && !isAiDisabled()) {
            carpetAgop$paused = true;
            for (PrioritizedGoal goal : targetSelector.getGoals()) if (goal.isRunning()) goal.stop();
            for (PrioritizedGoal goal : goalSelector.getGoals()) if (goal.isRunning()) goal.stop();
            getNavigation().stop();
            setTarget(null);
            setBeamTarget(0);
            setSpikesRetracted(false);
            setForwardSpeed(0);
            setSidewaysSpeed(0);
            setUpwardSpeed(0);
            setJumping(false);
        }
    }

    @ModifyExpressionValue(method = "tickMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/mob/GuardianEntity;isOnGround()Z"))
    private boolean carpetAgop$skipFlop(boolean grounded) {
        return grounded && !GuardianOptimization.applies(this);
    }

    @ModifyExpressionValue(method = "damage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/mob/GuardianEntity;areSpikesRetracted()Z"))
    private boolean carpetAgop$skipThorns(boolean retracted) {
        return retracted || GuardianOptimization.applies(this);
    }

    @Override
    protected void tickCramming() {
        if (!GuardianOptimization.applies(this)) super.tickCramming();
    }
}
