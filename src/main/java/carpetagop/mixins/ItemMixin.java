package carpetagop.mixins;

import carpetagop.CarpetAgopSettings;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
    private void carpetAgop$keepTridentsEnchantable(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (CarpetAgopSettings.stackableTridents && stack.isOf(Items.TRIDENT)) {
            cir.setReturnValue(stack.getCount() == 1 && stack.contains(DataComponentTypes.MAX_DAMAGE));
        }
    }
}
