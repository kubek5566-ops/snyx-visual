package pl.snyx.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private boolean dragging = false;
    private int grabX;
    private int grabY;

    public HudEditorScreen() {
        super(Text.literal("Edytor HUD"));
    }

    private boolean overWatermark(double mx, double my) {
        return mx >= SnyxConfig.watermarkX
                && mx <= SnyxConfig.watermarkX + HudRenderer.watermarkWidth()
                && my >= SnyxConfig.watermarkY
                && my <= SnyxConfig.watermarkY + HudRenderer.HEIGHT;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x80000000);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                "Przeciagnij watermark myszka. K lub Esc zamyka.",
                this.width / 2, 10, 0xFFFFFFFF);
        HudRenderer.drawWatermark(ctx, SnyxConfig.watermarkX, SnyxConfig.watermarkY,
                dragging || overWatermark(mouseX, mouseY));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && overWatermark(mx, my)) {
            dragging = true;
            grabX = (int) mx - SnyxConfig.watermarkX;
            grabY = (int) my - SnyxConfig.watermarkY;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            int maxX = this.width - HudRenderer.watermarkWidth();
            int maxY = this.height - HudRenderer.HEIGHT;
            SnyxConfig.watermarkX = Math.max(0, Math.min(maxX, (int) mx - grabX));
            SnyxConfig.watermarkY = Math.max(0, Math.min(maxY, (int) my - grabY));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
