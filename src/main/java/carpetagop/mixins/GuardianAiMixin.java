package carpetagop.mixins;

import carpetagop.GuardianOptimization;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class GuardianAiMixin {
    // Keep voluntary movement enabled so vanilla travel still applies gravity.
    @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$skipGuardianGoals(CallbackInfo ci) {
        if (!GuardianOptimization.applies(this)) return;
        GuardianEntity guardian = (GuardianEntity) (Object) this;
        guardian.setDespawnCounter(guardian.getDespawnCounter() + 1);
        ci.cancel();
    }
}
