package carpetagop.transport.mixin;
import carpetagop.CarpetAgopSettings;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import carpetagop.transport.*;
import com.google.common.collect.AbstractIterator;
@Pseudo
@Mixin(targets="net.caffeinemc.mods.lithium.common.entity.movement.ChunkAwareBlockCollisionSweeper",remap=false)
abstract class Sweep extends AbstractIterator<VoxelShape>{
    @Shadow @Final private World world;
    @Shadow @Final private Box box;
    @Shadow @Final private VoxelShape shape;
    @Shadow @Final private ShapeContext context;
    @Shadow @Final private boolean hideLastCollision;
    @Shadow private VoxelShape maxShape;
    @Shadow private static VoxelShape getCollidedShape(Box b,VoxelShape s,VoxelShape a,int x,int y,int z){throw new AssertionError();}
    @Unique private int agop$cursor,agop$rank=-1;
    @Unique private Geometry agop$g;
    @Shadow @Final private int minX,minY,minZ,maxX,maxY,maxZ;
    @Inject(method="computeNext()Lnet/minecraft/class_265;",at=@At("HEAD"),cancellable=true)
    private void agop$shared(CallbackInfoReturnable<VoxelShape> cir){
        if(!CarpetAgopSettings.itemEntityPhysicsOptimization || agop$cursor<0)return;
        if(agop$g==null){
            agop$cursor=-1;
            if(!(context instanceof EntityShapeContext ctx)||!(ctx.getEntity() instanceof ItemEntity it)||it!=Flow.LOCAL.get().active)return;
            agop$g=Geometry.get(world,context,minX,minY,minZ,maxX,maxY,maxZ);
            if(agop$g==null)return;
            agop$cursor=0;
        }
        Geometry g=agop$g;
        while(agop$cursor<g.n){
            int i=agop$cursor++,x=g.xs[i],y=g.ys[i],z=g.zs[i];
            var hit=getCollidedShape(box,shape,g.shapes[i],x,y,z);
            if(hit==null)continue;
            int rank=(z-minZ+1)*16+(y-minY+1)*4+x-minX+1;
            if(rank>agop$rank){agop$rank=rank;var prev=maxShape;maxShape=hit;hit=prev;}
            if(hit!=null){cir.setReturnValue(hit);return;}
        }
        if(!hideLastCollision&&maxShape!=null){cir.setReturnValue(maxShape);maxShape=null;return;}
        cir.setReturnValue(endOfData());
    }
}
