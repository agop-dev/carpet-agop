package carpetagop.transport.mixin;
import carpetagop.CarpetAgopSettings;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


@Mixin(value=HopperBlockEntity.class)
abstract class Accept {
    @Shadow private DefaultedList<ItemStack> inventory;

    @Inject(method="extract(Lnet/minecraft/inventory/Inventory;Lnet/minecraft/entity/ItemEntity;)Z",at=@At("HEAD"),cancellable=true)
    private static void agop$accept(Inventory hopper,ItemEntity entity,CallbackInfoReturnable<Boolean> cir){
        if(!CarpetAgopSettings.hopperPickupOptimization || hopper.getClass()!=HopperBlockEntity.class)return;
        var list=((Accept)(Object)hopper).inventory;
        if(list.size()!=5)return;
        var item=entity.getStack();
        if(item.isEmpty())return;

        for(int i=0;i<5;i++){
            var slot=list.get(i);
            if(slot.isEmpty())return;
            if(slot.getItem()==item.getItem() && slot.getCount()<slot.getMaxCount()
                        && ItemStack.areItemsAndComponentsEqual(slot,item))return;
        }

        cir.setReturnValue(false);
    }
}
