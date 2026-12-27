package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.entity.mob.WardenEntity$VibrationCallback")
public abstract class WardenVibrationMixin {
    @Inject(method = "accepts", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$ignoreVibration(CallbackInfoReturnable<Boolean> cir) {
        if (CarpetAgopSettings.wardenNoAI) {
            cir.setReturnValue(false);
        }
    }
}
