package carpetagop;

import carpet.api.settings.Rule;

import static carpet.api.settings.RuleCategory.FEATURE;
import static carpet.api.settings.RuleCategory.OPTIMIZATION;
import static carpet.api.settings.RuleCategory.SURVIVAL;

public class CarpetAgopSettings {
    public static final String AGOP = "agop";

    @Rule(categories = {AGOP, FEATURE, SURVIVAL})
    public static boolean zombieToDrownedLosesArmor = false;

    @Rule(categories = {AGOP, FEATURE, SURVIVAL})
    public static boolean piglinSpawnsWithoutArmor = false;

    @Rule(categories = {AGOP, FEATURE, SURVIVAL})
    public static boolean zombifiedPiglinSpawnsWithoutArmor = false;

    @Rule(categories = {AGOP, FEATURE, SURVIVAL})
    public static boolean zombieReinforcementSpawnsWithoutArmor = false;

    @Rule(categories = {AGOP, FEATURE, SURVIVAL})
    public static boolean stackableTridents = false;

    @Rule(categories = {AGOP, FEATURE, SURVIVAL})
    public static boolean pigsDontDrown = false;

    @Rule(categories = {AGOP, OPTIMIZATION}, validators = LithiumValidator.class)
    public static boolean pseudoPeacefulOptimization = false;

    @Rule(categories = {AGOP, FEATURE, SURVIVAL})
    public static boolean stationaryWither = false;

    @Rule(categories = {AGOP, FEATURE, SURVIVAL})
    public static boolean wardenNoAI = false;

    @Rule(categories = {AGOP, OPTIMIZATION, SURVIVAL})
    public static boolean piglinBarteringPlatform = false;

    @Rule(categories = {AGOP, OPTIMIZATION})
    public static boolean netherGuardianOptimization = false;

    @Rule(categories = {AGOP, OPTIMIZATION}, validators = LithiumValidator.class)
    public static boolean hopperPickupOptimization = false;

    @Rule(categories = {AGOP, OPTIMIZATION}, validators = LithiumValidator.class)
    public static boolean itemEntityPhysicsOptimization = false;

    @Rule(categories = {AGOP, OPTIMIZATION})
    public static boolean witherSkeletonNoAI = false;

    @Rule(categories = {AGOP, OPTIMIZATION})
    public static boolean blazeNoAI = false;
}
