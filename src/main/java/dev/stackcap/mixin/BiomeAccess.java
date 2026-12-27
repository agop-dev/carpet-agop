package dev.stackcap.mixin;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value=SpawnHelper.class)
public interface BiomeAccess {
    @Invoker("getBiomeDirectly")
    static Biome stackcap$biome(BlockPos pos,Chunk chunk) {throw new AssertionError();}
}
