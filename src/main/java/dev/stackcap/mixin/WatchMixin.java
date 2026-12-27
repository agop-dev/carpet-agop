package dev.stackcap.mixin;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.WardenEntity;
import dev.stackcap.*;
import org.spongepowered.asm.mixin.*;

@Mixin(value={WardenEntity.class,WitherEntity.class})
abstract class WatchMixin implements Tracked {
    @Unique private Batch stackcap$batch;
    public Batch stackcap$token() { return stackcap$batch; }
    public void stackcap$watch(Batch batch) {
        if (stackcap$batch != null && stackcap$batch != batch) stackcap$batch.invalidate();
        stackcap$batch = batch;
    }
    public void stackcap$invalidate() {
        if (stackcap$batch != null) {
            stackcap$batch.invalidate();
            stackcap$batch = null;
        }
    }
}
