package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
    @WrapOperation(
            method = "onStoppedUsing",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damage(ILnet/minecraft/entity/LivingEntity;Lnet/minecraft/entity/EquipmentSlot;)V")
    )
    private void carpetAgop$skipStackDamageOnThrow(ItemStack stack, int amount, LivingEntity entity, EquipmentSlot slot, Operation<Void> original, @Local float spinStrength) {
        if (CarpetAgopSettings.stackableTridents && spinStrength == 0.0F && stack.getCount() > 1) {
            return;
        }
        original.call(stack, amount, entity, slot);
    }

    @WrapOperation(
            method = "onStoppedUsing",
            at = @At(value = "NEW", target = "(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;)Lnet/minecraft/entity/projectile/TridentEntity;")
    )
    private TridentEntity carpetAgop$throwSingleTrident(World world, LivingEntity owner, ItemStack stack, Operation<TridentEntity> original) {
        if (CarpetAgopSettings.stackableTridents && stack.getCount() > 1) {
            ItemStack single = stack.copyWithCount(1);
            single.damage(1, owner, LivingEntity.getSlotForHand(owner.getActiveHand()));
            return original.call(world, owner, single);
        }
        return original.call(world, owner, stack);
    }

    @WrapOperation(
            method = "onStoppedUsing",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerInventory;removeOne(Lnet/minecraft/item/ItemStack;)V")
    )
    private void carpetAgop$removeSingleTrident(PlayerInventory inventory, ItemStack stack, Operation<Void> original) {
        if (CarpetAgopSettings.stackableTridents && stack.getCount() > 1) {
            stack.decrement(1);
            return;
        }
        original.call(inventory, stack);
    }
}
