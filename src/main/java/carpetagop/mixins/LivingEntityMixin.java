package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.passive.PigEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "canBreatheInWater", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$breatheUnderwater(CallbackInfoReturnable<Boolean> cir) {
        if (CarpetAgopSettings.pigsDontDrown && (Object) this instanceof PigEntity) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$noDrownDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (CarpetAgopSettings.pigsDontDrown && (Object) this instanceof PigEntity && source.isOf(DamageTypes.DROWN)) {
            cir.setReturnValue(false);
        }
    }
}