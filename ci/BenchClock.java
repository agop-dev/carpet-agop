package carpetagop.mixins;
import carpetagop.FortressBench;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MinecraftServer.class)
abstract class BenchClock {
    @Inject(method="tick",at=@At("HEAD"))
    private void before(CallbackInfo ci) { FortressBench.before((MinecraftServer)(Object)this); }
    @Inject(method="tick",at=@At("RETURN"))
    private void after(CallbackInfo ci) { FortressBench.after(); }
}
