package carpetagop.transport;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class TransportPlugin implements IMixinConfigPlugin {
    // The section tracker and collision sweeper use private Lithium fields.
    private final boolean supported = FabricLoader.getInstance().getModContainer("lithium")
            .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
            .filter("0.15.4+mc1.21.1"::equals).isPresent();

    @Override public boolean shouldApplyMixin(String target, String mixin) { return supported; }
    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
}
