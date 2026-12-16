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
    private static KvasModule playerEsp, fullbright, coordinates, autoTool, zoom, fps, targetHud, armorHud;
    private static double previousGamma = -1;
    private static int auraDelay;
    private static final Map<UUID, Boolean> previousGlow = new HashMap<>();
    private static Object lastWorld;
    private static double previousFov = -1;

    private KvasModules() {}

    public static void initialize() {
        add("Player ESP", "Highlights other players", "Visuals", true);
        add("Fullbright", "Raises client world brightness", "Render", true);
        add("Coordinates", "Displays XYZ coordinates", "HUD", true);
        add("Auto Tool", "Selects the best hotbar tool for the targeted block while mining", "Player", true);
        add("Zoom", "Hold C to zoom the camera while this module is enabled", "Render", true);
        add("FPS", "Displays the current frame rate", "HUD", true);
        add("Target HUD", "Shows the entity under your crosshair with health", "HUD", true);
        add("Armor HUD", "Shows equipped armor durability", "HUD", true);

        String[][] catalogue = {
            {"Player", "Auto Tool", "Auto Totem", "Auto Armor", "Auto Eat", "Auto Respawn"},
            {"Visuals", "Player ESP", "Entity ESP", "Mob ESP", "Item ESP", "Tracers", "Name Tags", "Entity Glow", "Storage ESP", "Target ESP", "Trail", "Particles", "Damage Particles", "Block Outline", "Hit Color", "Hit Marker", "Jump Effect", "Totem Animation", "Hit Bubble", "Krit Effect", "Walk Particles"},
            {"Render", "Fullbright", "No Render", "No Fog", "No Hurt Camera", "No Fire Overlay", "View Model", "Custom FOV", "Zoom"},
            {"HUD", "Coordinates", "FPS", "CPS", "Ping", "Keystrokes", "Target HUD", "Module List", "Armor HUD"},
            {"Customize", "Accent Color", "Menu Transparency", "Custom Fonts", "Menu Background", "Themes", "HUD Editor", "Animation Speed"},
            {"KVAS", "Module Search", "Module Favorites", "Config Import Export", "KVAS Profiles"}
        };
        for (String[] group : catalogue) {
            String category = group[0];
            for (int i = 1; i < group.length; i++) {
                String name = group[i];
                if (find(name) == null) add(name, "Planned module — implementation pending", category, false);
            }
        }

        playerEsp = find("Player ESP");
        fullbright = find("Fullbright");
        coordinates = find("Coordinates");
        autoTool = find("Auto Tool");
        zoom = find("Zoom");
        fps = find("FPS");
        targetHud = find("Target HUD");
        armorHud = find("Armor HUD");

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
            if (targetHud.enabled() && client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit) {
                net.minecraft.entity.Entity entity = hit.getEntity();
                if (entity instanceof net.minecraft.entity.LivingEntity living && living.isAlive()) {
                    int width = 142, height = 52;
                    int x = (client.getWindow().getScaledWidth() - width) / 2;
                    int y = client.getWindow().getScaledHeight() - 92;
                    drawContext.fill(x, y, x + width, y + height, 0xD91A1A1F);
                    drawContext.fill(x, y, x + 3, y + height, 0xFFFF8A24);
                    drawContext.drawTextWithShadow(client.textRenderer, living.getName(), x + 9, y + 7, 0xFFFFFFFF);
                    float maxHealth = Math.max(1.0F, living.getMaxHealth());
                    float ratio = MathHelper.clamp(living.getHealth() / maxHealth, 0.0F, 1.0F);
                    drawContext.fill(x + 9, y + 25, x + width - 9, y + 31, 0xFF45454D);
                    drawContext.fill(x + 9, y + 25, x + 9 + (int)((width - 18) * ratio), y + 31, 0xFF55D477);
                    String health = String.format(java.util.Locale.ROOT, "%.1f / %.1f HP", living.getHealth(), maxHealth);
                    drawContext.drawTextWithShadow(client.textRenderer, health, x + 9, y + 34, 0xFFEDEFF2);
                }
            }
            if (armorHud.enabled()) {
                int x = (client.getWindow().getScaledWidth() - 92) / 2;
                int y = client.getWindow().getScaledHeight() - 42;
                drawContext.fill(x - 5, y - 5, x + 87, y + 29, 0xA91A1A1F);
                for (int i = 0; i < 4; i++) {
                    net.minecraft.item.ItemStack stack = client.player.getInventory().getArmorStack(3 - i);
                    drawContext.drawItem(stack, x + i * 22, y);
                    drawContext.drawStackOverlay(client.textRenderer, stack, x + i * 22, y);
                }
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


    }
}
