package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(WitherSkullEntity.class)
public abstract class WitherSkullEntityMixin {
    @ModifyArg(method = "onCollision", index = 6, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;createExplosion(Lnet/minecraft/entity/Entity;DDDFZLnet/minecraft/world/World$ExplosionSourceType;)Lnet/minecraft/world/explosion/Explosion;"))
    private World.ExplosionSourceType carpetAgop$preserveBlocks(World.ExplosionSourceType original) {
        if (CarpetAgopSettings.stationaryWither && !((WitherSkullEntity) (Object) this).isCharged()) {
            return World.ExplosionSourceType.NONE;
        }
        return original;
    }
}
