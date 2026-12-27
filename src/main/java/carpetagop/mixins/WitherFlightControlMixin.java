package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlightMoveControl.class)
public abstract class WitherFlightControlMixin extends MoveControl {
    protected WitherFlightControlMixin(MobEntity entity) {
        super(entity);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void carpetAgop$idleWither(CallbackInfo ci) {
        if (CarpetAgopSettings.stationaryWither && entity instanceof WitherEntity) {
            // Run the vanilla idle branch so that gravity and external velocity still apply.
            state = State.WAIT;
        }
    }
}
