package dev.voidclient.module;

import java.util.*;

public final class ModuleManager {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private static boolean initialized;
    private ModuleManager() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        String combat = "UI entry only. No automated attacks, targeting, reach changes, or combat packet manipulation.";
        String explore = "Works only with data already loaded or visible to the client; no hidden/unloaded chunk discovery.";
        add(Category.COMBAT, combat, "AutoCrystal","AnchorMacro","SafeAnchor","AutoHitCrystal","CrystalOptimizer","ObsidianOptimizer","AutoTrap","AimAssist","SilentAim","TriggerBot","AutoClicker","Criticals","Reach","AutoShieldDisabler","AutoMace","MaceSwap","PerfectWindCharge");
        add(Category.PLAYER, "Utility placeholder; behavior not yet implemented.", "AutoTotem","AutoInventoryTotem","AutoRefillHotbar","AutoXP","KeyPearl","AutoAggroPearl","PearlCatchAssist","AutoTool","Fastbreak","AutoPot","PotionRefill");
        add(Category.RENDER, "Visual placeholder; behavior not yet implemented.", "PlayerESP","StorageESP","BlockESP","SpawnerFinder","HoleESP","LootESP","TargetESP","HeatColor","ShowHUD","SpotifyHUD","NameTags","TotemCounter","CustomFlame","NoFlame","NoExplosions","Radar","FPSGraph","CustomCrosshair","CustomSky","CustomWorld","RealisticWater","HandShader","SwingAnimation","SwordInspect");
        add(Category.MOVEMENT, "Movement placeholder; behavior not yet implemented.", "Freelook","Fullbright","TimeChanger","WeatherChanger","FOVSlider","Zoom","Flight","Freecam","SpeedHack","Sprint","KeepSprint","WTap");
        add(Category.MISC, explore, "DeepPlayerFinder","ChunkFinder");
        add(Category.MISC, "Privacy/display placeholder; behavior not yet implemented.", "NameProtect","SkinProtect","CapesLibrary");
        add(Category.MISC, "GUI opens with Right Shift.", "ClickGUI","DropdownGUI","GUISettings","ThemeCustomizer","Configs");
        add(Category.MISC, "Disabled by design; no destructive file actions.", "SelfDestruct");
        // Small set of safe visual/quality toggles can be enabled in the scaffold.
        for (String n : List.of("ShowHUD", "Fullbright", "Zoom", "Sprint")) {
            find(n).ifPresent(m -> m.setEnabled(false));
        }
    }

    private static void add(Category c, String description, String... names) {
        for (String name : names) MODULES.add(new ClientModule(name, c, description));
    }
    public static List<ClientModule> all() { return Collections.unmodifiableList(MODULES); }
    public static List<ClientModule> in(Category c) {
        return MODULES.stream().filter(m -> m.category() == c).toList();
    }
    public static Optional<ClientModule> find(String name) {
        return MODULES.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst();
    }
    public static Map<String, Boolean> snapshot() {
        Map<String, Boolean> out = new LinkedHashMap<>();
        for (ClientModule m : MODULES) out.put(m.name(), m.enabled());
        return out;
    }
    public static void apply(Map<String, Boolean> values) {
        for (ClientModule m : MODULES) m.setEnabled(values.getOrDefault(m.name(), false));
    }
}
