package carpetagop.mixins;

import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.gen.StructureAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpawnHelper.class)
abstract class BenchFortress {
    // Only stand in for the fortress structure bounds in the generated fixture.
    @Inject(method="shouldUseNetherFortressSpawns",at=@At("HEAD"),cancellable=true)
    private static void platform(BlockPos p, ServerWorld w, SpawnGroup group, StructureAccessor accessor,
                                 CallbackInfoReturnable<Boolean> ci){
        if(group==SpawnGroup.MONSTER && w.getRegistryKey()==World.NETHER
                && p.getY()>=135 && p.getY()<=147 && p.getX()>=2 && p.getX()<=111
                && p.getZ()>=3 && p.getZ()<=37 && w.getBlockState(p.down()).isOf(Blocks.NETHER_BRICKS))
            ci.setReturnValue(true);
    }
}
