package net.reseraph.spectacam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.reseraph.spectacam.camera.SpectatorCameraController;
import net.reseraph.spectacam.command.SpectaCamCommand;
import net.reseraph.spectacam.config.SpectaCamConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SpectaCam — Multi-version spectator camera mod for Minecraft 1.18.2–26.1.2 (Fabric).
 *
 * Tracks a named player with configurable camera modes:
 *   FIRST_PERSON  — camera at the target's eye position
 *   THIRD_PERSON  — camera pulled back behind the target
 *   ORBIT         — camera slowly circles the target
 *
 * When the target is dead or offline the camera drifts in a slow
 * creative fly-around above the map until the player is seen again.
 */
public class SpectaCam implements ClientModInitializer {

    public static final String MOD_ID = "spectacam";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Singleton camera controller — read by CameraMixin every render frame. */
    public static SpectatorCameraController cameraController;

    @Override
    public void onInitializeClient() {
        // 1. Load config from disk (writes defaults on first run)
        SpectaCamConfig.load();

        // 2. Create controller
        cameraController = new SpectatorCameraController();

        // 3. Register keybinds
        KeyBindings.register();

        // 4. Register /spectacam command
        SpectaCamCommand.register();

        // 5. Tick the controller and process keybinds every game tick
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            KeyBindings.handleInput(client);
            if (!client.isPaused()) {
                cameraController.tick(client);
            }
        });

        // 6. Auto-target defaultTarget on every connection, and reset state on disconnect
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            String def = SpectaCamConfig.get().defaultTarget;
            if (def != null && !def.isBlank()) {
                String trimmed = def.trim();
                client.execute(() -> {
                    cameraController.startSpectating(trimmed);
                    LOGGER.info("[SpectaCam] Auto-targeting default player: {}", trimmed);
                });
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
            cameraController.onDisconnect());

        LOGGER.info("[SpectaCam] Initialized — use /spectacam <name> to begin.");
    }
}
