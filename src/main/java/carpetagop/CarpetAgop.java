package carpetagop;

import carpet.CarpetServer;
import net.fabricmc.api.ModInitializer;

public class CarpetAgop implements ModInitializer {
    public static final String MOD_ID = "carpet-agop";

    @Override
    public void onInitialize() {
        CarpetServer.manageExtension(new CarpetAgopExtension());
    }
}
