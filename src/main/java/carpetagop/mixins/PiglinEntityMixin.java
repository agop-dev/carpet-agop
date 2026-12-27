package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LocalDifficulty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiglinEntity.class)
public abstract class PiglinEntityMixin {
    @Inject(method = "initEquipment", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$skipSpawnArmor(Random random, LocalDifficulty localDifficulty, CallbackInfo ci) {
        if (CarpetAgopSettings.piglinSpawnsWithoutArmor) {
            ci.cancel();
        }
    }
}
