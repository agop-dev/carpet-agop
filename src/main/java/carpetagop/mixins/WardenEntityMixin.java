package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.world.World;
import net.minecraft.world.event.Vibrations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WardenEntity.class)
public abstract class WardenEntityMixin extends HostileEntity {
    protected WardenEntityMixin(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    // Gate AI execution without changing the NoAI flag that MobEntity saves.
    @Override
    public boolean canMoveVoluntarily() {
        return !CarpetAgopSettings.wardenNoAI && super.canMoveVoluntarily();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void carpetAgop$clearInputs(CallbackInfo ci) {
        if (CarpetAgopSettings.wardenNoAI) {
            setForwardSpeed(0);
            setSidewaysSpeed(0);
            setUpwardSpeed(0);
            setJumping(false);
        }
    }

    @ModifyExpressionValue(method = {"damage", "pushAway", "increaseAngerAt(Lnet/minecraft/entity/Entity;IZ)V"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/mob/WardenEntity;isAiDisabled()Z"))
    private boolean carpetAgop$ignoreProvocation(boolean disabled) {
        return disabled || CarpetAgopSettings.wardenNoAI;
    }

    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/event/Vibrations$Ticker;tick(Lnet/minecraft/world/World;Lnet/minecraft/world/event/Vibrations$ListenerData;Lnet/minecraft/world/event/Vibrations$Callback;)V"))
    private boolean carpetAgop$tickVibrations(World world, Vibrations.ListenerData data, Vibrations.Callback callback) {
        return !CarpetAgopSettings.wardenNoAI;
    }
}
