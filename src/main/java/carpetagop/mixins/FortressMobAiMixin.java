package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WitherSkeletonEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class FortressMobAiMixin {
    @Shadow @Final protected GoalSelector goalSelector;
    @Shadow @Final protected GoalSelector targetSelector;
    @Unique private boolean carpetAgop$fortressPaused;

    @Unique
    private static void carpetAgop$stopActiveGoals(GoalSelector selector) {
        for (PrioritizedGoal goal : selector.getGoals()) {
            if (goal.isRunning()) goal.stop();
        }
    }

    @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$pauseFortressAi(CallbackInfo ci) {
        MobEntity mob = (MobEntity) (Object) this;
        if (!(CarpetAgopSettings.witherSkeletonNoAI && mob.getClass() == WitherSkeletonEntity.class)
                && !(CarpetAgopSettings.blazeNoAI && mob.getClass() == BlazeEntity.class)) {
            carpetAgop$fortressPaused = false;
            return;
        }
        var dimension = mob.getWorld().getRegistryKey();
        if (dimension != World.NETHER && dimension != World.OVERWORLD) {
            carpetAgop$fortressPaused = false;
            return;
        }

        if (!carpetAgop$fortressPaused) {
            // Stopping the active attack goal also ends a blaze's charged state.
            carpetAgop$stopActiveGoals(goalSelector);
            carpetAgop$stopActiveGoals(targetSelector);
            mob.getVisibilityCache().clear();
            mob.setAttacking(false);
            carpetAgop$fortressPaused = true;
        }
        if (mob.getTarget() != null) mob.setTarget(null);
        if (!mob.getNavigation().isIdle()) mob.getNavigation().stop();
        mob.setJumping(false);
        mob.setForwardSpeed(0);
        mob.setSidewaysSpeed(0);
        mob.setUpwardSpeed(0);
        // Vanilla increments this inside tickNewAi. Leave velocity and travel untouched.
        mob.setDespawnCounter(mob.getDespawnCounter() + 1);
        ci.cancel();
    }
}
