package gg.kvas.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/** Module catalogue. Only entries marked implemented have live runtime handlers. */
public final class KvasModules {
    private static final List<KvasModule> MODULES = new ArrayList<>();
    private static KvasModule killAura, playerEsp, fullbright, coordinates, autoSprint, autoTool, zoom, fps;
    private static double previousGamma = -1;
    private static int auraDelay;
    private static final Map<UUID, Boolean> previousGlow = new HashMap<>();
    private static Object lastWorld;
    private static double previousFov = -1;

    private KvasModules() {}

    public static void initialize() {
        add("KillAura", "Attacks nearby player targets", "Combat", true);
        add("Player ESP", "Highlights other players", "Visuals", true);
        add("Fullbright", "Raises client world brightness", "Render", true);
        add("Coordinates", "Displays XYZ coordinates", "HUD", true);
        add("Auto Sprint", "Keeps sprint enabled while moving", "Movement", true);
        add("Auto Tool", "Selects the best hotbar tool for the targeted block while mining", "Player", true);
        add("Zoom", "Hold C to zoom the camera while this module is enabled", "Render", true);
        add("FPS", "Displays the current frame rate", "HUD", true);

        String[][] catalogue = {
            {"Combat", "TriggerBot", "Aim Assist", "Criticals", "Auto Weapon", "Auto Shield", "Velocity", "Target Strafe", "Crystal Aura", "Auto Crystal", "Auto Anchor", "Auto Pot", "Auto Bow", "Auto Crossbow", "Auto Gapple", "Auto Web", "Auto Fireball", "Backtrack", "Hit Prediction", "Combo Counter", "Reach Display", "Combat Feedback", "Auto Weapon Switch", "Hit Sounds", "Auto Shield Break", "Auto Totem", "Auto Soup", "Aim Visualizer", "CPS Counter", "Target HUD"},
            {"Movement", "Fly", "Speed", "High Jump", "Long Jump", "Spider", "Jesus", "No Slow", "Step", "Safe Walk", "No Fall", "Inventory Move", "Elytra Boost", "Air Jump", "Bunny Hop", "Strafe", "Parkour", "Edge Jump", "Auto Walk", "No Jump Delay", "Sprint Reset", "Elytra Swap", "Auto Climb", "Boat Fly", "Dolphin Move"},
            {"Player", "Auto Armor", "Auto Eat", "Auto Tool", "Auto Respawn", "Auto Fish", "Fast Use", "Auto Reconnect", "Anti AFK", "Inventory Manager", "Chest Stealer", "Auto Totem", "Auto Refill", "Auto Repair", "Auto Soup", "Auto Trade", "Auto Accept", "Item Saver", "Auto Drop", "Auto Craft", "Auto Smelt", "Auto Brew"},
            {"Visuals", "X-Ray", "Entity ESP", "Mob ESP", "Item ESP", "Tracers", "Name Tags", "Health Display", "Armor Display", "Entity Glow", "Storage ESP", "Projectile ESP", "Breadcrumbs", "Cave ESP", "Ore Finder", "Structure ESP", "Entity Radar", "Tunnel ESP", "Chest Finder", "Hitbox Display", "Waypoints", "Player Chams", "Block Overlay", "Spawner ESP", "Dropped Item Labels", "Target Highlight", "Line of Sight", "Skeleton ESP", "Sound ESP"},
            {"Render", "Bloom", "Motion Blur", "Ambient Occlusion", "Dynamic Lights", "Color Correction", "Saturation", "Contrast", "Gamma Control", "Custom Sky", "Custom Fog", "Custom Clouds", "Shadow Quality", "Outline Effects", "World Color", "Water Reflections", "Rain Effects", "Snow Effects", "Particle Quality", "Custom Weather", "No Hurt Camera", "No Fire Overlay", "No Pumpkin Overlay", "Custom FOV", "View Bobbing", "Hand View Model"},
            {"World", "Biome Finder", "Slime Chunk Finder", "Stronghold Finder", "Portal Finder", "Spawn Finder", "Seed Calculator", "World Map", "Chunk Borders", "Light Level", "Ancient City Finder", "Structure Finder", "Nether Explorer", "End Explorer", "Death Coordinates", "Spawn Coordinates", "Dungeon Finder", "Base Finder", "Cave Finder", "Chunk Finder", "Waypoint Manager", "Village Finder", "Trial Chamber Finder", "Bastion Finder", "Monument Finder"},
            {"Mining", "Auto Mine", "Auto Tunnel", "Vein Miner", "Ancient Debris Finder", "Mining Statistics", "Tunnel Builder", "Ore Highlighter", "Auto Drop", "Cave Mapping", "Mining Alerts", "Block Counter", "Durability Warning", "Tool Warning", "Ore Radar", "Lava Warning", "Safe Mining", "Auto Torch", "Light Overlay", "Mining Timer", "Excavation Helper"},
            {"Automation", "Auto Farm", "Auto Replant", "Auto Harvest", "Auto Fishing", "Auto Craft", "Auto Smelt", "Auto Brewing", "Auto Eat", "Auto Refill", "Auto Reconnect", "Auto Respawn", "Auto Sell", "Auto Trade", "Villager Helper", "Auto Build", "Auto Bridge", "Auto Sort", "Auto Plant", "Auto Cook", "Auto Collect", "Auto Repair"},
            {"Inventory", "Inventory Profiles", "Inventory Cleaner", "Armor Durability", "Item Value", "Item Counter", "Totem Counter", "Potion Counter", "Shulker Preview", "Container Preview", "Chest Search", "Quick Move", "Quick Drop", "Item Lock", "Favorite Items", "Inventory Search", "Equipment Manager", "Hotbar Manager", "Loadout Manager", "Stack Counter", "Trash Filter", "Slot Highlight"},
            {"HUD", "Custom HUD", "FPS", "CPS", "Ping", "Keystrokes", "Armor HUD", "Potion HUD", "Inventory HUD", "Direction HUD", "Target HUD", "Speedometer", "Clock", "Biome HUD", "Memory Usage", "KVAS Watermark", "Radar HUD", "Staff Detector HUD", "Totem HUD", "Durability HUD", "World Info HUD", "Server Info HUD", "Ping Graph", "FPS Graph", "CPS Graph", "Combo HUD", "Kill Counter", "Session Statistics", "Damage Indicator", "Module List"},
            {"Network", "Connection Monitor", "Server Information", "Latency Graph", "Packet Counter", "Network Notifications", "Reconnect Manager", "Server Switcher", "Network Statistics", "Connection Alerts", "Ping Display", "Server Region", "Connection History", "Packet Rate", "Network HUD", "Timeout Warning", "Auto Server Join", "Address Book", "Latency Alerts", "Session Uptime"},
            {"Chat", "Chat Translator", "Chat Cleaner", "Chat Timestamps", "Chat Mentions", "Chat Notifications", "Auto GG", "Auto Reply", "Message Templates", "Friend List", "Enemy List", "Ignore List", "Nickname History", "Chat Search", "Chat Copy", "Custom Chat Font", "Chat Background", "Private Message Alerts", "Chat Filter", "Chat Scale", "Chat Sounds"},
            {"Misc", "Anti Blindness", "Anti Levitation", "No Boss Bar", "No Scoreboard", "No Weather", "No Fog", "Timer Display", "Screenshot Manager", "Replay Tools", "Zoom", "Freecam", "Camera Clip", "Auto Tooltips", "Item Physics", "Custom Name Tags", "Notification Center", "Mouse Settings", "Custom Crosshair", "Toast Manager", "Debug Overlay"},
            {"Customize", "Accent Color", "Menu Transparency", "Corner Radius", "Open Animation", "Custom Fonts", "Custom Icons", "Text Color", "Menu Background", "Blur", "Themes", "Presets", "HUD Editor", "HUD Scaling", "HUD Positioning", "Card Layout", "Module Sorting", "Compact Mode", "Click Sounds", "Animation Speed", "Color Presets"},
            {"KVAS", "KVAS Dashboard", "KVAS Module Manager", "KVAS Performance", "KVAS Smart Config", "KVAS Notifications", "KVAS Profiles", "KVAS Presets", "Config Import Export", "Module Search", "Module Favorites", "Per Server Profiles", "Module Creator", "Account Panel", "License Manager", "Device Manager", "KVAS Store", "KVAS Inventory", "Update Center", "Cloud Sync", "Session Manager"}
        };
        for (String[] group : catalogue) {
            String category = group[0];
            for (int i = 1; i < group.length; i++) {
                String name = group[i];
                if (find(name) == null) add(name, "Planned module — implementation pending", category, false);
            }
        }

        killAura = find("KillAura");
        playerEsp = find("Player ESP");
        fullbright = find("Fullbright");
        coordinates = find("Coordinates");
        autoSprint = find("Auto Sprint");
        autoTool = find("Auto Tool");
        zoom = find("Zoom");
        fps = find("FPS");

        ClientTickEvents.END_CLIENT_TICK.register(KvasModules::onTick);
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            if (fps.enabled()) {
                drawContext.drawTextWithShadow(client.textRenderer, "FPS: " + client.getCurrentFps(), 6, 18, 0xFFEDEFF2);
            }
            if (coordinates.enabled()) {
                String xyz = String.format("XYZ: %.1f  %.1f  %.1f", client.player.getX(), client.player.getY(), client.player.getZ());
                drawContext.drawTextWithShadow(client.textRenderer, xyz, 6, 6, 0xFFFF8A24);
            }
        });
    }

    private static void add(String name, String description, String category, boolean implemented) {
        MODULES.add(new KvasModule(name, description, category, implemented));
    }
    public static List<KvasModule> all() { return List.copyOf(MODULES); }
    public static KvasModule find(String name) { return MODULES.stream().filter(m -> m.name().equals(name)).findFirst().orElse(null); }

    public static void toggle(KvasModule module) {
        if (module == null || !module.implemented()) return;
        module.toggle();
        MinecraftClient client = MinecraftClient.getInstance();
        if (module == fullbright && client.options != null) {
            if (module.enabled()) {
                previousGamma = client.options.getGamma().getValue();
                client.options.getGamma().setValue(16.0);
            } else if (previousGamma >= 0) {
                client.options.getGamma().setValue(previousGamma);
                previousGamma = -1;
            }
        }
        if (module == playerEsp && !module.enabled()) restoreGlow(client);
        if (module == zoom && !module.enabled() && previousFov >= 0 && client.options != null) {
            client.options.getFov().setValue((int) previousFov);
            previousFov = -1;
        }
        KvasConfig.save();
    }

    public static void disableAll() {
        MinecraftClient client = MinecraftClient.getInstance();
        for (KvasModule module : MODULES) module.setEnabled(false);
        restoreGlow(client);
        if (client.options != null && previousFov >= 0) {
            client.options.getFov().setValue((int) previousFov);
            previousFov = -1;
        }
        if (client.options != null && previousGamma >= 0) {
            client.options.getGamma().setValue(previousGamma);
            previousGamma = -1;
        }
    }

    private static void restoreGlow(MinecraftClient client) {
        if (client.world != null) {
            for (PlayerEntity player : client.world.getPlayers()) {
                Boolean wasGlowing = previousGlow.remove(player.getUuid());
                if (wasGlowing != null) player.setGlowing(wasGlowing);
            }
        }
        previousGlow.clear();
    }

    private static void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            restoreGlow(client);
            if (previousGamma >= 0 && client.options != null) {
                client.options.getGamma().setValue(previousGamma);
                previousGamma = -1;
            }
            lastWorld = null;
            return;
        }
        if (lastWorld != client.world) {
            restoreGlow(client);
            lastWorld = client.world;
        }
        if (client.isPaused()) return;
        if (fullbright.enabled() && client.options.getGamma().getValue() < 15.9) {
            client.options.getGamma().setValue(16.0);
        }
        if (autoSprint.enabled() && client.player.input.movementForward > 0.0f && !client.player.isSneaking()) {
            client.player.setSprinting(true);
        }
        if (playerEsp.enabled()) {
            for (PlayerEntity target : client.world.getPlayers()) {
                if (target == client.player || target.isSpectator() || !target.isAlive()) continue;
                previousGlow.putIfAbsent(target.getUuid(), target.isGlowing());
                target.setGlowing(true);
            }
        } else if (!previousGlow.isEmpty()) {
            restoreGlow(client);
        }

        if (zoom.enabled()) {
            boolean pressed = org.lwjgl.glfw.GLFW.glfwGetKey(client.getWindow().getHandle(), org.lwjgl.glfw.GLFW.GLFW_KEY_C) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
            if (pressed && previousFov < 0) {
                previousFov = client.options.getFov().getValue();
                client.options.getFov().setValue(30);
            } else if (!pressed && previousFov >= 0) {
                client.options.getFov().setValue((int) previousFov);
                previousFov = -1;
            }
        } else if (previousFov >= 0) {
            client.options.getFov().setValue((int) previousFov);
            previousFov = -1;
        }
        if (autoTool.enabled() && client.options.attackKey.isPressed() && client.crosshairTarget instanceof BlockHitResult hit) {
            BlockState state = client.world.getBlockState(hit.getBlockPos());
            int bestSlot = client.player.getInventory().selectedSlot;
            float bestSpeed = client.player.getInventory().getStack(bestSlot).getMiningSpeedMultiplier(state);
            for (int slot = 0; slot < 9; slot++) {
                float speed = client.player.getInventory().getStack(slot).getMiningSpeedMultiplier(state);
                if (speed > bestSpeed) { bestSpeed = speed; bestSlot = slot; }
            }
            client.player.getInventory().selectedSlot = bestSlot;
        }

        if (!killAura.enabled()) return;
        if (auraDelay > 0) auraDelay--;
        PlayerEntity target = null;
        double bestDistance = 3.6;
        for (PlayerEntity candidate : client.world.getPlayers()) {
            if (candidate == client.player || candidate.isSpectator() || !candidate.isAlive()) continue;
            double distance = client.player.distanceTo(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                target = candidate;
            }
        }
        if (target == null) return;
        Vec3d delta = target.getBoundingBox().getCenter().subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = (float) (MathHelper.atan2(delta.z, delta.x) * (180.0 / Math.PI)) - 90.0f;
        float pitch = (float) (-(MathHelper.atan2(delta.y, horizontal) * (180.0 / Math.PI)));
        client.player.setYaw(yaw);
        client.player.setPitch(pitch);
        if (auraDelay == 0 && client.player.getAttackCooldownProgress(0.0f) >= 1.0f) {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
            auraDelay = 2;
        }
    }
}
