package carpetagop;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

/** Inspect class files without loading mixin targets during startup. */
public final class LithiumSupport {
    private static final Logger LOG = LoggerFactory.getLogger("carpet-agop");
    public static final String REQUIRED = "0.15.4+mc1.21.1";
    private static final ModContainer MOD = FabricLoader.getInstance().getModContainer("lithium").orElse(null);
    private static final boolean SERVER = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    private static final String BASE = baseProblem();
    public static final String HOPPER = check(true);
    public static final String PHYSICS = check(false);
    public static final String SPAWN = Boolean.getBoolean("stackcap.disable") ? "启动参数已禁用伪和平优化" : BASE;

    private LithiumSupport() {}

    private static String baseProblem() {
        if (!SERVER) return "仅适用于独立服务端";
        if (MOD == null) return "未安装 Lithium，需要 " + REQUIRED;
        String version = MOD.getMetadata().getVersion().getFriendlyString();
        return REQUIRED.equals(version) ? null : "当前 Lithium 为 " + version + "，需要 " + REQUIRED;
    }

    private static String check(boolean hopper) {
        if (BASE != null) return BASE;
        try {
            if (hopper) {
                ClassNode tracker = read("tracking/entity/SectionedEntityMovementTracker");
                field(tracker, "sortedSections", "Ljava/util/ArrayList;");
                field(tracker, "sectionVisible", "[Z");
                field(tracker, "clazz", "Ljava/lang/Class;");
                method(read("tracking/entity/SectionedItemEntityMovementTracker"), "getEntities",
                        "(Lnet/minecraft/class_238;)Ljava/util/List;", false);
            } else {
                ClassNode sweep = read("entity/movement/ChunkAwareBlockCollisionSweeper");
                String shape = "Lnet/minecraft/class_265;";
                field(sweep, "world", "Lnet/minecraft/class_1937;");
                field(sweep, "box", "Lnet/minecraft/class_238;");
                field(sweep, "context", "Lnet/minecraft/class_3726;");
                field(sweep, "shape", shape);
                field(sweep, "maxShape", shape);
                field(sweep, "hideLastCollision", "Z");
                for (String name : new String[]{"minX", "minY", "minZ", "maxX", "maxY", "maxZ"}) {
                    field(sweep, name, "I");
                }
                method(sweep, "computeNext", "()" + shape, false);
                method(sweep, "getCollidedShape", "(Lnet/minecraft/class_238;" + shape + shape + "III)" + shape, true);
            }
            return null;
        } catch (IOException | RuntimeException ex) {
            return "Lithium 接口检查失败，" + ex.getMessage();
        }
    }

    private static ClassNode read(String name) throws IOException {
        String path = "net/caffeinemc/mods/lithium/common/" + name + ".class";
        try (InputStream in = Files.newInputStream(MOD.findPath(path).orElseThrow(() -> new IOException(path)))) {
            ClassNode node = new ClassNode();
            new ClassReader(in).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            return node;
        }
    }

    private static void field(ClassNode node, String name, String desc) throws IOException {
        if (node.fields.stream().noneMatch(f -> f.name.equals(name) && f.desc.equals(desc)
                && (f.access & Opcodes.ACC_STATIC) == 0)) throw new IOException(node.name + "." + name);
    }

    private static void method(ClassNode node, String name, String desc, boolean isStatic) throws IOException {
        if (node.methods.stream().noneMatch(m -> m.name.equals(name) && m.desc.equals(desc)
                && ((m.access & Opcodes.ACC_STATIC) != 0) == isStatic)) throw new IOException(node.name + "." + name);
    }

    public static void report() {
        if (!SERVER) return;
        if (BASE != null) {
            LOG.warn("伪和平优化、漏斗精准吸取优化和掉落物物理优化不可用，{}", BASE);
            return;
        }
        if (SPAWN != null) LOG.warn("伪和平优化不可用，{}", SPAWN);
        if (HOPPER != null) LOG.warn("漏斗精准吸取优化不可用，{}", HOPPER);
        if (PHYSICS != null) LOG.warn("掉落物物理优化不可用，{}", PHYSICS);
    }
}
