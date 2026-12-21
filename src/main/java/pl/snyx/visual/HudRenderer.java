package pl.snyx.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class HudRenderer {
    private static final Identifier LOGO = Identifier.of("snyxvisual", "textures/gui/logo.png");
    private static final Identifier STAR = Identifier.of("snyxvisual", "textures/gui/star.png");
    private static final Identifier USER = Identifier.of("snyxvisual", "textures/gui/user.png");
    private static final Identifier FPS = Identifier.of("snyxvisual", "textures/gui/fps.png");

    private static final Set<Identifier> REGISTERED = new HashSet<>();

    private static final int HEIGHT_PILL = 22;
    private static final int LOGO_SIZE = 22;
    private static final int GAP = 3;
    private static final int ICON = 12;
    private static final int PAD = 7;

    public static final int HEIGHT = LOGO_SIZE;

    private static final int PANEL = 0xE0101018;
    private static final int PURPLE = 0xFF8A4DFF;
    private static final int CYAN = 0xFF55E0FF;
    private static final int DIVIDER = 0xFF5A3A9A;

    private static String nick() {
        return MinecraftClient.getInstance().getSession().getUsername();
    }

    private static String fpsText() {
        return MinecraftClient.getInstance().getCurrentFps() + " FPS";
    }

    private static int sectionWidth(TextRenderer font, String text, boolean icon) {
        return PAD + (icon ? ICON + 5 : 0) + font.getWidth(text) + PAD;
    }

    private static int pillWidth() {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        return sectionWidth(font, "SNYX VISUAL", true)
                + sectionWidth(font, "USER", true)
                + sectionWidth(font, nick(), true)
                + sectionWidth(font, fpsText(), true)
                + 3;
    }

    public static int watermarkWidth() {
        return LOGO_SIZE + GAP + pillWidth();
    }

    public static void renderWatermark(DrawContext ctx) {
        if (!SnyxConfig.watermarkEnabled) return;
        drawWatermark(ctx, SnyxConfig.watermarkX, SnyxConfig.watermarkY, false);
    }

    private static void border(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        ctx.fill(x1, y1, x2, y1 + 1, color);
        ctx.fill(x1, y2 - 1, x2, y2, color);
        ctx.fill(x1, y1, x1 + 1, y2, color);
        ctx.fill(x2 - 1, y1, x2, y2, color);
    }

    private static void ensureRegistered(Identifier id) {
        if (REGISTERED.contains(id)) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        try {
            Optional<Resource> res = mc.getResourceManager().getResource(id);
            if (res.isPresent()) {
                try (InputStream stream = res.get().getInputStream()) {
                    NativeImage image = NativeImage.read(stream);
                    mc.getTextureManager().registerTexture(id, new NativeImageBackedTexture(id::toString, image));
                    REGISTERED.add(id);
                }
            }
        } catch (IOException e) {
            SnyxVisualClient.LOGGER.warn("Snyx Visual: nie udalo sie wczytac tekstury " + id, e);
        }
    }

    private static void icon(DrawContext ctx, Identifier tex, int x, int y, int size) {
        ensureRegistered(tex);
        ctx.drawTexture(RenderLayer::getGuiTextured, tex, x, y, 0f, 0f, size, size, size, size);
    }

    public static void drawWatermark(DrawContext ctx, int x, int y, boolean highlight) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer font = mc.textRenderer;
        int edge = highlight ? CYAN : PURPLE;

        ctx.fill(x, y, x + LOGO_SIZE, y + LOGO_SIZE, PANEL);
        border(ctx, x, y, x + LOGO_SIZE, y + LOGO_SIZE, edge);
        icon(ctx, LOGO, x + 2, y + 2, LOGO_SIZE - 4);

        int px = x + LOGO_SIZE + GAP;
        int pw = pillWidth();
        ctx.fill(px, y, px + pw, y + HEIGHT_PILL, PANEL);
        border(ctx, px, y, px + pw, y + HEIGHT_PILL, edge);

        int ty = y + (HEIGHT_PILL - 8) / 2;
        int iy = y + (HEIGHT_PILL - ICON) / 2;
        int cx = px + 1;

        icon(ctx, STAR, cx + PAD, iy, ICON);
        ctx.drawText(font, "SNYX VISUAL", cx + PAD + ICON + 5, ty, 0xFFFFFFFF, true);
        cx += sectionWidth(font, "SNYX VISUAL", true);
        ctx.fill(cx, y + 4, cx + 1, y + HEIGHT_PILL - 4, DIVIDER);

        icon(ctx, USER, cx + PAD, iy, ICON);
        ctx.drawText(font, "USER", cx + PAD + ICON + 5, ty, 0xFFFFFFFF, true);
        cx += sectionWidth(font, "USER", true);
        ctx.fill(cx, y + 4, cx + 1, y + HEIGHT_PILL - 4, DIVIDER);

        if (mc.player != null) {
            PlayerSkinDrawer.draw(ctx, mc.player.getSkinTextures(), cx + PAD, iy, ICON);
        } else {
            ctx.fill(cx + PAD, iy, cx + PAD + ICON, iy + ICON, 0xFF3A3A52);
        }
        ctx.drawText(font, nick(), cx + PAD + ICON + 5, ty, 0xFFFFFFFF, true);
        cx += sectionWidth(font, nick(), true);
        ctx.fill(cx, y + 4, cx + 1, y + HEIGHT_PILL - 4, DIVIDER);

        icon(ctx, FPS, cx + PAD, iy, ICON);
        ctx.drawText(font, fpsText(), cx + PAD + ICON + 5, ty, 0xFFFFFFFF, true);
    }
}
