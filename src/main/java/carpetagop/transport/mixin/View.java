package carpetagop.transport.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import carpetagop.transport.*;
import java.util.*;
@Pseudo
@Mixin(targets="net.caffeinemc.mods.lithium.common.tracking.entity.SectionedEntityMovementTracker",remap=false)
public interface View {
    @Accessor("sortedSections") ArrayList<?> agop$sections();
    @Accessor("sectionVisible") boolean[] agop$visible();
    @Accessor("clazz") Class<?> agop$type();
}
