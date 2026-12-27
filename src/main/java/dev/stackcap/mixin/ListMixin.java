package dev.stackcap.mixin;
import net.minecraft.util.collection.TypeFilterableList;
import dev.stackcap.*;
import java.util.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=TypeFilterableList.class)
abstract class ListMixin {
    @Shadow @Final private List<?> allElements;
    @Unique private Batch stackcap$proof;

    @Inject(method={"add","remove"},remap=false,at=@At("HEAD"),require=2)
    private void stackcap$changed(CallbackInfoReturnable<Boolean> cir) {
        if (stackcap$proof != null) {
            stackcap$proof.invalidate();
            stackcap$proof = null;
        }
    }

    @Inject(method="iterator",remap=false,at=@At("HEAD"),cancellable=true)
    private void stackcap$visit(CallbackInfoReturnable<Iterator<?>> cir) {
        int n = allElements.size();
        if (n < 2) return;
        Run run = Run.ACTIVE.get();
        if (run == null || run.busy || n <= run.limit) return;
        run.busy = true;
        try {
            Batch proof = stackcap$proof;
            if (proof == null || proof.generation != Run.generation || proof.dirty || proof.size != n) {
                proof = run.validate(allElements);
                stackcap$proof = proof;
            }
            if (proof != null && !proof.rejected && run.prepare(allElements,proof))
                cir.setReturnValue(Collections.singleton(allElements.get(0)).iterator());
        } finally {
            run.busy = false;
        }
    }
}
