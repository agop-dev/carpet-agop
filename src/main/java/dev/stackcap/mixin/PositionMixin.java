package dev.stackcap.mixin;
import net.minecraft.entity.Entity;
import dev.stackcap.Tracked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=Entity.class)
abstract class PositionMixin {
    // Only a block change matters. The write is conditional inside setPosRaw.
    @Inject(method="setPos(DDD)V",at=@At(value="FIELD",opcode=181,
        target="Lnet/minecraft/entity/Entity;blockPos:Lnet/minecraft/util/math/BlockPos;"))
    private void stackcap$move(CallbackInfo ci) {
        if (this instanceof Tracked t) t.stackcap$invalidate();
    }

    @Inject(method={"dismountVehicle","setWorld"},at=@At("HEAD"))
    private void stackcap$detach(CallbackInfo ci) {
        if (this instanceof Tracked t) t.stackcap$invalidate();
    }

    @Inject(method="startRiding(Lnet/minecraft/entity/Entity;Z)Z",at=@At("HEAD"))
    private void stackcap$ride(CallbackInfoReturnable<Boolean> cir) {
        if (this instanceof Tracked t) t.stackcap$invalidate();
    }
}
