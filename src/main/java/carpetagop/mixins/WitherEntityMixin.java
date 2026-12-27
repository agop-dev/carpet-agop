package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherEntity.class)
public abstract class WitherEntityMixin {
    // Only the explosion at the end of the invulnerability countdown.
    @ModifyArg(method = "mobTick", index = 6, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;createExplosion(Lnet/minecraft/entity/Entity;DDDFZLnet/minecraft/world/World$ExplosionSourceType;)Lnet/minecraft/world/explosion/Explosion;"))
    private World.ExplosionSourceType carpetAgop$preserveSpawnBlocks(World.ExplosionSourceType original) {
        return CarpetAgopSettings.stationaryWither ? World.ExplosionSourceType.NONE : original;
    }

    // Skip only the chase acceleration guard. Leave tracked targets and combat intact.
    @ModifyExpressionValue(method = "tickMovement", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/entity/boss/WitherEntity;getTrackedEntityId(I)I"))
    private int carpetAgop$skipChase(int targetId) {
        return CarpetAgopSettings.stationaryWither ? 0 : targetId;
    }

    // Both the main head and idle side heads route charged shots through this overload.
    @Inject(method = "shootSkullAt(IDDDZ)V", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$skipBlueSkull(int head, double x, double y, double z,
                                          boolean charged, CallbackInfo ci) {
        if (charged && CarpetAgopSettings.stationaryWither) {
            ci.cancel();
        }
    }
}
