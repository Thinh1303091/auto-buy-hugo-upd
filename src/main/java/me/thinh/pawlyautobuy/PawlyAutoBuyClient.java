package me.thinh.pawlyautobuy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

/**
 * HugoSMP confirmation helper. Pawly remains responsible for finding/selecting
 * the requested listing. This addon only confirms the dedicated confirmation
 * screen after checking its title and configured handler slot.
 */
public final class PawlyAutoBuyClient implements ClientModInitializer {
    private final AutoBuyConfig config = AutoBuyConfig.load();
    private Object observedScreen;
    private int ticksOnScreen;
    private Object clickedScreen;
    private KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        config.saveIfMissing();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pawly_autobuy.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyBinding.Category.MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        System.out.println("[PawlyAutoBuy] Loaded. Confirm slot=" + config.confirmSlot
                + ", title contains '" + config.confirmTitle + "'.");
    }

    private void tick(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            config.enabled = !config.enabled;
            config.save();
            System.out.println("[PawlyAutoBuy] Auto Buy " + (config.enabled ? "ENABLED" : "DISABLED"));
            if (client.player != null) {
                client.player.sendMessage(
                        net.minecraft.text.Text.literal("[Hugo AutoBuy] "
                                + (config.enabled ? "Enabled" : "Disabled")),
                        true
                );
            }
        }
        if (client.currentScreen != observedScreen) {
            observedScreen = client.currentScreen;
            ticksOnScreen = 0;
        } else if (observedScreen != null) {
            ticksOnScreen++;
        }

        if (!config.enabled || !config.autoConfirm || client.player == null
                || client.interactionManager == null
                || !(client.currentScreen instanceof HandledScreen<?> screen)) {
            return;
        }

        // Avoid repeated clicks while the confirmation screen remains open.
        if (clickedScreen == screen || ticksOnScreen < Math.max(0, config.confirmDelayTicks)) return;

        String title = screen.getTitle().getString();
        if (title == null || !title.toUpperCase(java.util.Locale.ROOT)
                .contains(config.confirmTitle.toUpperCase(java.util.Locale.ROOT))) {
            return;
        }

        int slotId = config.confirmSlot;
        if (slotId < 0 || slotId >= screen.getScreenHandler().slots.size()) return;
        ItemStack buttonStack = screen.getScreenHandler().getSlot(slotId).getStack();
        if (buttonStack.isEmpty()) {
            System.err.println("[PawlyAutoBuy] Confirm slot " + slotId + " is empty; not clicking.");
            return;
        }

        // The configured slot must be verified against the live HugoSMP GUI.
        // We deliberately do not guess by screen pixel coordinates.
        client.interactionManager.clickSlot(
                screen.getScreenHandler().syncId,
                slotId,
                0,
                SlotActionType.PICKUP,
                client.player
        );
        clickedScreen = screen;
        System.out.println("[PawlyAutoBuy] Clicked confirmation slot " + slotId + ".");
    }
}
