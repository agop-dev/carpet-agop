package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getMaxCount", at = @At("RETURN"), cancellable = true)
    private void carpetAgop$stackTridents(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (CarpetAgopSettings.stackableTridents && cir.getReturnValue() == 1 && self.isOf(Items.TRIDENT) && !self.isDamaged()) {
            cir.setReturnValue(64);
        }
    }

    @Unique private static boolean carpetAgop$warnedUnowned;

    @Inject(
            method = "damage(ILnet/minecraft/entity/LivingEntity;Lnet/minecraft/entity/EquipmentSlot;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void carpetAgop$damageMobTrident(int amount, LivingEntity owner, EquipmentSlot slot, CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!CarpetAgopSettings.stackableTridents || amount <= 0 || owner instanceof ServerPlayerEntity
                || !(owner.getWorld() instanceof ServerWorld) || stack.getCount() <= 1
                || !stack.isOf(Items.TRIDENT) || !stack.isDamageable()) return;

        ItemStack single = stack.copyWithCount(1);
        single.damage(amount, owner, slot);
        if (single.isEmpty()) {
            stack.decrement(1);
        } else if (single.getDamage() != stack.getDamage() && owner.dropStack(single) != null) {
            stack.decrement(1);
        }
        ci.cancel();
    }

    @Inject(
            method = "damage(ILnet/minecraft/server/world/ServerWorld;Lnet/minecraft/server/network/ServerPlayerEntity;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void carpetAgop$damageSingleTrident(int amount, ServerWorld world, @Nullable ServerPlayerEntity player, Consumer<Item> breakCallback, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (!CarpetAgopSettings.stackableTridents || amount <= 0 || self.getCount() <= 1
                || !self.isOf(Items.TRIDENT) || !self.isDamageable()) return;
        if (player == null) {
            // No inventory or position is available for returning a damaged item.
            if (!carpetAgop$warnedUnowned) {
                LoggerFactory.getLogger("carpet-agop").warn("跳过无持有者的整叠三叉戟耐久扣减，请先拆出单件");
                carpetAgop$warnedUnowned = true;
            }
            ci.cancel();
            return;
        }
        if (player.isInCreativeMode()) return;
        ItemStack single = self.copyWithCount(1);
        single.damage(amount, world, player, breakCallback);
        if (single.isEmpty() || single.getDamage() != self.getDamage()) {
            self.decrement(1);
            if (!single.isEmpty()) player.getInventory().offerOrDrop(single);
        }
        ci.cancel();
    }
}
