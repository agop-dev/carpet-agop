package carpetagop.transport;

import java.util.List;
import java.util.Set;
import carpetagop.LithiumSupport;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class TransportPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        return switch (mixin.substring(mixin.lastIndexOf('.') + 1)) {
            case "Phase", "Bounds", "Section", "View", "Probe", "Accept" -> LithiumSupport.HOPPER == null;
            case "Fluid", "Space", "Move", "Window", "Change", "Sweep" -> LithiumSupport.PHYSICS == null;
            default -> false;
        };
    }

    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
}
