package dev.stackcap.mixin;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.ChunkSectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(targets="net.minecraft.server.world.ServerChunkLoadingManager$EntityTracker")
public interface TrackerView {
    @Accessor("entity") Entity stackcap$entity();
    @Accessor("trackedSection") ChunkSectionPos stackcap$last();
}
