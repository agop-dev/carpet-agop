package carpetagop.mixins;

import carpetagop.SwordRoom;
import net.minecraft.entity.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(ServerWorld.class)
abstract class BenchItems {
    @Inject(method="spawnEntity",at=@At("RETURN"))
    private void recordItem(Entity e,CallbackInfoReturnable<Boolean> ci) {
        if(ci.getReturnValueZ()) SwordRoom.item((ServerWorld)(Object)this,e);
    }
}

@Mixin(ExperienceOrbEntity.class)
abstract class BenchXp {
    @Inject(method="spawn",at=@At("HEAD"))
    private static void recordXp(ServerWorld w,Vec3d pos,int amount,CallbackInfo ci) {
        SwordRoom.experience(w,pos,amount);
    }
}
