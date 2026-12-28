package carpetagop.transport.mixin;
import carpetagop.CarpetAgopSettings;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import carpetagop.transport.*;
@Mixin(value=Entity.class)
abstract class Fluid {
    @Redirect(method="updateMovementInFluid",at=@At(value="INVOKE",target="Lnet/minecraft/fluid/FluidState;getVelocity(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d agop$flow(FluidState state,BlockView view,BlockPos pos){
        if(CarpetAgopSettings.itemEntityPhysicsOptimization && (Object)this instanceof ItemEntity it
            && (state.getFluid()==Fluids.FLOWING_WATER||state.getFluid()==Fluids.WATER))
                return Flow.LOCAL.get().read(state,view,pos);
        return state.getVelocity(view,pos);
    }
}
@Mixin(value=ItemEntity.class)
abstract class Space {
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/World;isSpaceEmpty(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Box;)Z"))
    private boolean agop$space(World w,Entity e,Box box){

        if(!CarpetAgopSettings.itemEntityPhysicsOptimization)return w.isSpaceEmpty(e,box);
        Flow f=Flow.LOCAL.get();var prev=f.active;f.active=e;boolean v;
        try{v=w.isSpaceEmpty(e,box);}finally{f.active=prev;}
        return v;
    }
}
@Mixin(value=Entity.class)
abstract class Move {
    @Shadow private Vec3d adjustMovementForCollisions(Vec3d v){throw new AssertionError();}
    @Redirect(method="move",at=@At(value="INVOKE",target="Lnet/minecraft/entity/Entity;adjustMovementForCollisions(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d agop$move(Entity e,Vec3d v){
        if(!CarpetAgopSettings.itemEntityPhysicsOptimization || !(e instanceof ItemEntity))return adjustMovementForCollisions(v);
        Flow f=Flow.LOCAL.get();var prev=f.active;f.active=e;Vec3d a;
        try{a=adjustMovementForCollisions(v);}finally{f.active=prev;}
        return a;
    }
}
@Mixin(value=ServerWorld.class)
abstract class Window {
    @Inject(method="tick",at=@At("HEAD"))
    private void agop$open(CallbackInfo ci){if(!CarpetAgopSettings.itemEntityPhysicsOptimization)return;var f=Flow.LOCAL.get(); f.reset();f.world=(ServerWorld)(Object)this;}
    @Inject(method="tick",at=@At("RETURN"))
    private void agop$close(CallbackInfo ci){if(CarpetAgopSettings.itemEntityPhysicsOptimization)Flow.LOCAL.get().world=null;}
}
@Mixin(value=WorldChunk.class)
abstract class Change {
    @Inject(method="setBlockState",at={@At("HEAD"),@At("RETURN")})
    private void agop$write(CallbackInfoReturnable<BlockState> ci){if(CarpetAgopSettings.itemEntityPhysicsOptimization)Flow.LOCAL.get().reset();}
}
