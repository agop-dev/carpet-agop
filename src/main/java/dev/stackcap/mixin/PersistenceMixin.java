package dev.stackcap.mixin;
import net.minecraft.entity.mob.MobEntity;
import dev.stackcap.Tracked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=MobEntity.class)
abstract class PersistenceMixin {
    // All three vanilla writers of Mob.persistenceRequired, including NBT reload.
    @Inject(method={"readCustomDataFromNbt","equipLootStack","setPersistent"},at=@At("HEAD"),require=3)
    private void stackcap$status(CallbackInfo ci) {
        if (this instanceof Tracked t) t.stackcap$invalidate();
    }
}
