package pl.wypadzikk.betterpainting;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;

public class BetterPaintingScreen extends Screen {
    private static final int W = 300, H = 190;
    private long openedAt;

    public BetterPaintingScreen() {
        super(Text.literal("BetterPainting"));
    }

    @Override
    protected void init() {
        if (openedAt == 0) openedAt = Util.getMeasuringTimeMs();
        addDrawableChild(new Switch(width / 2 + 35, height / 2 - 12));
        addDrawableChild(new FlatButton(width / 2 + 25, height / 2 + 36, 100, 20));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float open = MathHelper.clamp((Util.getMeasuringTimeMs() - openedAt) / 250f, 0f, 1f);
        ctx.fillGradient(0, 0, width, height,
                ColorHelper.withAlpha((int) (170 * open), 0x14082B),
                ColorHelper.withAlpha((int) (220 * open), 0x05020C));

        long time = Util.getMeasuringTimeMs();
        for (int i = 0; i < 70; i++) {
            int px = Math.floorMod(i * 7919, Math.max(width, 1));
            int py = height - (int) Math.floorMod(i * 104729L + time / (20 + i % 5 * 8), (long) Math.max(height, 1));
            int size = 1 + i % 3 / 2;
            int alpha = (int) ((60 + i % 6 * 25) * open);
            ctx.fill(px, py, px + size, py + size, ColorHelper.withAlpha(alpha, 0xC9A8FF));
        }

        int x = width / 2 - W / 2, y = height / 2 - H / 2 + slide();

        float pulse = 0.5f + 0.5f * MathHelper.sin(time / 500f);

        // Poswiata i plynaca ramka
        for (int i = 8; i >= 3; i--) {
            rounded(ctx, x - i, y - i, W + i * 2, H + i * 2,
                    ColorHelper.withAlpha((int) ((9 - i) * 6 * open), flow(time, 0)));
        }
        for (int px = 0; px < W; px += 4) {
            ctx.fill(x + px, y - 2, x + px + 4, y, flow(time, px));
            ctx.fill(x + px, y + H, x + px + 4, y + H + 2, flow(time, W + H + W - px));
        }
        for (int py = 0; py < H; py += 2) {
            ctx.fill(x - 2, y + py, x, y + py + 2, flow(time, 2 * W + 2 * H - py));
            ctx.fill(x + W, y + py, x + W + 2, y + py + 2, flow(time, W + py));
        }
        ctx.fillGradient(x, y, x + W, y + H, 0xF51C1236, 0xF50B0716);

        // Tytul z gradientem po literach
        String title = "BETTERPAINTING";
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, y + 12f, 0);
        ctx.getMatrices().scale(1.8f, 1.8f, 1f);
        int tx = -textRenderer.getWidth("§l" + title) / 2;
        for (int i = 0; i < title.length(); i++) {
            String letter = "§l" + title.charAt(i);
            ctx.drawTextWithShadow(textRenderer, letter, tx, 0, flow(time, i * 30));
            tx += textRenderer.getWidth(letter);
        }
        ctx.getMatrices().pop();
        ctx.drawCenteredTextWithShadow(textRenderer, "obrazy przez pajęczyny", width / 2, y + 32, 0xFFBFA8EE);

        // Dwie karty
        rounded(ctx, x + 12, y + 48, 132, 118, 0x50FFFFFF);
        rounded(ctx, x + 13, y + 49, 130, 116, 0xFF171029);
        rounded(ctx, x + 156, y + 48, 132, 118, 0x50FFFFFF);
        rounded(ctx, x + 157, y + 49, 130, 116, 0xFF171029);

        preview(ctx, x + 30, y + 59);

        String status = BetterPainting.enabled ? "§a● WŁĄCZONY" : "§c● WYŁĄCZONY";
        ctx.drawCenteredTextWithShadow(textRenderer, status, x + 222, y + 60, 0xFFFFFFFF);

        ctx.drawCenteredTextWithShadow(textRenderer, "✦ created by wypadzikk ✦",
                width / 2, y + H - 15, ColorHelper.lerp(pulse, 0xFF9B7BE0, 0xFFFFFFFF));
    }

    private static int flow(long time, int pos) {
        float t = 0.5f + 0.5f * MathHelper.sin(time / 450f - pos / 55f);
        return ColorHelper.lerp(t, 0xFF8B4DFF, 0xFF4DE1FF);
    }

    // Obrazek w ramie, pajeczyna blednie po wlaczeniu moda
    private void preview(DrawContext ctx, int x, int y) {
        ctx.fill(x, y, x + 96, y + 80, 0xFF8A5A2B);
        ctx.fill(x + 3, y + 3, x + 93, y + 77, 0xFF4A2D12);
        ctx.fillGradient(x + 6, y + 6, x + 90, y + 56, 0xFF3B2A7A, 0xFFFF9A6B);
        ctx.fill(x + 62, y + 24, x + 74, y + 36, 0xFFFFE38A);
        for (int i = 0; i < 24; i++) {
            ctx.fill(x + 30 - i, y + 32 + i, x + 31 + i, y + 33 + i, 0xFF2C5E5A);
        }
        ctx.fill(x + 6, y + 56, x + 90, y + 74, 0xFF1E4438);

        int color = ColorHelper.withAlpha(BetterPainting.enabled ? 50 : 210, 0xFFFFFF);
        for (int i = 0; i < 80; i += 2) {
            ctx.fill(x + 8 + i, y + i, x + 9 + i, y + i + 2, color);
            ctx.fill(x + 87 - i, y + i, x + 88 - i, y + i + 2, color);
        }
        for (int r = 12; r <= 36; r += 12) {
            ctx.drawBorder(x + 48 - r, y + 40 - r, r * 2, r * 2, color);
        }
    }

    private int slide() {
        float t = MathHelper.clamp((Util.getMeasuringTimeMs() - openedAt) / 350f, 0f, 1f);
        float left = 1f - t;
        return (int) (left * left * left * 40);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int offset = slide();
        for (var child : children()) {
            if (child instanceof Switch w) w.setY(height / 2 - 12 + offset);
            if (child instanceof FlatButton b) b.setY(height / 2 + 36 + offset);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    private static void rounded(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 2, y, x + w - 2, y + 1, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        ctx.fill(x, y + 2, x + w, y + h - 2, color);
        ctx.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        ctx.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // Animowany przelacznik
    private class Switch extends PressableWidget {
        private float anim = BetterPainting.enabled ? 1f : 0f;
        private long last = Util.getMeasuringTimeMs();

        Switch(int x, int y) {
            super(x, y, 80, 30, Text.literal("Włącz / wyłącz"));
        }

        @Override
        public void playDownSound(net.minecraft.client.sound.SoundManager soundManager) {
        }

        @Override
        public void onPress() {
            BetterPainting.toggle();
            client.getSoundManager().play(PositionedSoundInstance.master(
                    SoundEvents.ENTITY_PAINTING_PLACE, BetterPainting.enabled ? 1.3f : 0.7f));
        }

        @Override
        protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            long now = Util.getMeasuringTimeMs();
            float step = (now - last) / 180f;
            last = now;
            anim = MathHelper.clamp(anim + (BetterPainting.enabled ? step : -step), 0f, 1f);

            int x = getX(), y = getY();
            if (isSelected()) rounded(ctx, x - 2, y - 2, width + 4, height + 4, 0xFFD2B8FF);
            rounded(ctx, x, y, width, height, ColorHelper.lerp(anim, 0xFF5A2436, 0xFF1F8F55));
            rounded(ctx, x + 3 + (int) (anim * (width - 30)), y + 3, 24, 24, 0xFFFFFFFF);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }

    private class FlatButton extends PressableWidget {
        FlatButton(int x, int y, int w, int h) {
            super(x, y, w, h, Text.literal("Zamknij"));
        }

        @Override
        public void onPress() {
            close();
        }

        @Override
        protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            rounded(ctx, getX(), getY(), width, height, isSelected() ? 0xFF6E3BD1 : 0xFF2A1F47);
            ctx.drawCenteredTextWithShadow(textRenderer, getMessage(),
                    getX() + width / 2, getY() + 5, 0xFFFFFFFF);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }
}
