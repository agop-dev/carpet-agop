package dev.stackcap.mixin;
import net.minecraft.entity.SpawnGroup;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets="net.minecraft.world.SpawnDensityCapper$DensityCap")
public interface CountAccess {
    @Accessor("spawnGroupsToDensity") Object2IntMap<SpawnGroup> stackcap$counts();
}
