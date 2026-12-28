package carpetagop.mixins;

import carpetagop.GuardianOptimization;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class GuardianWaterMixin {
    @ModifyVariable(method = "updateMovementInFluid", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double carpetAgop$waterPush(double value, TagKey<Fluid> tag, double strength) {
        return tag == FluidTags.WATER && GuardianOptimization.applies(this) ? 0.0 : value;
    }
}
