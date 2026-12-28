package carpetagop.mixins;

import net.minecraft.entity.ai.brain.Brain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Brain.class)
public interface BarterBrainAccess {
    @Invoker("tickMemories")
    void carpetAgop$tickMemories();
}
