package pl.wypadzikk.betterpainting;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BetterPainting implements ClientModInitializer {
    public static boolean enabled = false;

    private static final Path CONFIG =
            FabricLoader.getInstance().getConfigDir().resolve("betterpainting.txt");

    @Override
    public void onInitializeClient() {
        load();
        // Klawisz tylko otwiera GUI, nie wlacza moda
        KeyBinding openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Otworz GUI BetterPainting", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_COMMA, "BetterPainting"));

        // Wskaznik na ekranie, gdy mod dziala i trzymasz obraz
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!enabled || client.player == null || client.options.hudHidden) return;
            boolean holds = client.player.getMainHandStack().isOf(Items.PAINTING)
                    || (client.player.getMainHandStack().isEmpty()
                        && client.player.getOffHandStack().isOf(Items.PAINTING));
            if (!holds) return;

            String text = "BetterPainting aktywny";
            int w = client.textRenderer.getWidth(text) + 28;
            int x = (ctx.getScaledWindowWidth() - w) / 2;
            int y = ctx.getScaledWindowHeight() / 2 + 14;
            ctx.fill(x, y, x + w, y + 18, 0xC0120D20);
            ctx.fill(x, y + 17, x + w, y + 18, 0xFF8B4DFF);
            ctx.drawItem(new ItemStack(Items.PAINTING), x + 3, y + 1);
            ctx.drawTextWithShadow(client.textRenderer, text, x + 23, y + 5, 0xFFE8DAFF);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new BetterPaintingScreen());
            }
        });
    }

    public static void toggle() {
        enabled = !enabled;
        try {
            Files.writeString(CONFIG, Boolean.toString(enabled));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void load() {
        try {
            if (Files.exists(CONFIG)) enabled = Boolean.parseBoolean(Files.readString(CONFIG).trim());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
