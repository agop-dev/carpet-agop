package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.vehicle.*;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class CartPassengerMixin {
    @Shadow protected abstract void tryCheckBlockCollision();

    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void agop$passengerMotion(MovementType type, Vec3d delta, CallbackInfo ci) {
        if (!CarpetAgopSettings.minecartPassengerPhysics || type != MovementType.SELF) return;
        Entity self = (Entity) (Object) this;
        Entity vehicle = self.getVehicle();
        if (vehicle == null || self.getWorld().isClient || self.getWorld().getRegistryKey() != World.NETHER) return;
        if (self instanceof BoatEntity boat) {
            if (self.getType() != EntityType.BOAT || boat.hasPlayerRider()) return;
        } else {
            EntityType<?> kind = self.getType();
            if (kind != EntityType.BLAZE && kind != EntityType.WITHER_SKELETON
                    && kind != EntityType.SKELETON && kind != EntityType.ZOMBIFIED_PIGLIN) return;
            if (vehicle instanceof BoatEntity boat) {
                if (boat.hasPlayerRider()) return;
                vehicle = boat.getVehicle();
            }
        }
        if (!(vehicle instanceof MinecartEntity) || vehicle.getType() != EntityType.MINECART
                || vehicle.hasVehicle() || !vehicle.isAlive() || !self.isAlive()
                || self.noClip || self.isTouchingWater() || self.isInLava() || self.isOnFire()
                || self.portalManager != null || delta.lengthSquared() > 0.0625) return;
        // tickRiding resets motion before the tick and places riders at the vehicle afterwards.
        // Keep block callbacks; do not intercept piston pushes or the cart's own movement.
        tryCheckBlockCollision();
        ci.cancel();
    }

    @Inject(method = "tickRiding", at = @At("HEAD"), cancellable = true)
    private void agop$fastRide(CallbackInfo ci) {
        if (!CarpetAgopSettings.minecartPassengerPhysics) return;
        Entity self = (Entity) (Object) this;
        if (!(self instanceof MobEntity mob) || self.getWorld().isClient
                || self.getWorld().getRegistryKey() != World.NETHER) return;
        EntityType<?> kind = mob.getType();
        if (kind != EntityType.BLAZE && kind != EntityType.WITHER_SKELETON
                && kind != EntityType.SKELETON && kind != EntityType.ZOMBIFIED_PIGLIN) return;
        Entity seat = mob.getVehicle();
        Entity cart = seat;
        if (seat instanceof BoatEntity boat) {
            if (boat.getType() != EntityType.BOAT || boat.hasPlayerRider() || !boat.isAlive()) return;
            cart = boat.getVehicle();
        }
        if (!(cart instanceof MinecartEntity) || cart.getType() != EntityType.MINECART
                || cart.hasVehicle() || !cart.isAlive() || !mob.isAlive()
                || mob.noClip || mob.isTouchingWater() || mob.isInLava() || mob.isOnFire()
                || mob.portalManager != null || mob.hurtTime > 0 || mob.hasCustomName()
                || mob.hasPassengers() || !mob.getStatusEffects().isEmpty()
                || mob.age < 3) return;
        // 保留方块接触与座位同步。离开载具后，实体恢复常规更新。
        mob.setVelocity(Vec3d.ZERO);
        tryCheckBlockCollision();
        if (mob.getVehicle() == seat)seat.updatePassengerPosition(mob);
        ci.cancel();
    }
}
