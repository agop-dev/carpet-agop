package dev.stackcap.mixin;
import net.minecraft.server.world.ChunkTicketManager;
import net.minecraft.server.world.ServerChunkLoadingManager;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.stackcap.*;
import it.unimi.dsi.fastutil.ints.*;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ServerChunkLoadingManager.class)
abstract class TrackingMixin implements PassAccess {
    @Shadow @Final private Int2ObjectMap<?> entityTrackers;
    @Shadow public abstract ChunkTicketManager getTicketManager();
    @Unique private Object stackcap$pending;
    @Unique private TrackerPlan stackcap$plan;
    public void stackcap$approve(Object pass){stackcap$pending=pass;}

    @Inject(method={"loadEntity","unloadEntity"},at=@At("HEAD"),require=2)
    private void stackcap$reset(CallbackInfo ci) {
        // Membership changes invalidate the cached order, not the current spawn pass.
        // The next traversal consumes pending once and rebuilds from the live table,
        // checking the pass, dirty flag and tracked section for each candidate.
        if(stackcap$plan!=null){
            stackcap$plan.cancel();
            stackcap$plan=null;
        }
    }

    // Only the first vanilla traversal. Keep the entire second traversal for moved players.
    @ModifyExpressionValue(method="tickEntityMovement",require=0,at=@At(value="INVOKE",remap=false,ordinal=0,
        target="Lit/unimi/dsi/fastutil/objects/ObjectCollection;iterator()Lit/unimi/dsi/fastutil/objects/ObjectIterator;"))
    private ObjectIterator<?> stackcap$first(ObjectIterator<?> original) {
        Object pass=stackcap$pending;
        stackcap$pending=null;
        if(pass==null || !Run.enabled() || entityTrackers.getClass()!=Int2ObjectOpenHashMap.class) {
            stackcap$plan=null;
            return original;
        }
        int size=entityTrackers.size();
        if(stackcap$plan==null || !stackcap$plan.valid(pass,size)){
            stackcap$plan=TrackerPlan.build(entityTrackers,pass);
        }
        return stackcap$plan==null ? original : stackcap$plan.cursor(original,pass,getTicketManager());
    }
}
