package carpetagop;

import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.world.World;

public final class GuardianOptimization {
    private GuardianOptimization() {}

    public static boolean applies(Object entity) {
        return CarpetAgopSettings.netherGuardianOptimization
                && entity.getClass() == GuardianEntity.class
                && ((GuardianEntity) entity).getWorld().getRegistryKey() == World.NETHER;
    }
}
