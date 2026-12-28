package carpetagop.mixins;

import net.minecraft.entity.mob.PiglinBrain;
import net.minecraft.entity.mob.PiglinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PiglinBrain.class)
public interface PiglinBarterAccess {
    @Invoker("consumeOffHandItem")
    static void carpetAgop$finishBarter(PiglinEntity piglin, boolean barter) {
        throw new AssertionError();
    }
}
