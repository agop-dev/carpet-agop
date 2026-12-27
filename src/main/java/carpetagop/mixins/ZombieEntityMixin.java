package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ZombieEntity.class)
public abstract class ZombieEntityMixin {
    @Inject(method = "convertTo(Lnet/minecraft/entity/EntityType;)V", at = @At("HEAD"))
    private void carpetAgop$loseArmorBeforeDrownedConversion(EntityType<? extends ZombieEntity> entityType, CallbackInfo ci) {
        ZombieEntity zombie = (ZombieEntity) (Object) this;
        if (!CarpetAgopSettings.zombieToDrownedLosesArmor
                || entityType != EntityType.DROWNED
                || zombie.getWorld().isClient()
                || zombie.isRemoved()) {
            return;
        }

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                zombie.equipStack(slot, ItemStack.EMPTY);
            }
        }
    }

    @Inject(method = "initialize", at = @At("RETURN"))
    private void carpetAgop$removeSpawnArmor(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, EntityData entityData, CallbackInfoReturnable<EntityData> cir) {
        ZombieEntity zombie = (ZombieEntity) (Object) this;
        boolean zombifiedPiglinSpawn = CarpetAgopSettings.zombifiedPiglinSpawnsWithoutArmor
                && zombie instanceof ZombifiedPiglinEntity;
        boolean reinforcementSpawn = CarpetAgopSettings.zombieReinforcementSpawnsWithoutArmor
                && spawnReason == SpawnReason.REINFORCEMENT;
        if (!zombifiedPiglinSpawn && !reinforcementSpawn) {
            return;
        }

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !zombie.getEquippedStack(slot).isEmpty()) {
                zombie.equipStack(slot, ItemStack.EMPTY);
            }
        }
    }
}
