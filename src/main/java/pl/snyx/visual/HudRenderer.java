package pl.snyx.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class HudRenderer {
    public static final int HEIGHT = 16;

    public static String watermarkText() {
        MinecraftClient mc = MinecraftClient.getInstance();
        String nick = mc.getSession().getUsername();
        return "SNYX VISUAL  |  " + nick + "  |  " + mc.getCurrentFps() + " FPS";
    }

    public static int watermarkWidth() {
        return MinecraftClient.getInstance().textRenderer.getWidth(watermarkText()) + 12;
    }

    public static void renderWatermark(DrawContext ctx) {
        if (!SnyxConfig.watermarkEnabled) return;
        drawWatermark(ctx, SnyxConfig.watermarkX, SnyxConfig.watermarkY, false);
    }

    public static void drawWatermark(DrawContext ctx, int x, int y, boolean highlight) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int w = watermarkWidth();

        ctx.fill(x, y, x + w, y + HEIGHT, 0xB0101018);
        int border = highlight ? 0xFF55FFFF : 0xFF8A4DFF;
        ctx.fill(x, y, x + w, y + 1, border);
        ctx.fill(x, y + HEIGHT - 1, x + w, y + HEIGHT, border);
        ctx.fill(x, y, x + 1, y + HEIGHT, border);
        ctx.fill(x + w - 1, y, x + w, y + HEIGHT, border);

        ctx.drawText(font, watermarkText(), x + 6, y + 4, 0xFFB388FF, true);
    }
}
