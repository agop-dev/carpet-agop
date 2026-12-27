package dev.stackcap.mixin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.world.SpawnDensityCapper;
import net.minecraft.world.SpawnHelper;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.stackcap.Run;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Iterator;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value=SpawnHelper.class)
abstract class SpawnMixin {
    @Shadow @Final private static int CHUNK_AREA;
    @ModifyExpressionValue(method="setupSpawn",require=0,at=@At(value="INVOKE",remap=false,
        target="Ljava/lang/Iterable;iterator()Ljava/util/Iterator;"))
    private static Iterator<Entity> stackcap$scope(Iterator<Entity> it,
            @Local(argsOnly=true) int chunks, @Local(argsOnly=true) SpawnDensityCapper local,
            @Local(argsOnly=true) SpawnHelper.ChunkSource query,
            @Local Object2IntOpenHashMap<SpawnGroup> counts) {
        if (!Run.enabled() || !Run.supported(it)) return it;
        return new Run(it,local,query,counts,SpawnGroup.MONSTER.getCapacity()*chunks/CHUNK_AREA);
    }
}
