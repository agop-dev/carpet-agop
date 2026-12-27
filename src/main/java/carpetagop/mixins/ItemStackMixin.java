package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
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

    @Inject(
            method = "damage(ILnet/minecraft/server/world/ServerWorld;Lnet/minecraft/server/network/ServerPlayerEntity;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void carpetAgop$damageSingleTrident(int amount, ServerWorld world, @Nullable ServerPlayerEntity player, Consumer<Item> breakCallback, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (CarpetAgopSettings.stackableTridents && amount > 0 && player != null && !player.isInCreativeMode()
                && self.getCount() > 1 && self.isOf(Items.TRIDENT) && self.isDamageable()) {
            ItemStack single = self.split(1);
            single.damage(amount, world, player, breakCallback);
            if (!single.isEmpty()) {
                player.getInventory().offerOrDrop(single);
            }
            ci.cancel();
        }
    }
}
