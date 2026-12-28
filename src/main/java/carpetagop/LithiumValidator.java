package carpetagop;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.Validator;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class LithiumValidator extends Validator<Boolean> {
    @Override
    public Boolean validate(ServerCommandSource source, CarpetRule<Boolean> rule, Boolean value, String input) {
        if (!value || source == null) return value;
        String problem = switch (rule.name()) {
            case "hopperPickupOptimization" -> LithiumSupport.HOPPER;
            case "itemEntityPhysicsOptimization" -> LithiumSupport.PHYSICS;
            case "pseudoPeacefulOptimization" -> LithiumSupport.SPAWN;
            default -> null;
        };
        if (problem == null) return value;
        source.sendError(Text.literal("无法开启 " + rule.name() + "，" + problem));
        return null;
    }
}
