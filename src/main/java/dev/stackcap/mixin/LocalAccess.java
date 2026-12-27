package dev.stackcap.mixin;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.SpawnDensityCapper;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.*;

@Mixin(value=SpawnDensityCapper.class)
public interface LocalAccess {
    @Accessor("playersToDensityCap") Map<ServerPlayerEntity, ?> stackcap$players();
    @Invoker("getMobSpawnablePlayers") List<ServerPlayerEntity> stackcap$near(ChunkPos pos);
}
