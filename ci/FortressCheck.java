package carpetagop;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import static carpetagop.CarpetAgopSettings.*;

final class FortressCheck {
    static boolean ran;
    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
    }

    static void exercise(MobEntity mob, boolean paused) {
        var world = (ServerWorld) mob.getWorld();
        var target = EntityType.IRON_GOLEM.create(world);
        mob.setPosition(0.5, 180, 0.5);
        target.setPosition(4.5, 181, 0.5);
        mob.setTarget(target);
        mob.setForwardSpeed(1);
        mob.setVelocity(0.125, -0.3, 0);
        int age = mob.getDespawnCounter();
        mob.tickMovement();
        check(!mob.isAiDisabled(), "NoAI modified");
        check(mob.getDespawnCounter() > age, "despawn time stopped");
        if (paused) {
            check(mob.getTarget() == null, "retained target " + mob);
            check(mob.getX() > 0.5 && mob.getY() < 180, "lost external motion");
        } else {
            check(mob.getTarget() != null, "unrelated mob or resumed AI lost target " + mob);
        }
    }

    static void vehicles(ServerWorld world) {
        for (int i = 0; i < 176; i++) {
            var cart = EntityType.MINECART.create(world);
            var boat = EntityType.BOAT.create(world);
            cart.setPosition(i % 16, 190, i / 16);
            boat.setPosition(cart.getPos());
            check(boat.startRiding(cart, true), "mount boat");
            MobEntity rider = i % 2 == 0 ? EntityType.BLAZE.create(world) : EntityType.WITHER_SKELETON.create(world);
            check(rider.startRiding(boat, true), "mount rider");
            boat.tickRiding();
            rider.tickRiding();
            check(boat.getVehicle() == cart && rider.getVehicle() == boat, "lost passenger");
        }
        System.out.println("PASS 176 synthetic cart/boat/rider chains");
    }

    static void run(MinecraftServer server) {
        if (ran) return;
        ran = true;
        try {
            check(!blazeNoAI && !witherSkeletonNoAI, "defaults");
            for (var key : java.util.List.of(World.NETHER, World.OVERWORLD, World.END)) {
                var world = server.getWorld(key);
                var blaze = EntityType.BLAZE.create(world);
                var skeleton = EntityType.WITHER_SKELETON.create(world);
                var ordinary = EntityType.SKELETON.create(world);
                for (int mode : new int[]{0, 1, 3, 2, 0}) {
                    witherSkeletonNoAI = (mode & 1) != 0;
                    blazeNoAI = (mode & 2) != 0;
                    exercise(blaze, key != World.END && blazeNoAI);
                    exercise(skeleton, key != World.END && witherSkeletonNoAI);
                    exercise(ordinary, false);
                    if (mode == 3 && key == World.NETHER) vehicles(world);
                    System.out.println("PASS " + key.getValue() + " mode " + mode);
                }
            }
            System.out.println("FORTRESS_CHECKS_PASSED");
        } finally {
            server.stop(false);
        }
    }
}
