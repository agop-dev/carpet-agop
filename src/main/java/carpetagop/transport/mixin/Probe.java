package carpetagop.transport.mixin;
import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.collection.TypeFilterableList;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.entity.EntityTrackingSection;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import carpetagop.transport.*;
import java.util.*;
@Mixin(value=World.class)
abstract class Phase {
    @Inject(method="tickBlockEntities",at=@At("HEAD"))
    private void agop$start(CallbackInfo ci){if(CarpetAgopSettings.hopperPickupOptimization){Area.epoch++;Area.open=Thread.currentThread();}}
    @Inject(method="tickBlockEntities",at=@At("RETURN"))
    private void agop$end(CallbackInfo ci){Area.open=null;}
}
@Mixin(value=Entity.class)
abstract class Bounds {
    @Inject(method="setBoundingBox",at=@At("RETURN"))
    private void agop$move(CallbackInfo ci){if(Area.open!=null && (Object)this instanceof ItemEntity)Area.epoch++;}
}
@Mixin(value=EntityTrackingSection.class)
abstract class Section implements Area.Index {
    @Shadow @Final private TypeFilterableList<Entity> collection;
    @Unique private Area agop$area;
    @Inject(method="add",at=@At("RETURN"))
    private void agop$add(CallbackInfo ci){if(agop$area!=null)agop$area.invalidate();}
    @Inject(method="remove",at=@At("RETURN"))
    private void agop$del(CallbackInfoReturnable<Boolean> ci){if(agop$area!=null)agop$area.invalidate();}
    public Area area(){
        if(agop$area==null)agop$area=new Area();
        return agop$area.prepare(collection);
    }
}
@Pseudo
@Mixin(targets="net.caffeinemc.mods.lithium.common.tracking.entity.SectionedItemEntityMovementTracker",remap=false)
abstract class Probe {
    @Inject(method="getEntities",at=@At("HEAD"),cancellable=true)
    private void agop$empty(Box b,CallbackInfoReturnable<List<?>> cir){
        if(Area.open!=Thread.currentThread())return;
        View view=(View)(Object)this;
        int x=(int)b.minX,y=(int)b.maxY-2,z=(int)b.minZ;
        if(view.agop$type()!=ItemEntity.class||b.minX!=x||b.minZ!=z||b.minY!=y+0.6875||b.maxX!=x+1||b.maxZ!=z+1||b.maxY!=y+2)return;
        var sections=view.agop$sections();var visible=view.agop$visible();
        int k=Area.bucket(x,z);
        List<ItemEntity> result=Collections.emptyList();
        for(int i=0;i<sections.size();i++)if(visible[i]){
            result=((Area.Index)sections.get(i)).area().collect(k,b,result);
            if(result==null)return;
        }
        cir.setReturnValue(result);
    }
}
